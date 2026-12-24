# **Punctuah — Architecture & Implementation Plan**

# **1\. Product Overview & Comprehension-First Design**

Punctuah is a daily and on-demand web game that turns current news summaries into interactive proofreading puzzles. Players spot and fix spelling, grammar, and punctuation errors to score points while actually retaining the day's news.

To prevent players from slipping into shallow visual scanning (spotting typos without absorbing the story), the game engine enforces four research-backed design rules:

* **Context-Heavy Error Mix (\~70/30 Split):** Roughly 70% of errors require semantic or syntactic comprehension (homophones, subject-verb agreement, tense mismatches, meaning-shifting punctuation/apostrophes) and only \~30% are classic spelling mistakes.  
* **Moderate Error Density:** 4 to 6 errors per 100–130 word summary (\~1 error per 20–30 words). This preserves natural reading flow and keeps working memory available for story retention.  
* **Accuracy Over Speed:** Scoring rewards precision, streaks, and avoiding false positives rather than frantic countdown timers.  
* **Post-Round Comprehension Reinforcement:** After finishing a round, players see the clean corrected summary, brief explanations for each fix, a link to the original reporting, and a quick 1-question bonus check on the story's core takeaway.

# **2\. System Architecture & Tech Stack**

The application runs entirely on Cloudflare's edge platform with zero external database or server infrastructure to manage.

| Layer | Technology | Role |
| :---- | :---- | :---- |
| **API & Runtime** | Cloudflare Workers \+ Hono (TypeScript) | HTTP routing, answer validation, puzzle delivery, and Cron job execution |
| **Frontend** | Cloudflare Workers Static Assets (Vanilla JS, HTML, CSS) | Lightweight, zero-bloat interactive reading UI with minimalist dark theme (`#000011` background, `#000022` cards) |
| **Database** | Cloudflare D1 (SQLite) | Stores ingested puzzles, validated error manifests, play sessions, and streak stats |
| **AI Pipeline** | Cloudflare Workers AI | Two-pass article summarization, error injection, and comprehension bonus generation |
| **Ingestion** | Cloudflare Cron Triggers \+ RSS Feeds | Scheduled fetching of clean public RSS feeds (e.g., NPR, AP, BBC, Reuters) without paid news API lock-in |

# **3\. Data Pipeline: Two-Pass AI Generation & Deterministic Verification**

LLMs struggle to output accurate character offsets and frequently introduce unlogged typos when rewriting text. Punctuah avoids this by separating generation from token indexing in a scheduled Cron Worker (e.g., running daily at 05:00 UTC):

* **1\. Ingest & Deduplicate:** Fetch configured RSS feeds, extract headline, URL, publication date, and article body/description, and skip any URL hash already in D1.  
* **2\. Pass 1 — Clean Summary & Bonus Question (Workers AI):**  
  * Model: `@cf/meta/llama-3.3-70b-instruct-fp8-fast` (or `@cf/meta/llama-3.1-8b-instruct` for lower neuron cost) using JSON Schema structured outputs.  
  * Output: A neutral, 100–130 word summary (`clean_summary`), a category tag, and one 3-option comprehension bonus question (`bonus_question`) testing the main takeaway.  
* **3\. Pass 2 — Structured Error Proposals (Workers AI):**  
  * Prompt the model to propose 5–6 targeted edits against `clean_summary`, enforcing the 70/30 mix (e.g., 2 homophone/word-choice swaps, 2 grammar/tense/agreement errors, 1 punctuation/apostrophe error, 1 spelling error).  
  * Each proposal returns: `original_phrase` (exact unique substring), `corrupted_phrase`, `error_type`, `distractors` (2 plausible wrong fixes for tap-to-fix mode), and a 1-sentence `explanation`.  
* **4\. Deterministic Verification & Tokenization (TypeScript in Worker):**  
  * Tokenize `clean_summary` into indexed word/punctuation spans.  
  * Verify each `original_phrase` appears exactly once in `clean_summary` and does not overlap another error.  
  * Programmatically apply the swaps to generate `corrupted_summary` and record exact `token_indices`.  
  * Reject and retry (or discard) any puzzle that fails validation or drops below 4 verified errors before inserting into D1 with `status = 'ready'`.

# **4\. Database Schema (Cloudflare D1)**

Keep reads fast and simple so serving a daily puzzle requires a single indexed query.

## **Table: `puzzles`**

* `id` (TEXT PRIMARY KEY — UUID)  
* `play_date` (TEXT — `YYYY-MM-DD`, indexed for daily puzzle lookups)  
* `source_name` (TEXT)  
* `source_url` (TEXT UNIQUE)  
* `headline` (TEXT)  
* `category` (TEXT)  
* `clean_summary` (TEXT)  
* `corrupted_tokens_json` (TEXT — pre-tokenized array sent to client)  
* `errors_json` (TEXT — server-side answer key: token indices, original text, corrupted text, error\_type, distractors, explanation)  
* `bonus_question_json` (TEXT — prompt, options, correct\_index)  
* `error_count` (INTEGER)  
* `status` (TEXT — `ready`, `archived`, `flagged`)  
* `created_at` (TEXT — ISO timestamp)

