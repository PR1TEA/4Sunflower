# 4Sunflower 技术栈

这篇内置文章同时是示例文档：它展示阅读器如何呈现标题、列表、引用、代码区块与链接，也记录了这个 App 背后的技术选择。

## 这是什么

4Sunflower 是一个为长篇阅读而做的离线 Markdown 阅读器。它不编辑文件、不使用 WebView，也不需要任何网络连线。

> 阅读器应该把写好的内容呈现好，而不是把内容变成自己的格式。

## 语言与界面

- **Kotlin 2.2.10** —— 专案唯一的程式语言。
- **Jetpack Compose**（BOM 2026.02.01）搭配 **Material 3 1.4.0**：整个界面都是 composable，没有 XML 版面。
- **单一 Activity** —— `MainActivity` 只负责接线与接收外部 Intent，画面切换由 Compose 状态驱动。
- **不使用 AppCompat** —— App 内的语言切换在 `attachBaseContext` 覆写 locale，不需要额外的框架。

## 建置环境

- Android Gradle Plugin **9.5.2**，使用内建 Kotlin 支援
- Gradle **9.6.0**、JDK **25**
- compileSdk 与 targetSdk **37**、minSdk **31**
- 版本统一管理于 `gradle/libs.versions.toml`

## Markdown 解析

解析器位于 `markdown` 套件，与 Android 完全解耦：

- `BlockParser` 是逐行的状态机，处理标题、清单、引用、围栏代码区块与分隔线。
- `InlineParser` 以字元扫描处理粗体、斜体、行内程序码、链接与反斜线转义。
- AST 由两个 sealed interface 组成：`Block` 与 `Inline`。

因为它是纯 Kotlin，所有解析测试都能在 JVM 上执行，不需要装置。

## 渲染

`ui/markdown` 把 AST 对应到 composable：

- `BlockComposables` 用穷尽的 `when` 处理每种区块，新增区块型别时编译会失败，直到补上渲染。
- `InlineText` 产生 `AnnotatedString`，链接使用官方的 `LinkAnnotation.Url`。
- `MarkdownContent` 使用 `LazyColumn`，长文章只量测可见的区块。

## 资料与储存

- **Room 2.8.5** 搭配 **KSP 2.3.14** 储存文件、分类与标签。
- 汇入的文件会复制到 `filesDir/library/`，档名是内容的 **SHA-256**，去重与路径安全都因此变得简单。
- 资料库只存档名、不存绝对路径，备份还原或重新安装都不会让参照失效。

## 汇入

- 以 Storage Access Framework 选取本机文件。
- 支援 `ACTION_VIEW` 与 `ACTION_SEND`，其他 App 可以「用 4Sunflower 开启」或分享文件。
- 汇入时立即复制，因此不依赖临时 URI 持续有效。

## 多语言

- 支援英文、简体中文、繁体中文与日文。
- 字串分别位于 `values/`、`values-b+zh+Hans/`、`values-b+zh+Hant/` 与 `values-ja/`。
- 单元测试会比对四个语系的 key 与格式参数是否一致。

## 测试

- JVM 测试涵盖解析、汇入规则、档案储存、排序、相对时间与字级缩放。
- Instrumentation 测试涵盖 Room DAO、Repository、URI 抽取与各语系的资源解析。

---

原始码以 GNU GPL v3.0 授权。Copyright (C) 2026 PR1TEA。
