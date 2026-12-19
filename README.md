> 献给我最爱的人。
>
> Dedicated to the person I love most.

# 4Sunflower

<p align="center">
  <a href="https://developer.android.com/"><img alt="Android" src="https://img.shields.io/badge/Android-12%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a>
  <a href="https://kotlinlang.org/"><img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white"></a>
  <a href="https://developer.android.com/compose"><img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white"></a>
  <a href="https://m3.material.io/"><img alt="Material 3" src="https://img.shields.io/badge/Material%203-Design-757575?style=for-the-badge&logo=materialdesign&logoColor=white"></a>
  <a href="https://developer.android.com/training/data-storage/room"><img alt="Room" src="https://img.shields.io/badge/Room-AndroidX-3DDC84?style=for-the-badge&logo=android&logoColor=white"></a>
  <a href="https://gradle.org/"><img alt="Gradle" src="https://img.shields.io/badge/Gradle-9.6.0-02303A?style=for-the-badge&logo=gradle&logoColor=white"></a>
</p>

[简体中文](#简体中文) · [English](#english)

------------------------------------------------------------------------

## 简体中文

4Sunflower 是一款面向 Android 的离线优先 Markdown 阅读器。导入
`.md`、`.markdown`、`.mdx` 或含图片的文章 ZIP，在自己的书库中阅读、整理和管理文章。

> 一份好的文档，应该在十年后依然能够打开。

-   **当前版本：** 0.1.0
-   **最低系统要求：** Android 12（API 31）
-   **许可证：** GNU GPL v3.0
-   **界面语言：** 简体中文、繁体中文、English、日本語

### 功能

#### 文件导入

-   使用 Android Storage Access Framework 内置文件选择器导入文件。
-   支持从其他应用通过「打开方式」或「分享」导入。
-   支持 `.md`、`.markdown` 和 `.mdx` 正文（最大 10 MiB），也支持单篇文章 ZIP。
-   导入时将文件复制到应用私有目录，并使用内容的 SHA-256 命名。
-   自动识别重复内容；再次导入相同文件时，直接打开书库中已有的文档。

#### 带图文章 ZIP

把以下文件直接压缩，不要再套一层文件夹。根目录放一篇 UTF-8 Markdown，文件名不限。图片可放在根目录或子目录，`metadata.json` 可省略。

```text
article.zip
├── article.md
├── metadata.json
├── sunflower.png
└── images/leaf.jpg
```

```markdown
![向日葵](./sunflower.png)

![叶片](./images/leaf.jpg)
```

```json
{"title":"向日葵","author":"林","date":"2026-07-01","category":"植物","tags":["夏天","观察"]}
```

字段均可省略。标题优先使用 `title`，其次为正文首个标题或文件名。作者和日期显示在正文开头；同名分类、标签会复用。元数据上限 64 KiB，最多 32 个标签。

ZIP 压缩前后各不超过 64 MiB，最多 512 项。仅打包正文、元数据与 PNG、JPEG、WebP 或 GIF 图片（静态显示）。应用按原包字节去重，直接从包内按需解码，不解压到共享目录。

要复现内置示例，将[文章](app/src/main/res/raw/sample_tech_stack.md)、[元数据](app/src/main/res/raw/sample_metadata.json)和[插图](app/src/main/res/raw/sample_sunflower.png)分别命名为 `article.md`、`metadata.json`、`sunflower.png` 后一起压缩。

#### 书库管理

-   按标题或原始文件名搜索。
-   按全部、最近阅读、未分类筛选，也可以叠加标签筛选。
-   按最近阅读、最近导入或标题排序。
-   最近阅读区域显示相对时间。
-   文档卡片显示标题、分类颜色和标签。
-   设置中导出或恢复 `.4sbackup` 书库备份（含图片、分类、标签），仍可恢复旧版 ZIP 备份。文章 ZIP 用书库的 **+** 导入，不会触发整库恢复。

#### 分类与标签

-   创建、重命名、修改颜色和删除分类；每篇文章只能属于一个分类。
-   每篇文章可以添加多个标签。
-   删除分类时，文章会移至「未分类」；删除标签只会移除关联。两者都不会删除文章。
-   长按文档卡片，可以指派分类、管理标签或删除文档。

#### 阅读体验

-   使用原生 Jetpack Compose 渲染 Markdown，不使用 WebView。
-   支持标题、段落、粗体、斜体、行内代码、链接、列表、引用、围栏代码块和分隔线。
-   提供四档字号和三档行距，仅影响阅读内容。
-   根据标题生成目录，并支持按层级缩进和跳转。
-   按文档记忆阅读位置；调整字号后仍可恢复到对应位置。
-   支持选择和复制文本。
-   长文使用 `LazyColumn`，只测量当前可见的内容区块。

#### 外观与语言

-   支持浅色、深色和跟随系统。
-   支持简体中文、繁体中文、英语和日语，可跟随系统或在应用内单独设置。
-   配色：
    -   浅色背景：`#FDF9F0`
    -   深色背景：`#16140F`
    -   强调色：`#8A6A3B` / `#E8C88A`

#### 隐私

-   不申请任何 Android 权限。
-   不包含网络连接功能，也不申请网络权限。
-   书库和数据库排除在系统备份及设备迁移之外。
-   导入的文件保存在应用私有目录；原始文件不会被修改、移动或删除。

### 下载

最新版本：**v0.1.0**（2026-11-22）

-   APK：[`releases/v0.1/4Sunflower-v0.1.0.apk`](releases/v0.1/4Sunflower-v0.1.0.apk)
-   发行说明：[`releases/v0.1/RELEASE_NOTES.md`](releases/v0.1/RELEASE_NOTES.md)
-   SHA-256
    校验文件：[`releases/v0.1/SHA256SUMS.txt`](releases/v0.1/SHA256SUMS.txt)

使用 ADB 安装：

``` bash
adb install releases/v0.1/4Sunflower-v0.1.0.apk
```

也可以在 Android 设备上直接打开 APK 安装；设备需要允许安装未知来源应用。

首次启动时，应用会自动导入一篇以四种语言介绍项目技术栈的示例文章。

APK SHA-256：

``` text
51b6c2af0efbeb10b14c3a65aa429d0cf496ebaeee0e05ef4a3608f1a1d073c6
```

APK 使用 PR1TEA 的发布密钥签署，签名方案为 APK Signature Scheme
v3。后续版本必须使用同一把密钥签署，才能作为更新直接覆盖安装。

### 从源码构建

``` bash
./gradlew :app:assembleDebug          # 构建 Debug APK
./gradlew :app:testDebugUnitTest      # 运行 JVM 单元测试，无需连接设备
./gradlew :app:assembleRelease        # 构建未签名的 Release APK
```

开发环境与构建工具版本：

  项目                     版本
  ------------------------ ----------------------
  JDK                      25
  Gradle                   9.6.0（Wrapper）
  Android Gradle Plugin    9.5.2（内置 Kotlin）
  Kotlin                   2.2.10
  KSP                      2.3.14
  compileSdk / targetSdk   37
  minSdk                   31

依赖版本统一在 `gradle/libs.versions.toml` 中管理。项目没有使用 DI
框架、导航框架或图片加载库。

### 项目结构

``` text
app/src/main/java/dev/pr1tea/foursunflower/
├── MainActivity.kt        应用入口、外部 Intent、语言设置
├── markdown/              纯 Kotlin Markdown 解析器，无 Android 依赖
├── domain/                数据模型与 ImportRepository 接口
├── data/                  Room、文件存储、导入流程和 Repository
│   ├── files/             导入规则、SHA-256 文件存储、URI 读取
│   ├── local/             Entity、DAO 和 Relation
│   └── repository/
└── ui/                    Jetpack Compose 界面
    ├── library/           书库、文档卡片和操作面板
    ├── reader/            阅读器、目录、字号和阅读进度
    ├── category/ tags/    分类与标签
    ├── settings/          设置与关于
    └── theme/ common/ markdown/
```

`markdown/` 与 `ui/markdown/` 只通过 `List<Block>`
交换数据，因此解析器和 UI 可以独立替换。

### 技术概览

-   **Markdown 解析：** 使用自编写的 `BlockParser`（逐行状态机）和
    `InlineParser`（字符扫描），生成由 `Block` 与 `Inline` 两个 sealed
    interface 组成的 AST。解析器为纯 Kotlin，测试可直接在 JVM 上运行。
-   **Markdown 渲染：** `BlockComposables`
    根据区块类型进行穷尽式分派；行内样式转换为
    `AnnotatedString`，链接使用官方 `LinkAnnotation.Url`。长文使用
    `LazyColumn`。
-   **数据库：** Room 2.8.5 + KSP。包含
    `documents`、`categories`、`tags` 和 `document_tag_cross_ref`
    四张表。删除操作使用明确的数据库事务处理。
-   **文件存储：** 文件副本位于 `filesDir/library/`，文件名使用内容
    SHA-256。数据库只保存文件名，不保存绝对路径。导入时先写入暂存文件，验证后再原子重命名；失败时清理暂存文件。
-   **外部打开：** 支持 `ACTION_VIEW`（同时匹配 MIME
    类型和文件扩展名）与 `ACTION_SEND`。收到 URI
    后立即导入，不依赖临时授权长期有效，也不申请持久 URI 权限。

### 多语言

  语言              Android 资源目录
  ----------------- ---------------------
  English（默认）   `values/`
  简体中文          `values-b+zh+Hans/`
  繁体中文          `values-b+zh+Hant/`
  日本語            `values-ja/`

-   可在「设置 → 语言」中选择语言，或跟随系统。
-   Android 13 及以上版本也可以在「系统设置 → 应用 → 4Sunflower →
    语言」中设置。
-   `TranslationConsistencyTest` 检查不同语言资源中的
    key、格式参数和空白翻译。

### 测试

``` bash
./gradlew :app:testDebugUnitTest          # JVM：59 项测试
./gradlew :app:connectedDebugAndroidTest  # 设备：46 项测试
```

**注意：** `connectedDebugAndroidTest`
结束时会卸载应用，因此会清除本地数据。如需保留数据，可手动安装测试 APK
并运行 instrumentation：

``` bash
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w dev.pr1tea.foursunflower.debug.test/androidx.test.runner.AndroidJUnitRunner
```

测试覆盖 Markdown
解析、导入规则、文件存储、排序、相对时间、字号缩放、目录、翻译一致性、Room
DAO、Repository 行为、外部 Intent URI 提取和各语言资源解析。

### 已知限制

-   图片只读取同一文章 ZIP 内的相对路径；外部地址、缺失或无法解码的图片显示替代文字。
-   不支持 HTML 区块、表格、脚注、任务列表或缩进式嵌套列表。
-   没有网络功能，不支持网址导入或 RSS。
-   分类和标签暂不支持手动排序。
-   排序设置仅应用于书库首页；分类和标签页面始终按最近阅读排序。
-   如果文件管理器只提供 `application/octet-stream`，且 URI
    路径不含文件扩展名，4Sunflower
    可能不会出现在「打开方式」列表中。这是 Android Intent
    匹配方面的限制。
-   尚未针对平板和折叠屏设备设计专门布局。
-   恢复备份会替换整个书库，不支持合并。
-   0.x 版本期间数据库结构仍可能调整。

### 许可证

本程序是自由软件。你可以根据 **GNU General Public License v3.0**
的条款重新分发和/或修改本程序。本程序不提供任何担保。完整许可证见
[`LICENSE`](LICENSE)。

``` text
Copyright (C) 2026 PR1TEA
```

#### 第三方组件

项目使用以下基于 Apache License 2.0 发布的组件。它们与 GPLv3
兼容，并继续受各自许可证约束：

  组件                                         许可证
  -------------------------------------------- --------------------
  Kotlin（标准库、Compose 编译器插件）         Apache License 2.0
  AndroidX Core、Activity、Lifecycle           Apache License 2.0
  Jetpack Compose（UI、Foundation、Runtime）   Apache License 2.0
  Material 3                                   Apache License 2.0
  Room                                         Apache License 2.0
  Gradle / Android Gradle Plugin / KSP         Apache License 2.0

Android、Google Play 和 Google Play 标志是 Google LLC 的商标。本应用与
Google 没有隶属关系，也未获得 Google 认可或赞助。

#### 图标与内容

-   UI 图标（`res/drawable/ic_*.xml`）是本项目原创的 Vector
    Drawable，并非来自第三方图标集。
-   Launcher 图标由 `tools/generate_launcher_icons.py`
    根据设计源文件生成。
-   `res/raw/sample_tech_stack.md` 是本项目原创内容。

------------------------------------------------------------------------

## English

4Sunflower is an offline-first Markdown reader for Android. Import
`.md`, `.markdown`, `.mdx` files or illustrated article ZIPs, then read and organise them in
your own library.

> A good document should still open ten years from now.

-   **Current version:** 0.1.0
-   **Minimum Android version:** Android 12 (API 31)
-   **License:** GNU GPL v3.0
-   **UI languages:** English, Simplified Chinese, Traditional Chinese,
    Japanese

### Features

#### Import

-   Built-in file picker powered by Android Storage Access Framework.
-   Import files from other apps using **Open with** or **Share**.
-   Supports `.md`, `.markdown`, and `.mdx` files up to 10 MiB, and single-article ZIPs.
-   Imported files are copied into app-private storage and named by
    their content SHA-256.
-   Duplicate content is detected automatically. Re-importing the same
    file opens the existing library entry.

#### Library

-   Search by title or original filename.
-   Filter by All, Recently read, or Uncategorized; filters can be
    combined with tags.
-   Sort by recently read, recently imported, or title.
-   Recently read section with relative timestamps.
-   Document cards show the title, category colour, and tags.
-   Export or restore a `.4sbackup` library in Settings, including images, categories and tags. Older ZIP backups can still be restored. Import article ZIPs with **+** in the library instead.

#### Illustrated article ZIPs

Zip the files themselves, without a containing folder. Include exactly one UTF-8 Markdown file at the root. Reference images as `![Sunflowers](./sunflower.png)` or `![Leaf](./images/leaf.jpg)`. PNG, JPEG, WebP and GIF are displayed as still images. The archive is stored intact, deduplicated by its bytes and decoded on demand. Both compressed and expanded sizes are limited to 64 MiB, with up to 512 entries.

Optional root-level `metadata.json` (64 KiB maximum):

```json
{"title":"Sunflowers","author":"Lin","date":"2026-07-01","category":"Plants","tags":["Summer","Field notes"]}
```

All fields are optional. The title falls back to the first heading, then the filename. Author and date appear at the start of the article. Existing categories and tags are reused by name (up to 32 tags per import).

#### Categories and tags

-   Create, rename, recolour, and delete categories. Each document has
    one category.
-   A document can have multiple tags.
-   Deleting a category moves its documents to Uncategorized. Deleting a
    tag only removes its associations. **Neither action deletes
    documents.**
-   Long-press a document to assign a category, manage tags, or delete
    it.

#### Reading

-   Native Jetpack Compose Markdown rendering --- **no WebView**.
-   Supported syntax: headings, paragraphs, bold, italic, inline code,
    links, lists, block quotes, fenced code blocks, and thematic breaks.
-   Four font sizes and three line-spacing options, applied only to
    reading content.
-   Table of contents generated from headings, with indentation by
    heading level.
-   Reading position is remembered per document and restored after
    font-size changes.
-   Text selection and copying.
-   Long documents use `LazyColumn` to measure only visible blocks.

#### Appearance and language

-   Light, dark, or follow system theme.
-   English, Simplified Chinese, Traditional Chinese, and Japanese.
    Follow the system language or choose one in the app.
-   colour palette:
    -   Light background: `#FDF9F0`
    -   Dark background: `#16140F`
    -   Accent colours: `#8A6A3B` / `#E8C88A`

#### Privacy

-   No Android permissions requested.
-   No networking code and no network permission.
-   The library and database are excluded from system backup and device
    transfer.
-   Imported copies are stored in app-private storage. Original files
    are never modified, moved, or deleted.

### Download

Latest release: **v0.1.0** (2026-11-22)

-   APK:
    [`releases/v0.1/4Sunflower-v0.1.0.apk`](releases/v0.1/4Sunflower-v0.1.0.apk)
-   Release notes:
    [`releases/v0.1/RELEASE_NOTES.md`](releases/v0.1/RELEASE_NOTES.md)
-   SHA-256 checksums:
    [`releases/v0.1/SHA256SUMS.txt`](releases/v0.1/SHA256SUMS.txt)

Install with ADB:

``` bash
adb install releases/v0.1/4Sunflower-v0.1.0.apk
```

Alternatively, open the APK on your Android device. You may need to
allow installation from unknown sources.

On first launch, the app imports a built-in sample article describing
its technology stack in all four supported languages.

APK SHA-256:

``` text
51b6c2af0efbeb10b14c3a65aa429d0cf496ebaeee0e05ef4a3608f1a1d073c6
```

The APK is signed with PR1TEA's release key using APK Signature Scheme
v3. Future versions must use the same key to install as in-place
updates.

### Build from source

``` bash
./gradlew :app:assembleDebug          # Build the debug APK
./gradlew :app:testDebugUnitTest      # Run JVM unit tests; no device required
./gradlew :app:assembleRelease        # Build an unsigned release APK
```

Build environment:

  Component                Version
  ------------------------ -------------------------
  JDK                      25
  Gradle                   9.6.0 (wrapper)
  Android Gradle Plugin    9.5.2 (built-in Kotlin)
  Kotlin                   2.2.10
  KSP                      2.3.14
  compileSdk / targetSdk   37
  minSdk                   31

Dependencies are managed in `gradle/libs.versions.toml`. The project
uses no DI framework, navigation framework, or image-loading library.

### Project structure

``` text
app/src/main/java/dev/pr1tea/foursunflower/
├── MainActivity.kt        app wiring, external intents, locale override
├── markdown/              pure Kotlin Markdown parser; no Android dependencies
├── domain/                data models and ImportRepository interface
├── data/                  Room, file storage, import pipeline, repositories
│   ├── files/             import rules, SHA-256 storage, URI reading
│   ├── local/             entities, DAOs, and relations
│   └── repository/
└── ui/                    Jetpack Compose UI
    ├── library/           library screen, document cards, actions sheet
    ├── reader/            reader, table of contents, font scaling, progress
    ├── category/ tags/    categories and tags
    ├── settings/          settings and about
    └── theme/ common/ markdown/
```

`markdown/` and `ui/markdown/` communicate only through `List<Block>`,
so the parser and UI can be replaced independently.

### Technical overview

-   **Parsing:** A hand-written `BlockParser` (line-based state machine)
    and `InlineParser` (character scan) produce an AST built from the
    sealed interfaces `Block` and `Inline`. The parser is pure Kotlin,
    so parsing tests run on the JVM.
-   **Rendering:** `BlockComposables` dispatches on block type with an
    exhaustive `when`. Inline styles become an `AnnotatedString`; links
    use the official `LinkAnnotation.Url`. Long documents use
    `LazyColumn`.
-   **Database:** Room 2.8.5 with KSP. Four tables: `documents`,
    `categories`, `tags`, and `document_tag_cross_ref`. Delete
    operations use explicit transactions.
-   **File storage:** Copies live in `filesDir/library/`, named by
    content SHA-256. The database stores only the filename, never an
    absolute path. Imports are staged, verified, and atomically renamed;
    failures clean up temporary files.
-   **External opening:** Supports `ACTION_VIEW` (matching both MIME
    type and file extension) and `ACTION_SEND`. Import begins as soon as
    a URI is received, so the app does not rely on temporary grants
    remaining valid and does not request persistable URI permissions.

### Localization

  Language              Android resource directory
  --------------------- ----------------------------
  English (default)     `values/`
  Simplified Chinese    `values-b+zh+Hans/`
  Traditional Chinese   `values-b+zh+Hant/`
  Japanese              `values-ja/`

-   Choose a language in Settings → Language, or follow the system.
-   On Android 13 and later, the app language can also be set in System
    Settings → Apps → 4Sunflower → Language.
-   `TranslationConsistencyTest` checks resource keys, format arguments,
    and blank translations across locales.

### Testing

``` bash
./gradlew :app:testDebugUnitTest          # JVM: 59 tests
./gradlew :app:connectedDebugAndroidTest  # Device: 46 tests
```

**Note:** `connectedDebugAndroidTest` uninstalls the app when it
finishes, which clears local data. To keep your data, install the test
APKs and run instrumentation manually:

``` bash
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w dev.pr1tea.foursunflower.debug.test/androidx.test.runner.AndroidJUnitRunner
```

Coverage includes Markdown parsing, import rules, file storage, sorting,
relative time, font scaling, table of contents, translation consistency,
Room DAOs, repository behaviour, external Intent URI extraction, and
per-locale resource resolution.

### Known limitations

-   Only relative image paths inside the same article ZIP are loaded. External, missing or unreadable images fall back to alternate text.
-   HTML blocks, tables, footnotes, task lists, and indented nested
    lists are not supported.
-   No networking, URL import, or RSS.
-   Categories and tags cannot be manually reordered.
-   Sorting applies only to the library screen; category and tag screens
    always use recently-read order.
-   If a file manager reports `application/octet-stream` and the URI
    path has no file extension, 4Sunflower may not appear in the **Open
    with** list. This is an Android intent-matching limitation.
-   No dedicated layouts for tablets or foldable devices yet.
-   Backup restoration replaces the entire library; merging is not
    supported.
-   The database schema may change during 0.x releases.

### License

This program is free software. You can redistribute it and/or modify it
under the terms of the **GNU General Public License v3.0**. It is
provided without any warranty. See [`LICENSE`](LICENSE) for the full
license text.

``` text
Copyright (C) 2026 PR1TEA
```

#### Third-party components

This project uses the following components released under Apache License
2.0. They are compatible with GPLv3 and remain governed by their
respective licenses:

  Component                                   License
  ------------------------------------------- --------------------
  Kotlin (stdlib, Compose compiler plugin)    Apache License 2.0
  AndroidX Core, Activity, Lifecycle          Apache License 2.0
  Jetpack Compose (UI, Foundation, Runtime)   Apache License 2.0
  Material 3                                  Apache License 2.0
  Room                                        Apache License 2.0
  Gradle / Android Gradle Plugin / KSP        Apache License 2.0

Android, Google Play, and the Google Play logo are trademarks of Google
LLC. This app is not affiliated with, endorsed by, or sponsored by
Google.

#### Icons and content

-   UI icons (`res/drawable/ic_*.xml`) are original vector drawables
    created for this project, not taken from a third-party icon set.
-   The launcher icon is generated by `tools/generate_launcher_icons.py`
    from the design source.
-   `res/raw/sample_tech_stack.md` is original content created for this
    project.
