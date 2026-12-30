# GuardPass

GuardPass 是一个本地优先的 Android 密码管理器，用于保存账号、密码、API Key、网址和备注。当前版本已从旧的多 Activity 页面重构为单 Activity + Navigation Compose，界面基于 [Miuix 0.7.2](https://compose-miuix-ui.github.io/miuix/zh_CN/) 重建（Vault Slate 冷钢卡匣设计，设计契约见根目录 `DESIGN.md`）。

## 功能

- 密码库：按最近修改时间浏览记录，支持收藏和分类筛选。
- 收藏：独立查看常用记录。
- 搜索：实时搜索标题、账号和网址。
- 记录编辑：普通密码与 API Key 使用统一 secret 字段，敏感内容默认遮罩。
- 分类：创建、编辑、删除分类，并显示分类数量；删除分类不会删除密码记录。
- 应用锁：支持生物识别或设备凭据。
- 备份：导出和恢复本地加密备份文件。
- WebDAV：上传和恢复与本地文件相同格式的加密备份。
- 导航与布局：Miuix `NavigationBar` 底部导航（密码库 / 收藏 / 分类 / 设置）；页面适配系统安全区和输入法。
- 主题：支持浅色、深色和跟随系统，基于 Miuix `MiuixTheme` 色彩与文字样式体系并本地持久化。

`LINEAR_OAUTH_PLAN.md` 中的 Linear OAuth 暂不实现。该文件只作为未来设计资料，不属于当前运行路径。

## 技术栈

| 领域 | 当前实现 |
| --- | --- |
| UI | Kotlin、Jetpack Compose、Miuix 0.7.2 |
| 导航 | 单 `MainActivity`、Navigation Compose |
| 状态 | ViewModel、StateFlow、LiveData |
| 数据 | Room 2.7.2 |
| 加密 | Android Keystore AES-GCM；备份使用 AES-GCM + PBKDF2 |
| 网络 | OkHttp 4.12.0，WebDAV |
| 序列化 | Gson 2.10.1 |
| 生物识别 | AndroidX Biometric |
| Android | `minSdk 24`，`targetSdk 36`，`compileSdk 36` |
| 构建 | AGP 9.3.1（内置 Kotlin 2.2.10）、Gradle 9.7.1、Compose 编译插件 Kotlin 2.2.10、Compose BOM 2025.11.00 |
| Java | Gradle 使用 JDK 21；Android 源码和 Kotlin JVM 目标为 Java 11 |

## 代码结构

```text
app/src/main/java/com/example/myandroid/
├── App.java
├── data/
│   ├── db/             # Room 数据库、DAO、实体
│   ├── model/          # 导入导出模型
│   └── repository/     # 数据访问、加密和备份边界
└── util/               # 加密、生物识别、WebDAV 工具

app/src/main/kotlin/com/example/myandroid/ui/
├── AppNavHost.kt       # 当前路由图
├── AppRoute.kt
├── component/          # 共享 UI 组件
├── vault/              # 密码库和收藏
├── search/             # 搜索
├── entry/              # 记录编辑
├── category/           # 分类管理
├── settings/           # 安全、WebDAV 和数据设置
└── theme/              # Miuix ColorScheme、TextStyles 与扩展语义色
```

旧版未注册的重复 Activity、V1 页面和 Glass 组件源码已在 Miuix 重建中清理（无引用纯 UI 壳）；独立的 `AddEditViewModel`、`SearchViewModel`、`MainViewModel` 业务类仍保留且可编译。Manifest 只注册 `MainActivity`。

## 数据兼容与安全

- 数据库文件名保持为 `password_manager.db`，应用 ID 保持为 `com.example.myandroid`。
- 密码、API Key 和 WebDAV 凭据使用 Android Keystore 保护的 AES-GCM 加密后保存。
- 导出文件使用用户输入的密码通过 PBKDF2 派生密钥，再使用 AES-GCM 加密。
- 新备份格式为 `ExportData.version = 2`，仍可导入没有分类数据的 version 1 备份。
- 恢复前会校验密码、JSON、版本、分类引用和重复 ID；清理与插入在同一个 Room 事务中执行，失败会回滚。
- 旧 API Key 数据会从历史的 username 存储形式迁移到加密 secret。
- 复制敏感内容后，应用会在剪贴板仍由自身持有时自动清理。

## 构建源与 CI

项目使用官方构建源（避免镜像站 404 或反爬拦截导致构建失败）：

- Google Maven：`google()`
- Maven Central：`mavenCentral()`
- Gradle Plugin Portal：`gradlePluginPortal()`
- Gradle Wrapper：`https://services.gradle.org/distributions/gradle-9.7.1-bin.zip`

配置位于 `settings.gradle` 和 `gradle/wrapper/gradle-wrapper.properties`。项目已接入 GitHub Actions CI（`.github/workflows/android-ci.yml`），在每次推送 `main` 或发起 PR 时自动执行 Debug 构建、JVM/Robolectric 单测、AndroidTest 编译与 Lint 检查。

## Windows 环境配置

建议使用 JDK 21 运行 Gradle：

1. 安装 Android SDK Platform 36 和 Build Tools 36.0.0。
2. 在 Android Studio 的 Gradle JDK 设置中选择本地 JDK 21 根目录，或选择 Android Studio 自带的 JDK。
3. 在项目根目录的 `local.properties` 中配置 SDK（该文件已被 `.gitignore` 排除，不会提交到 Git）：

```properties
sdk.dir=<你的 Android SDK 路径，例如 C:/Android/Sdk>
```

也可以在 PowerShell 中指定环境变量：

```powershell
$env:JAVA_HOME = '<你的 JDK 21 根目录>'
$env:ANDROID_HOME = '<你的 Android SDK 根目录>'
```

## 构建、测试和安装

在项目根目录执行：

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:compileDebugAndroidTestKotlin
```

Debug APK 输出在 `app/build/outputs/apk/debug/app-debug.apk`。连接 Android 设备并启用 USB 调试后，可以使用：

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

需要真实设备或可用模拟器时，再执行仪器测试：

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

## 开发说明

- `app/src/test` 保存 JVM 单元测试，`app/src/androidTest` 保存 Room 和 Compose 仪器测试。
- 构建缓存、SDK 配置、`local.properties`、`.android` 和 `.kotlin` 不属于源码提交内容。
- 当前不包含 Linear OAuth；如未来实现，应先更新设计文档、权限边界和数据安全方案。
