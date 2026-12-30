import type { CompiledPuzzle, ErrorSpec, PuzzleDefinition, ScoringResult, TokenSpan, VerifiedError } from './models';

export const POINTS_PER_FIX = 100;
export const STREAK_BONUS_POINTS = 25;
export const FALSE_POSITIVE_PENALTY = 25;
export const COMPREHENSION_BONUS_POINTS = 50;

export const MIN_WORDS = 70;
export const MAX_WORDS = 165;

const LEADING_PUNCT = new Set(['"', '“', '(', '[']);
const TRAILING_PUNCT = new Set(['.', ',', ';', ':', '!', '?', '"', '”', ')', ']']);

export const tokenize = (text: string) => text.trim().split(/\s+/).filter(Boolean);

export function stripOuterPunct(token: string): string {
  let start = 0;
  while (start < token.length && LEADING_PUNCT.has(token[start])) start++;
  let end = token.length;
  while (end > start && TRAILING_PUNCT.has(token[end - 1])) end--;
  return token.slice(start, end);
}

/** Deterministic string hash → 32-bit seed. */
export function hashString(s: string): number {
  let h = 2166136261;
  for (let i = 0; i < s.length; i++) {
    h ^= s.charCodeAt(i);
    h = Math.imul(h, 16777619);
  }
  return h >>> 0;
}

