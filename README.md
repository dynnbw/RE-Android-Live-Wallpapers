# AndroidLiveWallpapers

一个基于 Java 和传统 XML 布局的实时动态壁纸示例项目。

核心信息
- 包名: `com.android.wallpaper`
- 最低 SDK: 19（Android 4.4）
- 语言: Java
- UI: 传统 XML 布局

快速开始

1. 在 Android Studio 中打开此目录 `AndroidLiveWallpapers`。
2. 同步 Gradle 并运行应用到设备或模拟器。

使用命令行（Windows）构建 Debug APK：

```powershell
cd AndroidLiveWallpapers
gradlew.bat assembleDebug
```

或者在类 Unix 环境：

```bash
cd AndroidLiveWallpapers
./gradlew assembleDebug
```

注意
- 如果尚未安装 Android SDK / Android Studio，请先安装并配置 `ANDROID_HOME`/`ANDROID_SDK_ROOT`。
- 该项目包含一个简单的 `WallpaperService` 实现，用于展示移动图形样例；在真实产品中请替换占位资源并实现配置界面。

许可
本项目默认附带 `LICENSE` 文件（MIT）。

下一步
- 我可以为你运行一次构建以验证项目（需要本地 Gradle wrapper 与 SDK），或者继续添加更完整的示例资源与设置界面。
