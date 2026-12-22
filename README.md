# 国产遥测卸载器

[![下载量](https://img.shields.io/github/downloads/ahdsx/mi-preinstall-cleaner/total)](https://github.com/ahdsx/mi-preinstall-cleaner/releases)

## 致谢与来源（请保留）

本项目基于开源项目 **[TelemetryCleaner](https://github.com/Eynnzerr/TelemetryCleaner)** 二次开发，衷心感谢原作者 **Eynnzerr** 及各位贡献者：是原项目验证过的 Shizuku 免 Root 扫描、卸载与恢复框架，让本项目不必从零手工拼包。同样感谢 [Shizuku](https://github.com/RikkaApps/Shizuku) 与 [Dhizuku](https://github.com/iamr0s/Dhizuku) 的作者与维护者。

- 原项目：Eynnzerr/TelemetryCleaner，MIT 许可证，Copyright © 2026 Eynnzerr（以仓库内 `LICENSE` 原文为准）。
- 本项目保留 MIT 许可证与原作者版权声明；新增部分为各国产厂商预装清单、中文详细说明与风险分级、厂商自动识别切换。
- 本项目与小米、运营商及原作者均无隶属或背书关系；问题请先在本仓库反馈，不要去打扰原作者。

## 项目初衷

买一台手机，不该还要自己清理偷偷上报的遥测。部分国产厂商与运营商在国行固件中预置无桌面入口、无法常规禁用或卸载的组件，后台采集设备标识、应用使用情况、位置等数据——我们反对的是这种**未经用户知情同意的预装遥测行为**，抵制国产不良厂商的这类做法，主张：预装可卸载、收集要明示、用户说了算。本工具把每个预装软件“干啥的、收集什么、卸了有什么影响”写清楚，由用户自己判断卸不卸。

> 运营商为终端入网、自注册、网络运维和故障排查，确有在相应场景收集必要数据的实际需求。本项目仅供学习与个人设备管理，用于了解 Android 系统包管理机制；请只在自己的设备上使用。

## 与原版 TelemetryCleaner 的区别

- **定位**：原版 各厂商运营商遥测组件清理；本项目 国产手机预装专项（v3.0 起自动识别厂商切换清单）
- **清单**：原版 运营商组件（跨厂商）；本项目 小米 75 项 + OPPO/一加/realme 62 + vivo/iQOO 64 + 华为 45 + 荣耀 17 + 三星国行 64 + 魅族 47 + 努比亚/红魔 48 + 联想 51，共 473 项
- **说明**：原版 组件与权限信息；本项目 每项中文详细说明 + 三级风险分级
- **包名**：原版 原版包名；本项目 `com.xiaomi.cleaner`，可与原版共存
- **框架**：原版 Shizuku / Dhizuku / Root、双空间、自动清理；本项目 继承原框架能力

## 功能

- **v3.3.1 上报清单为空兜底**：修复部分机型「上报系统应用清单」读到 0 个的问题——直接查询被系统拦截/过滤时，改走已授权的 Shizuku 通道枚举系统包；两条路都读不到时弹窗提示排查，不再打开一封空清单邮件。仍只在用户点上报并同意后收集、由用户在邮件应用里审阅发送，不新增权限。**已真机验证（上报数量正常）。**
- **v3.3 联想支持**：新增联想 ZUI 清单 51 项（放心卸 14 / 按需卸 22 / 别卸 15，UAD-ng 公开源核对，未真机验证，保守分级），厂商自动识别 lenovo/legion，可手动切换；保留 v3.2.1 商店提醒修复。
- **v3.2.1 关键应用提醒补漏**：应用商店补认华为/荣耀 `appmarket`、OPPO `.market`（此前卸应用商店不弹替代提醒）；全厂商 422 项逐项核对输入法/浏览器/桌面/拨号/短信/商店匹配，排除安全键盘、主题商店、商店小组件等误报。
- **v3.2 负一屏系统保护标记**：`com.miui.newhome` 加入系统保护名单，说明改为 Shizuku 卸不了、可禁用或开 Dhizuku 重试（澎湃 OS4 用户反馈实测 Failure [-1000]）。首页加「♥ 支持作者」自愿打赏页（支付宝/微信收款码，不打赏功能一样全）；反馈保留邮件，另加 QQ 群 1032964697 入口（可复制/跳转）。

- **v3.1 中文邮箱反馈与清单上报**：组件清单页反馈入口改中文邮件（yafei1860@gmail.com）；新增「上报系统应用清单」按钮，用户同意后通过自己的邮件应用把本机系统应用包名/名称与机型信息发给维护者（发送前可查看修改，不收集账号/手机号/位置），用于分析哪些预装可卸载、完善后续清单。

- **v3.1 关键应用提醒**：卸载/停用输入法、浏览器、桌面、拨号/联系人、短信、应用商店前弹窗提醒先装好替代应用并设为默认，确认后再继续，防止没键盘、回不了桌面、打不了电话。

- **v3.0 厂商自动识别**：按 `Build.MANUFACTURER/BRAND` 自动识别小米/OPPO/vivo/华为/荣耀/三星/魅族/努比亚并切换对应清单，顶部显示识别机型，可手动切换。小米以外清单来自公开 debloat 资料调研（2026-12-20），**未真机验证**，保守分级、争议项进别卸锁定；先卸一项「放心卸」试，异常立即恢复。

- 扫描主空间（用户 0）与手机分身 XSpace（用户 999）中清单内组件的安装状态。
- 每项卡片显示：名称、包名、风险等级、详细说明（干啥的 / 收集什么 / 卸了影响）。
- 通过 Shizuku 以 shell 身份卸载**当前用户空间**的组件：原包保留在系统分区，可随时在 App 内恢复；关机重启不会自动恢复，系统更新或恢复出厂后可能回来。
- 🔴「别卸」15 项在 App 内锁定：无卸载按钮、不可勾选，仓库层同时拦截破坏性操作（恢复功能保留）。

## 使用方法（Shizuku）

1. 安装 [Shizuku](https://github.com/RikkaApps/Shizuku/releases/latest)，按其指南用无线调试（Android 11+）或 ADB 启动服务；重启手机后需重新启动 Shizuku 服务。
2. 安装本 App（Release 附件 APK），打开后在弹窗中授权 Shizuku。
3. 先看每项说明再决定。建议**逐个卸载**，先拿一项🟢「可放心卸」试；卸完等约 1 分钟再重启（系统落盘），重启后测试通话、短信、移动流量。
4. 有异常就在 App 内点「恢复」；原包还在系统分区，恢复不依赖网络。
5. 可选：开启自动清理，系统更新把组件装回来后定期再清；受保护组件可配合 Dhizuku 增强（见原项目说明）。

## 风险提示（必读）

- 卸载只作用于当前用户空间且可恢复，但**不是零风险**：个别机型曾有运营商组件卸载后流量变卡、电信卡不识别的个案，恢复后正常。逐个卸、重启验证，别一键全清。
- 🟡「按需卸」有前置条件：输入法卸前必须先装好其他输入法并设为默认，否则没键盘；浏览器同理先设默认；用小米云、钱包闪付、车载互联等功能就别卸对应项。
- 🔴「别卸」项卸了可能卡米（开不了机）、黑屏、无法装 APK、推送异常——App 已锁定，请不要用其他工具强卸。
- 本 APK 为 debug 签名（自制工具，非官方发布签名）；与旧手工版 v1.1 同包名但签名不同，装 v2.0 前须先卸载 v1.1。
- 清单包名核对自公开小米精简清单（HyperOS 通用 ADB 精简清单 gist、fyonecon/clean_hyperos）与 TelemetryCleaner 包清单，来源冲突项按保守原则标「别卸」；不同机型/系统版本预装可能不同，未检测到即不存在。操作后果自负。

## 清单总览（75 项）

- 🟢 可放心卸 31 项：遥测、广告、运营商组件等。
- 🟡 按需卸 29 项：浏览器、小爱、云服务、输入法等，用不用由你。
- 🔴 别卸 15 项：手机管家核心、权限核心、桌面、设置等，App 内锁定。

每项详细说明见下方列表（与 App 内说明一致）。

### 🟢 可放心卸（31 项）

- **小米广告分析** `com.miui.analytics` — 小米核心数据分析上报，收集设备与使用行为发回小米。卸了无影响。
- **系统广告服务** `com.miui.systemAdSolution` — 小米系统广告核心通道，推送横幅/开屏广告并分析行为定向投放。卸了广告变少。
- **OneTrack 埋点** `com.xiaomi.security.onetrack` — 全系统行为埋点通道，你在系统里点了什么经它上报。卸了无影响。
- **MIUI Daemon** `com.miui.daemon` — 后台守护进程，定期收集设备使用情况静默上传。卸了无影响。
- **快应用框架** `com.miui.hybrid` — 快应用运行框架，弹窗推广和流氓轻应用唤醒重灾区。卸了快应用打不开，普通 App 不受影响。
- **快应用配件** `com.miui.hybrid.accessory` — 快应用框架的配件组件。随快应用一起卸。
- **小米画报** `com.mfashiongallery.emag` — 锁屏轮播壁纸+新闻资讯+轮播广告。**系统保护：MIUI 拦截 Shizuku 卸载（实测 Failure [-1000]），可尝试禁用，或开启 Dhizuku 增强后重试。**
- **负一屏短视频插件** `com.miui.newhome` — 负一屏里的短视频流和激励广告推送。**系统保护：新澎湃拦截 Shizuku 卸载（用户实测 Failure [-1000]），可尝试禁用，或开启 Dhizuku 增强后重试。**
- **全局搜索** `com.android.quicksearchbox` — 桌面下拉搜索，带商业热词和应用推荐。卸了下拉搜索没了，桌面图标搜索不受影响。
- **小米快游戏** `com.xiaomi.minigame` — 轻游戏微端框架，开屏小游戏弹窗来源。卸了无影响。
- **游戏中心** `com.xiaomi.gamecenter` — 小米游戏商店，推广通知多。不玩小米渠道游戏可卸。
- **游戏中心服务** `com.xiaomi.gamecenter.sdk.service` — 游戏中心后台唤醒与推广推送服务。随游戏中心一起卸。
- **UGD 增长统计** `com.xiaomi.ugd` — 用户留存/活跃/行为统计埋点。卸了无影响。
- **AI 推荐引擎** `com.xiaomi.aireco` — 本地计算用户偏好，为广告和信息流推荐供数据。卸了推荐变少。
- **MiSight 诊断** `com.miui.misightservice` — 自动捕获系统异常/崩溃日志静默回传小米。卸了无影响。
- **UI 上报器** `com.miui.uireporter` — 界面崩溃与交互事件捕获上报。卸了无影响。
- **CatchLog 抓日志** `com.bsp.catchlog` — 系统底层常驻抓 Log 服务。卸了无影响。
- **用户反馈** `com.miui.bugreport` — 错误日志打包上报工具。卸了不能给小米提 bug 反馈，其它无影响。
- **设备诊断** `com.android.devicediagnostics` — 后台诊断信息收集服务。卸了无影响。
- **联通 SystemHelper** `com.mobiletools.systemhelper` — 联通预装：上报双卡 IMEI/IMSI/ICCID、基站位置、装了哪些 App 及使用时长流量。卸了不影响通话上网（个案见风险提示）。
- **电信 AutoRegistration** `com.xiaomi.registration` — 电信自动入网注册：上传 IMEI、MAC、Wi-Fi 热点标识、本机 IP。卸了不影响通话上网（个案见风险提示）。
- **移动 RegService** `com.miui.dmregservice` — 移动设备管理与注册后台服务。卸了不影响通话上网（个案见风险提示）。
- **内容抓取服务** `com.miui.contentcatcher` — 全局文字/图像识别分析（传送门）。不用传送门可卸。
- **传送门扩展** `com.miui.contentextension` — 配合屏幕文字拖拽分析的扩展服务。随内容抓取一起卸。
- **音频监控** `com.miui.audiomonitor` — 后台音频状态监听服务。卸了无影响。
- **绿色守护/防沉迷** `com.miui.greenguard` — 儿童模式、防沉迷与应用危险拦截风控。成年人可卸。
- **小米信息服务** `com.xiaomi.mis` — 系统推广与消息拉取组件。卸了推广消息变少。
- **谷歌广告服务 API** `com.android.adservices.api` — 安卓原生广告隐私沙盒 API。国行基本用不上，卸了无影响。
- **服务与反馈** `com.miui.miservice` — 服务反馈，后台向小米发送反馈与数据。卸了无影响。
- **第三方应用分析** `com.miui.thirdappassistant` — 分析第三方应用（主要 32 位应用兼容）。卸了无影响。
- **WMService** `com.miui.wmsvc` — 开机自启，带联网和定位，为快应用供数据。卸了无影响。

### 🟡 按需卸（29 项）

- **小米浏览器** `com.android.browser` — 小米浏览器，首屏资讯短视频和广告多。卸前先装好别的浏览器并设默认。
- **小米音乐** `com.android.music` — 小米音乐，开屏广告和在线推荐。不用可卸。
- **多看阅读** `com.duokan.reader` — 图书商城，开屏广告弹窗。不看书可卸。
- **酷我音乐小米版** `cn.kuwo.player` — 预装定制音乐客户端带广告。不用可卸。
- **WPS Office 小米版** `cn.wps.moffice_eng.xiaomi.lite` — 带启动广告的办公套件。不用或已装正式版可卸。
- **米币支付** `com.xiaomi.payment` — 小米游戏充值与米币体系。不玩小米代理游戏、不买付费主题可卸。
- **小米钱包** `com.mipay.wallet` — 钱包+借贷办卡推广。用门禁/公交/闪付就别卸，不用可卸。
- **小爱同学** `com.miui.voiceassist` — 语音助手主程序。不用小爱可卸，连同下面几项一起。
- **小爱后台服务** `com.xiaomi.aiasst.service` — 小爱常驻唤醒后台服务。不用小爱可卸。
- **小爱核心服务** `com.xiaomi.aiservice` — 小爱核心 AI 业务逻辑。不用小爱可卸。
- **小爱语音识别** `com.xiaomi.mibrain.speech` — 语音转文字识别引擎。不用小爱可卸。
- **小爱推理引擎** `com.xiaomi.xaee` — 端侧 AI 计算模型。不用小爱可卸。
- **小爱视觉** `com.xiaomi.aiasst.vision` — 屏幕文字识别与扫一扫辅助。不用可卸。
- **搜狗输入法小米版** `com.sohu.inputmethod.sogou.xiaomi` — 定制输入法，联网词库上传。卸前必须先装好别的输入法并设默认，否则没键盘！
- **百度输入法小米版** `com.baidu.input_mi` — 定制输入法。卸前必须先装好别的输入法并设默认，否则没键盘！
- **小米黄页** `com.miui.yellowpage` — 来电号码识别+生活服务推广。卸了来电识别没了。
- **万能遥控** `com.duokan.phone.remotecontroller` — 红外遥控器，带广告。不用手机遥控家电可卸。
- **悬浮球** `com.miui.touchassistant` — 屏幕边缘快捷小圆点。不用可卸。
- **全球上网** `com.miui.vsimcore` — 出国虚拟漫游 SIM 服务。不出境可卸。
- **CarWith 车载互联** `com.miui.carlink` — 小米车载投屏互联。不用车机互联可卸。
- **小米妙享桌面** `com.xiaomi.mirror` — 平板/电脑跨屏协同与镜像。无小米生态设备可卸。
- **HyperComm 协同** `com.xiaomi.hypercomm` — 跨设备协同通信组件。不用协同可卸。
- **自动化任务** `com.xiaomi.macro` — 智能生活自动化场景/游戏自动连招。不用可卸。
- **小米云服务** `com.miui.cloudservice` — 小米云相册/云备份。不用小米云可卸，用就别卸。
- **小米云同步** `com.miui.micloudsync` — 备忘录等云同步。不用小米云可卸。
- **小米云备份** `com.miui.cloudbackup` — 整机云备份。不用小米云可卸。
- **小米云 SDK** `com.xiaomi.micloud.sdk` — 云服务支撑组件。随云服务一起卸。
- **智能助理（负一屏）** `com.miui.personalassistant` — 负一屏主程序，聚合新闻流和广告卡片。卸了负一屏没了。
- **Joyose 调度** `com.xiaomi.joyose` — 温控降频/锁帧调度，也带遥测。卸了游戏帧率可能更稳但发热增加，谨慎。

### 🔴 别卸（App 内已锁定，无卸载按钮）（15 项）

- **手机管家核心** `com.miui.securitycenter` — 权限、电池、应用启动都靠它。卸了直接卡米（开不了机）！
- **权限核心** `com.lbe.security.miui` — 权限底层核心。卸了桌面、权限弹窗、设置崩溃！
- **安全组件** `com.miui.guardprovider` — 与手机管家深度耦合。卸了管家疯狂报错屡次停止！
- **管家附加组件** `com.miui.securityadd` — 应用安装扫描与管家拦截扩展。卸了管家异常崩溃！
- **垃圾清理引擎** `com.miui.cleanmaster` — 清理引擎与手机管家绑定。卸了管家清理模块损坏！
- **应用包安装程序** `com.miui.packageinstaller` — 装 APK 靠它。卸了点本地 APK 完全无法安装！
- **电量与性能** `com.miui.powerkeeper` — 刷新率/温控/快充调度。卸了高刷锁 60Hz、快充失常！
- **小米服务框架** `com.xiaomi.xmsf` — 小米推送底层。卸了大量 App 推送异常报错！
- **查找设备** `com.xiaomi.finddevice` — 防盗锁机绑定。登录小米账号时卸易触发风控锁机！
- **系统桌面** `com.miui.home` — 系统桌面。卸了手势失效、黑屏！
- **系统设置** `com.android.settings` — 系统设置骨架。不可动！
- **网络位置** `com.xiaomi.metoknlp` — 基站/Wi-Fi 定位辅助。卸了切换明暗主题可能卡米！
- **融合位置** `com.xiaomi.location.fused` — 小米融合定位。卸了切换明暗主题可能卡米！
- **小米壁纸** `com.miui.miwallpaper` — 壁纸服务。卸了屏幕黑屏什么都看不到！
- **HTML 查看器** `com.android.htmlviewer` — 卸了重启卡米。可以停用，不要卸载！

## 下载与版本

- v2.1：包名 `com.xiaomi.cleaner`，versionName 2.1 / versionCode 21，minSdk 28，targetSdk 37，APK 6,639,163 字节，debug 签名（与 v2.0 同签名，可直接覆盖升级），SHA-256 `987cc111d026511afec2c5227c7c86bf4b770012c82d5550c690722ef558aa6d`。设置页项目主页与检查更新已指向本仓库。
- v2.0：包名 `com.xiaomi.cleaner`，versionName 2.0 / versionCode 20，minSdk 28，targetSdk 37，APK 6,738,037 字节，debug 签名，SHA-256 `70422ebf543b83001365c47ec8fc3891ed94860cf8d706f7e9c1bcf74a4840cb`。
- 对比原版 TelemetryCleaner v1.7（6,668,182 字节）：略大 69,855 字节，为新增 75 项清单与中文说明的正常增量。
- 真机验证状态：构建与签名已验证；请先卸一项🟢试，确认后再批量。欢迎在 Issues 反馈机型、系统版本与实测结果。

## 许可证

MIT。原项目 Copyright © 2026 Eynnzerr；本项目新增内容同以 MIT 发布。详见 `LICENSE`。

## 仓库说明

本仓库经连接器以文本快照发布：运营商 Logo PNG 已替换为矢量占位图、旧密度启动图标与截图未包含、gradle-wrapper.jar 未包含（请使用本地 Gradle 构建，或从原项目补齐 wrapper）。APK 下载见 Release 说明草稿中的校验信息。
