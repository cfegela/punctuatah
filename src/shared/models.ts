export type ErrorType = 'HOMOPHONE' | 'GRAMMAR' | 'PUNCTUATION' | 'SPELLING';

export const ERROR_TYPES: Record<ErrorType, { label: string; contextHeavy: boolean }> = {
  HOMOPHONE: { label: 'Word Choice', contextHeavy: true },
  GRAMMAR: { label: 'Grammar', contextHeavy: true },
  PUNCTUATION: { label: 'Punctuation', contextHeavy: true },
  SPELLING: { label: 'Spelling', contextHeavy: false },
};

export type NewsCategory = 'WORLD' | 'SCIENCE' | 'TECH' | 'BUSINESS' | 'CLIMATE' | 'HEALTH' | 'CULTURE';

export const CATEGORIES: { id: NewsCategory; label: string }[] = [
  { id: 'WORLD', label: 'World' },
  { id: 'SCIENCE', label: 'Science' },
  { id: 'TECH', label: 'Tech' },
  { id: 'BUSINESS', label: 'Business' },
  { id: 'CLIMATE', label: 'Climate' },
  { id: 'HEALTH', label: 'Health' },
  { id: 'CULTURE', label: 'Culture' },
];

export const categoryLabel = (c: NewsCategory) => CATEGORIES.find((x) => x.id === c)?.label ?? c;

export interface ErrorSpec {
  originalPhrase: string;
  corruptedPhrase: string;
  errorType: ErrorType;
  distractors: string[];
  explanation: string;
}

export interface BonusQuestion {
  prompt: string;
  options: string[];
  correctIndex: number;
}

export interface PuzzleDefinition {
  id: string;
  number: number;
  playDate: string;
  headline: string;
  category: NewsCategory;
  sourceName: string;
  sourceUrl: string;
  cleanSummary: string;
  errors: ErrorSpec[];
  bonusQuestion: BonusQuestion;
  /** How the summary was produced: 'ai' (Workers AI) or 'extract' (trimmed article text). */
  summarySource?: 'ai' | 'extract' | 'curated';
}

export interface TokenSpan {
  index: number;
  cleanText: string;
  corruptedText: string;
  errorId: number | null;
}

export interface VerifiedError {
  errorId: number;
  tokenIndices: number[];
  originalPhrase: string;
  corruptedPhrase: string;
  originalDisplayTokens: string[];
  corruptedDisplayTokens: string[];
  errorType: ErrorType;
  options: string[];
  explanation: string;
}

export interface CompiledPuzzle {
  definition: PuzzleDefinition;
  tokens: TokenSpan[];
  errors: VerifiedError[];
}

export interface ScoringResult {
  basePoints: number;
  streakBonusPoints: number;
  falsePositivePenalty: number;
  bonusPoints: number;
  totalScore: number;
}

export interface Edition {
  date: string;
  generatedAt: string;
  model: string | null;
  puzzles: PuzzleDefinition[];
}
