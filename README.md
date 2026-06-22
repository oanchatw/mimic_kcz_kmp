# MimicKzc — Kotlin Multiplatform Port

KMP + Compose Multiplatform 重寫 `kzc-client`（Flutter）的對等實作。

## 目標平台

| 平台 | Target | Entry |
|---|---|---|
| Android | `androidTarget()` | `composeApp/src/androidMain/.../MainActivity.kt` |
| iOS | `iosX64 / iosArm64 / iosSimulatorArm64` | `iosApp/iosApp/iOSApp.swift` → `MainViewController.kt` |
| Desktop (Windows / Linux / macOS) | `jvm("desktop")` | `composeApp/src/desktopMain/.../Main.kt` |
| Web | `wasmJs` | `composeApp/src/wasmJsMain/.../Main.kt` |

## 工具鏈

- Kotlin `2.4.0`
- Compose Multiplatform `1.10.0`
- AGP `8.7+` / Gradle `8.11+`
- JVM target `17`

## 套件（核心）

詳見 `gradle/libs.versions.toml`，分區：
- **Compose**：runtime / foundation / material3 / icons / resources
- **Voyager**：navigator / transitions / koin / screenmodel / bottom-sheet
- **Koin**：core / compose / compose-viewmodel / android
- **Ktor**：core / content-negotiation / logging / websockets + 平台 engine（OkHttp / Darwin / Java / Js）
- **Krossbow**：STOMP-core / kxserialization-json / websocket-ktor / websocket-sockjs
- **Multiplatform Settings**：SharedPrefs / NSUserDefaults / Preferences / localStorage 統一 KV
- **kotlinx**：coroutines / serialization-json / datetime
- **Decimal**：`ionspin/kotlin-bignum`
- **Logging**：`co.touchlab:kermit`
- **UUID**：`com.benasher44:uuid`
- **Image**：`io.coil-kt.coil3:coil-compose` + ktor3 fetcher
- **Charts**：`io.github.koalaplot:koalaplot-core`
- **JCEF (desktop WebView)**：`dev.datlag:kcef`

## 怎麼跑

### Android
```bash
./gradlew :composeApp:installDebug
```

### iOS
```bash
open iosApp/iosApp.xcworkspace   # (or .xcodeproj)
# build & run on simulator / device
```

> 第一次 build iOS 之前要先跑 `./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`
> 或在 Xcode 加 Build Phase script。

### Desktop（Windows / Linux / macOS）
```bash
./gradlew :composeApp:run                 # Dev run
./gradlew :composeApp:packageDistributionForCurrentOS  # 打包 .dmg / .msi / .deb
```

### Web (Wasm)
```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun   # Dev server
./gradlew :composeApp:wasmJsBrowserDistribution     # Production bundle
```

## 模組結構（單 module）

```
composeApp/
├── build.gradle.kts
└── src/
    ├── commonMain/              ← 99% UI + 業務邏輯
    │   └── kotlin/com/kzc/mimic/
    │       ├── App.kt           ← Voyager root + Theme
    │       ├── di/              ← Koin module
    │       ├── env/             ← compile-time constants
    │       ├── i18n/            ← en / zh / zhTW maps + .tr()
    │       ├── storage/         ← Settings wrapper (expect)
    │       ├── theme/           ← AppColors / StaticColors / AppTheme
    │       ├── widgets/         ← CScaffold / CButton / ...
    │       └── pages/
    │           ├── splash/
    │           └── lobby/
    ├── androidMain/             ← MainActivity + KzcApp + Storage.actual
    ├── iosMain/                 ← MainViewController + Storage.actual
    ├── desktopMain/             ← Main.kt + Storage.actual
    └── wasmJsMain/              ← Main.kt + Storage.actual + index.html
```

## 已完成 / 待補

### ✅ 已完成（v0.0.1 骨架）
- 5 平台 build 配置
- Compose / Voyager / Koin / Ktor / Krossbow / Settings 依賴宣告
- Theme 系統（AppColors + StaticColors + AppTheme）
- i18n 系統（en / zh / zhTW + `.tr()` extension）
- Storage（multiplatform Settings + 4 平台 actual）
- DI module（Koin + Storage 註冊）
- Splash → Lobby Voyager 流
- 平台 entry points

### 🚧 待補（依優先序）
1. **Ktor REST client**（KzcClient + 各 API endpoint）
2. **Repo**（cross-page state subjects）
3. **Krossbow WsHub + WsStompService + sealed WsInbound / WsOutbound**
4. **Auth flow**（Login / Register / Auth dialog）
5. **Lobby chrome**：sidebar、top bar、game grid、入口圓鈕
6. **WebView expect/actual**（Android WebView / WKWebView / JCEF / HTMLIframeElement）
7. **Member Center / Agent dialog / Chat dialog / 公告**
8. **`flutter_screenutil` 932×430 fixed-canvas scale 機制**
9. **Orientation lock**（Android + iOS）
10. **PRD 對齊**：分批移植各 panel

## 從 Flutter 來的人懶人對照

| Flutter | KMP |
|---|---|
| `getIt<T>()` | `get<T>()` (Koin) |
| `BehaviorSubject<T>.seeded(x)` | `MutableStateFlow(x)` |
| `Stream<T>` | `Flow<T>` |
| `Rx.combineLatest2/3` | `combine(f1, f2)` |
| `appRouter.pushByEnum(...)` | `navigator.push(XxxScreen())` |
| `showCDialog(child:)` | Compose `Dialog { ... }` 配 state flag |
| `'Login'.locale` | `"Login".tr()` |
| `.w` / `.sp`（ScreenUtil）| 自寫 extension on `Dp` / `TextUnit`（v1 還沒做） |
| `@JsonSerializable` | `@Serializable` |
| `@RestApi` retrofit | 手寫 Ktor ext functions |
| `sealed class WsInbound` | 同名 sealed class |
| `expect / actual` | 同上 |
