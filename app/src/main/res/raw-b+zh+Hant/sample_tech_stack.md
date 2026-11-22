# 4Sunflower 技術棧

這篇內建文章同時是示例文件：它展示閱讀器如何呈現標題、清單、引用、程式碼區塊與連結，也記錄了這個 App 背後的技術選擇。

## 這是什麼

4Sunflower 是一個為長篇閱讀而做的離線 Markdown 閱讀器。它不編輯檔案、不使用 WebView，也不需要任何網路連線。

> 閱讀器應該把寫好的內容呈現好，而不是把內容變成自己的格式。

## 語言與介面

- **Kotlin 2.2.10** —— 專案唯一的程式語言。
- **Jetpack Compose**（BOM 2026.02.01）搭配 **Material 3 1.4.0**：整個介面都是 composable，沒有 XML 版面。
- **單一 Activity** —— `MainActivity` 只負責接線與接收外部 Intent，畫面切換由 Compose 狀態驅動。
- **不使用 AppCompat** —— App 內的語言切換在 `attachBaseContext` 覆寫 locale，不需要額外的框架。

## 建置環境

- Android Gradle Plugin **9.5.2**，使用內建 Kotlin 支援
- Gradle **9.6.0**、JDK **25**
- compileSdk 與 targetSdk **37**、minSdk **31**
- 版本統一管理於 `gradle/libs.versions.toml`

## Markdown 解析

解析器位於 `markdown` 套件，與 Android 完全解耦：

- `BlockParser` 是逐行的狀態機，處理標題、清單、引用、圍欄程式碼區塊與分隔線。
- `InlineParser` 以字元掃描處理粗體、斜體、行內程式碼、連結與反斜線轉義。
- AST 由兩個 sealed interface 組成：`Block` 與 `Inline`。

因為它是純 Kotlin，所有解析測試都能在 JVM 上執行，不需要裝置。

## 渲染

`ui/markdown` 把 AST 對應到 composable：

- `BlockComposables` 用窮盡的 `when` 處理每種區塊，新增區塊型別時編譯會失敗，直到補上渲染。
- `InlineText` 產生 `AnnotatedString`，連結使用官方的 `LinkAnnotation.Url`。
- `MarkdownContent` 使用 `LazyColumn`，長文章只量測可見的區塊。

## 資料與儲存

- **Room 2.8.5** 搭配 **KSP 2.3.14** 儲存文件、分類與標籤。
- 匯入的文件會複製到 `filesDir/library/`，檔名是內容的 **SHA-256**，去重與路徑安全都因此變得簡單。
- 資料庫只存檔名、不存絕對路徑，備份還原或重新安裝都不會讓參照失效。

## 匯入

- 以 Storage Access Framework 選取本機檔案。
- 支援 `ACTION_VIEW` 與 `ACTION_SEND`，其他 App 可以「用 4Sunflower 開啟」或分享文件。
- 匯入時立即複製，因此不依賴臨時 URI 持續有效。

## 多語言

- 支援英文、簡體中文、繁體中文與日文。
- 字串分別位於 `values/`、`values-b+zh+Hans/`、`values-b+zh+Hant/` 與 `values-ja/`。
- 單元測試會比對四個語系的 key 與格式參數是否一致。

## 測試

- JVM 測試涵蓋解析、匯入規則、檔案儲存、排序、相對時間與字級縮放。
- Instrumentation 測試涵蓋 Room DAO、Repository、URI 抽取與各語系的資源解析。

---

原始碼以 GNU GPL v3.0 授權。Copyright (C) 2026 PR1TEA。
