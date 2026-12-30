import { useEffect, useRef, useState } from 'preact/hooks';
import { COMPREHENSION_BONUS_POINTS } from '../../shared/engine';
import { ERROR_TYPES, type TokenSpan } from '../../shared/models';
import { editionIndex, isLive, selectedError, type GameActions, type GameState } from '../useGame';
import { CategoryBadge, ErrorTypeBadge, Modal, plural } from './ui';

export function PlayScreen({ state, actions }: { state: GameState; actions: GameActions }) {
  const err = selectedError(state);
  return (
    <div class="play">
      <EditionNav state={state} actions={actions} />
      <ProgressStrip state={state} />
      {state.feedback && <FeedbackBanner key={state.feedback.id} feedback={state.feedback} />}
      <ArticleCard state={state} actions={actions} />
      {state.phase === 'playing' && (
        <div class="round-actions">
          <button class="btn ghost danger" onClick={actions.requestGiveUp} disabled={state.fixed.size === state.puzzle.errors.length}>
            Give up &amp; reveal
          </button>
          <button class="btn ghost" onClick={actions.nextUnsolved}>
            Skip story
          </button>
        </div>
      )}
      {state.phase === 'bonus' && <BonusCard state={state} actions={actions} />}
      {state.phase === 'summary' && <SummaryCard state={state} actions={actions} />}
      {err && state.phase === 'playing' && <FixDock state={state} actions={actions} />}
      {state.showGiveUp && (
        <Modal onClose={actions.dismissGiveUp} labelledBy="giveup-title">
          <h2 id="giveup-title">Give up on this story?</h2>
          <p class="muted">
            We'll reveal the {plural(state.puzzle.errors.length - state.fixed.size, 'remaining error')} along with proofreading notes. You can replay
            any time for a full completion.
          </p>
          <div class="modal-actions">
            <button class="btn ghost" onClick={actions.dismissGiveUp} autoFocus>
              Keep trying
            </button>
            <button class="btn danger" onClick={actions.confirmGiveUp}>
              Reveal answers
            </button>
          </div>
        </Modal>
      )}
    </div>
  );
}

function EditionNav({ state, actions }: { state: GameState; actions: GameActions }) {
  const idx = editionIndex(state);
  const live = isLive(state);
  const label = live
    ? `${state.liveLoaded ? "Today's edition" : 'Daily edition'} · ${idx + 1} of ${state.dailyEdition.length}`
    : 'Archive story';
  return (
    <nav class="edition-nav" aria-label="Story navigation">
      <button class="icon-btn" onClick={() => actions.step(-1)} aria-label="Previous story">
        ‹
      </button>
      <div class="edition-label">
        {live && (
          <div class="edition-dots" aria-hidden="true">
            {state.dailyEdition.map((p, i) => (
              <span
                key={p.definition.id}
                class={`dot ${i === idx ? 'current' : ''} ${state.records[p.definition.id] ? 'done' : ''}`}
              />
            ))}
          </div>
        )}
        <span>{label}</span>
      </div>
      <button class="icon-btn" onClick={() => actions.step(1)} aria-label="Next story">
        ›
      </button>
    </nav>
  );
}

function ProgressStrip({ state }: { state: GameState }) {
  const total = state.puzzle.errors.length;
  return (
    <div class="progress-strip">
      <div class="fix-pips" aria-label={`${state.fixed.size} of ${total} errors fixed`}>
        {state.puzzle.errors.map((e) => (
          <span key={e.errorId} class={`pip ${state.fixed.has(e.errorId) ? 'fixed' : state.revealed.has(e.errorId) ? 'missed' : ''}`} />
        ))}
        <strong>
          {state.fixed.size}/{total}
        </strong>
      </div>
      <div class="strip-right">
        {state.streak >= 2 && <span class="chip streak">🔥 {state.streak}x</span>}
        {state.falsePositives > 0 && <span class="chip slips">{plural(state.falsePositives, 'slip')}</span>}
        <span class="score" aria-live="polite">
          {state.scoring.totalScore} pts
        </span>
      </div>
    </div>
  );
}

