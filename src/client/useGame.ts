import { useCallback, useEffect, useRef, useState } from 'preact/hooks';
import { curatedEditionFor, curatedPuzzles } from '../shared/catalog';
import {
  COMPREHENSION_BONUS_POINTS,
  FALSE_POSITIVE_PENALTY,
  POINTS_PER_FIX,
  STREAK_BONUS_POINTS,
  buildShareText,
  calculateScore,
  checkHardModeAnswer,
  errorForToken,
  tryCompile,
} from '../shared/engine';
import { ERROR_TYPES, type CompiledPuzzle, type Edition, type NewsCategory, type ScoringResult, type VerifiedError } from '../shared/models';
import * as store from './store';

export type Tab = 'play' | 'archive' | 'stats';
export type Phase = 'playing' | 'bonus' | 'summary';
export type FeedbackKind = 'success' | 'error' | 'info';

export interface Feedback {
  title: string;
  detail: string;
  delta: string | null;
  kind: FeedbackKind;
  id: number;
}

export interface GameState {
  tab: Tab;
  dailyEdition: CompiledPuzzle[];
  editionDate: string | null;
  editionModel: string | null;
  allPuzzles: CompiledPuzzle[];
  liveLoaded: boolean;
  refreshing: boolean;
  puzzle: CompiledPuzzle;
  phase: Phase;
  fixed: Set<number>;
  revealed: Set<number>;
  gaveUp: boolean;
  showGiveUp: boolean;
  selectedErrorId: number | null;
  hardMode: boolean;
  hardInput: string;
  hardWrong: boolean;
  shake: { index: number; nonce: number } | null;
  streak: number;
  streakBonuses: number;
  falsePositives: number;
  bonusSelected: number | null;
  bonusCorrect: boolean | null;
  scoring: ScoringResult;
  feedback: Feedback | null;
  roundStart: number;
  category: NewsCategory | null;
  records: Record<string, store.PlayRecord>;
  stats: store.PlayerStats;
  showHelp: boolean;
}

const EMPTY_SCORE: ScoringResult = { basePoints: 0, streakBonusPoints: 0, falsePositivePenalty: 0, bonusPoints: 0, totalScore: 0 };
let feedbackSeq = 0;
const fb = (title: string, detail: string, delta: string | null, kind: FeedbackKind): Feedback => ({
  title,
  detail,
  delta,
  kind,
  id: ++feedbackSeq,
});

const merge = (daily: CompiledPuzzle[], curated: CompiledPuzzle[]) => {
  const seen = new Set<string>();
  return [...daily, ...curated].filter((p) => !seen.has(p.definition.id) && seen.add(p.definition.id));
};

const compileEdition = (e: Edition) =>
  e.puzzles.map(tryCompile).filter((p): p is CompiledPuzzle => p !== null);

const vibrate = (pattern: number | number[]) => {
  try {
    navigator.vibrate?.(pattern);
  } catch {
    /* unsupported */
  }
};

function initialState(): GameState {
  const cached = store.loadCachedEdition();
  const fresh = cached && Date.now() - Date.parse(cached.date) < 2 * 86_400_000 ? compileEdition(cached) : [];
  const daily = fresh.length ? fresh : curatedEditionFor(new Date());
  const records = store.loadRecords();
  return {
    tab: 'play',
    dailyEdition: daily,
    editionDate: fresh.length ? cached!.date : null,
    editionModel: fresh.length ? cached!.model : null,
    allPuzzles: merge(daily, curatedPuzzles()),
    liveLoaded: fresh.length > 0,
    refreshing: false,
    puzzle: daily.find((p) => !records[p.definition.id]) ?? daily[0],
    phase: 'playing',
    fixed: new Set(),
    revealed: new Set(),
    gaveUp: false,
    showGiveUp: false,
    selectedErrorId: null,
    hardMode: store.isHardModeDefault(),
    hardInput: '',
    hardWrong: false,
    shake: null,
    streak: 0,
    streakBonuses: 0,
    falsePositives: 0,
    bonusSelected: null,
    bonusCorrect: null,
    scoring: EMPTY_SCORE,
    feedback: null,
    roundStart: Date.now(),
    category: null,
    records,
    stats: store.loadStats(records),
    showHelp: !store.hasSeenHelp(),
  };
}

