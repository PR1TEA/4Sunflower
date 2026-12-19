# 4Sunflower Tech Stack

![Sunflowers · 向日葵 · ひまわり](./sunflower.png)

This built-in article documents the app in four languages.
Scroll to the language you prefer, or use the table of contents.

## English

This built-in article doubles as a sample document. It shows how the reader renders headings, lists, quotes, code blocks and links — and documents the stack behind it.

### What this app is

4Sunflower is an offline-first Markdown reader built for long-form reading. It does not edit files, does not use a WebView, and needs no network connection.

> A reader should present what was written, not take ownership of it.

### Language and UI

- **Kotlin 2.2.10** — the only programming language in the project.
- **Jetpack Compose** (BOM 2026.02.01) with **Material 3 1.4.0** — the whole interface is composable; there are no XML layouts.
- **One Activity** — `MainActivity` only wires dependencies and receives external intents. Navigation is Compose state.
- **No AppCompat** — the in-app language switch overrides the locale in `attachBaseContext`, so no extra framework is needed.

### Build environment

- Android Gradle Plugin **9.5.2** with built-in Kotlin support
- Gradle **9.6.0**, JDK **25**
- compileSdk and targetSdk **37**, minSdk **31**
- Versions are managed in `gradle/libs.versions.toml`

### Markdown parsing

The parser lives in the `markdown` package and has no Android dependency:

- `BlockParser` is a line-based state machine for headings, lists, quotes, fenced code blocks and thematic breaks.
- `InlineParser` scans characters for bold, italic, inline code, links and backslash escapes.
- The AST is made of two sealed interfaces: `Block` and `Inline`.

Because it is pure Kotlin, every parsing test runs on the JVM without a device.

### Rendering

`ui/markdown` maps the AST to composables:

- `BlockComposables` handles each block type with an exhaustive `when`, so adding a block type breaks the build until it is rendered.
- `InlineText` builds an `AnnotatedString`; links use the official `LinkAnnotation.Url`.
- `MarkdownContent` uses `LazyColumn`, so long articles only measure the blocks that are visible.

### Data and storage

- **Room 2.8.5** with **KSP 2.3.14** stores documents, categories and tags.
- Imported files are copied to `filesDir/library/` and named by their **SHA-256**, which makes duplicate detection and path safety trivial.
- The database stores only the file name, never an absolute path, so backups and reinstalls do not break references.

### Import

The illustration above lives beside `article.md` and `metadata.json` in this article ZIP. Write `![Sunflowers](./sunflower.png)` to display it offline. A `.4sbackup` file is a whole library, restored in Settings.

- The Storage Access Framework picks local files.
- `ACTION_VIEW` and `ACTION_SEND` let other apps open or share a document with 4Sunflower.
- Imports are copied immediately, so the app never depends on a temporary URI staying valid.

### Localization

- English, Simplified Chinese, Traditional Chinese and Japanese.
- Strings live in `values/`, `values-b+zh+Hans/`, `values-b+zh+Hant/` and `values-ja/`.
- A unit test compares keys and format arguments across all four locales.

### Testing

- JVM tests cover parsing, import rules, file storage, sorting, relative time and typography scaling.
- Instrumented tests cover the Room DAOs, the repositories, URI extraction and per-locale resource resolution.

---

## 简体中文

这篇内置文章同时是示例文档：它展示阅读器如何呈现标题、列表、引用、代码区块与链接，也记录了这个 App 背后的技术选择。

### 这是什么

4Sunflower 是一个为长篇阅读而做的离线 Markdown 阅读器。它不编辑文件、不使用 WebView，也不需要任何网络连线。

> 阅读器应该把写好的内容呈现好，而不是把内容变成自己的格式。

### 语言与界面

- **Kotlin 2.2.10** —— 专案唯一的程式语言。
- **Jetpack Compose**（BOM 2026.02.01）搭配 **Material 3 1.4.0**：整个界面都是 composable，没有 XML 版面。
- **单一 Activity** —— `MainActivity` 只负责接线与接收外部 Intent，画面切换由 Compose 状态驱动。
- **不使用 AppCompat** —— App 内的语言切换在 `attachBaseContext` 覆写 locale，不需要额外的框架。

### 建置环境

- Android Gradle Plugin **9.5.2**，使用内建 Kotlin 支援
- Gradle **9.6.0**、JDK **25**
- compileSdk 与 targetSdk **37**、minSdk **31**
- 版本统一管理于 `gradle/libs.versions.toml`

### Markdown 解析

解析器位于 `markdown` 套件，与 Android 完全解耦：

- `BlockParser` 是逐行的状态机，处理标题、清单、引用、围栏代码区块与分隔线。
- `InlineParser` 以字元扫描处理粗体、斜体、行内程序码、链接与反斜线转义。
- AST 由两个 sealed interface 组成：`Block` 与 `Inline`。

