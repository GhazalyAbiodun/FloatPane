# Float Pane

Float Pane 是一个基于 Shizuku 的 Android 小窗/自由窗口工具，可将支持的应用以悬浮小窗方式打开。

## 功能

- 侧边栏 / 磁贴 / 常驻服务启动
- 将选定应用以小窗模式打开
- 通知触发小窗打开
- 仅基于 Shizuku 控制 — 无 root、Xposed、Sui
- 完全离线：无跟踪器、无统计、无崩溃上报、无诊断日志，且不申请网络权限

## 构建

```bash
export JAVA_HOME=/path/to/jdk-17
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug
```

输出：

- `app/build/outputs/apk/debug/app-debug.apk`

## 预编译 APK

仓库中包含一个 debug 签名的构建：

- `apk/FloatPane-debug.apk`

同时也发布了 GitHub Release，可直接下载：

- Release 页面：https://github.com/GhazalyAbiodun/FloatPane/releases/tag/v1.0.0
- 直接下载 APK：https://github.com/GhazalyAbiodun/FloatPane/releases/download/v1.0.0/FloatPane-1.0.0-debug.apk

## 说明

- 包名：`io.github.ghazalyabiodun.floatpane`
- 版本：1.0.0
- 需要 Android 8.1+（minSdk 27）
- 需要 Shizuku 权限
- 不申请 `INTERNET` 权限，也不包含可联网的图片加载库
- 部分带 FLAG_SECURE 的应用在无特权系统集成时可能无法正常显示

## 致谢

部分代码基于 sunshine0523 的原始项目（GPL-3.0）。

## 许可证

GPL-3.0 — 见 [LICENSE](LICENSE)。
