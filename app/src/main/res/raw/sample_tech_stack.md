# 4Sunflower 技術棧

這篇文章說明 4Sunflower 目前使用的技術，以及每一個選擇背後的理由。

## 定位

4Sunflower（太陽花）是一個離線優先的 Markdown 閱讀器：不做編輯、不連伺服器、不依賴 WebView，只負責把寫好的文件排版成適合長時間閱讀的樣子。

> 閱讀器的工作是把內容呈現好，而不是把內容變成自己的格式。

## 語言與 UI

- **Kotlin 2.2.10**：專案唯一的程式語言。
- **Jetpack Compose**（BOM 2026.02.01）：整個介面都是 Composable，沒有 XML 版面。
- **Material 3 1.4.0**：顏色、字體、元件都走 Material 3 的角色（role），因此主題只定義色票與排版，不寫死任何顏色。
- **單一 Activity**：`MainActivity` 只負責接線與接收外部 Intent，畫面切換由 Compose 狀態驅動。

## 建置環境

| 項目 | 版本 |
| --- | --- |
| Android Gradle Plugin | 9.5.2（使用內建 Kotlin 支援） |
| Gradle | 9.6.0 |
| JDK | 25 |
| compileSdk / targetSdk | 37 |
| minSdk | 31 |

專案使用 Gradle 的 version catalog（`gradle/libs.versions.toml`）統一管理版本，並且啟用了 configuration cache。

## Markdown 解析：自己寫

解析器放在 `markdown/` 套件，刻意與 Android 完全解耦：

- `BlockParser`：逐行狀態機，處理標題、清單、引用、圍欄程式碼區塊、分隔線。
- `InlineParser`：字元掃描加遞迴下降，處理粗體、斜體、行內程式碼、連結與反斜線轉義。
- `Block` / `Inline`：以 `sealed interface` 定義的 AST。

好處是解析器可以純 JVM 測試，不需要裝置，也不需要模擬器。第一階段刻意只支援常用子集，之後若要完整相容 CommonMark，只要替換 `MarkdownParser` 的實作，UI 完全不用改。

## 渲染：AST 到畫面

`ui/markdown/` 只認識 AST，不知道資料從哪裡來：

- `BlockComposables`：每一種區塊一個 Composable，分派用窮盡的 `when`，新增區塊型別時編譯器會強制補上。
- `InlineText`：把行內節點轉成 `AnnotatedString`，連結使用官方的 `LinkAnnotation.Url`。
- `MarkdownContent`：`LazyColumn` 逐塊排版，長文章只量測可見範圍；外層 `SelectionContainer` 讓文字可以選取。

## 資料層

- **Room 2.8.5** 搭配 **KSP 2.3.14**：文件、分類、標籤與其關聯都存在本機資料庫。
- 一篇文章只有一個主要分類（可為空，代表未分類），一篇文章可以有多個標籤。
- 分類與標籤是邏輯資料，不對應磁碟上的資料夾。

## 檔案儲存

- 匯入的文件會複製到 App 私有的 `filesDir/library/`。
- 檔名使用內容的 **SHA-256**，因此不需要處理中文檔名、路徑穿越或名稱衝突，也能天然去重。
- 資料庫只儲存檔名，執行時才組出完整路徑，避免備份還原後路徑失效。

```
library/
├── 3f9a1c...c2.md      ← 內容雜湊即檔名
└── 8d47e0...a1.markdown
```

## 外部檔案

- 透過 Storage Access Framework 的 `OpenDocument` 讓使用者選檔。
- 也支援 `ACTION_VIEW` 與 `ACTION_SEND`，出現在檔案管理員的「開啟方式」與分享面板。
- 因為匯入時就完成複製，所以不依賴第三方提供的暫時 URI 永久有效。

## 測試

- **JVM 單元測試**：解析器行為（含中文與 CRLF）、匯入規則（副檔名、大小上限、檔名淨化）。
- **Instrumented 測試**：Room 的 DAO 行為，包含刪除分類不會刪除文章、刪除標籤不會刪除文章。

## 設計原則

1. 只用官方 API 與 Jetpack。
2. 不申請 `MANAGE_EXTERNAL_STORAGE` 或其他儲存權限。
3. 離線優先，所有功能都不需要網路。
4. 解析器與 UI 分離，任何一層都能單獨替換。
5. 一次只加一個功能，每一步都要能建置與測試。
