# Takesora SuperIsland（Android）

这是一个可落地的 Android 应用原型：
- 通过 **无障碍服务** 获取当前 Activity / 页面文本。
- 自动识别 **奶茶自取取餐码、团购核销券码、快递取件码**。
- 将结果通过高优先级持续通知发布，兼容：
  - 小米 HyperOS 的「超级岛」通知呈现路径（无公开独立 SDK，依赖系统对通知的聚合展示）。
  - Android 侧的实况通知/持续通知路径。
- 提供「自动策略」与「手动切换策略」。
- 预留 SiliconFlow API 接口，后续可做 OCR+语义增强识别。

> 说明：小米超级岛目前没有面向第三方公开且稳定的独立专用 SDK。实际接入通常是通过系统通知能力、前台服务通知和设备特性适配来完成。本项目采用“标准通知 + 模式策略”实现可用方案。

---

## 1. 架构说明

- `CaptureAccessibilityService`
  - 监听窗口变化与内容变化，递归抓取可见控件文本。
  - 使用规则引擎提取候选码。
- `CodeExtractor`
  - 正则匹配取餐码/核销码/快递码。
- `NotificationPublisher`
  - 统一输出到高优先级通知通道。
  - `AUTO` / `XIAOMI_SUPER_ISLAND` / `ANDROID_LIVE_NOTIFICATION` 三种策略。
- `SiliconFlowApi`
  - 预留远程视觉识别能力（图片 + 提示词）。

---

## 2. 与官方文档对齐建议（请上线前复核最新文档）

下面是你实现此类能力时建议重点对照的官方文档方向：

1. **Google Android 文档**
   - AccessibilityService 生命周期、事件类型、隐私与最小权限原则。
   - Foreground Service 与通知权限（Android 13+）。
   - Notification Channel、高优先级通知、持续通知设计规范。
   - MediaProjection（如需屏幕共享 OCR）权限申请与用户告知。

2. **Xiaomi HyperOS 文档/开发者社区说明**
   - 超级岛对通知展示的兼容规则（通知类型、优先级、样式）。
   - 后台限制、自动启动、电量策略、通知折叠行为。
   - 手势/快捷唤醒能力与无障碍相关合规要求。

> 由于厂商策略会动态变化，请每个版本发布前用目标机型做实机回归。

---

## 3. 你要求的功能映射

已实现：
1. 通过无障碍服务唤醒并读取界面文本。
2. 自动识别常见业务码：奶茶、团购券、快递码。
3. 自动选择策略并允许手动切换。
4. 允许使用无障碍/通知等权限，无需 root / adb。
5. 预留 SiliconFlow API 接口。

建议下一阶段增强（设计已给出，可继续迭代）：
1. **MediaProjection OCR 通道**：页面无可访问文本时截图 OCR 兜底。
2. **跨应用模板库**：按美团、饿了么、抖音团购、丰巢等做专属解析器。
3. **去重与时效管理**：同一券码短时间不重复弹出；过期自动收起。
4. **卡片交互**：一键复制、打开原 App、语音播报。
5. **SiliconFlow 增强模式**：本地规则失败时请求云端视觉模型。
6. **隐私隔离**：仅在白名单应用工作，敏感文本脱敏存储。
7. **多语言识别**：中英混合券码语义提取。

---

## 4. Windows 上编译 APK（超详细）

### 4.1 环境准备

1. 安装 **JDK 17**（推荐 Temurin 17）。
2. 安装 **Android Studio（最新稳定版）**。
3. 首次启动 Android Studio，安装：
   - Android SDK Platform 35
   - Build-Tools（最新）
   - Android SDK Command-line Tools
4. 配置环境变量（可选，但推荐）
   - `JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17...`
   - `ANDROID_HOME=C:\Users\你的用户名\AppData\Local\Android\Sdk`
   - `Path` 增加 `%ANDROID_HOME%\platform-tools` 与 `%ANDROID_HOME%\cmdline-tools\latest\bin`

### 4.2 导入项目

1. 打开 Android Studio。
2. 选择 `Open`，定位到本目录 `android-superisland`。
3. 等待 Gradle Sync 完成。

### 4.3 调试打包（Debug APK）

在 Android Studio Terminal 或 PowerShell 执行：

```powershell
cd android-superisland
.\gradlew.bat assembleDebug
```

产物路径：

```text
app\build\outputs\apk\debug\app-debug.apk
```

### 4.4 发布打包（Release APK）

1. 先生成签名文件（若没有）：

```powershell
keytool -genkeypair -v -keystore takesora-release.jks -alias takesora -keyalg RSA -keysize 2048 -validity 10000
```

2. 在 Android Studio -> `Build` -> `Generate Signed Bundle / APK`。
3. 选择 `APK`，填写 keystore、alias、密码。
4. 构建后输出：

```text
app\release\app-release.apk
```

### 4.5 安装与权限开启（无 root / adb）

1. 把 APK 发到手机安装。
2. 打开 App：
   - 点“打开无障碍设置”，启用本应用服务。
   - 允许通知权限。
3. 点击“启动识别服务”。
4. 切换到外卖/团购/快递应用界面，出现券码时会自动通知展示。

---

## 5. 合规与隐私建议

- 首次引导弹窗明确说明：
  - 采集范围（仅用于识别券码）。
  - 数据去向（默认本地，不上传）。
  - 可随时关闭权限。
- 仅在白名单 App 包名中启用识别，减少误采集。
- 对日志脱敏，避免落地完整订单隐私信息。

---

## 6. 后续接入 SiliconFlow 的推荐流程

1. 在设置页配置 API Key（加密存储）。
2. 本地规则识别失败时，触发云端识别。
3. 上传前做图像裁剪 + 隐私遮罩（手机号、姓名）。
4. 对云端返回结果再做本地规则校验，避免幻觉。

