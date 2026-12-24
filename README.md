# <img src="assets/icon.png" width="40" height="40" alt="Punctuatah Icon" valign="middle"> Punctuatah

A comprehension-first proofreading & news-retention puzzle game for Android built with **Kotlin** and **Jetpack Compose (Material 3)**.

---

## Features

- **Comprehension-First Proofreading (~70/30 Mix)**: Roughly 70% of errors require semantic or syntactic reading (homophones, subject-verb agreement, tense mismatches, and meaning-shifting punctuation/apostrophes) while ~30% are spelling slips.
- **21 Deterministically Verified News Puzzles**: 3 stories across each of 7 beats (**World**, **Science**, **Tech**, **Business**, **Climate**, **Health**, **Culture**), each 100–130 words with 5 verified non-overlapping errors and a 1-question takeaway comprehension bonus.
- **Tap-to-Fix & Hard Mode**: Tap any word or punctuation group to pick from 3 plausible fixes in **Standard Mode**, or switch to **Hard Mode** to type corrections yourself. Tapping clean words triggers haptic + shake feedback and a `-25 pt` slip penalty.
- **Accuracy-First Scoring & Share Cards**: `+100 pts` per fix, `+25 pts` consecutive streak bonuses, `-25 pts` false-positive penalty, `+50 pts` comprehension bonus, editorial proofreading notes, source links, and native shareable score summaries.
- **Daily Edition, Archive & Local Stats**: Rotates deterministically to a fresh Daily puzzle each day, filters the full archive by category, and tracks streaks, fix accuracy, and bonus rate locally.

## Building & Testing

```bash
./gradlew testDebugUnitTest assembleRelease
```