export const selectedError = (s: GameState): VerifiedError | null =>
  s.selectedErrorId == null ? null : (s.puzzle.errors.find((e) => e.errorId === s.selectedErrorId) ?? null);

export const isLive = (s: GameState) => s.dailyEdition.some((p) => p.definition.id === s.puzzle.definition.id);
export const editionIndex = (s: GameState) => s.dailyEdition.findIndex((p) => p.definition.id === s.puzzle.definition.id);

export function useGame() {
  const [state, setState] = useState<GameState>(initialState);
  const ref = useRef(state);
  ref.current = state;

  const update = useCallback((patch: Partial<GameState> | ((s: GameState) => Partial<GameState>)) => {
    setState((s) => ({ ...s, ...(typeof patch === 'function' ? patch(s) : patch) }));
  }, []);

  const scrollTop = () => window.scrollTo({ top: 0, behavior: 'smooth' });

  const startRound = useCallback(
    (target: CompiledPuzzle) => {
      update({
        tab: 'play',
        puzzle: target,
        phase: 'playing',
        fixed: new Set(),
        revealed: new Set(),
        gaveUp: false,
        showGiveUp: false,
        selectedErrorId: null,
        hardInput: '',
        hardWrong: false,
        shake: null,
        streak: 0,
        streakBonuses: 0,
        falsePositives: 0,
        bonusSelected: null,
        bonusCorrect: null,
        scoring: EMPTY_SCORE,
        feedback: null,
        roundStart: Date.now(),
      });
      scrollTop();
    },
    [update],
  );

  const refresh = useCallback(
    async (manual: boolean) => {
      if (ref.current.refreshing) return;
      update({ refreshing: true });
      try {
        const res = await fetch('/api/edition', { cache: manual ? 'reload' : 'default' });
        if (!res.ok) throw new Error(String(res.status));
        const edition = (await res.json()) as Edition;
        const daily = compileEdition(edition);
        if (!daily.length) throw new Error('empty edition');
        store.saveCachedEdition(edition);
        const isNew = edition.date !== ref.current.editionDate;
        update((s) => {
          const untouched = s.phase === 'playing' && s.fixed.size === 0 && s.falsePositives === 0 && s.selectedErrorId === null;
          const switchPuzzle = untouched && (!s.liveLoaded || isNew);
          return {
            dailyEdition: daily,
            editionDate: edition.date,
            editionModel: edition.model,
            allPuzzles: merge(daily, curatedPuzzles()),
            liveLoaded: true,
            refreshing: false,
            ...(switchPuzzle ? { puzzle: daily.find((p) => !s.records[p.definition.id]) ?? daily[0] } : {}),
            feedback: manual
              ? fb(isNew ? 'Fresh news loaded' : 'Up to date', `${daily.length} stories in today's edition.`, null, 'info')
              : s.feedback,
          };
        });
      } catch {
        update((s) => ({
          refreshing: false,
          feedback: manual
            ? fb('Offline mode', "Couldn't reach the news desk, so you're seeing curated stories.", null, 'info')
            : s.feedback,
        }));
      }
    },
    [update],
  );

  useEffect(() => {
    void refresh(false);
  }, [refresh]);

  const penalize = (s: GameState, extra: Partial<GameState>, title: string, detail: string): Partial<GameState> => {
    const falsePositives = s.falsePositives + 1;
    return {
      falsePositives,
      streak: 0,
      scoring: calculateScore(s.fixed.size, s.streakBonuses, falsePositives, false),
      feedback: fb(title, detail, `-${FALSE_POSITIVE_PENALTY}`, 'error'),
      ...extra,
    };
  };

  const applyCorrect = (err: VerifiedError) => {
    vibrate(15);
    update((s) => {
      const fixed = new Set(s.fixed).add(err.errorId);
      const streak = s.streak + 1;
      const earned = streak >= 2;
      const streakBonuses = s.streakBonuses + (earned ? 1 : 0);
      const delta = POINTS_PER_FIX + (earned ? STREAK_BONUS_POINTS : 0);
      return {
        fixed,
        selectedErrorId: null,
        hardInput: '',
        hardWrong: false,
        streak,
        streakBonuses,
        scoring: calculateScore(fixed.size, streakBonuses, s.falsePositives, false),
        phase: fixed.size >= s.puzzle.errors.length ? 'bonus' : 'playing',
        feedback: fb(
          `${ERROR_TYPES[err.errorType].label}: "${err.corruptedPhrase}" → "${err.originalPhrase}"`,
          err.explanation,
          earned ? `+${delta} 🔥` : `+${delta}`,
          'success',
        ),
      };
    });
  };

  const actions = {
    selectTab: (tab: Tab) => {
      update({ tab, selectedErrorId: null });
      window.scrollTo({ top: 0 });
    },
    selectCategory: (category: NewsCategory | null) => update({ category }),
    toggleHelp: (show: boolean) => {
      if (!show) store.markHelpSeen();
      update({ showHelp: show });
    },
    refresh: () => refresh(true),
    toggleHardMode: (hardMode: boolean) => {
      store.setHardModeDefault(hardMode);
      update({ hardMode, hardInput: '', hardWrong: false });
    },
    openPuzzle: (id: string) => {
      const target = ref.current.allPuzzles.find((p) => p.definition.id === id);
      if (target) startRound(target);
    },
    step: (dir: 1 | -1) => {
      const s = ref.current;
      const list = s.allPuzzles;
      const idx = Math.max(0, list.findIndex((p) => p.definition.id === s.puzzle.definition.id));
      startRound(list[(idx + dir + list.length) % list.length]);
    },
    nextUnsolved: () => {
      const s = ref.current;
      const list = s.allPuzzles;
      const idx = Math.max(0, list.findIndex((p) => p.definition.id === s.puzzle.definition.id));
      const next =
        Array.from({ length: list.length }, (_, k) => list[(idx + k + 1) % list.length]).find(
          (p) => !s.records[p.definition.id] && p.definition.id !== s.puzzle.definition.id,
        ) ?? list[(idx + 1) % list.length];
      startRound(next);
    },
    replay: () => startRound(ref.current.puzzle),
    requestGiveUp: () => ref.current.phase === 'playing' && update({ showGiveUp: true, selectedErrorId: null }),
    dismissGiveUp: () => update({ showGiveUp: false }),
    confirmGiveUp: () => {
      const s = ref.current;
      if (s.phase !== 'playing') return;
      const missed = new Set(s.puzzle.errors.map((e) => e.errorId).filter((id) => !s.fixed.has(id)));
      update({
        phase: 'summary',
        revealed: missed,
        gaveUp: true,
        showGiveUp: false,
        selectedErrorId: null,
        hardInput: '',
        hardWrong: false,
        streak: 0,
        bonusCorrect: false,
        scoring: calculateScore(s.fixed.size, s.streakBonuses, s.falsePositives, false),
        feedback: fb(
          `Revealed ${missed.size} missed error${missed.size === 1 ? '' : 's'}`,
          'Missed fixes are highlighted in red. Tap one, or check the proofreading notes below.',
          null,
          'info',
        ),
      });
      scrollTop();
    },
    tapToken: (index: number) => {
      const s = ref.current;
      const err = errorForToken(s.puzzle, index);
      if (s.phase !== 'playing') {
        if (err && (s.fixed.has(err.errorId) || s.revealed.has(err.errorId))) {
          const prefix = s.revealed.has(err.errorId) ? 'Missed' : 'Fixed';
          update({
            feedback: fb(
              `${prefix} (${ERROR_TYPES[err.errorType].label}): "${err.corruptedPhrase}" → "${err.originalPhrase}"`,
              err.explanation,
              null,
              'info',
            ),
          });
        }
        return;
      }
      if (!err) {
        vibrate([30, 40, 30]);
        update((st) =>
          penalize(
            st,
            { selectedErrorId: null, shake: { index, nonce: (st.shake?.nonce ?? 0) + 1 } },
            'Clean word',
            'That word is already correct. Keep reading for context clues.',
          ),
        );
        return;
      }
      if (s.fixed.has(err.errorId)) {
        update({
          selectedErrorId: null,
          feedback: fb(`Fixed (${ERROR_TYPES[err.errorType].label}): "${err.originalPhrase}"`, err.explanation, null, 'info'),
        });
        return;
      }
      update({ selectedErrorId: s.selectedErrorId === err.errorId ? null : err.errorId, hardInput: '', hardWrong: false });
    },
    dismissFix: () => update({ selectedErrorId: null, hardInput: '', hardWrong: false }),
    setHardInput: (hardInput: string) => update({ hardInput, hardWrong: false }),
    chooseFix: (choice: string) => {
      const err = selectedError(ref.current);
      if (!err) return;
      if (choice === err.originalPhrase) return applyCorrect(err);
      vibrate([30, 40, 30]);
      update((s) =>
        penalize(s, {}, `"${choice}" doesn't fit here`, 'Re-read the surrounding clause and pick the fix that matches the meaning.'),
      );
    },
    submitHard: () => {
      const s = ref.current;
      const err = selectedError(s);
      if (!err || !s.hardInput.trim()) return;
      if (checkHardModeAnswer(s.hardInput, err)) return applyCorrect(err);
      vibrate([30, 40, 30]);
      update((st) => penalize(st, { hardWrong: true }, 'Not quite', 'Check spelling, tense, or punctuation and try again.'));
    },
    answerBonus: (index: number) => {
      const s = ref.current;
      if (s.phase !== 'bonus') return;
      const q = s.puzzle.definition.bonusQuestion;
      const correct = index === q.correctIndex;
      const scoring = calculateScore(s.fixed.size, s.streakBonuses, s.falsePositives, correct);
      const { records, stats } = store.recordCompletion({
        puzzleId: s.puzzle.definition.id,
        score: scoring.totalScore,
        errorsFound: s.fixed.size,
        totalErrors: s.puzzle.errors.length,
        falsePositives: s.falsePositives,
        bonusCorrect: correct,
        hardMode: s.hardMode,
        durationMs: Math.max(1000, Date.now() - s.roundStart),
      });
      vibrate(correct ? [15, 60, 15] : 20);
      update({
        phase: 'summary',
        bonusSelected: index,
        bonusCorrect: correct,
        scoring,
        records,
        stats,
        feedback: fb(
          correct ? 'Comprehension bonus!' : 'Good read!',
          correct ? "You nailed the story's main takeaway." : `Answer: ${q.options[q.correctIndex]}`,
          correct ? `+${COMPREHENSION_BONUS_POINTS} 🧠` : null,
          correct ? 'success' : 'info',
        ),
      });
    },
    share: async () => {
      const s = ref.current;
      const text = buildShareText({
        puzzle: s.puzzle,
        errorsFound: s.fixed.size,
        falsePositives: s.falsePositives,
        bonusCorrect: s.bonusCorrect === true,
        totalScore: s.scoring.totalScore,
        hardMode: s.hardMode,
        gaveUp: s.gaveUp,
      });
      const full = `${text}\n${location.origin}`;
      try {
        if (navigator.share) {
          await navigator.share({ text: full });
          return;
        }
        await navigator.clipboard.writeText(full);
        update({ feedback: fb('Copied to clipboard', 'Paste your score card anywhere.', null, 'info') });
      } catch {
        /* share sheet dismissed */
      }
    },
  };

  return { state, actions };
}

export type GameActions = ReturnType<typeof useGame>['actions'];
