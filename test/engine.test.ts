import { describe, expect, it } from 'vitest';
import { CURATED_DEFINITIONS, curatedEditionFor, curatedPuzzles } from '../src/shared/catalog';
import { calculateScore, checkHardModeAnswer, compile, tokenize } from '../src/shared/engine';
import { pickErrors } from '../src/shared/generator';
import { validateBrief } from '../src/worker/ai';
import { parseRss } from '../src/worker/feeds';
import { extractParagraphs } from '../src/worker/text';

const SAMPLE_SUMMARY =
  "The European Union has announced a new plan to cut carbon emissions from heavy industry by forty percent before 2035. Officials said the policy would affect steel and cement makers first, because their factories produce more pollution than any other sector. Several member states have warned that the rules could raise prices for consumers, but supporters argue the long-term savings will outweigh the costs. The commission's proposal also includes a fund worth 20 billion euros to help smaller companies upgrade their equipment. Lawmakers are expected to debate the measure next week, and a final vote could come before the summer recess if negotiators reach an agreement on how the money will be shared between countries.";

describe('curated catalog', () => {
  it('compiles all 21 curated puzzles', () => {
    expect(CURATED_DEFINITIONS).toHaveLength(21);
    const puzzles = curatedPuzzles();
    for (const p of puzzles) {
      expect(p.errors).toHaveLength(5);
      // Every corrupted token differs from the clean token, and nothing else changed.
      for (const t of p.tokens) {
        if (t.errorId == null) expect(t.corruptedText).toBe(t.cleanText);
      }
    }
  });

  it('rotates a 7-story offline edition by day', () => {
    const a = curatedEditionFor(new Date(2026, 11, 24));
    const b = curatedEditionFor(new Date(2026, 11, 25));
    expect(a).toHaveLength(7);
    expect(a[0].definition.id).not.toBe(b[0].definition.id);
  });

  it('keeps option order stable', () => {
    const def = CURATED_DEFINITIONS[0];
    expect(compile(def).errors[0].options).toEqual(compile(def).errors[0].options);
  });
});

describe('scoring', () => {
  it('matches the original rules', () => {
    expect(calculateScore(5, 4, 1, true).totalScore).toBe(500 + 100 + 50 - 25);
    expect(calculateScore(0, 0, 10, false).totalScore).toBe(0);
  });

  it('accepts hard-mode answers with curly quotes and case differences', () => {
    const p = curatedPuzzles()[0];
    const its = p.errors.find((e) => e.originalPhrase === 'its')!;
    expect(checkHardModeAnswer('  ITS ', its)).toBe(true);
    expect(checkHardModeAnswer("it's", its)).toBe(false);
  });
});

describe('generator', () => {
  it('picks 4–5 verifiable, mostly context-heavy errors from an AI-style summary', () => {
    const errors = pickErrors(SAMPLE_SUMMARY, 'sample')!;
    expect(errors.length).toBeGreaterThanOrEqual(4);
    const puzzle = compile({
      id: 'sample',
      number: 1,
      playDate: '2026-12-30',
      headline: 'EU plans industry emissions cut',
      category: 'CLIMATE',
      sourceName: 'Test',
      sourceUrl: 'https://example.com',
      cleanSummary: SAMPLE_SUMMARY,
      errors,
      bonusQuestion: { prompt: 'Why?', options: ['a', 'b', 'c'], correctIndex: 0 },
    });
    const lower = errors.map((e) => e.originalPhrase.toLowerCase());
    expect(new Set(lower).size).toBe(lower.length);
    const context = puzzle.errors.filter((e) => e.errorType !== 'SPELLING').length;
    expect(context).toBeGreaterThanOrEqual(3);
  });
});

describe('AI brief validation', () => {
  const good = {
    summary: SAMPLE_SUMMARY,
    question: {
      prompt: 'Why do some member states oppose the plan?',
      correct: 'They fear the rules could push up consumer prices.',
      distractors: ['They think the fund is too small for big firms', 'They want the vote delayed until 2035'],
    },
  };

  it('accepts a well-formed brief and shuffles the correct answer in', () => {
    const brief = validateBrief(good, 'fallback', 'seed')!;
    expect(brief).not.toBeNull();
    expect(brief.bonusQuestion.options[brief.bonusQuestion.correctIndex]).toBe('They fear the rules could push up consumer prices');
    expect(tokenize(brief.summary).length).toBeGreaterThan(85);
  });

  it('rejects summaries that are too short or questions with duplicate options', () => {
    expect(validateBrief({ ...good, summary: 'Too short.' }, 'f', 's')).toBeNull();
    expect(
      validateBrief({ ...good, question: { ...good.question, distractors: [good.question.correct, 'x y z'] } }, 'f', 's'),
    ).toBeNull();
  });

  it("keeps the publisher's headline", () => {
    expect(validateBrief(good, 'Original feed headline here', 's')!.headline).toBe('Original feed headline here');
  });
});

describe('feed parsing', () => {
  it('parses RSS items with CDATA and entities', () => {
    const xml = `<rss><channel><item><title><![CDATA[Scientists find water on a distant moon]]></title>
      <link>https://example.com/a</link>
      <description><![CDATA[<p>Researchers said the discovery&nbsp;was &ldquo;remarkable&rdquo; for the field.</p><p>Continue reading...</p>]]></description>
      </item></channel></rss>`;
    const [item] = parseRss(xml, { url: '', sourceName: 'Test', category: 'SCIENCE' });
    expect(item.headline).toBe('Scientists find water on a distant moon');
    expect(item.paragraphs).toEqual(['Researchers said the discovery was "remarkable" for the field.']);
  });

  it('drops captions and boilerplate paragraphs', () => {
    const html = '<figure><p>Photograph: someone</p></figure><p>Sign up for our newsletter today please</p><p>A real paragraph that has enough words in it to count.</p>';
    expect(extractParagraphs(html)).toEqual(['A real paragraph that has enough words in it to count.']);
  });
});