function FeedbackBanner({ feedback }: { feedback: NonNullable<GameState['feedback']> }) {
  return (
    <div class={`feedback ${feedback.kind}`} role="status" aria-live="polite">
      <div class="feedback-text">
        <strong>{feedback.title}</strong>
        <span>{feedback.detail}</span>
      </div>
      {feedback.delta && <span class="delta">{feedback.delta}</span>}
    </div>
  );
}

function ArticleCard({ state, actions }: { state: GameState; actions: GameActions }) {
  const def = state.puzzle.definition;
  const live = isLive(state);
  return (
    <article class="card article">
      <header class="article-meta">
        <CategoryBadge category={def.category} />
        <span class="meta-num">{live && state.liveLoaded ? `Daily #${def.number}` : `#${def.number}`}</span>
        {def.summarySource === 'ai' && (
          <span class="meta-ai" title="Summary written by Cloudflare Workers AI from the original article">
            AI brief
          </span>
        )}
      </header>
      <h1 class="headline">{def.headline}</h1>
      <p class="instructions">
        {state.phase === 'playing'
          ? `Find ${plural(state.puzzle.errors.length, 'error')}. Tap a word that looks wrong.`
          : 'Tap a highlighted word to see the proofreading note.'}
      </p>
      <p class="story" lang="en">
        {state.puzzle.tokens.map((t) => (
          <Token key={`${def.id}-${t.index}`} token={t} state={state} onTap={actions.tapToken} />
        ))}
      </p>
      <footer class="source">
        Adapted from{' '}
        <a href={def.sourceUrl} target="_blank" rel="noopener noreferrer">
          {def.sourceName}
        </a>
      </footer>
    </article>
  );
}

function Token({ token, state, onTap }: { token: TokenSpan; state: GameState; onTap: (i: number) => void }) {
  const ref = useRef<HTMLButtonElement>(null);
  const [flash, setFlash] = useState(false);
  const isFixed = token.errorId != null && state.fixed.has(token.errorId);
  const isRevealed = token.errorId != null && state.revealed.has(token.errorId);
  const isSelected = token.errorId != null && token.errorId === state.selectedErrorId;
  const shakeNonce = state.shake?.index === token.index ? state.shake.nonce : 0;

  useEffect(() => {
    if (!shakeNonce) return;
    setFlash(true);
    ref.current?.animate(
      [-10, 10, -7, 7, -3, 0].map((x) => ({ transform: `translateX(${x}px)` })),
      { duration: 240, easing: 'ease-out' },
    );
    const t = setTimeout(() => setFlash(false), 520);
    return () => clearTimeout(t);
  }, [shakeNonce]);

  const text = isFixed || isRevealed ? token.cleanText : token.corruptedText;
  const cls = flash || isRevealed ? 'tok bad' : isFixed ? 'tok fixed' : isSelected ? 'tok selected' : 'tok';
  return (
    <>
      <button ref={ref} type="button" class={cls} onClick={() => onTap(token.index)} aria-pressed={isSelected || undefined}>
        {text}
      </button>{' '}
    </>
  );
}

function FixDock({ state, actions }: { state: GameState; actions: GameActions }) {
  const err = selectedError(state)!;
  const inputRef = useRef<HTMLInputElement>(null);
  useEffect(() => {
    if (state.hardMode) inputRef.current?.focus();
  }, [state.hardMode, err.errorId]);
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => e.key === 'Escape' && actions.dismissFix();
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [actions]);

  return (
    <div class="fix-dock" role="dialog" aria-label={`Fix "${err.corruptedPhrase}"`}>
      <div class="fix-head">
        <span>
          Fix <strong>"{err.corruptedPhrase}"</strong>
        </span>
        <button class="icon-btn small" onClick={actions.dismissFix} aria-label="Close">
          ×
        </button>
      </div>
      {state.hardMode ? (
        <form
          class="hard-form"
          onSubmit={(e) => {
            e.preventDefault();
            actions.submitHard();
          }}
        >
          <input
            ref={inputRef}
            class={state.hardWrong ? 'wrong' : ''}
            value={state.hardInput}
            onInput={(e) => actions.setHardInput(e.currentTarget.value)}
            placeholder="Type the correction…"
            autoComplete="off"
            autoCapitalize="off"
            spellcheck={false}
            aria-label="Correction"
          />
          <button class="btn primary" type="submit" disabled={!state.hardInput.trim()}>
            Fix
          </button>
          {state.hardWrong && <p class="hint">Try again. Check spelling, agreement, or punctuation.</p>}
        </form>
      ) : (
        <div class="fix-options">
          {err.options.map((o) => (
            <button key={o} class="btn option" onClick={() => actions.chooseFix(o)}>
              {o}
            </button>
          ))}
        </div>
      )}
    </div>
  );
}

