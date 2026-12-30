import type { Edition } from '../shared/models';

export interface PlayRecord {
  puzzleId: string;
  bestScore: number;
  lastScore: number;
  errorsFound: number;
  totalErrors: number;
  falsePositives: number;
  bonusCorrect: boolean;
  hardMode: boolean;
  durationMs: number;
  completedDate: string;
  playsCount: number;
}

export interface PlayerStats {
  currentStreak: number;
  bestStreak: number;
  storiesRead: number;
  totalFixes: number;
  totalFalsePositives: number;
  bonusCorrectCount: number;
  totalBestScore: number;
  hardModeWins: number;
  accuracyPercent: number;
  bonusRatePercent: number;
}

const KEYS = {
  records: 'punctuatah.records.v1',
  streak: 'punctuatah.streak.v1',
  hardMode: 'punctuatah.hardMode.v1',
  edition: 'punctuatah.edition.v1',
  seenHelp: 'punctuatah.seenHelp.v1',
};

interface StreakState {
  lastDate: string | null;
  current: number;
  best: number;
}

const read = <T,>(key: string, fallback: T): T => {
  try {
    const raw = localStorage.getItem(key);
    return raw ? (JSON.parse(raw) as T) : fallback;
  } catch {
    return fallback;
  }
};
const write = (key: string, value: unknown) => {
  try {
    localStorage.setItem(key, JSON.stringify(value));
  } catch {
    /* storage full or disabled — progress just won't persist */
  }
};

export const localDate = (d = new Date()) =>
  `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;

const daysBetween = (a: string, b: string) => Math.round((Date.parse(b) - Date.parse(a)) / 86_400_000);

export const loadRecords = (): Record<string, PlayRecord> => read(KEYS.records, {});

export function loadStats(records = loadRecords(), today = localDate()): PlayerStats {
  const streak = read<StreakState>(KEYS.streak, { lastDate: null, current: 0, best: 0 });
  const active = streak.lastDate && daysBetween(streak.lastDate, today) <= 1 ? streak.current : 0;
  const values = Object.values(records);
  const totalFixes = values.reduce((s, r) => s + r.errorsFound, 0);
  const totalFalsePositives = values.reduce((s, r) => s + r.falsePositives, 0);
  const bonusCorrectCount = values.filter((r) => r.bonusCorrect).length;
  const attempts = totalFixes + totalFalsePositives;
  return {
    currentStreak: active,
    bestStreak: streak.best,
    storiesRead: values.length,
    totalFixes,
    totalFalsePositives,
    bonusCorrectCount,
    totalBestScore: values.reduce((s, r) => s + r.bestScore, 0),
    hardModeWins: values.filter((r) => r.hardMode).length,
    accuracyPercent: attempts ? Math.floor((totalFixes / attempts) * 100) : 100,
    bonusRatePercent: values.length ? Math.floor((bonusCorrectCount / values.length) * 100) : 0,
  };
}

export function recordCompletion(
  r: Omit<PlayRecord, 'bestScore' | 'lastScore' | 'completedDate' | 'playsCount'> & { score: number },
): { records: Record<string, PlayRecord>; stats: PlayerStats } {
  const today = localDate();
  const records = loadRecords();
  const prev = records[r.puzzleId];
  records[r.puzzleId] = prev
    ? {
        ...prev,
        bestScore: Math.max(prev.bestScore, r.score),
        lastScore: r.score,
        errorsFound: Math.max(prev.errorsFound, r.errorsFound),
        falsePositives: Math.min(prev.falsePositives, r.falsePositives),
        bonusCorrect: prev.bonusCorrect || r.bonusCorrect,
        hardMode: prev.hardMode || r.hardMode,
        durationMs: prev.durationMs ? Math.min(prev.durationMs, r.durationMs) : r.durationMs,
        completedDate: today,
        playsCount: prev.playsCount + 1,
      }
    : {
        puzzleId: r.puzzleId,
        bestScore: r.score,
        lastScore: r.score,
        errorsFound: r.errorsFound,
        totalErrors: r.totalErrors,
        falsePositives: r.falsePositives,
        bonusCorrect: r.bonusCorrect,
        hardMode: r.hardMode,
        durationMs: r.durationMs,
        completedDate: today,
        playsCount: 1,
      };
  write(KEYS.records, records);

  const streak = read<StreakState>(KEYS.streak, { lastDate: null, current: 0, best: 0 });
  const gap = streak.lastDate ? daysBetween(streak.lastDate, today) : null;
  const current = gap === 0 ? Math.max(1, streak.current) : gap === 1 ? streak.current + 1 : 1;
  write(KEYS.streak, { lastDate: today, current, best: Math.max(streak.best, current) });

  return { records, stats: loadStats(records, today) };
}

export const isHardModeDefault = () => read(KEYS.hardMode, false);
export const setHardModeDefault = (v: boolean) => write(KEYS.hardMode, v);

export const hasSeenHelp = () => read(KEYS.seenHelp, false);
export const markHelpSeen = () => write(KEYS.seenHelp, true);

/** Last live edition, so a reload (or flaky network) still shows real news. */
export const loadCachedEdition = () => read<Edition | null>(KEYS.edition, null);
export const saveCachedEdition = (e: Edition) => write(KEYS.edition, e);
