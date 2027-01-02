<div align="center">
  <img src="assets/app-icon.png" alt="ZEE5Dash Icon" width="112" />
  <h1>ZEE5Dash</h1>
  <p><strong>面向极核 AE5i 6.2 寸全彩 TFT（原生并行 1024×480 / 1024×600）的开源改装车投屏座舱</strong></p>
  <p>7 档全实车映射 · 4 套精选内置 + 40 套云端双分辨率 OTA 主题 · 实时蓝牙歌词 · 车机优先无感连断 · 速牛 / 蚂蚁 BMS 双蓝牙直读 · App & 主题全链路应用内优雅更新</p>

  <p>
    <a href="https://github.com/Waynedotapk/ZEE5Dash/releases/latest">
      <img src="https://img.shields.io/badge/Download-APK%20v1.8.18--zee5-2563eb?style=for-the-badge&logo=android&logoColor=white" alt="Download Latest APK" />
    </a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B-3ddc84?style=flat-square" alt="Android 8.0+" />
    <img src="https://img.shields.io/badge/Display-1024%C3%97480%20%2F%20600%20%C2%B7%2060%20FPS-0ea5e9?style=flat-square" alt="1024x480 / 1024x600 60FPS" />
    <img src="https://img.shields.io/badge/Themes-4%20Bundled%20%2B%2040%20Cloud%20OTA%20(.nd)-8b5cf6?style=flat-square" alt="4 Bundled + 40 Cloud OTA FluxVM Themes" />
    <img src="https://img.shields.io/badge/Engineered%20by-Google%20Gemini%20(~4%E4%BA%BF%20Tokens)-f59e0b?style=flat-square" alt="Built by Gemini · ~400M Tokens" />
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/License-GPL--3.0--only-22c55e?style=flat-square" alt="License: GPL-3.0-only" />
    </a>
  </p>

  <p>
    <a href="https://github.com/Waynedotapk/ZEE5Dash/releases/latest"><strong>下载最新 APK</strong></a>
    ·
    <a href="https://github.com/Waynedotapk/ZEE5Dash-Themes"><strong>独立主题仓 (40 套双分辨率)</strong></a>
    ·
    <a href="#项目来源与致谢">来源与致谢</a>
    ·
    <a href="#核心特性">核心特性</a>
    ·
    <a href="#内置主题与独立云端主题库">内置与云端主题</a>
    ·
    <a href="#仪表主题支持什么">主题支持能力</a>
    ·
    <a href="docs/ZEE5DASH_THEME_GUIDE.md"><strong>主题开发指南（怎么写）</strong></a>
    ·
    <a href="#本地编译与安装">源码编译</a>
  </p>
</div>