function BonusCard({ state, actions }: { state: GameState; actions: GameActions }) {
  const q = state.puzzle.definition.bonusQuestion;
  return (
    <section class="card bonus" aria-labelledby="bonus-title">
      <p class="eyebrow purple">Comprehension bonus · +{COMPREHENSION_BONUS_POINTS} pts</p>
      <p class="muted small">All {state.puzzle.errors.length} errors fixed! Lock in the takeaway:</p>
      <h2 id="bonus-title">{q.prompt}</h2>
      <div class="bonus-options">
        {q.options.map((o, i) => (
          <button key={o} class="btn option left" onClick={() => actions.answerBonus(i)}>
            <span class="opt-letter">{String.fromCharCode(65 + i)}.</span>
            <span>{o}</span>
          </button>
        ))}
      </div>
    </section>
  );
}

function SummaryCard({ state, actions }: { state: GameState; actions: GameActions }) {
  const { puzzle, scoring } = state;
  const q = puzzle.definition.bonusQuestion;
  const title = state.gaveUp
    ? 'Answers revealed'
    : state.fixed.size === puzzle.errors.length && state.falsePositives === 0 && state.bonusCorrect
      ? 'Flawless edit!'
      : 'Story complete';
  return (
    <section class="card summary">
      <div class="summary-top">
        <div>
          <p class="eyebrow">{title}</p>
          <p class="big-score">{scoring.totalScore} pts</p>
        </div>
        {state.stats.currentStreak > 0 && !state.gaveUp && (
          <div class="day-streak">
            <strong>🔥 {state.stats.currentStreak}</strong>
            <span>day streak</span>
          </div>
        )}
      </div>
      <dl class="breakdown">
        <div>
          <dt>Fixes</dt>
          <dd>+{scoring.basePoints}</dd>
        </div>
        <div>
          <dt>Streak</dt>
          <dd>+{scoring.streakBonusPoints}</dd>
        </div>
        <div>
          <dt>Bonus</dt>
          <dd>+{scoring.bonusPoints}</dd>
        </div>
        <div>
          <dt>Slips</dt>
          <dd class={scoring.falsePositivePenalty ? 'neg' : ''}>−{scoring.falsePositivePenalty}</dd>
        </div>
      </dl>
      {state.bonusSelected != null && !state.bonusCorrect && (
        <p class="takeaway">
          <strong>Takeaway:</strong> {q.options[q.correctIndex]}
        </p>
      )}
      <div class="summary-actions">
        <button class="btn primary" onClick={actions.nextUnsolved}>
          Next story
        </button>
        {!state.gaveUp && (
          <button class="btn" onClick={actions.share}>
            Share
          </button>
        )}
        <button class="btn ghost" onClick={actions.replay}>
          Replay
        </button>
        <a class="btn ghost" href={puzzle.definition.sourceUrl} target="_blank" rel="noopener noreferrer">
          Read {puzzle.definition.sourceName} ↗
        </a>
      </div>
      <h3 class="eyebrow notes-title">Proofreading notes</h3>
      <ol class="notes">
        {puzzle.errors.map((e) => (
          <li key={e.errorId} class={state.revealed.has(e.errorId) ? 'missed' : ''}>
            <div class="note-head">
              <span class="strike">{e.corruptedPhrase}</span>
              <span aria-hidden="true">→</span>
              <span class="correct">{e.originalPhrase}</span>
              <ErrorTypeBadge type={e.errorType} />
              {state.revealed.has(e.errorId) && <span class="badge missed-badge">Missed</span>}
            </div>
            <p>{e.explanation}</p>
          </li>
        ))}
      </ol>
      <p class="muted small mix-note">
        This story: {puzzle.errors.filter((e) => ERROR_TYPES[e.errorType].contextHeavy).length} context errors ·{' '}
        {puzzle.errors.filter((e) => !ERROR_TYPES[e.errorType].contextHeavy).length} spelling
      </p>
    </section>
  );
}
