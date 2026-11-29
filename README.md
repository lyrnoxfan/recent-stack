# recent-stack

LSPosed 模块：在 **realme / OPPO（realmeUI / ColorOS）** 上，当你把默认桌面换成第三方启动器（如 Niagara Launcher / `bitpit.launcher`）时，系统会改用精简的 `FallbackRecentsView` 渲染最近任务，导致「堆叠式最近任务」失效、只剩平铺。本模块让最近任务在第三方桌面下也能用**堆叠**布局。

## 原理
- 目标进程：`com.android.launcher`（realmeUI 系统桌面 / OplusLauncher，即使默认桌面是第三方，它仍负责绘制最近任务）
- Hook：`com.oplus.quickstep.common.settingsvalue.a.d()Z`（即 `isStackLayout`）恒返回 `true`
- 效果：`zo7` / `FallbackRecentsView` 构造时选择堆叠预设 `ActivePreset.q` + `StackLayoutEffectBranch`，最近任务显示为堆叠

## 环境要求
- 已 Root（KernelSU / APatch），安装 **Zygisk Next + LSPosed**
- 实测：realme RMX8899 / realmeUI 17（Android 17），第三方桌面 Niagara Launcher（`bitpit.launcher`）

## 安装
1. 安装 `releases/recent-stack.apk`（或用 `build.sh` 自行构建）
2. 打开 LSPosed → 模块 → 启用 **RecentStack**
3. 模块作用域勾选「系统桌面 / `com.android.launcher`」
4. 重启手机

## 构建
```bash
bash build.sh
# 可用环境变量覆盖：ANDROID_JAR / BUILD_TOOLS / KEYSTORE / KS_PASS / KS_ALIAS
```
需要 JDK 与 Android SDK（`android.jar` + `build-tools` 中的 `dx`、`aapt`、`zipalign`、`apksigner`、`keytool`）。

## 目录结构
- `src/` Hook 源码
- `stub/` 编译期 Xposed API 桩（仅用于编译，不打包）
- `assets/xposed_init` 模块入口声明
- `build.sh` 构建脚本

## 许可
MIT
