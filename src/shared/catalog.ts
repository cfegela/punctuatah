import raw from './catalog.json';
import { compile } from './engine';
import type { CompiledPuzzle, PuzzleDefinition } from './models';

export const CURATED_DEFINITIONS: PuzzleDefinition[] = (raw as PuzzleDefinition[]).map((d) => ({
  ...d,
  summarySource: 'curated',
}));

let compiled: CompiledPuzzle[] | null = null;
export function curatedPuzzles(): CompiledPuzzle[] {
  compiled ??= CURATED_DEFINITIONS.map(compile);
  return compiled;
}

/** Offline fallback: rotates [count] curated stories by calendar day. */
export function curatedEditionFor(date: Date, count = 7): CompiledPuzzle[] {
  const all = curatedPuzzles();
  const anchor = Date.UTC(2026, 11, 24);
  const day = Math.floor((Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()) - anchor) / 86_400_000);
  const start = (((day * count) % all.length) + all.length) % all.length;
  return Array.from({ length: Math.min(count, all.length) }, (_, i) => all[(start + i) % all.length]);
}