> [!IMPORTANT]
> **非官方衍生修改声明（GPL-3.0 §5(a) & §7(c)）**
> - **ZEE5Dash**（包名 `com.zeehodash.app`，修改日期 `2026-12-24 ~ 2027-01-02`）是基于 [@Fancy (`zyfzsi`)](https://github.com/zyfzsi) 的开源项目 **[NinebotDash](https://github.com/zyfzsi/NinebotDash)** 进行深度定制修改的非官方衍生版本，与 NinebotDash 原作者、极核（ZEEHO / 春风动力）或任何控制器/BMS 厂商无隶属或背书关系。
> - 在极核 AE5i 车机投屏协议、P2P/EasyConn 发现与连接链路设计上，本项目**充分参考了开源项目 [几何面板 (`lswlc33/zeeho-dashboard-next`)](https://github.com/lswlc33/zeeho-dashboard-next)**。
> - 本项目的架构定制、协议对齐、4 套核心原创主题、8 套赛事涂装与高转转子主题落地、蓝牙歌词引擎、双层续航模型、骑行战报打分与单测由 **Google Gemini（累计耗费近 4 亿 Tokens）** 完成；24 套机械/复古/图形系主题与赛事涂装创意原型由 **DeepSeek** 设计创作，随后适配编入 FluxVM 引擎。

---

## 项目来源与致谢

| 来源项目 / 引擎 | 贡献与参考内容 |
| :--- | :--- |
| **[NinebotDash](https://github.com/zyfzsi/NinebotDash)** (`@Fancy / zyfzsi`) | 本项目直接基于 NinebotDash（`GPL-3.0-only`）修改，完整继承其 **FluxCluster / FluxVM** 跨端矢量渲染沙盒、Android 硬件 H.264 编码推流框架、多品牌外接控制器与蓝牙智能 BMS 双通道 BLE 遥测架构。 |
| **[几何面板 (`zeeho-dashboard-next`)](https://github.com/lswlc33/zeeho-dashboard-next)** (`@lswlc33`) | 充分参考其极核 AE5i MotoPlay / EasyConn PXC 投屏协议、二维码/热点配置解析、`_EasyConn._tcp` DNS-SD 端口发现与 Wi-Fi Direct 车机身份核验机制。 |
| **Google Gemini（Antigravity）** | 主导架构裁剪、暗夜钛金极简 UI 重构、车机优先无感唤醒与连断结算状态机、4 通道蓝牙实时歌词管线、4 套核心原创与 8 套赛事涂装/高转转子主题研发、双向功率转子/涡轮物理、双层续航模型与全量单测验证，**累计消耗近 4 亿 Tokens**。 |
| **DeepSeek** | 创作设计 **24 套**机械/复古/图形系仪表主题及经典赛事涂装系列创意原型（审美在线，经 FluxVM 适配、动态满刻度与 7 档视觉换色精修后编入 App）。 |

---

## 核心特性

### 1. 极核 AE5i 原生并行双分辨率投屏（`1024×480` / `1024×600` · 最高 `60 FPS`）
- 取消上游比例黑边与高德导航模块，在「设置」中并行提供 **`1024×480`（原厂导航窗）** 与 **`1024×600`（全屏满幅）** 两种分辨率选项，投屏握手严格按 App 所选分辨率上报，通过 PXC/TCP `10930` 硬件 H.264 编码直投 AE5i 6.2 寸 TFT 屏幕（日常推荐 `30 FPS`，支持 `60 FPS`）。
- 液态玻璃极简双主入口：**「座舱」** + **「主题」**，并打通 **App & 主题双闭环应用内优雅更新**：严格锁定专属源 `Waynedotapk/ZEE5Dash`（App APK，含包名校验与多镜像加速自动回退）与 `Waynedotapk/ZEE5Dash-Themes`（40 套双分辨率 `.nd` 主题，一键批量热更新），绝不串线到上游仓库。

### 2. 车机优先无感上电唤醒 · 系统级特权保活 · 编码器并行预热 · 断开即停结算
- **套餐 B 完全体系统级自动连接**：支持 Android **Companion Device（伴随设备特权绑定）**、**蓝牙芯片卸载硬件过滤扫描（`PendingIntent` 唤醒，划掉 App 后台仍待命）**、**经典蓝牙 ACL 车机直连唤醒**、开机/升级后自动恢复待命、**阶梯式冷启动 P2P 发现突发（`800ms / 1.8s / 3.2s`）**、**P2P + 热点双通路热切兜底**，以及发现车机瞬间提前 **并行预热 H.264 硬件编码器**，显著压低冷启动首帧出画时间。
- **车机信号为主，控制器信号解耦**：后台零功耗 BLE 硬件过滤扫描默认**仅监听 AE5i 车机亮屏广播**（`ZEEHO-XXXXXX` / EasyConn `9F03B326`，严格排除 24 小时常电感应解锁 T-Box `0000B354`），避免速牛等常电控制器导致停车误唤醒；在「设置 → 上电自动唤醒投屏」下保留**「控制器辅助唤醒（补充信号）」**折叠开关（默认关闭），供控制器随电门通断的车型按需开启。
- **连上车机即自动投屏**：无论 App 在前台还是手机锁屏揣兜在后台，只要 Wi-Fi Direct（`onGoReady`）或 AE5i 车机热点连上，立即自动拉起推流并联动回连控制器与 BMS。
- **断开车机即自动停投并结算行程**：Wi-Fi Direct 断开、车机热点断开或硬断电心跳丢失满 6 秒时，立即停止编码推流、将本次里程/时长/极速/均速/峰值功率/电耗以及**结束剩余电量 `%` 与自学习预估剩余续航 `km`** 写入本地 `ride_history.jsonl` 并置顶展示在「座舱」首页卡片，同步清零本次单程计数（防止常电控制器把上次里程带入下次骑行），经 5 秒断电防抖后自动回归零功耗待机。

### 3. 改装车双蓝牙直读（控制器 + 智能 BMS）
- **外接控制器直读**：支持速牛（`SUNIU`，内置 10 寸 / 12 寸分组胎规选择弹窗与手动 `mm` 微调）、远驱（FarDriver）、凌博（Lingbo）、蓝石（Votol/BST）、雁鑫（Yanxin）、APT、AUSI、SPD 等；实时读取车速、电机功率（`W`）、动能回收与 **7 档全实车档位映射（`1=ASSIST` / `2=ECO` / `3=STREET` / `4=ZEEHO SPORT` / `-1=R 倒车` / `-2=H 坡道驻车` / `-3=P 驻车`）**。
- **蓝牙智能 BMS 直读与双层续航模型**：支持蚂蚁保护板（ANT）、极空（JK）、嘉佰达（JBD）、达锂（DALY）、小哈锂电；基于实时剩余安时（`Ah`）、10 段 SOC 效率曲线 + 20 km 滚动窗口自学习电耗（`Wh/km`）动态估算真实剩余续航，支持无默认值的自定义三电温度/压差（`mV`）红线告警，以及基于加减速数据的骑行战报打分评价。

### 4. 四通道实时蓝牙歌词与专辑封面
- 面向 ColorOS / Flyme / 主流音乐 App 打造 `MediaLyricArbiter` 四通道歌词采集（`MediaSession` 回调 + 350ms 主动轮询 + `Notification.tickerText` / 魅族状态栏歌词标志 + `com.android.music.metachanged` 车载蓝牙广播），实时向仪表主题注入当前歌词、上一句歌词、歌名/专辑、歌手、播放进度及 `128×128` 圆角专辑封面（`__media_album_art`）。

---

## 内置主题与独立云端主题库

自 `v1.8.17-zee5` 起，ZEE5Dash 正式完成 **APK 瘦身与主题彻底解耦**：APK 内仅保留 **4 套精选核心内置主题**，全部 **40 套**（均已升级为**单 `.nd` 文件原生自适应 `1024×480` / `1024×600` 双分辨率**、7 档全视觉换色 + 动态满刻度 + 实时歌词 + 60 FPS 电影级拉镜氮气）均托管于独立主题仓 **[`Waynedotapk/ZEE5Dash-Themes`](https://github.com/Waynedotapk/ZEE5Dash-Themes)**，在 App「主题 → 在线主题库」中支持预览、一键安装与一键全部热更新：

| 精选内置主题 | 标识 / 预览 | 特点 |
| :--- | :---: | :--- |
| **Gemini Neon**<br>`outrun` | `Wayne feat. Gemini Neon`<br>24h 实况天象 + 霓虹透视网格 | 24 小时日出/正午/落日/月夜天象联动，速度驱动透视网格与速度数字霓虹变色；放歌时半透明液态玻璃歌词居左、速度居右；`ZEEHO SPORT` 触发全幅 7 条霓虹百叶窗进场动画。 |
| **Solar Eclipse**<br>`solar_eclipse` | 日蚀光轨 + 星际山脉<br>电影级拉镜氮气 | 巨型日蚀光环与动态星际公路光轨随 7 档实时换色，动能回收浮现绿色极光，氮气加速触发电影级镜头拉近与动态模糊特效。 |
| **Zeeho Gear**<br>`lfa_zeeho_sport` | <img src="AndroidApp/app/src/main/assets/bundled_themes/lfa_zeeho_sport/preview.jpg" alt="Zeeho Gear" width="240" /> | 居中运动圆表盘，0 km/h 仅保留极简圆环、起步信息分步进场；7 档全视觉独立色域 + 5 阶功率/动能回收刻度；切入 `ZEEHO SPORT` 触发三幕收缩进场动画；放歌时自动切入左歌曲封面/歌词、右电量功率的 Scheme B 滑移布局。 |
| **Lfa Metal Ring**<br>`lfa_cluster` | <img src="AndroidApp/app/src/main/assets/bundled_themes/lfa_cluster/preview.jpg" alt="Lfa Metal Ring" width="240" /> | 6 层 CNC 拉丝金属滑环，随 7 个档位（含 `R / H / P`）动态变换金属材质（哑光原钛 / 冰钛 / 香槟金钛 / 锻造黑钛 + 猩红斜边 / 冰蓝 / 铜橙 / 冷钢灰）；支持 Sport 三幕进场动画与滑环右侧大封面实时歌词。 |

> 其余 **36 套主题**（含 `AE5i Chroma Shift` 实车小米车漆三合一、`Aero Weather` & `Material Weather` 实况气象、`Zeeho Lyric`、`Night Rotor` 航空涡轮、**24 套 DeepSeek 机械/复古/图形系**以及 **8 套传奇赛事涂装与高转转子性能表盘**）均已发布在 **[`Waynedotapk/ZEE5Dash-Themes`](https://github.com/Waynedotapk/ZEE5Dash-Themes)**，支持 App 内一键下载、在线升级与全屏模拟骑行（支持 `480p ↔ 600p` 实时切换预览）。

---

## 仪表主题支持什么

ZEE5Dash 沿用并扩展了 NinebotDash 的 **FluxVM 原生矢量沙盒引擎**，主题以**单文件 Swift 子集（`*Theme.swift`）+ `theme.json`** 编写，打包为 `.nd` / `.ndtheme` / `.zip` 即可在 App 内热加载安装，无需重新编译 APK。

### 主题可读取的实时数据与能力一览

| 能力维度 | 主题可访问的宿主属性 / 接口 | 说明 |
| :--- | :--- | :--- |
| **满幅画布与缩放** | `ctx.screen`、`ctx.metrics`、`mPx / mWx / mHy / mSp / mLine`、`resolveResponsiveStage` | AE5i 6.2 寸为原生 `1024×480` 无黑边满幅，支持 `DashCanvas` 矢量图形、路径、渐变与贴图 |
| **7 档全实车档位与换挡动画** | `ctx.effectiveGear.hasData` / `.rawValue`（`-3 / -2 / -1 / 0 / 1..4`） / `.label`、`ctx.fx.gearShiftElapsedSec`、`ctx.fx.gearShiftDirection` | 映射 `1=ASSIST`、`2=ECO`、`3=STREET`、`4=ZEEHO SPORT`、`-1=REVERSE`、`-2=HILL HOLD`、`-3=PARK` |
| **动态满刻度与双向转子/涡轮相位** | `s.maxScaleKmh`、`ctx.fx.wheelPhase`、`ctx.fx.rotorPhase` | 全系表盘自动同步 App 满刻度（`25/60/80/100/120 km/h`）；`wheelPhase`（46 叶航空涡轮）与 `rotorPhase`（3.4 圈/秒高转三角转子）均支持正功率正转、0 kW 与 P/H 挡静止、动能回收反转 |
| **实时车速与功率/回收** | `s.speedKmh`、`dashboardSpeedText(s)`、`s.vehiclePowerWatts`、`ctx.fx.powerDialWattsSmooth`、`s.peakPowerWatts`、`s.peakRegenWatts` | 功率单位为整瓦 `W`，负值表示动能回收；支持 `-1.5 ~ 8.0 kW` 或自适应量程 |
| **电量、电压与自学习续航** | `ctx.battery.hasData` / `.percent` / `.percentText` / `.voltageVolts` / `.voltageText`、`s.vehicleRangeKm`、`s.displayedTripDistanceKm` | 直读 BMS 电量/电压与自学习 `Wh/km` 预估剩余续航 |
| **实时蓝牙歌词与专辑封面** | `s.mediaPlaying`、`s.mediaTitle`、`s.mediaArtist`、`s.mediaAlbum`、`s.mediaProgress`、`s.mediaDurationSec`、`s.mediaHasArt`、`ctx.fx.mediaMix`、`ctx.fx.currentMediaTitle`、`ctx.fx.previousMediaTitle`、`ctx.fx.mediaLyricElapsedSec`、`canvas.drawImage(name: "__media_album_art", ...)` | 开启蓝牙歌词时 `mediaTitle` 为当前歌词、`mediaAlbum` 为歌名/专辑、`mediaArtist` 为歌手；`__media_album_art` 为宿主动态注入的 `128×128` 圆角封面 |
| **主题专属氮气加速特效** | `nitroEntry: "drawXxxNitro"`、`NitroEffectContext`、`ctx.fx.activeMix`、`ctx.fx.effectTime`、`ctx.s.nitro.levelPercent` | 主题可完全自定义氮气视觉效果（无需沿用两侧灯柱），受 App 氮气总开关控制 |
| **字体与中英文智能换行** | `DashFontDesign.mecha`（`ChakraPetch-Bold`）、`DashFontDesign.standard`（系统无衬线中文）、`DashFontDesign.serifOS`、`strWrapLine(text, maxUnits, 0\|1)` | 斜体居中数字（`skew > 0`）已在渲染器底层做光学居中补偿；`strWrapLine` 按中文 2 单位 / 英文 1 单位自动断行 |

> **如何从零编写并打包一套 ZEE5Dash 仪表主题？**  
> 请阅读完整的 **[ZEE5Dash 仪表主题能力与开发指南 (`docs/ZEE5DASH_THEME_GUIDE.md`)](docs/ZEE5DASH_THEME_GUIDE.md)**，内含全部宿主 API 清单、FluxVM 语法避坑指南（`nil`、`dSin`、跨帧状态通道、沙盒配额）以及可直接复制使用的最小主题模板与 `.nd` 打包命令。

---

## 本地编译与安装

需要 **JDK 21** 与 **Android SDK（API 35）**：

```bash
cd AndroidApp

# 1. 运行核心与 App 单元测试（含 FluxVM 主题编译与渲染验证）
./gradlew :core:test :app:testDebugUnitTest

# 2. 编译 Release APK
./gradlew :app:assembleRelease
```

产物位于 `AndroidApp/app/build/outputs/apk/release/app-release.apk`，也可直接前往本仓库 [Releases](https://github.com/Waynedotapk/ZEE5Dash/releases) 下载已编译好的安装包与 `.nd` 主题包。

---

## 开源协议与声明

本项目严格遵循 **[GNU General Public License v3.0 (GPL-3.0-only)](LICENSE)** 并完整保留上游 **[NOTICE](NOTICE)** 及其 GPL-3.0 第 7 条附加条款：

- 原始版权归 **Fancy (`zyfzsi`)** 及 NinebotDash 贡献者所有；
- 本仓库为非官方衍生修改版，已更换应用名称（`ZEE5Dash`）、包名（`com.zeehodash.app`）及独立视觉图标；
- 再次致谢 **[NinebotDash](https://github.com/zyfzsi/NinebotDash)** 与 **[几何面板 (`zeeho-dashboard-next`)](https://github.com/lswlc33/zeeho-dashboard-next)** 的开源贡献。
