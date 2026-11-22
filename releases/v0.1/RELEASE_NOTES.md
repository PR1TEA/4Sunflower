# 4Sunflower v0.1.0

- **發行日期**：2026-11-22
- **檔案**：`4Sunflower-v0.1.0.apk`
- **大小**：3.5 MB
- **套件**：`dev.pr1tea.foursunflower`
- **版本**：`0.1.0`（versionCode 1）
- **支援系統**：Android 12（API 31）以上，targetSdk 37
- **授權**：GNU General Public License v3.0

## 功能

**匯入**
- App 內建檔案選擇器（Storage Access Framework）
- 從其他 App 以「開啟方式」或「分享」匯入 `.md`、`.markdown`、`.mdx`
- 匯入時複製到 App 私有目錄，以內容 SHA-256 命名，自動去重
- 重複檔案會被辨識，直接開啟書庫中既有的那一份

**書庫**
- 搜尋（標題與原始檔名）
- 篩選：全部、最近閱讀、未分類，可再疊加標籤
- 排序：最近閱讀、最近匯入、標題
- 分類：新增／改名／換色／刪除，刪除時文章回到未分類
- 標籤：多標籤、新增／改名／換色／刪除，刪除時只移除關聯
- 長按文件開啟設定面板（指派分類、勾選標籤、刪除文件）

**閱讀**
- 原生 Compose 渲染 Markdown，不使用 WebView
- 四段字級、三段行距，只影響閱讀內容
- 目錄（依標題跳轉）
- 記憶每篇文章的閱讀位置
- 可選取並複製文字

**外觀與語言**
- 淺色、深色、跟隨系統
- 繁體中文、简体中文、日本語、English，可跟隨系統或在設定中指定

**備份**
- 設定 → 備份 → 匯出書庫：產生 zip（manifest、資料庫、所有文件副本）
- 匯入備份：確認後整批取代目前書庫，文章、分類、標籤一起還原
- 備份檔含版本資訊，不相容的備份會被拒絕

**隱私**
- 不申請任何權限（沒有網路權限、沒有儲存權限）
- 文件庫與資料庫排除於系統備份與裝置移轉
- 原始檔案不會被修改、移動或刪除

## 安裝

```bash
adb install 4Sunflower-v0.1.0.apk
```

或在手機上直接開啟 APK（需允許「安裝未知來源應用程式」）。

首次啟動會自動匯入一篇內建的四語系技術棧文章作為示例。

## 驗證資訊

```
SHA-256  51b6c2af0efbeb10b14c3a65aa429d0cf496ebaeee0e05ef4a3608f1a1d073c6
簽章      APK Signature Scheme v3
憑證      CN=PR1TEA, OU=4Sunflower, O=PR1TEA, C=TW
憑證 SHA-256
          a0af242adc5e879445d7ae3fbb98539bb389fb5a3ec341ad0ba6b29aaf727063
```

之後的版本必須使用同一把簽章金鑰簽署，才能直接覆蓋安裝。

## 從原始碼建置

```bash
./gradlew :app:assembleRelease
```

未簽章的 APK 會產生在 `app/build/outputs/apk/release/app-release-unsigned.apk`，
再以 `apksigner` 加上自己的金鑰即可。

## 本版修正

- 設定、分類、標籤頁頂部多餘的空白（內外兩層 Scaffold 重複套用系統列內距）
- Activity 重建（切換語言、旋轉螢幕）後誤開 id = 0 的文件而顯示「無法開啟這份文件」

## 已知限制

- 不支援 Markdown 圖片語法（`![](...)`），圖片不會顯示
- 沒有網路功能：不支援線上文章、RSS 或網址匯入
- 未針對平板與折疊機的大螢幕做專門版面
- 分類與標籤尚不支援手動排序
- 匯入備份是整批取代，不是與現有書庫合併
- `0.1.0` 為第一個發行版，資料庫結構仍可能在後續版本調整

## 授權

本程式為自由軟體，依 **GNU General Public License 第 3 版**釋出，不提供任何擔保。
完整條文見儲存庫根目錄的 [`LICENSE`](../../LICENSE)。

```
Copyright (C) 2026 PR1TEA
```

第三方元件（AndroidX、Jetpack Compose、Material 3、Room、Kotlin）皆為 Apache License 2.0，
詳細聲明可在 App 的「設定 → 關於」中查看。
