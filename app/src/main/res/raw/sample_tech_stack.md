# 4Sunflower Tech Stack

This built-in article doubles as a sample document. It shows how the reader renders headings, lists, quotes, code blocks and links — and documents the stack behind it.

## What this app is

4Sunflower is an offline-first Markdown reader built for long-form reading. It does not edit files, does not use a WebView, and needs no network connection.

> A reader should present what was written, not take ownership of it.

## Language and UI

- **Kotlin 2.2.10** — the only programming language in the project.
- **Jetpack Compose** (BOM 2026.02.01) with **Material 3 1.4.0** — the whole interface is composable; there are no XML layouts.
- **One Activity** — `MainActivity` only wires dependencies and receives external intents. Navigation is Compose state.
- **No AppCompat** — the in-app language switch overrides the locale in `attachBaseContext`, so no extra framework is needed.

## Build environment

- Android Gradle Plugin **9.5.2** with built-in Kotlin support
- Gradle **9.6.0**, JDK **25**
- compileSdk and targetSdk **37**, minSdk **31**
- Versions are managed in `gradle/libs.versions.toml`

## Markdown parsing

The parser lives in the `markdown` package and has no Android dependency:

- `BlockParser` is a line-based state machine for headings, lists, quotes, fenced code blocks and thematic breaks.
- `InlineParser` scans characters for bold, italic, inline code, links and backslash escapes.
- The AST is made of two sealed interfaces: `Block` and `Inline`.

Because it is pure Kotlin, every parsing test runs on the JVM without a device.

## Rendering

`ui/markdown` maps the AST to composables:

- `BlockComposables` handles each block type with an exhaustive `when`, so adding a block type breaks the build until it is rendered.
- `InlineText` builds an `AnnotatedString`; links use the official `LinkAnnotation.Url`.
- `MarkdownContent` uses `LazyColumn`, so long articles only measure the blocks that are visible.

## Data and storage

- **Room 2.8.5** with **KSP 2.3.14** stores documents, categories and tags.
- Imported files are copied to `filesDir/library/` and named by their **SHA-256**, which makes duplicate detection and path safety trivial.
- The database stores only the file name, never an absolute path, so backups and reinstalls do not break references.

## Import

- The Storage Access Framework picks local files.
- `ACTION_VIEW` and `ACTION_SEND` let other apps open or share a document with 4Sunflower.
- Imports are copied immediately, so the app never depends on a temporary URI staying valid.

## Localization

- English, Simplified Chinese, Traditional Chinese and Japanese.
- Strings live in `values/`, `values-b+zh+Hans/`, `values-b+zh+Hant/` and `values-ja/`.
- A unit test compares keys and format arguments across all four locales.

## Testing

- JVM tests cover parsing, import rules, file storage, sorting, relative time and typography scaling.
- Instrumented tests cover the Room DAOs, the repositories, URI extraction and per-locale resource resolution.

---

Source code is licensed under GNU GPL v3.0. Copyright (C) 2026 PR1TEA.
