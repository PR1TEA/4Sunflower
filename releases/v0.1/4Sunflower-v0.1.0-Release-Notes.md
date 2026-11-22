# 4Sunflower v0.1.0

**首个发行版本 / First Release**

4Sunflower 是一款轻量、离线的 Markdown
阅读器，支持文章导入、分类、标签、阅读进度记忆及本地备份。

## 基本信息

  项目           信息
  -------------- ----------------------------
  发布日期       2026-11-22
  APK            `4Sunflower-v0.1.0.apk`
  文件大小       3.5 MB
  版本           `0.1.0` (versionCode 1)
  Package ID     `dev.pr1tea.foursunflower`
  最低系统版本   Android 12 (API 31)
  Target SDK     37
  License        GNU GPL v3.0

## 主要功能

-   **文件导入：** 支持 `.md`、`.markdown` 和
    `.mdx`，可通过文件选择器或其他应用导入。
-   **本地书库：** 支持搜索、筛选、排序及重复文件识别。
-   **分类与标签：** 自定义分类、颜色及多标签管理。
-   **Markdown 阅读：** 使用原生 Jetpack Compose 渲染，不依赖 WebView。
-   **阅读体验：**
    支持目录导航、阅读位置记忆、文字选择与复制，以及字号和行距调整。
-   **主题与语言：**
    浅色、深色和跟随系统；支持简体中文、繁体中文、日语和英语。
-   **本地备份：** 支持将书库、数据库、分类、标签和文件导出为
    ZIP，并从备份恢复。

## 隐私

-   不申请网络或存储权限。
-   所有导入文件均保存在应用私有目录。
-   原始文件不会被修改、移动或删除。
-   文件库和数据库排除在 Android 系统备份及设备迁移之外。

## 安装

使用 ADB：

``` bash
adb install 4Sunflower-v0.1.0.apk
```

也可以在 Android 设备上直接打开 APK 安装（需要允许安装未知来源应用）。

首次启动时，应用会自动导入一篇多语言技术栈示例文章。

## 校验信息

**APK SHA-256**

``` text
51b6c2af0efbeb10b14c3a65aa429d0cf496ebaeee0e05ef4a3608f1a1d073c6
```

**签名信息**

``` text
Signature Scheme: APK Signature Scheme v3

Certificate:
CN=PR1TEA, OU=4Sunflower, O=PR1TEA, C=TW

Certificate SHA-256:
a0af242adc5e879445d7ae3fbb98539bb389fb5a3ec341ad0ba6b29aaf727063
```

后续版本将使用同一签名密钥签署，以支持直接覆盖安装。

## 已知限制

-   暂不支持 Markdown 图片显示。
-   不支持在线文章、RSS 或网址导入。
-   尚未针对平板和折叠屏设备进行专门适配。
-   分类和标签暂不支持手动排序。
-   备份恢复采用整库替换，不支持合并。
-   当前为首个发行版本，后续版本可能调整数据库结构。

## 许可证

本项目基于 **GNU General Public License v3.0** 发布，不提供任何担保。

完整许可证见仓库根目录的 `LICENSE` 文件。

Copyright (C) 2026 PR1TEA

第三方组件包括 AndroidX、Jetpack Compose、Material 3、Room 和
Kotlin，相关许可证及声明可在应用的「设置 → 关于」中查看。

------------------------------------------------------------------------

# 4Sunflower v0.1.0

**First Release**

4Sunflower is a lightweight, offline Markdown reader with document
importing, library management, categories, tags, reading progress
tracking, and local backups.

## Release Information

  Item                      Details
  ------------------------- ----------------------------
  Release Date              2026-11-22
  APK                       `4Sunflower-v0.1.0.apk`
  Size                      3.5 MB
  Version                   `0.1.0` (versionCode 1)
  Package ID                `dev.pr1tea.foursunflower`
  Minimum Android Version   Android 12 (API 31)
  Target SDK                37
  License                   GNU GPL v3.0

## Features

-   **Document Import:** Import `.md`, `.markdown`, and `.mdx` files
    through the built-in file picker or other applications.
-   **Local Library:** Search, filter, sort, and detect duplicate
    documents.
-   **Categories & Tags:** Create and manage custom categories, colors,
    and multiple tags.
-   **Markdown Rendering:** Native Jetpack Compose rendering without
    WebView.
-   **Reading Experience:** Table of contents, reading position memory,
    text selection and copying, adjustable font sizes and line spacing.
-   **Themes & Languages:** Light mode, dark mode, and system default.
    Supports Simplified Chinese, Traditional Chinese, Japanese, and
    English.
-   **Local Backups:** Export the library, database, categories, tags,
    and documents into a ZIP archive, and restore from backups.

## Privacy

-   No network or storage permissions requested.
-   Imported documents are stored in the app's private storage.
-   Original files are never modified, moved, or deleted.
-   The library and database are excluded from Android system backups
    and device transfers.

## Installation

Using ADB:

``` bash
adb install 4Sunflower-v0.1.0.apk
```

Alternatively, open the APK directly on your Android device.
Installation from unknown sources must be allowed.

On first launch, the app automatically imports a multilingual technical
stack sample document.

## Verification

**APK SHA-256**

``` text
51b6c2af0efbeb10b14c3a65aa429d0cf496ebaeee0e05ef4a3608f1a1d073c6
```

**Signature Information**

``` text
Signature Scheme: APK Signature Scheme v3

Certificate:
CN=PR1TEA, OU=4Sunflower, O=PR1TEA, C=TW

Certificate SHA-256:
a0af242adc5e879445d7ae3fbb98539bb389fb5a3ec341ad0ba6b29aaf727063
```

Future releases will use the same signing key to support in-place
updates.

## Known Limitations

-   Markdown images are not supported yet.
-   Online articles, RSS, and URL importing are not supported.
-   No dedicated layouts for tablets or foldable devices yet.
-   Manual sorting of categories and tags is not available.
-   Backup restoration replaces the entire library; merging is not
    supported.
-   As the first release, database structures may change in future
    versions.

## License

This project is free software released under the **GNU General Public
License v3.0**, without any warranty.

See the `LICENSE` file in the repository root for the full license text.

Copyright (C) 2026 PR1TEA

Third-party components include AndroidX, Jetpack Compose, Material 3,
Room, and Kotlin. Their license information is available in the app
under **Settings → About**.
