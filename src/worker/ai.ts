import { hashString, seededRandom, shuffled } from '../shared/engine';
import type { BonusQuestion } from '../shared/models';
import { cleanPlainText, trimToWordWindow, wordCount } from './text';

export const DEFAULT_MODEL = '@cf/meta/llama-3.3-70b-instruct-fp8-fast';

export interface AiBrief {
  headline: string;
  summary: string;
  bonusQuestion: BonusQuestion;
}

const SYSTEM_PROMPT = `You are a senior wire-service news editor. You write short, strictly factual news briefs for a daily proofreading game: readers study your copy closely and answer a comprehension question about it, so the copy must be accurate, clear, and grammatically flawless.`;

const buildUserPrompt = (headline: string, source: string, article: string) => `Write a brief of the article below as JSON.

"summary": one paragraph of 100 to 125 words in 5 to 7 complete sentences.
- Use ONLY facts stated in the article. No outside knowledge, speculation, or opinion.
- Lead with the core news (who did what, where, when), then the most important details, then consequences or context.
- Neutral third-person news style with American English spelling.
- Plain ASCII punctuation only: straight apostrophes and quotes, no em dashes, no ellipses. No direct quotations, lists, markdown, or line breaks.
- Write flowing, natural prose: vary sentence openings and length, and do not start consecutive sentences with the same words.
- Every sentence must carry a concrete fact. No filler, tributes, or wrap-up lines such as "He will be remembered..." or "This is a significant development."
- If the article is a review, interview, or opinion piece, say so and attribute its views to the writer ("the critic argues..."); never state opinions as fact.
- Spell every name exactly as it appears in the article.
- Use standard English. Possessives, comparisons, and perfect tenses (such as "has been" or "have warned") are welcome where they fit the facts.

"question": a multiple-choice comprehension check about the summary you wrote.
- "prompt": one question about a specific detail of the story (why something happened, what it led to, what someone decided or found). It must NOT be answerable from the headline alone or from general knowledge, so never ask who someone is or what their job is.
- "correct": the right answer, paraphrased rather than copied, 5 to 14 words.
- "distractors": exactly two wrong answers. Each must be specific and believable to someone who skimmed the story: reuse people, places, or ideas from the article but attach them to the wrong outcome or reason. Match the correct answer's length and grammatical form. Avoid giveaways like "only", "never", "no known", "all of the above", or "none of the above".

Source: ${source}
Headline: ${headline}

Article:
${article}`;

const RESPONSE_SCHEMA = {
  type: 'object',
  properties: {
    summary: { type: 'string' },
    question: {
      type: 'object',
      properties: {
        prompt: { type: 'string' },
        correct: { type: 'string' },
        distractors: { type: 'array', items: { type: 'string' }, minItems: 2, maxItems: 2 },
      },
      required: ['prompt', 'correct', 'distractors'],
    },
  },
  required: ['summary', 'question'],
};

interface RawBrief {
  summary?: unknown;
  question?: { prompt?: unknown; correct?: unknown; distractors?: unknown };
}

/** Pulls the model's answer out of Workers AI, OpenAI chat, or Responses-style results. */
function extractOutput(result: unknown): unknown {
  const r = result as {
    response?: unknown;
    choices?: { message?: { content?: unknown } }[];
    output?: { type?: string; content?: { type?: string; text?: string }[] }[];
  } | null;
  if (!r || typeof r !== 'object') return result;
  if (r.response !== undefined) return r.response;
  if (r.choices?.[0]?.message?.content !== undefined) return r.choices[0].message.content;
  const text = r.output
    ?.filter((o) => o.type === 'message')
    .flatMap((o) => o.content ?? [])
    .find((c) => c.type === 'output_text')?.text;
  return text ?? null;
}

function parseResponse(response: unknown): RawBrief | null {
  if (response && typeof response === 'object') return response as RawBrief;
  if (typeof response !== 'string') return null;
  const text = response.replace(/^```(?:json)?\s*|\s*```$/g, '');
  const start = text.indexOf('{');
  const end = text.lastIndexOf('}');
  if (start < 0 || end <= start) return null;
  try {
    return JSON.parse(text.slice(start, end + 1));
  } catch {
    return null;
  }
}

