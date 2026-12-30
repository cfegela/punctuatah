/** Plain-text helpers for turning RSS/HTML into clean ASCII-punctuated prose. */

const NAMED: Record<string, string> = {
  amp: '&', lt: '<', gt: '>', quot: '"', apos: "'", nbsp: ' ', rsquo: "'", lsquo: "'", rdquo: '"', ldquo: '"',
  ndash: '-', mdash: '—', hellip: '…', pound: '£', euro: '€', eacute: 'é', egrave: 'è', aacute: 'á', oacute: 'ó',
  iacute: 'í', uacute: 'ú', ntilde: 'ñ', ccedil: 'ç', ouml: 'ö', uuml: 'ü', auml: 'ä', deg: '°', middot: '·',
};

export function decodeEntities(s: string): string {
  return s.replace(/&(#x[0-9a-f]+|#\d+|[a-z]+);/gi, (m, code: string) => {
    if (code[0] === '#') {
      const n = code[1].toLowerCase() === 'x' ? parseInt(code.slice(2), 16) : parseInt(code.slice(1), 10);
      return Number.isFinite(n) ? String.fromCodePoint(n) : m;
    }
    return NAMED[code.toLowerCase()] ?? m;
  });
}

export const stripCdata = (s: string) => s.replace(/<!\[CDATA\[([\s\S]*?)\]\]>/g, '$1');

export function stripTags(html: string): string {
  return html.replace(/<script[\s\S]*?<\/script>/gi, ' ').replace(/<style[\s\S]*?<\/style>/gi, ' ').replace(/<[^>]+>/g, ' ');
}

export function cleanPlainText(text: string): string {
  return text
    .replace(/[   ]/g, ' ')
    .replace(/[⁠​﻿]/g, '')
    .replace(/[’‘]/g, "'")
    .replace(/[“”]/g, '"')
    .replace(/–/g, '-')
    .replace(/\s+/g, ' ')
    .trim();
}

export const htmlToText = (html: string) => cleanPlainText(decodeEntities(stripTags(stripCdata(html))));

const BOILERPLATE = /^(read (the )?full|continue reading|comments|sign up|subscribe|photograph:|illustration:|follow us|support the guardian|this article|newsletter|advertisement|related:)/i;

/** Splits HTML into readable paragraphs, dropping captions, promos and other boilerplate. */
export function extractParagraphs(html: string, minLength = 25): string[] {
  const cleaned = stripCdata(html)
    .replace(/<figure[\s\S]*?<\/figure>/gi, '')
    .replace(/<aside[\s\S]*?<\/aside>/gi, '')
    .replace(/<a[^>]*>\s*Continue reading\.{0,3}\s*<\/a>/gi, '');
  return cleaned
    .split(/<\/p>|<br\s*\/?>/i)
    .map((chunk) => htmlToText(chunk))
    .filter((p) => p.length >= minLength && !BOILERPLATE.test(p));
}

export const wordCount = (s: string) => s.split(/\s+/).filter(Boolean).length;

export function ensureSentenceEnd(p: string): string {
  const t = p.trim();
  return !t || /[.!?"]$/.test(t) ? t : `${t}.`;
}

/** Takes whole sentences until the text sits inside [min, max] words. */
export function trimToWordWindow(text: string, min: number, max: number): string | null {
  const sentences = text.split(/(?<=[.!?])\s+/).filter((s) => s.trim());
  const out: string[] = [];
  let count = 0;
  for (const s of sentences) {
    const n = wordCount(s);
    if (count + n > max && count >= min) break;
    out.push(s);
    count += n;
    if (count >= max) break;
  }
  const result = out.join(' ').trim();
  const finalCount = wordCount(result);
  return finalCount >= min && finalCount <= max + 20 ? result : null;
}
