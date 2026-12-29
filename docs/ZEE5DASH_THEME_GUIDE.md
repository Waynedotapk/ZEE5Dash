# ZEE5Dash 仪表主题能力与开发指南（FluxVM Swift `.nd` 规范）

本文档说明 **ZEE5Dash** 仪表主题底层支持的全部数据能力、绘图 API、FluxVM 语法约束以及打包导入流程，供主题作者（或 AI 辅助开发）直接编写可在极核 AE5i 6.2 寸屏幕（`1024×480`）上热加载运行的 `.nd` / `.ndtheme` 主题。

> ZEE5Dash 的热加载渲染引擎继承自 [NinebotDash](https://github.com/zyfzsi/NinebotDash) 的 **FluxVM** 纯原生矢量沙盒，并针对极核 AE5i 扩展了 **1024×480 满幅无黑边视口、7 档全实车档位映射（`ASSIST / ECO / STREET / ZEEHO SPORT / R / H / P`）、功率联动旋转相位 `wheelPhase`、四通道实时蓝牙歌词 + 动态专辑封面纹理（`__media_album_art`）以及主题自控氮气特效**。

---

## 一、仪表主题支持什么

### 1. 画布与屏幕规格
- **分辨率**：极核 AE5i 6.2 寸 TFT 原生 `1024×480` 满幅渲染（无两侧黑边），最高支持 `60 FPS` 硬件 H.264 推流。
- **坐标系**：左上角 `(0, 0)`，右下角 `(sp.width, sp.height)`。推荐通过 `resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)` 获取安全工作区 `work = stage.workRect`，并使用 `mPx(m, v)` / `mWx(m, v)` / `mHy(m, v)` / `mSp(m, v)` / `mLine(m, v)` 做等比缩放。
- **字体族（`canvas.setFontDesign(...)`）**：
  - `DashFontDesign.mecha`：内置 `ChakraPetch-Bold`，适合车速数字、英文标签、功率/电压等机甲/竞速风格；`align: .center` 且带斜体 `skew > 0` 时渲染器会自动做光学居中补偿。
  - `DashFontDesign.standard`：系统无衬线字体，**绘制中文歌词、歌名、歌手时务必切到此字体**。
  - `DashFontDesign.serifOS`：衬线字体。

### 2. 最新 7 档实车档位映射规则与换挡动效（速牛等外接控制器已全实车验证）
在 `theme.json` 中声明 `"usesGear": true`（并在 `.swift` 注释头写 `// usesGear: true`）后，即可读取外接控制器实时档位：
- `ctx.effectiveGear.hasData`（`Bool`）：当前是否有有效档位（无数据时建议默认呈现 `STREET` 风格）。
- `ctx.effectiveGear.rawValue`（`Int?`）与 `ctx.effectiveGear.label`（`String`）完整映射表：

| `rawValue` | `label` | 实车含义 | 建议视觉与交互 |
| :---: | :---: | :--- | :--- |
| **`-3`** | `"P"` | **P 挡 / 边撑驻车锁止**（最高优先级） | 冷钢灰 `rgba(138, 174, 214)`；速度 `< 0.8 km/h` 时表盘中心可显示大 **`P`** + `PARK / LOCKED` |
| **`-2`** | `"H"` | **H 挡 / 坡道驻车（Hill Hold）** | 电光冰蓝 `rgba(56, 178, 255)`；速度 `< 0.8 km/h` 时表盘中心可显示大 **`H`** + `HILL HOLD` |
| **`-1`** | `"R"` | **R 挡 / 倒车** | 安全铜橙 `rgba(255, 122, 28)`；低速即唤醒，不隐藏两翼，显示 `REVERSE` |
| `0` | `"N"` | 空档兜底 | 可归入 `H / HOLD` 或 `NEUTRAL` |
| `1` | `"1"` | **推车辅助档 `ASSIST`** | 克制中性钛灰 `rgba(154, 166, 182)`，不做炫技进场动画 |
| `2` | `"2"` | **`ECO`** | 冰青 / 冰玉 `rgba(34, 232, 188)` |
| `3` | `"3"` | **`STREET`** | 香槟琥珀金 `rgba(255, 182, 48)` |
| `4` | `"4"` | **`ZEEHO SPORT`** | 阳极绯红 `rgba(255, 32, 62)`，切入时可触发三幕机械过场动画 |

> ⚠️ **严禁踩坑**：**绝对不要写 `if raw < 0 { return -1 }`！** 那样会把 `H (-2)` 和 `P (-3)` 全部误判成 `R (-1)` 倒车挡！必须显式分别判断 `raw == -3`（P）、`raw == -2`（H）、`raw == -1`（R），并在 `label` 兜底分支同样区分 `"P"` / `"H"` / `"R"`。

- `ctx.fx.gearShiftElapsedSec`（`Double`）：距上次换挡已过去的秒数，可直接用于驱动切档进场动画（如 3 幕 `ZEEHO SPORT` 过场或全屏激光扫光）。
- `ctx.fx.gearShiftDirection`（`Int`）：`+1` 升档、`-1` 降档、`0` 未变。

### 3. 实时音乐、蓝牙歌词与专辑封面
ZEE5Dash 宿主通过 4 通道 `MediaLyricArbiter` 自动聚合系统 `MediaSession`、350ms 主动轮询、ColorOS/Flyme 通知栏歌词与车载蓝牙歌词广播：
- `s.mediaPlaying`（`Bool`）：当前是否在播放音乐。
- `ctx.fx.mediaMix`（`Double`, `0.0..1.0`）：宿主平滑过渡的播放显隐权重，用于驱动放歌/不放歌之间的优雅布局切换。
- `ctx.fx.currentMediaTitle` / `s.mediaTitle`（`String`）：开启蓝牙歌词时为**当前实时歌词**；未开歌词时为当前曲名。
- `ctx.fx.previousMediaTitle`（`String`）：**上一句歌词**（切句时自动留存，适合做退隐回显）。
- `ctx.fx.mediaLyricElapsedSec`（`Double`）：当前这句歌词出现后的秒数，用于驱动进场位移动画或扫光进度。
- `s.mediaAlbum`（`String`）：歌名/专辑名；`s.mediaArtist`（`String`）：歌手名。
- `s.mediaProgress`（`Double`, `0.0..1.0`）与 `s.mediaDurationSec`（`Double`）：当前进度与总时长（秒）。
- `s.mediaHasArt`（`Bool`）：是否有封面图。为 `true` 时直接调用：
  ```swift
  canvas.drawImage(
      name: "__media_album_art",
      cx: artX + artSize * 0.5,
      cy: artY + artSize * 0.5,
      width: artSize,
      height: artSize,
      alpha: alpha
  )
  ```
  即可绘制宿主动态注入并预裁好圆角的 `128×128` 专辑封面。

### 4. 车速、功率/动能回收、电量与自学习续航
- **车速**：`s.speedKmh`（`Double`）、`dashboardSpeedText(s)`（`String` 格式化整数车速）、`s.maxScaleKmh`、`ctx.fx.speedFrac`（平滑归一化车速）。
- **功率 / 动能回收**：`ctx.signals.hasPower`、`s.vehiclePowerWatts`（`Double?`，正数为输出 `W`，负数为动能回收 `W`）、`ctx.fx.powerDialWattsSmooth`、`s.peakPowerWatts`、`s.peakRegenWatts`。
- **功率联动旋转相位**：`ctx.fx.wheelPhase`（`Double`, `0.0..1.0`）：适合驱动涡轮叶片、飞轮、雷达扫盘等旋转部件。驻车 `< 0.3 km/h` 时**完全静止**（自动屏蔽 H 挡 150W 锁轮功耗）；行驶时按实时功率线性/开方加速（输出越大转得越快，且内置 30 FPS 防频闪上限，绝不出现“车轮倒转”错觉）；切入 `R` 倒车挡自动反转；无外控功率时自动回退车速驱动。
- **电量与续航**：`ctx.battery.hasData`、`ctx.battery.percentText`（如 `"82%"`）、`ctx.battery.voltageVolts`、`ctx.battery.voltageText`（如 `"73.9V"`）、`s.vehicleRangeKm`（`Double?`，基于 BMS 剩余安时与本地自学习 `Wh/km` 计算的预估续航）。
- **行程与姿态**：`s.displayedTripDistanceKm`、`s.displayedTripDurationSec`、`s.maxSpeedKmh`、`s.avgSpeedKmh`、`s.longitudinalG`、`s.leanAngleDeg`、`snapshotClockText(s)`。

### 5. 主题专属氮气加速特效（`nitroEntry`）
ZEE5Dash 将氮气视觉效果完全下放给主题，App 仅保留「氮气加速特效」总开关（由算法在急加速大功率爆发时自动触发）：
- 在 `theme.json` 中设置 `"nitroEntry": "drawMyThemeNitro"`（以及 `"nitroOpaqueTakeover": false` 叠加层或 `true` 全屏接管）。
- 函数签名：`public func drawMyThemeNitro(canvas: DashCanvas, ctx: NitroEffectContext)`
- 可用字段：`ctx.fx.activeMix`（`0..1` 强度）、`ctx.fx.effectTime`（持续时间秒）、`ctx.scheme`（`isPrism` / `speedGlow`）。
- **⚠️ 严禁在主仪表常驻绘制 `NITRO` 氮气罐进度条**：极核 AE5i 无实体氮气罐，氮气仅在爆发瞬间通过 `nitroEntry` 呈现视觉动效，不要把 `s.nitro.levelPercent` 画成常驻 UI 占用 6.2 寸屏幕版面。

### 6. 极核 AE5i 6.2 寸美学与布局红线（给 AI / 主题作者的硬约束）
1. **纯黑零廉价泛光**：背景底色固定 `#050608`，拒绝整屏大面积廉价渐变雾光；高光只落在金属倒角、指针刃口或刻度末端。
2. **排版规范**：所有档位文字无外框、全大写（`ZEEHO SPORT`、`ECO`、`STREET`、`ASSIST`、`REVERSE`、`HILL HOLD`、`PARK`），车速单位统一大写 `KM/H`。
3. **只放 AE5i 实车真有的数据，拒绝游戏化/无效占位**：
   - **优先常驻**：车速、7 档档位、实时功率/动能回收、电量 `%` 与电压 `V`、自学习续航 `km`、单次行程/极速/均速、时钟、音乐封面与蓝牙歌词；
   - **禁止常驻**：**不要画 `NITRO` 氮气罐进度条**，也不要画永远为空的胎压（TPMS）/ 高德导航占位框。
4. **音乐模式绝不能把主仪表缩太小**：放歌时若采用三区布局（左歌词舞台 + 中表盘 + 右紧凑遥测），主表盘直径应保持在原尺寸的 **`>= 90%`**（参考 `NIGHT ROTOR v1.2`：`musicCx = 626`、`dialR = 200` 即 `0.93×` = 400px 直径）；同时不要因隐藏左侧翼而丢失**电量 `%` 与续航 `km`**，应无缝折叠进右侧紧凑条或顶栏。
5. **氮气特效无边柱**：禁止九号风格屏幕左右两条灯柱，优先采用贴合表圈的脉冲环、马赫环、速度线等不遮挡核心读数的动效，且坐标必须与音乐模式下的表盘位移同步。
6. **跨帧动画禁止用模块级全局变量**：FluxVM 每帧重置顶层 `var`，所有跨帧动画状态一律读取 `ctx.fx.*`（如 `wheelPhase`、`ambientPhase`、`gearShiftElapsedSec`、`mediaMix`、`mediaLyricElapsedSec`）。

---

## 二、主题包目录结构与 `theme.json`

一套标准 `.nd`（或 `.ndtheme` / `.zip`）离线包为扁平 ZIP，包含以下文件：

```text
my_ae5i_theme/
├── theme.json            # 清单文件（推荐）
├── MyAe5iTheme.swift     # 主题源码（UTF-8）
├── preview.jpg           # 主题卡片预览图（推荐 1024×480 JPEG，<= 200 KB）
└── assets/               # 可选：自定义 PNG/JPG/WebP 贴图，drawImage(name: "xxx") 直接引用
```

### `theme.json` 示例

```json
{
  "schemaVersion": 1,
  "id": "my_ae5i_theme",
  "version": "1.0.0",
  "minAppVersion": "1.6.8",
  "name": "MY AE5I",
  "shortTag": "MY AE5I",
  "subtitle": "四档映射 · 实时歌词 · 专属氮气",
  "description": "面向极核 AE5i 1024×480 的自定义热加载主题。",
  "author": "YourName",
  "authorUrl": "https://github.com/YourName",
  "license": "GPL-3.0-only",
  "appearance": "dark",
  "brands": ["all"],
  "screens": ["all"],
  "tags": ["minimal", "music", "gear"],
  "entryFile": "MyAe5iTheme.swift",
  "entry": "drawMyAe5iTheme",
  "nitroEntry": "drawMyAe5iNitro",
  "preview": "preview.jpg",
  "assets": [],
  "capabilities": {
    "reactive": true,
    "navigation": false,
    "mapBackdrop": false,
    "continuousDynamic": false,
    "fullScreenMap": false,
    "requiresNinebotBLE": false,
    "usesGear": true,
    "nitroOpaqueTakeover": false,
    "customWallpaper": false
  },
  "mirrors": []
}
```

> `id` 需满足正则 `^[a-z][a-z0-9_]{1,31}$`。内置主题覆盖升级时，只要 `theme.json` 的 `version` 发生变化，App 启动即自动热更新。

---

## 三、FluxVM 语法规则与常见避坑

FluxVM 运行的是 Swift 的确定性安全子集，编写主题时请务必遵守以下规则：

1. **空值用 `nil`，不要写 `null`**：例如 `if x != nil`，或优先使用 `if let v = s.vehicleRangeKm { ... }`。
2. **模块级 `var` 全局变量不会跨帧保留**：FluxVM 每帧采用写时复制，**所有跨帧动画状态必须读取宿主对象**（如 `ctx.fx.gearShiftElapsedSec`、`ctx.fx.mediaLyricElapsedSec`、`ctx.fx.mediaMix`、`ctx.fx.speedFrac`、`ctx.fx.powerDialWattsSmooth`、`ctx.fx.ambientPhase`）。
3. **数学函数带 `d` / `i` 前缀**：
   - 浮点：`dSin(x)`、`dCos(x)`、`dAbs(x)`、`dExp(x)`、`dRem(a, b)`、`dMin(a, b)`、`dMax(a, b)`、`dClamp(v, lo, hi)`、`dLerp(a, b, t)`、`smoothstep(t)`。
   - 整数与转换：`iMin`、`iMax`、`iClamp`、`roundInt(x)`、`floorInt(x)`、`ceilInt(x)`、`toDouble(i)`、`toInt(d)`。
   - 格式化：`fmt0(x)`、`fmt1(x)`、`fmt2(x)`、`fmtInt2(i)`。
   - 颜色：`rgba(r, g, b)` / `rgba(r, g, b, a)`（`r,g,b` 为 `0..255`，`a` 为 `0..1`）、`withAlpha(col, a)`、`mixColor(c1, c2, t)`、`lightenColor(col, t)`。
   - 字符串与中英文换行：`strLen(s)`、`strCharAt(s, idx)`、`strWrapLine(raw, maxUnits, lineIndex)`（`lineIndex` 支持 `0` 或 `1`，按中文全角 2 单位 / ASCII 1 单位自动断行，超出第二行末尾自动加 `…`）。
4. **`canvas.save()` 与 `canvas.restore()` 必须严格配对**。
5. **沙盒安全配额**：每帧最多 `250,000` 指令、`8,192` 次绘图调用、单包 `<= 12 MB`、禁止携带外部 `.ttf`/`.otf` 字体文件。

---

## 四、`DashCanvas` 常用绘图 API 速查

| 方法 | 用途 |
| :--- | :--- |
| `fillRect(rect:color:)` | 填充矩形（常用于纯黑 `#050608` 背景、分割线、分段功率条） |
| `drawSolidCard(rect:fill:stroke:radius:)` | 绘制圆角实心卡片与描边 |
| `drawPill(rect:fill:stroke:radius:)` | 绘制胶囊标签 |
| `fillCircle(cx:cy:radius:color:)` | 绘制实心圆点（进度头、指示灯） |
| `drawLine(x1:y1:x2:y2:color:width:cap:)` | 绘制直线（`DashLineCap.butt / .round / .square`） |
| `drawArc(cx:cy:radius:startDeg:endDeg:color:lineWidth:cap:)` | 绘制圆弧表盘与刻度环 |
| `fillPath(path:color:)` / `strokePath(path:color:lineWidth:cap:join:dash:)` | 配合 `DashPath()`（`moveTo`/`lineTo`/`quadTo`/`addRoundedRect`/`close`）绘制任意多边形与折线 |
| `fillLinearGradient(rect:x1:y1:x2:y2:colors:locations:)` | 线性渐变填充 |
| `drawRadialGradient(cx:cy:radius:colors:locations:)` | 径向渐变填充 |
| `drawText(text:x:y:size:weight:color:align:monoDigits:glowColor:skew:kern:strokeColor:strokeWidthPercent:)` | 文本绘制（`weight`: `.medium/.semibold/.bold/.heavy`；`align`: `.left/.center/.right`） |
| `drawGradientText(text:x:y:size:colors:glowColor:skew:align:kern:horizontal:)` | 金属质感渐变大字（适合车速数字） |
| `drawImage(name:cx:cy:width:height:anchorX:anchorY:rotationDeg:scaleX:scaleY:alpha:additive:)` | 绘制自定义贴图或 `"__media_album_art"` 专辑封面 |

---

## 五、最小可运行模板（支持 4 档 + 歌词封面 + 氮气）

```swift
// @ninebot-theme
// id: my_ae5i_theme
// name: MY AE5I
// shortTag: MY AE5I
// subtitle: 四档映射 · 实时歌词 · 专属氮气
// author: YourName
// appearance: dark
// brands: all
// screens: all
// tags: minimal, music, gear
// entry: drawMyAe5iTheme
// nitroEntry: drawMyAe5iNitro
// nitroOpaqueTakeover: false
// reactive: true
// usesGear: true

import Foundation

private func myResolveMode(_ gear: VehicleGearReading) -> Int {
    if !gear.hasData { return 3 }
    if let raw = gear.rawValue {
        if raw == -3 { return -2 } // P / PARK
        if raw == -2 { return 0 }  // H / HILL HOLD
        if raw == -1 { return -1 } // R / REVERSE
        if raw == 0 { return 0 }
        if raw == 1 { return 1 }
        if raw == 2 { return 2 }
        if raw == 3 { return 3 }
        return 4
    }
    let lbl = gear.label
    if lbl == "P" { return -2 }
    if lbl == "R" { return -1 }
    if lbl == "H" || lbl == "N" { return 0 }
    if lbl == "1" { return 1 }
    if lbl == "2" { return 2 }
    if lbl == "3" { return 3 }
    if lbl == "4" || lbl == "S" || lbl == "S+" { return 4 }
    return 0
}

private func myGearAccent(_ mode: Int) -> DashColor {
    if mode == -2 { return rgba(138.0, 174.0, 214.0) } // P / PARK
    if mode == 0 { return rgba(56.0, 178.0, 255.0) }   // H / HILL HOLD
    if mode == -1 { return rgba(255.0, 122.0, 28.0) }  // R / REVERSE
    if mode == 1 { return rgba(154.0, 166.0, 182.0) }  // ASSIST
    if mode == 2 { return rgba(47.0, 214.0, 158.0) }   // ECO
    if mode == 4 { return rgba(255.0, 42.0, 54.0) }    // ZEEHO SPORT
    return rgba(255.0, 176.0, 46.0)                    // STREET
}

private func myGearName(_ mode: Int) -> String {
    if mode == -2 { return "PARK" }
    if mode == 0 { return "HILL HOLD" }
    if mode == -1 { return "REVERSE" }
    if mode == 1 { return "ASSIST" }
    if mode == 2 { return "ECO" }
    if mode == 4 { return "ZEEHO SPORT" }
    return "STREET"
}

public func drawMyAe5iTheme(
    canvas: DashCanvas,
    powerFX: PowerFXState,
    reactiveFX: ReactiveThemeState,
    s: TelemetrySnapshot
) {
    let ctx = beginReactiveThemeFrame(
        themeKey: "my_ae5i_theme",
        canvas: canvas,
        state: reactiveFX,
        powerFX: powerFX,
        s: s
    )
    let stage = resolveResponsiveStage(ctx: ctx, policy: UpperLayoutPolicy.expandHeroWhenNoNav)
    let m = ctx.metrics
    let sp = ctx.screen
    let work = stage.workRect
    let mode = myResolveMode(ctx.effectiveGear)
    let accent = myGearAccent(mode)

    // 1. 纯黑背景
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: sp.width, height: sp.height), color: rgba(5.0, 6.0, 8.0))

    canvas.save()
    canvas.setFontDesign(design: DashFontDesign.mecha)
    canvas.clipOutKeepouts()

    // 2. 车速 + 档位 + 电量
    canvas.drawGradientText(
        text: dashboardSpeedText(s),
        x: work.midX, y: work.minY + mHy(m, 190.0),
        size: mSp(m, 136.0),
        colors: [rgba(255.0, 255.0, 255.0), rgba(190.0, 200.0, 214.0)],
        glowColor: rgba(0.0, 0.0, 0.0, 0.0),
        skew: mode == 4 ? 0.14 : 0.0,
        align: DashTextAlign.center
    )
    canvas.drawText(
        text: myGearName(mode),
        x: work.maxX - mWx(m, 36.0), y: work.minY + mHy(m, 36.0),
        size: mSp(m, 22.0), weight: DashFontWeight.heavy,
        color: accent, align: DashTextAlign.right, kern: 2.8
    )

    // 3. 实时歌词与封面（播放音乐时出现）
    let musicMix = smoothstep(dClamp(ctx.fx.mediaMix, 0.0, 1.0))
    if musicMix > 0.02 {
        if s.mediaHasArt {
            canvas.drawImage(
                name: "__media_album_art",
                cx: work.minX + mWx(m, 88.0), cy: work.maxY - mHy(m, 86.0),
                width: mPx(m, 96.0), height: mPx(m, 96.0), alpha: musicMix
            )
        }
        let lyric = strLen(ctx.fx.currentMediaTitle) > 0 ? ctx.fx.currentMediaTitle : s.mediaTitle
        canvas.setFontDesign(design: DashFontDesign.standard)
        canvas.drawText(
            text: strWrapLine(lyric, 28, 0),
            x: work.minX + mWx(m, 156.0), y: work.maxY - mHy(m, 86.0),
            size: mSp(m, 30.0), weight: DashFontWeight.bold,
            color: rgba(248.0, 250.0, 255.0, musicMix), align: DashTextAlign.left
        )
        canvas.setFontDesign(design: DashFontDesign.mecha)
    }

    canvas.restore()
}

public func drawMyAe5iNitro(canvas: DashCanvas, ctx: NitroEffectContext) {
    let mix = dClamp(ctx.fx.activeMix, 0.0, 1.0)
    if mix <= 0.01 { return }
    let sp = ctx.screen
    let col = ctx.scheme.speedGlow
    canvas.save()
    canvas.fillRect(rect: DashRect(x: 0.0, y: 0.0, width: sp.width, height: 3.0), color: withAlpha(col, 0.9 * mix))
    canvas.fillRect(rect: DashRect(x: 0.0, y: sp.height - 3.0, width: sp.width, height: 3.0), color: withAlpha(col, 0.9 * mix))
    canvas.restore()
}
```

---

## 六、打包 `.nd` 与实机测试

将 `theme.json`、`*.swift`、`preview.jpg`（及可选 `assets/`）打包为扁平 ZIP 并改后缀为 `.nd` 即可导入 ZEE5Dash：

```powershell
# Windows PowerShell 打包示例
Compress-Archive -Path .\theme.json, .\MyAe5iTheme.swift, .\preview.jpg -DestinationPath .\MY-AE5I.zip -Force
Move-Item .\MY-AE5I.zip .\MY-AE5I.nd -Force
```

也可直接参考仓库内四套完整内置主题源码进行二创：
- [ZEEHO GEAR (`LfaZeehoSportTheme.swift`)](../AndroidApp/app/src/main/assets/bundled_themes/lfa_zeeho_sport/LfaZeehoSportTheme.swift)
- [LFA 机械滑环 (`LfaClusterTheme.swift`)](../AndroidApp/app/src/main/assets/bundled_themes/lfa_cluster/LfaClusterTheme.swift)
- [ZEEHO LYRIC v2.1 (`ZeehoLyricTheme.swift`)](../AndroidApp/app/src/main/assets/bundled_themes/zeeho_lyric/ZeehoLyricTheme.swift)
- [NIGHT ROTOR v1.2 (`NightRotorTheme.swift`)](../AndroidApp/app/src/main/assets/bundled_themes/night_rotor/NightRotorTheme.swift)（推荐参考：完整 7 档 `R/H/P` + 400px 音乐大表盘三区布局 + `ctx.fx.wheelPhase` 功率联动涡轮）