/** Small seeded PRNG (mulberry32) so option order is stable across devices. */
export function seededRandom(seed: number): () => number {
  let a = seed >>> 0;
  return () => {
    a = (a + 0x6d2b79f5) >>> 0;
    let t = a;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

export function shuffled<T>(items: readonly T[], rng: () => number): T[] {
  const a = [...items];
  for (let i = a.length - 1; i > 0; i--) {
    const j = Math.floor(rng() * (i + 1));
    [a[i], a[j]] = [a[j], a[i]];
  }
  return a;
}

export interface PhraseMatch {
  start: number;
  prefix: string;
  suffix: string;
}

/**
 * Finds every place [phraseParts] occurs in [rawTokens], allowing outer punctuation
 * (quotes, trailing commas/periods) around the phrase boundaries.
 */
export function findMatches(rawTokens: string[], phraseParts: string[], exactPunctuationMatch: boolean): PhraseMatch[] {
  const exact: PhraseMatch[] = [];
  const stripped: PhraseMatch[] = [];
  const n = phraseParts.length;

  for (let i = 0; i <= rawTokens.length - n; i++) {
    let allExact = true;
    for (let k = 0; k < n; k++) {
      if (rawTokens[i + k] !== phraseParts[k]) {
        allExact = false;
        break;
      }
    }
    if (allExact) {
      exact.push({ start: i, prefix: '', suffix: '' });
      continue;
    }

    const first = rawTokens[i];
    const last = rawTokens[i + n - 1];
    let leadEnd = 0;
    while (leadEnd < first.length && LEADING_PUNCT.has(first[leadEnd])) leadEnd++;
    const prefix = first.slice(0, leadEnd);
    let trailStart = last.length;
    while (trailStart > 0 && TRAILING_PUNCT.has(last[trailStart - 1])) trailStart--;
    const suffix = last.slice(trailStart);

    if (exactPunctuationMatch && !prefix && !suffix) continue;

    let allMatch = true;
    for (let k = 0; k < n; k++) {
      let tok = rawTokens[i + k];
      if (k === 0 && prefix) tok = tok.slice(prefix.length);
      if (k === n - 1 && suffix) tok = tok.slice(0, tok.length - suffix.length);
      if (tok !== phraseParts[k]) {
        allMatch = false;
        break;
      }
    }
    if (allMatch) stripped.push({ start: i, prefix, suffix });
  }

  return exact.length && exactPunctuationMatch ? exact : [...exact, ...stripped];
}

class PuzzleValidationError extends Error {}

function require(cond: boolean, msg: string): asserts cond {
  if (!cond) throw new PuzzleValidationError(msg);
}

/**
 * Tokenizes the clean summary, verifies every ErrorSpec matches exactly one non-overlapping
 * span, applies the corruptions, and builds deterministically shuffled tap-to-fix options.
 * Throws if the definition is invalid.
 */
export function compile(def: PuzzleDefinition): CompiledPuzzle {
  const raw = tokenize(def.cleanSummary);
  const id = def.id;
  require(raw.length >= MIN_WORDS && raw.length <= MAX_WORDS, `${id}: word count ${raw.length} out of range`);
  require(def.errors.length >= 4 && def.errors.length <= 6, `${id}: must have 4–6 errors`);
  require(def.bonusQuestion.options.length === 3, `${id}: bonus must have 3 options`);
  require(def.bonusQuestion.correctIndex >= 0 && def.bonusQuestion.correctIndex <= 2, `${id}: bad correctIndex`);

  const used = new Set<number>();
  const placements: { spec: ErrorSpec; match: PhraseMatch; count: number }[] = [];

  for (const spec of def.errors) {
    require(spec.originalPhrase !== spec.corruptedPhrase, `${id}: corrupted equals original '${spec.originalPhrase}'`);
    require(spec.distractors.length === 2, `${id}: '${spec.originalPhrase}' needs 2 distractors`);
    require(new Set([spec.originalPhrase, ...spec.distractors]).size === 3, `${id}: '${spec.originalPhrase}' options not distinct`);
    const parts = tokenize(spec.originalPhrase);
    const corrParts = tokenize(spec.corruptedPhrase);
    require(parts.length === corrParts.length, `${id}: token count mismatch for '${spec.originalPhrase}'`);
    const matches = findMatches(raw, parts, spec.errorType === 'PUNCTUATION');
    require(matches.length === 1, `${id}: '${spec.originalPhrase}' matched ${matches.length} times`);
    const m = matches[0];
    for (let i = m.start; i < m.start + parts.length; i++) {
      require(!used.has(i), `${id}: '${spec.originalPhrase}' overlaps another error`);
      used.add(i);
    }
    placements.push({ spec, match: m, count: parts.length });
  }

  placements.sort((a, b) => a.match.start - b.match.start);

  const tokenMap = new Map<number, { errorId: number; corrupted: string }>();
  const errors: VerifiedError[] = placements.map(({ spec, match, count }, errorId) => {
    const orig = tokenize(spec.originalPhrase);
    const corr = tokenize(spec.corruptedPhrase);
    const indices = Array.from({ length: count }, (_, k) => match.start + k);
    const originalDisplayTokens: string[] = [];
    const corruptedDisplayTokens: string[] = [];
    indices.forEach((tokenIdx, local) => {
      const lead = local === 0 ? match.prefix : '';
      const trail = local === indices.length - 1 ? match.suffix : '';
      const cleanTok = lead + orig[local] + trail;
      const corrTok = lead + corr[local] + trail;
      require(cleanTok === raw[tokenIdx], `${id}: reconstructed '${cleanTok}' != '${raw[tokenIdx]}'`);
      originalDisplayTokens.push(cleanTok);
      corruptedDisplayTokens.push(corrTok);
      tokenMap.set(tokenIdx, { errorId, corrupted: corrTok });
    });
    const rng = seededRandom(hashString(`${id}#${errorId}`));
    return {
      errorId,
      tokenIndices: indices,
      originalPhrase: spec.originalPhrase,
      corruptedPhrase: spec.corruptedPhrase,
      originalDisplayTokens,
      corruptedDisplayTokens,
      errorType: spec.errorType,
      options: shuffled([spec.originalPhrase, ...spec.distractors], rng),
      explanation: spec.explanation,
    };
  });

  const tokens: TokenSpan[] = raw.map((cleanText, index) => {
    const mapped = tokenMap.get(index);
    return { index, cleanText, corruptedText: mapped?.corrupted ?? cleanText, errorId: mapped?.errorId ?? null };
  });

  return { definition: def, tokens, errors };
}

export function tryCompile(def: PuzzleDefinition): CompiledPuzzle | null {
  try {
    return compile(def);
  } catch {
    return null;
  }
}

export function errorForToken(puzzle: CompiledPuzzle, tokenIndex: number): VerifiedError | null {
  const id = puzzle.tokens[tokenIndex]?.errorId;
  if (id == null) return null;
  return puzzle.errors.find((e) => e.errorId === id) ?? null;
}

const normalizeAnswer = (text: string) =>
  text
    .trim()
    .replace(/[’‘]/g, "'")
    .replace(/[“”]/g, '"')
    .replace(/\s+/g, ' ')
    .toLowerCase();

export function checkHardModeAnswer(input: string, error: VerifiedError): boolean {
  const n = normalizeAnswer(input);
  if (!n) return false;
  return n === normalizeAnswer(error.originalPhrase) || n === normalizeAnswer(error.originalDisplayTokens.join(' '));
}

export function calculateScore(errorsFound: number, streakBonuses: number, falsePositives: number, bonusCorrect: boolean): ScoringResult {
  const basePoints = errorsFound * POINTS_PER_FIX;
  const streakBonusPoints = streakBonuses * STREAK_BONUS_POINTS;
  const falsePositivePenalty = falsePositives * FALSE_POSITIVE_PENALTY;
  const bonusPoints = bonusCorrect ? COMPREHENSION_BONUS_POINTS : 0;
  return {
    basePoints,
    streakBonusPoints,
    falsePositivePenalty,
    bonusPoints,
    totalScore: Math.max(0, basePoints + streakBonusPoints + bonusPoints - falsePositivePenalty),
  };
}

export function buildShareText(opts: {
  puzzle: CompiledPuzzle;
  errorsFound: number;
  falsePositives: number;
  bonusCorrect: boolean;
  totalScore: number;
  hardMode: boolean;
  gaveUp: boolean;
}): string {
  const { puzzle, errorsFound, falsePositives, bonusCorrect, totalScore, hardMode, gaveUp } = opts;
  const status = gaveUp ? '🏳️ Gave up' : `🧠 Bonus ${bonusCorrect ? '✓' : '✗'}`;
  const mode = hardMode ? ' | 🔥 Hard Mode' : '';
  const blocks = puzzle.errors.map((_, i) => (i < errorsFound ? '🟩' : '⬜')).join('');
  const slips = falsePositives === 1 ? '1 slip' : `${falsePositives} slips`;
  return `Punctuatah #${puzzle.definition.number} — ${errorsFound}/${puzzle.errors.length} fixes | ${status} | ${totalScore} pts${mode}\n${blocks} (${slips})\n"${puzzle.definition.headline}"`;
}
