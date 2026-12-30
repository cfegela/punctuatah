import type { Edition } from '../shared/models';
import { buildEdition } from './edition';

export interface Env {
  AI: Ai;
  EDITIONS: KVNamespace;
  ASSETS: Fetcher;
  AI_MODEL?: string;
  STORIES_PER_CATEGORY?: string;
  /** Optional secret enabling POST /api/admin/regenerate. */
  ADMIN_TOKEN?: string;
}

const EDITION_TTL_SECONDS = 60 * 60 * 24 * 45;
const LOCK_TTL_SECONDS = 300;

const utcDate = (d = new Date()) => d.toISOString().slice(0, 10);
const editionKey = (date: string) => `edition:${date}`;

const json = (body: unknown, init: ResponseInit & { maxAge?: number } = {}) =>
  new Response(JSON.stringify(body), {
    status: init.status ?? 200,
    headers: {
      'Content-Type': 'application/json; charset=utf-8',
      'Cache-Control': init.maxAge ? `public, max-age=${init.maxAge}` : 'no-store',
    },
  });

async function generateAndStore(env: Env, date: string): Promise<Edition> {
  const edition = await buildEdition(env, date);
  if (edition.puzzles.length) {
    await env.EDITIONS.put(editionKey(date), JSON.stringify(edition), { expirationTtl: EDITION_TTL_SECONDS });
    await env.EDITIONS.put('edition:latest', date);
  }
  console.log(`Edition ${date}: ${edition.puzzles.length} stories (model: ${edition.model ?? 'extractive fallback'})`);
  return edition;
}

async function getEdition(env: Env, requestedDate: string | null): Promise<Response> {
  const today = utcDate();
  if (requestedDate) {
    if (!/^\d{4}-\d{2}-\d{2}$/.test(requestedDate)) return json({ error: 'bad date' }, { status: 400 });
    const stored = await env.EDITIONS.get(editionKey(requestedDate));
    return stored ? json(JSON.parse(stored), { maxAge: 3600 }) : json({ error: 'not found' }, { status: 404 });
  }

  const stored = await env.EDITIONS.get(editionKey(today));
  if (stored) return json(JSON.parse(stored), { maxAge: 300 });

  // Today's edition is missing (cron hasn't run yet). Generate once; others get the latest edition meanwhile.
  const lockKey = `lock:${today}`;
  if (!(await env.EDITIONS.get(lockKey))) {
    await env.EDITIONS.put(lockKey, '1', { expirationTtl: LOCK_TTL_SECONDS });
    try {
      const edition = await generateAndStore(env, today);
      if (edition.puzzles.length) return json(edition, { maxAge: 300 });
    } catch (err) {
      console.error('On-demand edition generation failed', String(err));
    }
  }

  const latestDate = await env.EDITIONS.get('edition:latest');
  const latest = latestDate && (await env.EDITIONS.get(editionKey(latestDate)));
  if (latest) return json({ ...JSON.parse(latest), stale: true }, { maxAge: 60 });
  return json({ error: 'edition unavailable' }, { status: 503 });
}

export default {
  async fetch(request, env): Promise<Response> {
    const url = new URL(request.url);

    if (url.pathname === '/api/edition' && request.method === 'GET') {
      return getEdition(env, url.searchParams.get('date'));
    }

    if (url.pathname === '/api/admin/regenerate' && request.method === 'POST') {
      if (!env.ADMIN_TOKEN || request.headers.get('Authorization') !== `Bearer ${env.ADMIN_TOKEN}`) {
        return json({ error: 'not found' }, { status: 404 });
      }
      const date = url.searchParams.get('date') ?? utcDate();
      const edition = await generateAndStore(env, date);
      return json({ date, stories: edition.puzzles.length, model: edition.model });
    }

    if (url.pathname.startsWith('/api/')) return json({ error: 'not found' }, { status: 404 });

    return env.ASSETS.fetch(request);
  },

  async scheduled(_controller, env, ctx) {
    ctx.waitUntil(generateAndStore(env, utcDate()));
  },
} satisfies ExportedHandler<Env>;
