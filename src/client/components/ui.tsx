import type { ComponentChildren } from 'preact';
import { ERROR_TYPES, categoryLabel, type ErrorType, type NewsCategory } from '../../shared/models';

export function CategoryBadge({ category }: { category: NewsCategory }) {
  return <span class={`badge cat-${category.toLowerCase()}`}>{categoryLabel(category)}</span>;
}

export function ErrorTypeBadge({ type }: { type: ErrorType }) {
  return <span class={`badge err-${type.toLowerCase()}`}>{ERROR_TYPES[type].label}</span>;
}

export function Logo({ size = 28 }: { size?: number }) {
  return <img src="/icon.svg" width={size} height={size} alt="" class="logo" />;
}

export function Modal({ children, onClose, labelledBy }: { children: ComponentChildren; onClose: () => void; labelledBy: string }) {
  return (
    <div class="modal-backdrop" onClick={(e) => e.target === e.currentTarget && onClose()}>
      <div class="modal" role="dialog" aria-modal="true" aria-labelledby={labelledBy} onKeyDown={(e) => e.key === 'Escape' && onClose()}>
        {children}
      </div>
    </div>
  );
}

export const plural = (n: number, word: string) => `${n} ${word}${n === 1 ? '' : 's'}`;

export function formatEditionDate(date: string | null) {
  if (!date) return null;
  const [y, m, d] = date.split('-').map(Number);
  return new Date(y, m - 1, d).toLocaleDateString(undefined, { weekday: 'long', month: 'long', day: 'numeric' });
}