因为它是纯 Kotlin，所有解析测试都能在 JVM 上执行，不需要装置。

### 渲染

`ui/markdown` 把 AST 对应到 composable：

- `BlockComposables` 用穷尽的 `when` 处理每种区块，新增区块型别时编译会失败，直到补上渲染。
- `InlineText` 产生 `AnnotatedString`，链接使用官方的 `LinkAnnotation.Url`。
- `MarkdownContent` 使用 `LazyColumn`，长文章只量测可见的区块。

### 资料与储存

- **Room 2.8.5** 搭配 **KSP 2.3.14** 储存文件、分类与标签。
- 汇入的文件会复制到 `filesDir/library/`，档名是内容的 **SHA-256**，去重与路径安全都因此变得简单。
- 资料库只存档名、不存绝对路径，备份还原或重新安装都不会让参照失效。

### 汇入

开头的插图和 `article.md`、`metadata.json` 放在同一个 ZIP 的根目录。写下 `![向日葵](./sunflower.png)` 就能离线显示图片。`.4sbackup` 是整座书库的备份，请从设置恢复。

- 以 Storage Access Framework 选取本机文件。
- 支援 `ACTION_VIEW` 与 `ACTION_SEND`，其他 App 可以「用 4Sunflower 开启」或分享文件。
- 汇入时立即复制，因此不依赖临时 URI 持续有效。

### 多语言

- 支援英文、简体中文、繁体中文与日文。
- 字串分别位于 `values/`、`values-b+zh+Hans/`、`values-b+zh+Hant/` 与 `values-ja/`。
- 单元测试会比对四个语系的 key 与格式参数是否一致。

### 测试

- JVM 测试涵盖解析、汇入规则、档案储存、排序、相对时间与字级缩放。
- Instrumentation 测试涵盖 Room DAO、Repository、URI 抽取与各语系的资源解析。

---

## 繁體中文

這篇內建文章同時是示例文件：它展示閱讀器如何呈現標題、清單、引用、程式碼區塊與連結，也記錄了這個 App 背後的技術選擇。

### 這是什麼

4Sunflower 是一個為長篇閱讀而做的離線 Markdown 閱讀器。它不編輯檔案、不使用 WebView，也不需要任何網路連線。

> 閱讀器應該把寫好的內容呈現好，而不是把內容變成自己的格式。

### 語言與介面

- **Kotlin 2.2.10** —— 專案唯一的程式語言。
- **Jetpack Compose**（BOM 2026.02.01）搭配 **Material 3 1.4.0**：整個介面都是 composable，沒有 XML 版面。
- **單一 Activity** —— `MainActivity` 只負責接線與接收外部 Intent，畫面切換由 Compose 狀態驅動。
- **不使用 AppCompat** —— App 內的語言切換在 `attachBaseContext` 覆寫 locale，不需要額外的框架。

### 建置環境

- Android Gradle Plugin **9.5.2**，使用內建 Kotlin 支援
- Gradle **9.6.0**、JDK **25**
- compileSdk 與 targetSdk **37**、minSdk **31**
- 版本統一管理於 `gradle/libs.versions.toml`

### Markdown 解析

解析器位於 `markdown` 套件，與 Android 完全解耦：

- `BlockParser` 是逐行的狀態機，處理標題、清單、引用、圍欄程式碼區塊與分隔線。
- `InlineParser` 以字元掃描處理粗體、斜體、行內程式碼、連結與反斜線轉義。
- AST 由兩個 sealed interface 組成：`Block` 與 `Inline`。

因為它是純 Kotlin，所有解析測試都能在 JVM 上執行，不需要裝置。

### 渲染

`ui/markdown` 把 AST 對應到 composable：

- `BlockComposables` 用窮盡的 `when` 處理每種區塊，新增區塊型別時編譯會失敗，直到補上渲染。
- `InlineText` 產生 `AnnotatedString`，連結使用官方的 `LinkAnnotation.Url`。
- `MarkdownContent` 使用 `LazyColumn`，長文章只量測可見的區塊。

### 資料與儲存

- **Room 2.8.5** 搭配 **KSP 2.3.14** 儲存文件、分類與標籤。
- 匯入的文件會複製到 `filesDir/library/`，檔名是內容的 **SHA-256**，去重與路徑安全都因此變得簡單。
- 資料庫只存檔名、不存絕對路徑，備份還原或重新安裝都不會讓參照失效。

### 匯入

開頭的插圖和 `article.md`、`metadata.json` 都放在 ZIP 根目錄。寫下 `![向日葵](./sunflower.png)` 即可離線顯示圖片。`.4sbackup` 是整個書庫的備份，請從設定還原。

