# <img src="assets/icon.png" width="40" height="40" alt="Punctuatah Icon" valign="middle"> Punctuatah

A comprehension-first proofreading and news-retention puzzle for the web, running on **Cloudflare Workers** with **Workers AI**.

Each day's edition is built from live news. Workers AI rewrites each article into a clean 100–130 word brief, a rule-checked engine plants 4–5 errors in it, and you tap to fix them, then answer a comprehension question about the story.

## Features

- **Fresh AI-written briefs every day.** A cron job pulls the RSS feeds for 7 beats (World, Science, Tech, Business, Climate, Health, Culture), fetches each article's full body text, and asks Workers AI (Llama 3.3 70B by default) for a factual summary plus a multiple-choice question about a specific detail. Every response is validated (length, punctuation, distinct options); summaries that run long are trimmed to whole sentences. If the AI step fails, the story falls back to an extract of the article text.
- **A comprehension-first error mix (~70/30).** Most errors need reading for meaning: homophones, subject-verb agreement, past participles, a/an, apostrophes, and comma/semicolon use. About 30% are spelling slips. Each error is checked to match exactly one place in the text, and repeat patterns are capped per story.
- **Tap-to-fix and hard mode.** Pick from 3 plausible fixes, or type corrections yourself. Tapping a clean word costs points.
- **Scoring and share cards.** +100 per fix, +25 streak bonus, −25 per slip, +50 comprehension bonus, plus emoji share cards.
- **Archive, stats and offline play.** Stats and day streaks are stored in `localStorage`. If the API is unreachable, 21 hand-verified curated stories serve as an offline edition.

## Architecture

```
src/shared/   Puzzle engine, error generator, models, curated catalog (used by client + worker)
src/worker/   Cloudflare Worker: /api/edition, daily cron, RSS + article extraction, Workers AI
src/client/   Preact + Vite single-page app (static assets served by the same Worker)
test/         Vitest unit tests
```

- `GET /api/edition` returns today's edition (UTC date) from KV. If the cron job hasn't run yet, the first request generates the edition (guarded by a KV lock), and other requests get the latest stored edition meanwhile.
- `GET /api/edition?date=YYYY-MM-DD` returns a past edition. Editions are kept for 45 days.
- `POST /api/admin/regenerate[?date=]` forces a rebuild. It needs an `ADMIN_TOKEN` secret and `Authorization: Bearer <token>`, and returns 404 if no token is set.
- The cron runs at `5 0 * * *` (00:05 UTC).

Configuration lives in `wrangler.jsonc`:

| Var | Default | Notes |
| --- | --- | --- |
| `AI_MODEL` | `@cf/meta/llama-3.3-70b-instruct-fp8-fast` | Any Workers AI chat model with JSON mode. |
| `STORIES_PER_CATEGORY` | `2` | 1–4. Editions have 7 × this many stories. |

## Development

```bash
npm install
npm test             # unit tests
npm run typecheck
npm run build        # builds the SPA into dist/
npx wrangler dev     # worker + built assets on :8787 (Workers AI calls run remotely)
npm run dev          # optional: Vite HMR on :5173, proxying /api to :8787
```

For local admin regeneration, add `ADMIN_TOKEN="..."` to `.dev.vars` (gitignored).

## Deploying to Cloudflare

```bash
npx wrangler kv namespace create EDITIONS     # paste the id into wrangler.jsonc
npx wrangler secret put ADMIN_TOKEN           # optional
npm run deploy
```

Each edition makes about 8 feed fetches, up to ~28 article fetches and up to ~56 Workers AI calls (two attempts per story at most). That fits the Workers Free plan's limits with `STORIES_PER_CATEGORY=2`, but Workers AI usage beyond the free daily neuron allowance is billed.
