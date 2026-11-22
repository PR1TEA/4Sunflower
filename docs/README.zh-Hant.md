# 4Sunflower 太陽花

[English](README.en.md) · 繁體中文

離線優先的 Markdown 閱讀器。匯入 `.md`、`.markdown`、`.mdx`，在自己的書庫裡閱讀、分類與標註。

> 一份好的文件，應該在十年後仍然打得開。

- 版本 **0.1.0**（[下載](#下載)）
- 授權 **GNU GPL v3.0**
- 支援 **Android 12 以上**
- 介面語言：**繁體中文 / 简体中文 / 日本語 / English**

## 功能

**匯入**
- App 內建檔案選擇器（Storage Access Framework）
- 從其他 App 以「開啟方式」或「分享」匯入 Markdown
- 檔案會複製到 App 私有目錄，以內容 SHA-256 命名，自動去重
- 重複內容直接開啟書庫中既有的那一份
- 單檔上限 10 MB；只接受 `.md`、`.markdown`、`.mdx`

**書庫**
- 搜尋標題與原始檔名
- 篩選：全部、最近閱讀、未分類，可再疊加標籤
- 排序：最近閱讀、最近匯入、標題
- 備份：匯出書庫為 zip（資料庫與所有文件副本），可再匯入還原
- 最近閱讀區塊，顯示相對時間（剛剛 / N 分鐘前 / N 天前 / 日期）
- 文件卡片顯示標題、分類色點、標籤

**分類與標籤**
- 分類：新增、改名、換色、刪除；一篇文章一個分類
- 標籤：一篇文章多個標籤
- 刪除分類時文章回到「未分類」；刪除標籤只移除關聯，**兩者都不會刪除文章**
- 長按文件開啟設定面板：指派分類、勾選標籤、刪除文件

**閱讀**
- 原生 Compose 渲染 Markdown，**不使用 WebView**
- 支援的語法：標題、段落、粗體／斜體、行內程式碼、連結、清單、引用、圍欄程式碼區塊、分隔線
- 四段字級、三段行距，只影響閱讀內容
- 目錄：依標題跳轉，依層級縮排
- 記憶每篇文章的閱讀位置，換字級後仍能回到正確區塊
- 可選取並複製文字

**外觀與語言**
- 淺色、深色、跟隨系統
- 四種介面語言，可跟隨系統或在設定中指定
- 向日葵色系：淺色 `#FDF9F0`、深色 `#16140F`、強調色 `#8A6A3B` / `#E8C88A`

**隱私**
- 不申請任何權限：沒有網路權限、沒有儲存權限
- 沒有任何連線功能
- 文件庫與資料庫排除於系統備份與裝置移轉
- 原始檔案不會被修改、移動或刪除

## 下載

最新版本：**v0.1.0**（2026-11-22）

- APK：[`releases/v0.1/4Sunflower-v0.1.0.apk`](releases/v0.1/4Sunflower-v0.1.0.apk)
- 發行說明：[`releases/v0.1/RELEASE_NOTES.md`](releases/v0.1/RELEASE_NOTES.md)
- 校驗碼：[`releases/v0.1/SHA256SUMS.txt`](releases/v0.1/SHA256SUMS.txt)

```bash
adb install releases/v0.1/4Sunflower-v0.1.0.apk
```

或在手機上直接開啟 APK（需允許安裝未知來源應用程式）。首次啟動會自動匯入一篇內建的四語系技術棧文章作為示例。

```
SHA-256  51b6c2af0efbeb10b14c3a65aa429d0cf496ebaeee0e05ef4a3608f1a1d073c6
```

APK 由 PR1TEA 的 release key 簽署（APK Signature Scheme v3）。之後的版本必須使用同一把金鑰才能直接覆蓋安裝。

## 建置

```bash
./gradlew :app:assembleDebug          # debug APK
./gradlew :app:testDebugUnitTest      # JVM 單元測試（不需要裝置）
./gradlew :app:assembleRelease        # release APK（未簽章）
```

| 項目 | 版本 |
| --- | --- |
| JDK | 25 |
| Gradle | 9.6.0（wrapper） |
| Android Gradle Plugin | 9.5.2（內建 Kotlin） |
| Kotlin | 2.2.10 |
| KSP | 2.3.14 |
| compileSdk / targetSdk | 37 |
| minSdk | 31 |

相依套件全部以 `gradle/libs.versions.toml` 管理。沒有 DI 框架、沒有導覽框架、沒有圖片載入庫。

## 專案結構

```
app/src/main/java/dev/pr1tea/foursunflower/
├── MainActivity.kt        接線、外部 Intent、語言 locale 覆寫
├── markdown/              純 Kotlin 的 Markdown 解析器（零 Android 依賴）
├── domain/                資料模型與 ImportRepository 介面
├── data/                  Room、檔案儲存、匯入流程、Repository
│   ├── files/             匯入規則、SHA-256 儲存、URI 讀取
│   ├── local/             Entity / DAO / Relation
│   └── repository/
└── ui/                    Compose 介面
    ├── library/           書庫首頁、文件卡片、設定面板
    ├── reader/            閱讀畫面、目錄、字級縮放、進度
    ├── category/ tags/    分類與標籤
    ├── settings/          設定與關於
    └── theme/ common/ markdown/
```

`markdown/` 與 `ui/markdown/` 只透過 `List<Block>` 溝通，解析器與介面可以各自替換。

## 技術細節

**Markdown 解析**：自寫的 `BlockParser`（逐行狀態機）與 `InlineParser`（字元掃描），輸出 `Block` / `Inline` 兩個 sealed interface 組成的 AST。因為是純 Kotlin，解析測試全部在 JVM 執行。

**渲染**：`BlockComposables` 以窮盡的 `when` 分派每種區塊，新增區塊型別時編譯會失敗直到補上渲染；行內樣式轉成 `AnnotatedString`，連結使用官方的 `LinkAnnotation.Url`；長文使用 `LazyColumn` 只量測可見區塊。

**資料庫**：Room 2.8.5 + KSP。四張表：`documents`、`categories`、`tags`、`document_tag_cross_ref`。Room 預設不啟用 SQLite 外鍵，因此刪除分類／標籤／文件一律使用明確的交易，不依賴 FK 連動。

**檔案儲存**：副本存於 `filesDir/library/`，檔名為內容的 SHA-256；資料庫只存檔名、不存絕對路徑。匯入時先寫暫存檔、驗證後原子改名，失敗必定清理。

**外部開啟**：`ACTION_VIEW`（MIME 與副檔名兩種比對）與 `ACTION_SEND`。取得 URI 後立即匯入，不依賴暫存授權長期有效，也不申請持久權限。

## 多語言

| 語言 | 資源目錄 |
| --- | --- |
| English（預設） | `values/` |
| 简体中文 | `values-b+zh+Hans/` |
| 繁體中文 | `values-b+zh+Hant/` |
| 日本語 | `values-ja/` |

- 可在「設定 → 語言」指定，或跟隨系統
- Android 13 以上也可在「系統設定 → 應用程式 → 4Sunflower → 語言」設定
- `TranslationConsistencyTest` 會檢查各語系的 key、格式參數與空白翻譯

## 測試

```bash
./gradlew :app:testDebugUnitTest          # JVM：59 個案例
./gradlew :app:connectedDebugAndroidTest  # 需要裝置：46 個案例
```

> ⚠️ `connectedDebugAndroidTest` 執行完會**卸載 App**，本機資料會被清空。若不想清資料，改用：

```bash
adb install -r -t app/build/outputs/apk/debug/app-debug.apk
adb install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w dev.pr1tea.foursunflower.test/androidx.test.runner.AndroidJUnitRunner
```

涵蓋範圍：Markdown 解析、匯入規則、檔案儲存、排序、相對時間、字級縮放、目錄、翻譯一致性、Room DAO、Repository 行為、外部 Intent URI 抽取、各語系資源解析。

## 已知限制

- 不支援 Markdown 圖片語法（`![](...)`），圖片不會顯示
- 不支援 HTML 區塊、表格、腳註、任務清單、巢狀清單縮排
- 沒有網路功能：不支援網址匯入或 RSS
- 分類與標籤不支援手動排序
- 書庫排序只套用在首頁，分類／標籤頁固定依最近閱讀
- 檔案管理員若只回報 `application/octet-stream` 且 URI 路徑不含副檔名，可能不會出現在「開啟方式」（Android 意圖比對限制）
- 未針對平板與折疊機的大螢幕設計專屬版面
- 匯入備份是「整批取代」目前的書庫，不是合併
- 0.x 版本仍可能調整資料庫結構

## 授權

本程式為自由軟體，依 **GNU General Public License 第 3 版**釋出，不提供任何擔保。
完整條文見 [`LICENSE`](LICENSE)。

```
Copyright (C) 2026 PR1TEA
```

### 第三方元件

本專案使用下列以 Apache License 2.0 釋出的元件，它們與 GPLv3 相容，且各自仍受原授權條款約束：

| 元件 | 授權 |
| --- | --- |
| Kotlin（標準庫、Compose 編譯器外掛） | Apache License 2.0 |
| AndroidX Core、Activity、Lifecycle | Apache License 2.0 |
| Jetpack Compose（UI、Foundation、Runtime） | Apache License 2.0 |
| Material 3 | Apache License 2.0 |
| Room | Apache License 2.0 |
| Gradle / Android Gradle Plugin / KSP | Apache License 2.0 |

Android、Google Play 與 Google Play 標誌是 Google LLC 的商標。本應用程式與 Google 無隸屬關係，亦未經 Google 認可或贊助。

### 圖示與文字內容

- 介面圖示（`res/drawable/ic_*.xml`）為本專案自繪的 vector drawable，未取自第三方圖示集
- Launcher icon 由 `tools/generate_launcher_icons.py` 從設計稿產生
- `res/raw/sample_tech_stack.md` 為本專案原創內容