- 以 Storage Access Framework 選取本機檔案。
- 支援 `ACTION_VIEW` 與 `ACTION_SEND`，其他 App 可以「用 4Sunflower 開啟」或分享文件。
- 匯入時立即複製，因此不依賴臨時 URI 持續有效。

### 多語言

- 支援英文、簡體中文、繁體中文與日文。
- 字串分別位於 `values/`、`values-b+zh+Hans/`、`values-b+zh+Hant/` 與 `values-ja/`。
- 單元測試會比對四個語系的 key 與格式參數是否一致。

### 測試

- JVM 測試涵蓋解析、匯入規則、檔案儲存、排序、相對時間與字級縮放。
- Instrumentation 測試涵蓋 Room DAO、Repository、URI 抽取與各語系的資源解析。

---

## 日本語

この内蔵記事はサンプル文書も兼ねています。リーダーが見出し・リスト・引用・コードブロック・リンクをどう描画するかを示し、同時にこのアプリの技術選択を記録します。

### これは何か

4Sunflower は長文読書のためのオフラインファースト Markdown リーダーです。ファイルの編集はせず、WebView も使わず、ネットワーク接続も必要としません。

> リーダーは書かれた内容を正しく見せることが仕事で、内容を自分の形式に変えることではありません。

### 言語と UI

- **Kotlin 2.2.10** — プロジェクト唯一のプログラミング言語。
- **Jetpack Compose**（BOM 2026.02.01）と **Material 3 1.4.0**：UI はすべて composable で、XML レイアウトはありません。
- **単一 Activity** — `MainActivity` は依存関係の接続と外部 Intent の受け取りだけを担当し、画面遷移は Compose の状態で行います。
- **AppCompat 不使用** — アプリ内の言語切り替えは `attachBaseContext` で locale を上書きするため、追加のフレームワークは不要です。

### ビルド環境

- Android Gradle Plugin **9.5.2**（組み込み Kotlin）
- Gradle **9.6.0**、JDK **25**
- compileSdk / targetSdk **37**、minSdk **31**
- バージョンは `gradle/libs.versions.toml` で一元管理

### Markdown の解析

パーサーは `markdown` パッケージにあり、Android に依存しません。

- `BlockParser` は行単位のステートマシンで、見出し・リスト・引用・コードフェンス・区切り線を処理します。
- `InlineParser` は文字を走査して、太字・斜体・インラインコード・リンク・バックスラッシュエスケープを処理します。
- AST は `Block` と `Inline` の 2 つの sealed interface で構成されています。

純粋な Kotlin なので、解析のテストは実機なしで JVM 上で実行できます。

### 描画

`ui/markdown` が AST を composable に対応付けます。

- `BlockComposables` はブロック種別ごとに網羅的な `when` で処理するため、新しい種別を追加すると描画を書くまでコンパイルが通りません。
- `InlineText` は `AnnotatedString` を組み立て、リンクには公式の `LinkAnnotation.Url` を使います。
- `MarkdownContent` は `LazyColumn` を使い、長い記事でも表示中のブロックだけを計測します。

### データと保存

- **Room 2.8.5** と **KSP 2.3.14** でドキュメント・カテゴリ・タグを保存します。
- 読み込んだファイルは `filesDir/library/` にコピーされ、ファイル名は内容の **SHA-256** です。重複判定とパスの安全性がこれで単純になります。
- データベースにはファイル名だけを保存し、絶対パスは保存しません。バックアップや再インストールで参照が壊れないためです。

### 読み込み

冒頭の画像は `article.md`、`metadata.json` と同じ ZIP の直下にあります。`![ひまわり](./sunflower.png)` でオフライン表示できます。`.4sbackup` はライブラリ全体のバックアップです。設定から復元してください。

- Storage Access Framework で端末内のファイルを選択します。
- `ACTION_VIEW` と `ACTION_SEND` に対応し、他のアプリから「4Sunflower で開く」や共有ができます。
- 読み込み時にすぐコピーするため、一時的な URI の有効期限に依存しません。

### 多言語対応

- 英語・簡体字中国語・繁体字中国語・日本語に対応。
- 文字列は `values/`、`values-b+zh+Hans/`、`values-b+zh+Hant/`、`values-ja/` にあります。
- 4 つの言語でキーと書式引数が一致するかを単体テストで検証しています。

### テスト

- JVM テスト：解析、読み込みルール、ファイル保存、並び順、相対時刻、文字サイズの拡大。
- Instrumented テスト：Room DAO、Repository、URI の抽出、ロケールごとのリソース解決。

---

Source code is licensed under GNU GPL v3.0. Copyright (C) 2026 PR1TEA.