const tidy = (s: unknown) =>
  typeof s === 'string'
    ? cleanPlainText(s)
        .replace(/[\u2010\u2011\u2012]/g, '-')
        .replace(/(\d) %/g, '$1%')
        .replace(/ — |—/g, ', ')
        .replace(/\s+,/g, ',')
        .replace(/…/g, '...')
    : '';

const tidyOption = (s: unknown) => tidy(s).replace(/[.;]+$/, '').replace(/^[a-z]/, (c) => c.toUpperCase());

/**
 * Validates a model response; the publisher's headline is always kept (an AI-rewritten
 * headline with a typo would be indistinguishable from a planted error).
 */
export function validateBrief(raw: RawBrief | null, headline: string, seedKey: string): AiBrief | null {
  const result = checkBrief(raw, headline, seedKey);
  return typeof result === 'string' ? null : result;
}

/** Like validateBrief, but returns the rejection reason as a string. */
export function checkBrief(raw: RawBrief | null, headline: string, seedKey: string): AiBrief | string {
  if (!raw) return 'unparseable response';
  let summary = tidy(raw.summary);
  // Models overshoot the length target; trim to whole sentences rather than discard.
  if (wordCount(summary) > 140) summary = trimToWordWindow(summary, 90, 135) ?? summary;
  const words = wordCount(summary);
  if (words < 85 || words > 155) return `summary has ${words} words`;
  if (!/[.!?]$/.test(summary)) return 'summary does not end with a sentence';
  if (/[\n*#]/.test(summary)) return 'summary contains markdown';

  const q = raw.question;
  const prompt = tidy(q?.prompt).replace(/[.:]?$/, (end) => (end === '?' ? end : '?')).replace(/\?\?$/, '?');
  const correct = tidyOption(q?.correct);
  const distractors = Array.isArray(q?.distractors) ? q.distractors.map(tidyOption) : [];
  if (!prompt.endsWith('?') || prompt.length < 15 || prompt.length > 200) return `bad question prompt: ${prompt}`;
  const options = [correct, ...distractors];
  if (options.length !== 3 || options.some((o) => o.length < 3 || o.length > 140)) return `bad options: ${JSON.stringify(options)}`;
  if (new Set(options.map((o) => o.toLowerCase())).size !== 3) return 'duplicate options';
  if (options.some((o) => /\b(all|none) of the above\b/i.test(o))) return '"of the above" option';

  const order = shuffled([0, 1, 2], seededRandom(hashString(`${seedKey}:bonus`)));
  return {
    headline,
    summary,
    bonusQuestion: { prompt, options: order.map((i) => options[i]), correctIndex: order.indexOf(0) },
  };
}

export async function summarizeWithAi(
  ai: Ai,
  model: string,
  input: { headline: string; sourceName: string; articleText: string; seedKey: string },
): Promise<AiBrief | null> {
  const article = input.articleText.slice(0, 9000);
  // Two attempts: JSON mode can occasionally produce an out-of-range summary.
  for (let attempt = 0; attempt < 2; attempt++) {
    try {
      const result = (await ai.run(model as keyof AiModels, {
        messages: [
          { role: 'system', content: SYSTEM_PROMPT },
          { role: 'user', content: buildUserPrompt(input.headline, input.sourceName, article) },
        ],
        response_format: { type: 'json_schema', json_schema: RESPONSE_SCHEMA },
        max_tokens: 3000,
        temperature: attempt === 0 ? 0.3 : 0.5,
      } as never)) as unknown;
      const brief = checkBrief(parseResponse(extractOutput(result)), input.headline, input.seedKey);
      if (typeof brief !== 'string') return brief;
      console.warn(`Rejected AI brief (${brief}):`, input.headline);
    } catch (err) {
      console.warn('Workers AI call failed', input.headline, String(err));
    }
  }
  return null;
}
