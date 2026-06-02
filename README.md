# 多人棋钟 (Multi Chess Clock)

Android 多人棋钟应用，支持 2~10 人、五种计时机制，Jetpack Compose 扁平高饱和 UI。

## 语言

- 默认语言：**简体中文（zh-CN）**
- 支持 **英文**：系统「应用语言」选 English 时使用 `values-en`
- 文案位于 `res/values`、`res/values-zh-rCN`（中文）与 `res/values-en`（英文）

## 功能

- **绝对时限**：包干，主时连续递减
- **费舍尔加秒**：每步结束加秒
- **布朗斯坦延时**：延时内不扣，超出部分换手结算
- **日式读秒**：主时 + 单次读秒 × 次数
- **加拿大读秒**：N 手 / T 秒包干，满步重置
- 自适应布局：2~4 人分屏大格；5~10 人当前玩家专区 + 其余玩家两列网格（一屏无滚动）
- 低时间秒级显示、可选滴答音与振动
- 玩家色板：[Coolors 10 色](https://coolors.co/palette/f94144-f3722c-f8961e-f9844a-f9c74f-90be6d-43aa8b-4d908e-577590-277da1)（走棋中为纯色，等待中为浅色混白）

## 构建

需 **Android SDK**（Android 14 / API 34）与 **JDK 17**（Temurin / Oracle JDK 17 均可）。

- **Gradle / 编译**：`app/build.gradle.kts` 已固定 `Java 17` + `kotlin.jvmToolchain(17)`
- **IDEA / Android Studio**：**Settings → Build Tools → Gradle → Gradle JVM** 选 **JDK 17**；**Project SDK** 亦为 17

在项目根目录创建 `local.properties`：

```properties
sdk.dir=C\:\\Users\\YourName\\AppData\\Local\\Android\\Sdk
```

或在环境变量中设置 `ANDROID_HOME`。

然后执行：

```bash
./gradlew assembleDebug
./gradlew test
```

Windows:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat test
```

## 手工测试清单

见 [TESTING.md](TESTING.md)
