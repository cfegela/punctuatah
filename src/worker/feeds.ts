import type { NewsCategory } from '../shared/models';
import { cleanPlainText, extractParagraphs, htmlToText, stripCdata, wordCount } from './text';

export interface FeedConfig {
  url: string;
  sourceName: string;
  category: NewsCategory;
}

export const FEEDS: FeedConfig[] = [
  { url: 'https://www.theguardian.com/world/rss', sourceName: 'The Guardian', category: 'WORLD' },
  { url: 'https://www.theguardian.com/science/rss', sourceName: 'The Guardian', category: 'SCIENCE' },
  { url: 'https://feeds.arstechnica.com/arstechnica/index', sourceName: 'Ars Technica', category: 'TECH' },
  { url: 'https://www.theguardian.com/technology/rss', sourceName: 'The Guardian', category: 'TECH' },
  { url: 'https://www.theguardian.com/business/rss', sourceName: 'The Guardian', category: 'BUSINESS' },
  { url: 'https://www.theguardian.com/environment/rss', sourceName: 'The Guardian', category: 'CLIMATE' },
  { url: 'https://www.theguardian.com/society/health/rss', sourceName: 'The Guardian', category: 'HEALTH' },
  { url: 'https://www.theguardian.com/culture/rss', sourceName: 'The Guardian', category: 'CULTURE' },
];

export interface FeedItem {
  headline: string;
  url: string;
  category: NewsCategory;
  sourceName: string;
  /** Article paragraphs available from the feed itself (may be just a standfirst). */
  paragraphs: string[];
}

const USER_AGENT = 'Mozilla/5.0 (compatible; PunctuatahBot/2.0; daily news proofreading game)';

const tag = (xml: string, name: string) => {
  const m = xml.match(new RegExp(`<${name}(?:\\s[^>]*)?>([\\s\\S]*?)</${name}>`, 'i'));
  return m ? stripCdata(m[1]) : '';
};

export function parseRss(xml: string, feed: FeedConfig, limit = 10): FeedItem[] {
  const items: FeedItem[] = [];
  for (const m of xml.matchAll(/<item[\s>][\s\S]*?<\/item>/gi)) {
    const block = m[0];
    const headline = htmlToText(tag(block, 'title'));
    const url = cleanPlainText(tag(block, 'link'));
    if (headline.length < 15 || !url.startsWith('http')) continue;
    const description = tag(block, 'description');
    const encoded = tag(block, 'content:encoded');
    const html = encoded.length > description.length + 120 ? encoded : description;
    items.push({ headline, url, category: feed.category, sourceName: feed.sourceName, paragraphs: extractParagraphs(html) });
    if (items.length >= limit) break;
  }
  return items;
}

export async function fetchFeed(feed: FeedConfig): Promise<FeedItem[]> {
  const res = await fetch(feed.url, { headers: { 'User-Agent': USER_AGENT }, cf: { cacheTtl: 600 } });
  if (!res.ok) throw new Error(`${feed.url} → ${res.status}`);
  return parseRss(await res.text(), feed);
}

/** Pulls the article page and extracts body paragraphs so the AI has more than a teaser. */
export async function fetchArticleText(url: string, fallback: string[]): Promise<string> {
  const fromFeed = fallback.join('\n\n');
  if (wordCount(fromFeed) >= 350) return fromFeed;
  try {
    const res = await fetch(url, { headers: { 'User-Agent': USER_AGENT, Accept: 'text/html' }, cf: { cacheTtl: 3600 } });
    if (!res.ok) return fromFeed;
    let html = await res.text();
    const body = html.match(/<article[\s\S]*<\/article>/i);
    if (body) html = body[0];
    const paras = extractParagraphs(html, 60).filter((p) => wordCount(p) >= 10);
    const text = paras.slice(0, 18).join('\n\n');
    return wordCount(text) > wordCount(fromFeed) ? text : fromFeed;
  } catch {
    return fromFeed;
  }
}
