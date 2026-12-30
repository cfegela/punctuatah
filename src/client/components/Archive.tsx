import {
  COMPREHENSION_BONUS_POINTS,
  FALSE_POSITIVE_PENALTY,
  POINTS_PER_FIX,
  STREAK_BONUS_POINTS,
} from '../../shared/engine';
import { CATEGORIES, type CompiledPuzzle } from '../../shared/models';
import type { GameActions, GameState } from '../useGame';
import { CategoryBadge, Modal, formatEditionDate } from './ui';

export function ArchiveScreen({ state, actions }: { state: GameState; actions: GameActions }) {
  const filter = (list: CompiledPuzzle[]) => (state.category ? list.filter((p) => p.definition.category === state.category) : list);
  const dailyIds = new Set(state.dailyEdition.map((p) => p.definition.id));
  const daily = filter(state.dailyEdition);
  const classic = filter(state.allPuzzles.filter((p) => !dailyIds.has(p.definition.id)));
  const date = formatEditionDate(state.editionDate);

  return (
    <div class="archive">
      <div class="section-head">
        <div>
          <h1>Archive</h1>
          <p class="muted small">
            {state.dailyEdition.length} stories today · {state.allPuzzles.length} total
          </p>
        </div>
        <button class="btn ghost small" onClick={actions.refresh} disabled={state.refreshing}>
          {state.refreshing ? 'Refreshing…' : 'Refresh news'}
        </button>
      </div>

      <div class="filters" role="group" aria-label="Filter by category">
        <button class={`pill ${state.category === null ? 'on' : ''}`} onClick={() => actions.selectCategory(null)}>
          All
        </button>
        {CATEGORIES.map((c) => (
          <button key={c.id} class={`pill ${state.category === c.id ? 'on' : ''}`} onClick={() => actions.selectCategory(c.id)}>
            {c.label}
          </button>
        ))}
      </div>

      <h2 class="eyebrow">
        {state.liveLoaded ? `Today's edition${date ? ` · ${date}` : ''}` : 'Daily edition (offline)'} ({daily.length})
      </h2>
      <PuzzleList list={daily} state={state} actions={actions} />
      {!daily.length && <p class="muted small">No stories in this category today.</p>}

      <h2 class="eyebrow">Curated archive ({classic.length})</h2>
      <PuzzleList list={classic} state={state} actions={actions} />
    </div>
  );
}

function PuzzleList({ list, state, actions }: { list: CompiledPuzzle[]; state: GameState; actions: GameActions }) {
  return (
    <ul class="puzzle-list">
      {list.map((p) => {
        const def = p.definition;
        const rec = state.records[def.id];
        const current = def.id === state.puzzle.definition.id;
        return (
          <li key={def.id}>
            <button class={`card row ${current ? 'current' : ''}`} onClick={() => actions.openPuzzle(def.id)}>
              <span class="row-num">#{def.number}</span>
              <span class="row-main">
                <span class="row-meta">
                  <CategoryBadge category={def.category} />
                  {rec && <span class="done-mark">✓ Read</span>}
                </span>
                <span class="row-title">{def.headline}</span>
                <span class="row-sub">
                  {p.errors.length} errors · {p.tokens.length} words
                  {rec && <span class="best"> · Best {rec.bestScore} pts</span>}
                </span>
              </span>
            </button>
          </li>
        );
      })}
    </ul>
  );
}

export function StatsScreen({ state, actions }: { state: GameState; actions: GameActions }) {
  const s = state.stats;
  const tiles: [string, string | number, string][] = [
    ['Day streak', `🔥 ${s.currentStreak}`, `Best ${s.bestStreak}`],
    ['Stories read', s.storiesRead, `${s.totalBestScore.toLocaleString()} best pts`],
    ['Fix accuracy', `${s.accuracyPercent}%`, `${s.totalFixes} fixes · ${s.totalFalsePositives} slips`],
    ['Bonus rate', `${s.bonusRatePercent}%`, `${s.bonusCorrectCount} takeaways`],
  ];
  return (
    <div class="stats">
      <h1>Your proofreading desk</h1>
      <div class="tiles">
        {tiles.map(([label, value, sub]) => (
          <div class="card tile" key={label}>
            <span class="tile-label">{label}</span>
            <span class="tile-value">{value}</span>
            <span class="tile-sub">{sub}</span>
          </div>
        ))}
      </div>

      <label class="card setting">
        <span>
          <strong>Hard mode (type to fix)</strong>
          <span class="muted small">Type exact corrections yourself instead of picking from three choices.</span>
        </span>
        <input
          type="checkbox"
          role="switch"
          class="switch"
          checked={state.hardMode}
          onChange={(e) => actions.toggleHardMode(e.currentTarget.checked)}
        />
      </label>

      <section class="card rules">
        <h2 class="eyebrow">Scoring &amp; rules</h2>
        <RuleRow points={`+${POINTS_PER_FIX}`} desc="Each error you fix" cls="green" />
        <RuleRow points={`+${STREAK_BONUS_POINTS}`} desc="Streak bonus for back-to-back fixes" cls="amber" />
        <RuleRow points={`+${COMPREHENSION_BONUS_POINTS}`} desc="Comprehension bonus question" cls="purple" />
        <RuleRow points={`−${FALSE_POSITIVE_PENALTY}`} desc="Tapping a clean word or picking a wrong fix" cls="red" />
        <h3>A comprehension-first mix (~70/30)</h3>
        <p class="muted small">
          About 70% of edits need you to read for meaning (homophones, subject-verb agreement, tense, and punctuation). Only about 30% are
          spelling slips, so you take in the story while sharpening your eye.
        </p>
        <p class="muted small">
          Today's stories are summarized fresh each morning by Cloudflare Workers AI from the original reporting, then seeded with errors by a
          rule-checked engine.
        </p>
      </section>
    </div>
  );
}

function RuleRow({ points, desc, cls }: { points: string; desc: string; cls: string }) {
  return (
    <div class="rule-row">
      <span class={`rule-pts ${cls}`}>{points}</span>
      <span>{desc}</span>
    </div>
  );
}

export function HowToPlay({ onClose }: { onClose: () => void }) {
  return (
    <Modal onClose={onClose} labelledBy="help-title">
      <h2 id="help-title">How to play Punctuatah</h2>
      <ol class="help-steps">
        <li>Read the news brief for meaning. Most errors hide in homophones, grammar agreement, tense, and apostrophes.</li>
        <li>
          Tap any word that looks wrong, then pick the correction (or type it in hard mode). Tapping a clean word costs{' '}
          {FALSE_POSITIVE_PENALTY} points.
        </li>
        <li>Chain correct fixes for streak bonuses, then answer the comprehension question for +{COMPREHENSION_BONUS_POINTS}.</li>
      </ol>
      <div class="modal-actions">
        <button class="btn primary" onClick={onClose} autoFocus>
          Got it
        </button>
      </div>
    </Modal>
  );
}