## **Table: `plays`**

* `id` (TEXT PRIMARY KEY)  
* `puzzle_id` (TEXT, foreign key to `puzzles.id`)  
* `player_id` (TEXT — anonymous UUID persisted in `localStorage`)  
* `score` (INTEGER)  
* `errors_found` (INTEGER)  
* `false_positives` (INTEGER)  
* `bonus_correct` (INTEGER — 0 or 1\)  
* `duration_ms` (INTEGER)  
* `completed_at` (TEXT)

## **Indexes**

* `idx_puzzles_play_date` on `puzzles(play_date, status)`  
* `idx_plays_player_puzzle` UNIQUE on `plays(player_id, puzzle_id)`

# **5\. API Design (Hono on Workers)**

Keep answer keys strictly server-side so players cannot inspect DevTools to cheat.

* `GET /api/puzzle/today` — Returns today's puzzle metadata, `headline`, `source_name`, `error_count`, and `corrupted_tokens` (without answer keys). Cached at the edge via Cloudflare Cache API.  
* `GET /api/puzzle/archive?limit=20&offset=0` — Lists previous daily puzzles with completion status for the current `player_id`.  
* `POST /api/puzzle/:id/check-token` — Accepts `{ tokenIndex }`. Returns `{ isError: true, options: [...] }` (shuffled fix choices) or `{ isError: false }` (logs a false positive). Enables immediate tactile feedback without leaking the full key.  
* `POST /api/puzzle/:id/verify-fix` — Accepts `{ tokenIndex, selectedFix }`. Validates the fix and returns `{ correct, explanation }`.  
* `POST /api/puzzle/:id/submit` — Accepts final play state \+ bonus question answer. Calculates authoritative score, persists to `plays`, and returns `clean_summary`, `source_url`, full explanations, and player streak stats.  
* `GET /api/stats/:playerId` — Returns current streak, total stories read, average accuracy, and comprehension bonus rate.

# **6\. Gameplay Loop, Scoring & UI/UX**

* **Reading-First Layout:** Centered single-column reading card (`max-width: 640px`), dark navy aesthetic (`#000011` background, `#000022` card, soft off-white text, `1.75` line height) to make reading comfortable on mobile and desktop.  
* **Tap-to-Fix Interaction:**  
  * Every word/punctuation group is an interactive span.  
  * **Standard Mode:** Tapping an erroneous word highlights it and opens a lightweight popover with 3 fix options (e.g., tapping "effect" offers `affect`, `effect`, `infect`). Tapping a clean word gives a subtle shake and deducts a false-positive penalty.  
  * **Hard Mode (Phase 2):** Players type the correction directly instead of picking from options.  
* **Scoring Rules:**  
  * `+100 pts` per error found and fixed correctly  
  * `+25 pts` streak bonus for consecutive accurate finds  
  * `-25 pts` per false positive (discourages spam-clicking)  
  * `+50 pts` for answering the post-round comprehension bonus correctly  
* **Post-Round Reveal & Sharing:**  
  * Smoothly transitions to the clean, corrected summary with green highlights on fixed words.  
  * Displays the 1-question comprehension check before showing the final score card.  
  * Generates a compact shareable text summary (e.g., `Punctuah #42 — 5/5 fixes | 🧠 Bonus ✓ | 625 pts`) and a direct link to read the full source article.

# **7\. Phased Implementation Roadmap**

* **Phase 1 — Foundation & Local Dev:** Initialize Wrangler config (`wrangler.jsonc`) with Hono, Static Assets binding, D1 binding, and Workers AI binding. Create D1 migrations and seed 2–3 hand-crafted test puzzles.  
* **Phase 2 — Core Gameplay UI:** Build the Vanilla JS tokenized reader, tap-to-fix popover, server-side token validation endpoints, scoring engine, and post-round comprehension modal.  
* **Phase 3 — Automated AI Pipeline:** Implement RSS ingestion, two-pass Workers AI prompts with JSON Schema enforcement, deterministic token-offset verifier, and daily Cron Trigger. Add an admin/debug route (protected by a Worker secret) to preview and regenerate puzzles on demand.  
* **Phase 4 — Retention & Polish:** Add `localStorage` anonymous player profiles, daily streaks, archive browser, shareable emoji result cards, edge caching for `GET /api/puzzle/today`, and an optional footer tip link.  
* **Phase 5 — Expansion:** Add Hard Mode (free-text fixes), topic filters (Tech, Science, World, Business), and an optional daily leaderboard.

