# Multi Chess Clock · 多人棋钟

<p align="center">
  <strong>One clock for every table — from casual blitz to ten-player free-for-all.</strong><br>
  <strong>一张棋钟，覆盖从快棋到十人混战。</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Kotlin-1.9+-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white" alt="Compose">
  <img src="https://img.shields.io/badge/Players-2%E2%80%9310-blue" alt="2-10 players">
  <img src="https://img.shields.io/badge/Timing%20modes-5-orange" alt="5 timing modes">
</p>

<p align="center">
  <a href="#简体中文">简体中文</a> · <a href="#english">English</a> · <a href="#构建--build">Build</a> · <a href="TESTING.md">Testing</a>
</p>

---

## 简体中文

### 为什么选它？

线下聚会、课堂对弈、俱乐部多桌赛——手机往往只有一款棋钟 App，却要么只支持两人，要么计时规则单一。**多人棋钟**专为 **2～10 人** 同屏设计：大色块、高对比、一点即换手，竖屏横屏都能看清。

### 核心亮点

| 亮点 | 说明 |
|------|------|
| **五种计时机制** | 绝对时限、费舍尔、布朗斯坦、日式读秒、加拿大读秒 |
| **智能布局** | 2～4 人大格分屏；5～10 人「当前玩家专区 + 双列网格」，一屏无滚动 |
| **读秒体验** | 低时间秒级大字、独立按钟/读秒音效、可调低时间阈值（默认 10 秒） |
| **状态可恢复** | 新对局设置、对局内偏好均持久保存 |
| **无障碍友好** | 走棋方高亮、语义化朗读、走棋中屏幕常亮 |

### 五种计时模式

| 模式 | 适用场景 |
|------|----------|
| **绝对时限** | 包干制，主时连续递减 |
| **费舍尔加秒** | 每步结束加秒（如 5+3） |
| **布朗斯坦延时** | 延时内不扣时；延时阶段显示「延时读秒」倒计时 |
| **日式读秒** | 主时用尽后进入单次读秒，换手重置读秒 |
| **加拿大读秒** | N 手 / T 秒包干，满步重置段时 |

每种模式均提供常用 **预设**，亦可细调主时、加秒、延时、读秒次数等。

### 对局操作

- **点击当前玩家区域** → 结束本回合并切换到下一位
- 顶栏：**返回**（暂停并打开菜单）、**暂停/继续**、**重置**、**设置**
- 超时后：若仍有 ≥2 名玩家有时间，可继续；否则提示重开或新对局

### 界面与语言

- **Material 3 + Jetpack Compose**，扁平高饱和配色，十位玩家各一色（[Coolors 调色板](https://coolors.co/palette/f94144-f3722c-f8961e-f9844a-f9c74f-90be6d-43aa8b-4d908e-577590-277da1)）
- 默认 **简体中文**；系统语言为 English 时自动切换英文界面

### 技术栈

Kotlin · Jetpack Compose · Material 3 · `ClockEngine` 状态机 · ViewModel + Coroutines · API 34（minSdk 26）

---

## English

### Why this app?

House parties, classrooms, club nights — you often need one phone to time **everyone**, not just two players with a single ruleset. **Multi Chess Clock** is built for **2–10 players** on one screen: bold colors, large tap targets, and layouts that stay readable in portrait or landscape.

### Highlights

| Feature | Details |
|---------|---------|
| **Five timing systems** | Sudden death, Fischer, Bronstein, Japanese byoyomi, Canadian byoyomi |
| **Adaptive layouts** | Large split panes for 2–4; focus zone + two-column grid for 5–10 (no scrolling) |
| **Low-time UX** | Second-level display, separate switch vs. countdown sounds, configurable threshold (10s default) |
| **Persistent prefs** | New-game setup and in-game settings survive app restarts |
| **Accessible** | Active-player highlight, content descriptions, keep screen on while running |

### Timing modes

| Mode | Description |
|------|-------------|
| **Sudden death** | Main time counts down continuously |
| **Fischer** | Increment added after each move (e.g. 5+3) |
| **Bronstein delay** | No deduction within delay; live delay countdown while in delay |
| **Japanese byoyomi** | Main time + per-move periods; period resets on turn switch |
| **Canadian byoyomi** | N moves per T seconds; segment resets after N moves |

Each mode includes **presets** and fine-grained sliders for main time, increment, delay, periods, etc.

### In-game controls

- **Tap the active player** → end turn and pass the clock
- Top bar: **Back** (pause + menu), **Pause/Resume**, **Reset**, **Settings**
- On flag: continue if ≥2 players still have time; otherwise restart or new game

### UI & localization

- **Material 3 + Jetpack Compose**, high-saturation [10-color player palette](https://coolors.co/palette/f94144-f3722c-f8961e-f9844a-f9c74f-90be6d-43aa8b-4d908e-577590-277da1)
- Default **Simplified Chinese**; switches to English when the system language is English

### Tech stack

Kotlin · Jetpack Compose · Material 3 · `ClockEngine` state machine · ViewModel + Coroutines · API 34 (minSdk 26)

---

## 构建 · Build

### 环境要求 · Requirements

| 项目 | 版本 |
|------|------|
| JDK | **17** (Temurin / Oracle) |
| Android SDK | **API 34** (Android 14) |
| Gradle | Wrapper 已包含 · included in repo |

在项目根目录创建 `local.properties`（或使用 `ANDROID_HOME`）：

```properties
sdk.dir=C\:\\Users\\YourName\\AppData\\Local\\Android\\Sdk
```

**Android Studio / IDEA**：*Settings → Build Tools → Gradle → Gradle JVM* 选择 **JDK 17**。

### 编译与测试 · Compile & test

```bash
./gradlew assembleDebug
./gradlew test
```

Windows:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat test
```

安装 Debug APK：`app/build/outputs/apk/debug/app-debug.apk`

### 项目结构 · Project layout

```
app/src/main/java/com/multichessclock/
├── clock/          # ClockEngine, timing modes, TimeConfig
├── viewmodel/      # GameViewModel, preferences, setup state
├── ui/
│   ├── setup/      # New game screen
│   ├── game/       # Game screen & layouts (2p / 3–4p / 5–10p)
│   └── components/ # PlayerClockCard, TimeDisplay
└── util/           # Sound, time format, settings persistence
```

### 手工测试 · Manual QA

See [TESTING.md](TESTING.md) for the full checklist.

---

## 反馈 · Feedback

Issues and pull requests are welcome. If this project helps your games, a star on GitHub is appreciated.

如有问题或建议，欢迎提交 Issue / PR。
