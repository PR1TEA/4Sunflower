# 4Sunflower

離線優先的 Markdown 閱讀器。匯入 `.md`、`.markdown`、`.mdx`，在自己的書庫裡閱讀、分類與標註。

## 功能

- **匯入**：App 內建檔案選擇器（Storage Access Framework），也支援從檔案管理員、其他 App 以「開啟方式」或「分享」匯入
- **書庫**：搜尋、最近閱讀、依分類與標籤組合篩選
- **分類**：新增、改名、換色、刪除（文章會回到「未分類」，不會被刪除）
- **標籤**：一篇文章可有多個標籤，可依標籤篩選
- **閱讀**：原生 Compose 渲染 Markdown，不使用 WebView；可選取文字
- **閱讀設定**：四段字級、三段行距，只影響閱讀內容，不動介面
- **閱讀進度**：記住每篇文章讀到的位置，下次開啟自動回到原處
- **目錄**：長文可從標題清單直接跳轉
- **排序**：書庫可依最近閱讀、最近匯入或標題排序
- **備份**：匯出書庫為 zip（資料庫＋所有文件副本），可再匯入還原
- **主題**：淺色、深色、跟隨系統
- **語言**：繁體中文、简体中文、日本語、English（可跟隨系統，或在設定中指定）
- **內建示例**：首次啟動會匯入一篇四語系的技術棧說明文章，語言依當下 App 語言決定

## 發行版

最新版本：**v0.1.0**（2026-11-22）

- 下載 APK：[`releases/v0.1/4Sunflower-v0.1.0.apk`](releases/v0.1/4Sunflower-v0.1.0.apk)
- 發行說明：[`releases/v0.1/RELEASE_NOTES.md`](releases/v0.1/RELEASE_NOTES.md)
- 校驗碼：[`releases/v0.1/SHA256SUMS.txt`](releases/v0.1/SHA256SUMS.txt)

```bash
adb install releases/v0.1/4Sunflower-v0.1.0.apk
```

## 建置

```bash
./gradlew :app:assembleDebug        # 產生 debug APK
./gradlew :app:testDebugUnitTest    # JVM 單元測試
./gradlew :app:lintDebug            # Android Lint
```

| 項目 | 版本 |
| --- | --- |
| JDK | 25 |
| Gradle | 9.6.0（wrapper） |
| Android Gradle Plugin | 9.5.2（內建 Kotlin 2.2.10） |
| compileSdk / targetSdk | 37 |
| minSdk | 31 |

## App 圖示

- **Adaptive Icon**：背景為純色 `#F3E9D8`，前景是透明背景的深棕色 `Md` 字樣，
  字樣寬度約 60% 的 108dp 畫布，位於 72dp 安全區內
- **Legacy Icon**：各密度 PNG，方形版本有圓角、圓形版本使用圓形遮罩
- **Android 13 主題化圖示**：提供 monochrome 圖層
- 圖示由 `tools/generate_launcher_icons.py` 從 `design/app-icon-mark.png` 產生，
  原始設計稿不會被修改

## 測試

```bash
./gradlew :app:testDebugUnitTest          # JVM 單元測試，不需裝置
./gradlew :app:connectedDebugAndroidTest  # instrumentation，需連接裝置
```

- **JVM 單元測試**：Markdown 解析、匯入規則、檔案儲存、時間格式、字級縮放、排序、目錄
- **Instrumentation 測試**：Room DAO 行為、Repository 行為（分類／標籤／文件）、
  外部 Intent 的 URI 抽取

## Release 建置

```bash
./gradlew :app:assembleRelease
# 產物為未簽章的 app-release-unsigned.apk
```

專案未內建 release 簽章設定；散布前請用自己的金鑰簽章：

```bash
apksigner sign --ks <your-keystore> --out app-release-signed.apk \
  app/build/outputs/apk/release/app-release-unsigned.apk
```

## 語言

介面支援繁體中文、简体中文、日本語與 English：

- 預設跟隨系統語言；系統語言不在清單內時使用英文
- 可在「設定 → 語言」個別指定，選擇後 App 會重新載入
- Android 13 以上也可在「系統設定 → 應用程式 → 4Sunflower → 語言」設定

翻譯字串位於 `res/values/`（英文，預設）、`res/values-b+zh+Hans/`、
`res/values-b+zh+Hant/`、`res/values-ja/`。`TranslationConsistencyTest`
會檢查各語系的 key 與格式參數是否一致。

## 資料與隱私

- 匯入的文件會複製到 App 私有的 `filesDir/library/`，檔名為內容的 SHA-256
- 中繼資料存在同一個 App 私有目錄下的 Room 資料庫 `foursunflower.db`
- 不申請任何儲存權限，不使用 `MANAGE_EXTERNAL_STORAGE`
- 不需要網路，App 不含任何連線功能
- 文件庫與資料庫已排除於系統備份與裝置移轉（見 `res/xml/`）
- 原始檔案不會被修改、移動或刪除

## 授權

```
Copyright (C) 2026 PR1TEA

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, version 3.
```

本專案以 **GNU General Public License 第 3 版（GPL-3.0-only）** 釋出。
完整授權條文見 [`LICENSE`](./LICENSE)，原文取自
<https://www.gnu.org/licenses/gpl-3.0.txt>（未經修改，SHA-256 `3972dc9744f6499f0f9b2dbf76696f2ae7ad8af9b23dde66d6af86c9dfb36986`）。

### 無擔保聲明

本程式基於「希望它有用」而散布，但**不提供任何擔保**，甚至不包含適售性或特定用途適用性的默示擔保。詳見 GNU GPL 第 15、16 條。

你應該已隨本程式收到一份 GNU General Public License；若沒有，請見 <https://www.gnu.org/licenses/>。

### 原始碼

本儲存庫即為本程式的完整對應原始碼。若你要散布本程式的二進位檔，GPL 第 6 條要求你同時提供對應原始碼。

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

### 圖示與文字內容

- 介面圖示（`res/drawable/ic_*.xml`）為本專案自繪的 vector drawable，未取自第三方圖示集
- `res/raw/sample_tech_stack.md` 為本專案原創內容
