import { ArchiveScreen, HowToPlay, StatsScreen } from './components/Archive';
import { PlayScreen } from './components/Reader';
import { Logo } from './components/ui';
import { useGame, type Tab } from './useGame';

const TABS: { id: Tab; label: string; icon: string }[] = [
  { id: 'play', label: 'Play', icon: '✎' },
  { id: 'archive', label: 'Archive', icon: '☰' },
  { id: 'stats', label: 'Stats', icon: '◔' },
];

export function App() {
  const { state, actions } = useGame();

  return (
    <div class="app">
      <header class="topbar">
        <div class="topbar-inner">
          <button class="brand" onClick={() => actions.selectTab('play')} aria-label="Punctuatah home">
            <Logo />
            <span>Punctuatah</span>
          </button>
          <nav class="tabs" aria-label="Sections">
            {TABS.map((t) => (
              <button
                key={t.id}
                class={`tab ${state.tab === t.id ? 'on' : ''}`}
                onClick={() => actions.selectTab(t.id)}
                aria-current={state.tab === t.id ? 'page' : undefined}
              >
                <span class="tab-icon" aria-hidden="true">
                  {t.icon}
                </span>
                {t.label}
              </button>
            ))}
          </nav>
          <div class="topbar-actions">
            <span
              class={`live-dot ${state.liveLoaded ? 'on' : ''} ${state.refreshing ? 'busy' : ''}`}
              title={state.liveLoaded ? "Live: today's news" : 'Offline: curated stories'}
            />
            <button class="icon-btn" onClick={() => actions.toggleHelp(true)} aria-label="How to play">
              ?
            </button>
          </div>
        </div>
      </header>

      <main class="content">
        {state.tab === 'play' && <PlayScreen state={state} actions={actions} />}
        {state.tab === 'archive' && <ArchiveScreen state={state} actions={actions} />}
        {state.tab === 'stats' && <StatsScreen state={state} actions={actions} />}
      </main>

      {state.showHelp && <HowToPlay onClose={() => actions.toggleHelp(false)} />}
    </div>
  );
}
