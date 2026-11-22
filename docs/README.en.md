# 4Sunflower

[繁體中文](README.zh-Hant.md) · English

An offline-first Markdown reader for Android. Import `.md`, `.markdown` and `.mdx` files, then read, organise and annotate them in your own library.

> A good document should still open ten years from now.

- Version **0.1.0** ([download](#download))
- License **GNU GPL v3.0**
- Requires **Android 12 or newer**
- UI languages: **English / 简体中文 / 繁體中文 / 日本語**

## Features

**Import**
- Built-in file picker (Storage Access Framework)
- "Open with" and "Share" from other apps
- Files are copied into the app's private storage and named by their SHA-256, which deduplicates automatically
- Re-importing the same content opens the existing document instead of creating a copy
- 10 MB per file; only `.md`, `.markdown` and `.mdx` are accepted

**Library**
- Search titles and original file names
- Filters: All, Recently read, Uncategorized — stackable with a tag filter
- Sorting: recently read, recently imported, title
- Backup: export the library as a zip (database plus every document copy) and restore it later
- "Recently read" section with relative timestamps (just now / N min ago / N days ago / date)
- Cards show title, category colour dot and tags

**Categories and tags**
- Categories: create, rename, recolour, delete — one category per document
- Tags: many tags per document
- Deleting a category moves its documents to Uncategorized; deleting a tag only removes the link. **Neither deletes documents.**
- Long-press a document to assign a category, toggle tags or delete it

**Reading**
- Native Compose rendering — **no WebView**
- Supported syntax: headings, paragraphs, bold/italic, inline code, links, lists, block quotes, fenced code blocks, thematic breaks
- Four font sizes and three line spacings, applied to the reading content only
- Table of contents with indentation by heading level
- Reading position is remembered per document and survives font size changes
- Text can be selected and copied

**Appearance and language**
- Light, dark, or follow the system
- Four UI languages, either following the system or set in-app
- Sunflower palette: light `#FDF9F0`, dark `#16140F`, accents `#8A6A3B` / `#E8C88A`

**Privacy**
- No permissions at all: no network permission, no storage permission
- No networking code whatsoever
- Library and database are excluded from system backup and device transfer
- Original files are never modified, moved or deleted

## Download

Latest release: **v0.1.0** (2026-11-22)

- APK: [`releases/v0.1/4Sunflower-v0.1.0.apk`](releases/v0.1/4Sunflower-v0.1.0.apk)
- Release notes: [`releases/v0.1/RELEASE_NOTES.md`](releases/v0.1/RELEASE_NOTES.md)
- Checksums: [`releases/v0.1/SHA256SUMS.txt`](releases/v0.1/SHA256SUMS.txt)

```bash
adb install releases/v0.1/4Sunflower-v0.1.0.apk
```

Or open the APK on your phone (you will need to allow installing from unknown sources). On first launch the app imports a built-in article about its own tech stack, written in all four languages.

```
SHA-256  51b6c2af0efbeb10b14c3a65aa429d0cf496ebaeee0e05ef4a3608f1a1d073c6
```

The APK is signed with PR1TEA's release key (APK Signature Scheme v3). Future versions must be signed with the same key to install as an update.

## Building

```bash
./gradlew :app:assembleDebug          # debug APK
./gradlew :app:testDebugUnitTest      # JVM unit tests (no device needed)
./gradlew :app:assembleRelease        # unsigned release APK
```

| Item | Version |
| --- | --- |
| JDK | 25 |
| Gradle | 9.6.0 (wrapper) |
| Android Gradle Plugin | 9.5.2 (built-in Kotlin) |
| Kotlin | 2.2.10 |
| KSP | 2.3.14 |
| compileSdk / targetSdk | 37 |
| minSdk | 31 |

All dependencies are managed in `gradle/libs.versions.toml`. There is no DI framework, no navigation framework and no image loading library.

## Project structure

```
app/src/main/java/dev/pr1tea/foursunflower/
├── MainActivity.kt        wiring, external intents, locale override
├── markdown/              pure Kotlin Markdown parser (no Android dependencies)
├── domain/                data models and the ImportRepository interface
├── data/                  Room, file storage, import pipeline, repositories
│   ├── files/             import rules, SHA-256 storage, URI reading
│   ├── local/             entities / DAOs / relations
│   └── repository/
└── ui/                    Compose UI
    ├── library/           library screen, document card, actions sheet
    ├── reader/            reader, table of contents, font scaling, progress
    ├── category/ tags/    categories and tags
    ├── settings/          settings and about
    └── theme/ common/ markdown/
```

`markdown/` and `ui/markdown/` communicate only through `List<Block>`, so the parser and the UI can be replaced independently.

## Technical notes

**Parsing** — a hand-written `BlockParser` (line-based state machine) and `InlineParser` (character scan) produce an AST built from two sealed interfaces, `Block` and `Inline`. Being pure Kotlin, every parsing test runs on the JVM.

**Rendering** — `BlockComposables` dispatches on block type with an exhaustive `when`, so adding a block type breaks the build until it is rendered. Inline styles become an `AnnotatedString`; links use the official `LinkAnnotation.Url`. Long documents use `LazyColumn`, measuring only visible blocks.

**Database** — Room 2.8.5 with KSP. Four tables: `documents`, `categories`, `tags` and `document_tag_cross_ref`. Room does not enable SQLite foreign keys by default, so deleting a category, tag or document uses explicit transactions instead of relying on FK cascades.

**File storage** — copies live in `filesDir/library/` named by content SHA-256; the database stores only the file name, never an absolute path. Imports are staged, verified, then atomically renamed, and any failure cleans up after itself.

**External opening** — `ACTION_VIEW` (matched by both MIME type and file extension) and `ACTION_SEND`. Once a URI is received the import starts immediately, so the app never depends on a temporary grant staying valid and never requests a persistable one.

## Localization

| Language | Resource directory |
| --- | --- |
| English (default) | `values/` |
| Simplified Chinese | `values-b+zh+Hans/` |
| Traditional Chinese | `values-b+zh+Hant/` |
| Japanese | `values-ja/` |

- Choose a language in Settings → Language, or follow the system
- On Android 13+ it can also be set in system settings → Apps → 4Sunflower → Language
- `TranslationConsistencyTest` verifies keys, format arguments and blank strings across all locales

## Testing

```bash
./gradlew :app:testDebugUnitTest          # JVM: 59 tests
./gradlew :app:connectedDebugAndroidTest  # device: 46 tests
```

> ⚠️ `connectedDebugAndroidTest` **uninstalls the app** when it finishes, which wipes local data. To keep data:

```bash
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w dev.pr1tea.foursunflower.test/androidx.test.runner.AndroidJUnitRunner
```

Coverage: Markdown parsing, import rules, file storage, sorting, relative time, font scaling, table of contents, translation consistency, Room DAOs, repository behaviour, external intent URI extraction and per-locale resource resolution.

## Known limitations

- Markdown image syntax (`![](...)`) is not supported and images will not render
- No HTML blocks, tables, footnotes, task lists or indented nested lists
- No networking: no URL import and no RSS
- Categories and tags cannot be reordered manually
- Sorting is applied on the library screen only; category and tag screens always use recently-read order
- If a file manager reports `application/octet-stream` with a URI path that has no file extension, 4Sunflower may not appear in the "open with" list (an Android intent-matching limitation)
- No dedicated layout for tablets or foldables
- Importing a backup replaces the whole library rather than merging
- Database schema may still change during 0.x releases

## License

This program is free software: you can redistribute it and/or modify it under the terms of the **GNU General Public License, version 3**, without any warranty. See [`LICENSE`](LICENSE) for the full text.

```
Copyright (C) 2026 PR1TEA
```

### Third-party components

This project uses the following components, released under the Apache License 2.0. They are compatible with GPLv3 and remain governed by their own licenses:

| Component | License |
| --- | --- |
| Kotlin (stdlib, Compose compiler plugin) | Apache License 2.0 |
| AndroidX Core, Activity, Lifecycle | Apache License 2.0 |
| Jetpack Compose (UI, Foundation, Runtime) | Apache License 2.0 |
| Material 3 | Apache License 2.0 |
| Room | Apache License 2.0 |
| Gradle / Android Gradle Plugin / KSP | Apache License 2.0 |

Android, Google Play and the Google Play logo are trademarks of Google LLC. This app is not affiliated with, endorsed by, or sponsored by Google.

### Icons and content

- UI icons (`res/drawable/ic_*.xml`) are original vector drawables created for this project, not taken from a third-party icon set
- The launcher icon is generated by `tools/generate_launcher_icons.py` from the design source
- `res/raw/sample_tech_stack.md` is original content written for this project
