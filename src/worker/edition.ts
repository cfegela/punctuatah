import { compile, hashString, seededRandom, shuffled } from '../shared/engine';
import { buildPuzzle } from '../shared/generator';
import { CATEGORIES, type BonusQuestion, type CompiledPuzzle, type Edition, type NewsCategory } from '../shared/models';
import { DEFAULT_MODEL, summarizeWithAi } from './ai';
import { FEEDS, fetchArticleText, fetchFeed, type FeedItem } from './feeds';
import { ensureSentenceEnd, trimToWordWindow, wordCount } from './text';

export interface EditionEnv {
  AI: Ai;
  AI_MODEL?: string;
  STORIES_PER_CATEGORY?: string;
}

const MAX_ATTEMPTS_PER_CATEGORY = 4;

const articleId = (date: string, url: string) => `live-${date}-${hashString(url).toString(16)}`;

/** Extractive fallback (the pre-AI behaviour) for when Workers AI is unavailable. */
function extractiveBrief(item: FeedItem, articleText: string, takeaways: string[], seedKey: string) {
  const paras = articleText.split(/\n\n+/);
  const body = paras.length >= 2 && wordCount(paras[0]) <= 35 ? paras.slice(1) : paras;
  const summary =
    trimToWordWindow(body.map(ensureSentenceEnd).join(' '), 80, 135) ??
    trimToWordWindow(paras.map(ensureSentenceEnd).join(' '), 80, 135);
  if (!summary) return null;
  const correct = item.paragraphs[0] && item.paragraphs[0].length <= 150 ? item.paragraphs[0] : summary.split(/(?<=\.)\s/)[0];
  const rng = seededRandom(hashString(`${seedKey}:bonus`));
  const distractors = shuffled(
    takeaways.filter((t) => t.length >= 25 && t.toLowerCase() !== correct.toLowerCase()),
    rng,
  ).slice(0, 2);
  if (distractors.length < 2) return null;
  const options = shuffled([correct, ...distractors], rng).map((o) => (o.length > 130 ? `${o.slice(0, 127).replace(/\s+\S*$/, '')}…` : o));
  const bonusQuestion: BonusQuestion = {
    prompt: 'Which takeaway accurately matches this news brief?',
    options,
    correctIndex: options.findIndex((o) => o.startsWith(correct.slice(0, 40))),
  };
  return { headline: item.headline, summary, bonusQuestion };
}

export async function buildEdition(env: EditionEnv, date: string): Promise<Edition> {
  const model = env.AI_MODEL || DEFAULT_MODEL;
  const perCategory = Math.max(1, Math.min(4, Number(env.STORIES_PER_CATEGORY) || 2));

  const feeds = await Promise.allSettled(FEEDS.map(fetchFeed));
  const seen = new Set<string>();
  const items = feeds
    .flatMap((r) => (r.status === 'fulfilled' ? r.value : []))
    .filter((i) => !seen.has(i.url) && seen.add(i.url));
  if (!items.length) throw new Error('No feed items could be fetched');

  const takeaways = items.map((i) => i.paragraphs[0]).filter(Boolean);
  let aiCount = 0;

  const byCategory = await Promise.all(
    CATEGORIES.map(async ({ id: category }) => {
      const pool = items.filter((i) => i.category === category).slice(0, MAX_ATTEMPTS_PER_CATEGORY);
      const built: CompiledPuzzle[] = [];
      for (const item of pool) {
        if (built.length >= perCategory) break;
        const id = articleId(date, item.url);
        const articleText = await fetchArticleText(item.url, item.paragraphs);
        if (wordCount(articleText) < 60) continue;
        const ai = await summarizeWithAi(env.AI, model, {
          headline: item.headline,
          sourceName: item.sourceName,
          articleText,
          seedKey: id,
        });
        const brief = ai ?? extractiveBrief(item, articleText, takeaways, id);
        if (!brief) continue;
        const puzzle = buildPuzzle(
          {
            id,
            headline: brief.headline,
            category: category as NewsCategory,
            sourceName: item.sourceName,
            sourceUrl: item.url,
            playDate: date,
            cleanSummary: brief.summary,
            summarySource: ai ? 'ai' : 'extract',
          },
          0,
          brief.bonusQuestion,
        );
        if (puzzle) {
          built.push(puzzle);
          if (ai) aiCount++;
        }
      }
      return built;
    }),
  );

  // Round-robin across beats so stories #1–#7 span every category.
  const interleaved: CompiledPuzzle[] = [];
  for (let round = 0; round < perCategory; round++) {
    for (const list of byCategory) if (list[round]) interleaved.push(list[round]);
  }
  const puzzles = interleaved.map((p, i) => compile({ ...p.definition, number: i + 1 }).definition);

  return {
    date,
    generatedAt: new Date().toISOString(),
    model: aiCount ? model : null,
    puzzles,
  };
}
