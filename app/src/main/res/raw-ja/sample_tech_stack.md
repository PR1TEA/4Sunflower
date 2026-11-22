# 4Sunflower 技術スタック

この内蔵記事はサンプル文書も兼ねています。リーダーが見出し・リスト・引用・コードブロック・リンクをどう描画するかを示し、同時にこのアプリの技術選択を記録します。

## これは何か

4Sunflower は長文読書のためのオフラインファースト Markdown リーダーです。ファイルの編集はせず、WebView も使わず、ネットワーク接続も必要としません。

> リーダーは書かれた内容を正しく見せることが仕事で、内容を自分の形式に変えることではありません。

## 言語と UI

- **Kotlin 2.2.10** — プロジェクト唯一のプログラミング言語。
- **Jetpack Compose**（BOM 2026.02.01）と **Material 3 1.4.0**：UI はすべて composable で、XML レイアウトはありません。
- **単一 Activity** — `MainActivity` は依存関係の接続と外部 Intent の受け取りだけを担当し、画面遷移は Compose の状態で行います。
- **AppCompat 不使用** — アプリ内の言語切り替えは `attachBaseContext` で locale を上書きするため、追加のフレームワークは不要です。

## ビルド環境

- Android Gradle Plugin **9.5.2**（組み込み Kotlin）
- Gradle **9.6.0**、JDK **25**
- compileSdk / targetSdk **37**、minSdk **31**
- バージョンは `gradle/libs.versions.toml` で一元管理

## Markdown の解析

パーサーは `markdown` パッケージにあり、Android に依存しません。

- `BlockParser` は行単位のステートマシンで、見出し・リスト・引用・コードフェンス・区切り線を処理します。
- `InlineParser` は文字を走査して、太字・斜体・インラインコード・リンク・バックスラッシュエスケープを処理します。
- AST は `Block` と `Inline` の 2 つの sealed interface で構成されています。

純粋な Kotlin なので、解析のテストは実機なしで JVM 上で実行できます。

## 描画

`ui/markdown` が AST を composable に対応付けます。

- `BlockComposables` はブロック種別ごとに網羅的な `when` で処理するため、新しい種別を追加すると描画を書くまでコンパイルが通りません。
- `InlineText` は `AnnotatedString` を組み立て、リンクには公式の `LinkAnnotation.Url` を使います。
- `MarkdownContent` は `LazyColumn` を使い、長い記事でも表示中のブロックだけを計測します。

## データと保存

- **Room 2.8.5** と **KSP 2.3.14** でドキュメント・カテゴリ・タグを保存します。
- 読み込んだファイルは `filesDir/library/` にコピーされ、ファイル名は内容の **SHA-256** です。重複判定とパスの安全性がこれで単純になります。
- データベースにはファイル名だけを保存し、絶対パスは保存しません。バックアップや再インストールで参照が壊れないためです。

## 読み込み

- Storage Access Framework で端末内のファイルを選択します。
- `ACTION_VIEW` と `ACTION_SEND` に対応し、他のアプリから「4Sunflower で開く」や共有ができます。
- 読み込み時にすぐコピーするため、一時的な URI の有効期限に依存しません。

## 多言語対応

- 英語・簡体字中国語・繁体字中国語・日本語に対応。
- 文字列は `values/`、`values-b+zh+Hans/`、`values-b+zh+Hant/`、`values-ja/` にあります。
- 4 つの言語でキーと書式引数が一致するかを単体テストで検証しています。

## テスト

- JVM テスト：解析、読み込みルール、ファイル保存、並び順、相対時刻、文字サイズの拡大。
- Instrumented テスト：Room DAO、Repository、URI の抽出、ロケールごとのリソース解決。

---

ソースコードは GNU GPL v3.0 で公開されています。Copyright (C) 2026 PR1TEA。
