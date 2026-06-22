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

### ✅ 已完成（v0.0.2）

**基礎**
- 5 平台 build 配置（Android / iOS×3 / Desktop JVM / Wasm Web）
- Compose / Voyager / Koin / Ktor / Krossbow / Settings 依賴宣告
- Theme 系統（StaticColors / AppColors / AppTheme + CompositionLocal）
- i18n 系統（en / zh / zhTW + `.tr()` extension，覆蓋 lobby + auth 用字）
- Storage（multiplatform Settings + 4 平台 actual）
- DI module（Koin：Storage / HttpClient / KzcClient / Repo / WsHub）
- **DesignCanvas 932×430 letter-box scaler**（對應 Flutter `flutter_screenutil`）
- **字型：Montserrat（英）+ HarmonyOSSansSC（中）**（從原專案直接複製過去）
- **89 個 PNG/SVG 資產全複製到 composeResources/drawable**

**網路層**
- Ktor `HttpClient` + 雙 interceptor（Auth header / 401-403 →
  `AppStateBus.loginFail`）
- `KzcClient` 5 隻 endpoint：`POST /auth/login` / `register` / `logout`、
  `GET /member/me` / `wallet/balance` / `config/public`
- `Repo` cross-page state（user / member / wallet / chatUnread / publicConfig）
  + login / register / logout / loadX 方法、401 自動清 local auth
- envelope models：`ApiResponse<T>` / `SimpleResponse` / `PageResult<T>` /
  `LoginVO` / `MemberVO` / `WalletVO` / `PublicConfigVO`

**WebSocket**
- `WsHub` singleton + STOMP（Krossbow）+ 重連退避 + reconnect attach 監聽
  `Repo.isLogin`
- sealed `WsInbound` 10 個 subtype（peer / group / system / site
  notification / unread tick / read receipt / room dismissed /
  publish error / presence change / unknown）+ `WsInbound.parse(body)`
- sealed `WsOutbound`（RoomMessage）
- `WsSubscription` 模組隔離訂閱（feature ctrl 各自 createSubscription /
  dispose）

**UI（按 Flutter 1:1 對應 + PNG 資產）**
- **SplashScreen** — `loading_bg.png` + 漸層 + 「即將進入遊戲大廳」+ 三顆
  跳動 dots（sin 鐘形軌跡）
- **LobbyBackground** — `img_lobby_bg.png` 全屏
- **LobbyTopBar** — `img_lobby_logo.png` + 下載 / 公告 / 設定三圓鈕
  （PNG 直接當按鈕）
- **LobbyRoundIconButton** — `painterResource(asset)` + 未讀紅泡（99+）+
  WS 斷線 cloud-off + 可選下方 caption
- **LobbySidebar** — 寬度動畫 73 ↔ 152；item bg PNG（未選 / 選中）+ 收 /
  展按鈕（`img_menu_close_bg` / `img_menu_extend_bg`）
- **LobbyBottomBar** — 木板 `img_footer_bg`（左右兩段）+ 上凸 SHOP 捲軸 +
  FAVORITE medallion + 客服 / 聊天圓鈕 + 會員資訊 chip
- **LobbyShopPlaque** — `img_shop_bg.png` 存款捲軸 + 紅字 DEPOSIT label
- **LobbyFavoriteButton** — `img_favorite_bg.png` 玉牌愛心 + FAVORITE label
- **LobbyMemberInfo** — 訪客時 Login 牌匾 / 登入時 帳號 + 刷新 + 元寶 + 餘額框；
  共用頭像 + 提款鈕
- **LobbyChatButton** — 聊天圓鈕 + 未讀 + 斷線
- **GameCard** — `img_game_bg.png` 木質金邊外框 + `img_game_mask` 底部漸層 +
  HOT / NEW 徽章 + 收藏愛心（未連網時 cover 用 placeholder gradient）
- **GameGrid** — 5 欄 grid（v1 用 grid；原 Flutter 是 carousel + page indicator）

**Dialog 系統**
- **DialogHost** + `DialogManager.show / dismiss / clear` — 對應 Flutter
  SmartDialog stack-based overlay
- **CDialogFrame** — `img_dialog_sm/md/lg.png` 三種尺寸外框 + 標題 + X 關閉
- **CInputter** — 輸入框（parchment / panel-maroon 兩種 fill）
- **CButton** — 五種類型（primary / secondary / outline / action / disable），
  支援 `onClick = null` 自動 disable
- **AuthDialog** — Login / Register 兩 tab，串到 `Repo.login / register`，
  錯誤訊息 + busy + success 自動關閉

### ✅ 已完成（v0.0.8）

**GamePlay + WebView routing**
- `GamePlayScreen(url)` Voyager screen — 全屏 `IframeView` + 右上角紅圓 X 返回鈕
- 不套 `DesignCanvas` letter-box（第三方遊戲頁有自己的縮放）
- LobbyCtrl 加 `suspend fun fetchGameUrl(gameId)`
- GameGrid `onLaunch` 串到 `nav.push(GamePlayScreen(url))`

**GameCard 雙層 stroke + 漸層 fill 標題**
- 新 `StrokedGradientText` widget：
  - 下層：`Text` 走 `drawStyle = Stroke(width, join = Round)` 描邊（深咖 `#1F0F08`）+ shadow
  - 上層：`Text(color = White)` + `Modifier.drawWithContent { drawRect(brush, BlendMode.SrcIn) }`
    把字面 alpha 換成線性漸層（底部金橘 `#F4A748` → 上半米黃 `#EDD7A8`）
- GameCard 標題替換完成

**Splash cover 預載**
- `warmGameCovers(client, imageLoader, platformContext, limit=30)`
  - 推薦 + 一般 兩條 game list 並行抓 → 收 cover URL set
  - 用 `SingletonImageLoader.get(...).execute(ImageRequest(...))` 批次預載到
    Coil memory cache；6 秒整批 timeout
- 跟 `delay(1500)` 並行 — 一定看到 1.5 秒文案 + 預載完才切 Lobby

**Deposit 真實提交**
- KzcClient 加 `getPaymentChannels(direction)` + 對應 `PaymentChannelVO`
- MemberCenterCtrl 加 `depositChannels` StateFlow + `loadDepositChannels()` +
  `submitDeposit(amount, channelId)`
- DepositPanel 重寫：
  - 進入時 `loadDepositChannels()`，默認選第一個
  - Channel row 列表（active 米黃凸出、HOT 標籤）
  - amount 輸入 + Confirm → 真實打 `createDeposit`
  - busy / error / `Deposit submitted (#orderNo)` 三態反饋

**Chat contacts tree（公眾號 / 上級 / 我的群組 / 下級）**
- ChatCtrl 加 `contacts: StateFlow<ContactsBundleVO?>` + `loadContacts()` /
  `loadContactsAsync()`（fire-and-forget）
- `ContactsPanel(ctrl)` 重寫成 4 段 `AnimatedVisibility` accordion
- ContactRow / GroupRow — 頭像 + 名稱 + 在線綠點 + 未讀紅泡（99+ 上限）

**iOS WKWebView actual**
- `UIKitView` 包 `WKWebView`，`loadRequest(NSURLRequest)`
- `update` 偵測 URL 改變才重新 load

**Desktop JCEF actual**
- `KCEF.newClientOrNullBlocking()` → `KCEFBrowser` → `Content { ... }` Composable
- `Main.kt` 啟動時背景 `KCEF.init { installDir(~/.kcef) }`（首次 ~150 MB
  下載；進度走 `co.touchlab:kermit` log）
- App close 時 `KCEF.disposeBlocking()`

### ✅ 已完成（v0.0.7）

**GameGrid 改成橫向 carousel（修正）**
- 原 Flutter 是 **`ListView.separated(scrollDirection: Axis.horizontal)`**，不是
  `GridView`；我之前用 `LazyVerticalGrid` 走 vertical drag 是錯的
- Compose 改用 `LazyRow`：高跟著容器、卡片寬由 `aspectRatio(173/268)` 在
  `GameCard` 內導出、separator 8.dp、padding 左右 21.dp / 上下 4.dp
- 兩側 fade 沒入遮罩 — `Modifier.drawWithContent` + `BlendMode.DstIn` +
  四 stops 線性漸層：
  - 左已 scroll → 左 20.dp 透明（內容淡入）
  - 右還有卡片 → 右 20.dp 透明（內容淡出）
- 用 `derivedStateOf` 從 `listState.layoutInfo` 推斷 `hasHead` / `hasTail`，
  避免每次 frame 都 recompose 整個 LazyRow
- 空狀態 — icon + "No data"，icon 按 category 切（收藏 → 愛心 / 其他 → 收件匣）

### ✅ 已完成（v0.0.6）

**Lobby 真實 API**
- `LobbyCtrl.bindClient(...)` 在 LobbyScreen 第一次掛時注入；自動觸發
  `loadGames()` + `loadCategories()`
- favorite toggle — 樂觀更新 + 後端確認，失敗自動回滾
- 切「收藏」分類自動 `loadFavorites()`
- GameCard 後端 cover 走 **Coil 3 `AsyncImage`**，透過 `String?.fullImageUrl`
  ext 把相對路徑展成完整 URL（對應 Flutter `image_url_ext.dart`）

**Settings PopupMenu**
- 齒輪改成 `LobbyMenuDropdown` — 三項：Help Center / Agent Center / Settings
- 代理只在 `member.agentLevel > 0` 時顯示（gated）

**Withdrawal / AccountRecords panel 真實串**
- WithdrawalPanel — 表單 + 近期紀錄分頁清單（接 `getWithdrawOrders`）
- AccountRecordsPanel — 三子頁（Transactions / Deposits / Withdrawals），各接
  `getTransactions` / `getDepositOrders` / `getWithdrawOrders`，含 wire-coded
  enum 對應的 color（succeeded 綠 / failed 紅）
- 共用 `RecordTable` 元件（HeaderRow / BodyRow / HeaderCell / BodyCell）+
  共用 `formatTime` / `formatMoney`

**Agent panel 五個全串真 API**
- `AgentCtrl` 加 `agentInfo` / `selfRebateRates` / `inviteLinks` / `teamStats`
  + 三條分頁 fetcher（`teamMembersApiStream` / `teamGameRecordsApiStream` /
  `teamProfitApiStream`）
- AccountPanel：代理資料 + 自己 rebate rates + 邀請鏈結列表
- TeamUsersPanel：分頁表（Username / Layer / Online / Deposit / Withdraw / Bet）
- TeamStatsPanel：8 個 KPI cards 兩排（Direct / Total / New / Active +
  Deposit / Withdraw / Bet / Commission）
- TeamGamesPanel：分頁表（Time / User / Game / Merchant / Bet / Net）
- TeamReportPanel：分頁表（User / Deposit / Withdraw / Bet / Net / Commission）

**IframeView expect/actual**
- commonMain `@Composable expect fun IframeView(url, modifier)`
- Android actual = `WebView`（javaScriptEnabled + domStorageEnabled）
- iOS actual = placeholder（TODO：UIKitView 包 `WKWebView`）
- Desktop actual = placeholder（TODO：JCEF `KCEFBrowser` + `KCEF.initBlocking`）
- Wasm actual = placeholder（TODO：JS interop 把 `<iframe>` overlay 在 Canvas 上）

**CustomerService / Download dialog**
- 都用 `IframeView` 嵌入，cs URL 從 `Repo.publicConfig.csUrl`
- 入口串好：底部客服圓鈕 / top bar 下載圓鈕

### ✅ 已完成（v0.0.5）

**Wire-coded enums（對應 Flutter `lib/enum/api_enums.dart` + 各 `*_status.dart`）**
- AccountType / MemberStatus / KycStatus
- TxType（會員端 6 碼）/ TeamTxType（代理端 13 碼）
- DepositStatus / WithdrawStatus / InviteLinkStatus
- CommissionStatus / CommissionPeriodType
- GameListStatus / GameDevice / GameTransferProcessStatus
- PromotionFilter / PaymentDirection / PaymentChannelForm / PaymentMethodStatus / FeeType

每個都帶 `code` / `label` + `fromCode(...)` 容錯解析（`when` expression）。

**CStreamPageListView<T>**
- 對應 Flutter 同名 widget — ctrl 的 `MutableStateFlow<PageFetcher<T>?>` 是唯一觸發點
- 自動分頁（滾到底自動加載下一頁）
- LoadingFooter / RetryFooter / EmptyHint
- 新 fetcher closure 推進來會重置到第 1 頁

**DateRangeFilter / DateRangeDropdown / DateRangeDisplay**
- 8 個預設（today / yesterday / thisWeek / lastWeek / thisMonth / lastMonth / last30 / last90）+ custom
- `DateRangePreset.rangeFor(today)` → `DateRange` 含 `startYMdHms` / `endYMdHms`（自動補 00:00:00 / 23:59:59）
- `DateRangeFilter` panel-side 狀態 holder

**BetRecordsPanel — 第一個串真 API 的範例**
- MemberCenterCtrl 加 `betRecordsApiStream: MutableStateFlow<PageFetcher<BetRecordVO>?>`
- `applyBetRecordsFilter(...)` 推新 fetcher → CStreamPageListView 重置 + 抓 page 1
- Search 按鈕觸發 reload，dropdown / preset 只 setState（與 Flutter 規則一致）
- 6 欄 table：Time / Game / Merchant / Bet / Win / Net（Net 正綠負紅）

**三個小 dialog**
- **AnnouncementDialog** — 左 list（從 `/announcement/list` 拉）+ 右 body，未讀紅點
- **SettingDialog** — 語系 3 選 1（en / 簡 / 繁，立即套 `Repo.setLocale`）+ Logout（已登入時）
- **HelpCenterDialog** — 8 個 section（about us / deposit / withdrawal / games / terms / privacy / FAQ / responsible），左 list 右 body
- 入口串好：top bar 公告鈕 → Announcement、top bar 齒輪 → Setting

**剩下的 lobby 特效**
- **InkBloomReveal**（`Modifier.inkBloomReveal`） — Sidebar 選中入場墨暈綻放（`BlendMode.DstIn` + radialGradient + Animatable）
- **HeartBurst** — GameCard 收藏成立時周圍 7 顆心向外飛 + 縮小淡出（Canvas Path 自繪愛心 + easeOut）

### ✅ 已完成（v0.0.4）

**WebSocket — SockJS 適配**
- **`StompWebSocketClient.expect/actual`** — 後端 `/ws/chat` 是 Spring **SockJS** endpoint，不是裸 WS（裸 WS 上游會 403）。
  - Desktop (JVM) / Android → `SockJSClient`（krossbow-websocket-sockjs，Spring sockjs-client）
  - iOS / wasm → 暫 fallback 裸 `KtorWebSocketClient`（要連 production 需 a) backend 開純 WS endpoint，或 b) 自己手寫 SockJS handshake — `GET /info` + 升級 `/{server}/{session}/websocket`）
- WsHub 改用 `provideStompWebSocketClient()` 替換原 `KtorWebSocketClient`。

**REST endpoints — ~30 個全補**
- Auth: login / register / logout / **changePassword**
- Member: getMyInfo
- Wallet: getBalance / **getTurnover** / **getTransactions**
- Deposit: **createDeposit** / **getDepositOrders**
- Withdraw: **applyWithdraw** / **getWithdrawOrders**
- Game: **getGameCategories** / **getGameMerchants** / **getGameList** / **searchGames** / **getGameUrl** / **add/removeFavorite** / **getFavorites** / **getBetRecords**
- Chat: **getChatUnread** / **getRooms** / **getRoomMessages** / **sendRoomMessage** / **sendPeerMessage** / **markRoomRead** / **getContacts** / **getMyGroups**
- Announcement: **getAnnouncements** / **getAnnouncementUnreadCount** / **markAnnouncementRead** / **getNotifications**
- Agent: **getAgentInfo** / **getAgentSelfRebateRates** / **getAgentReferrals** / **registerDownline** / **listInviteLinks** / **getTeamStats** / **getTeamMembers** / **getTeamGameRecords** / **getTeamProfitReport** / **getTeamTransactions**
- Config: getPublicConfig

**對應 VO**
- `chat/`: RoomVO / RoomMessageVO / ChatContactVO / ChatGroupSummaryVO / ContactsBundleVO
- `wallet/`: TransactionVO / DepositOrderVO / WithdrawOrderVO / TurnoverSummaryVO
- `game/`: GameCategoryVO / GameMerchantVO / GameListVO / GameUrlResponse / BetRecordVO
- `agent/`: AgentInfoVO / AgentSelfRebateRateVO / TeamStatsVO / TeamMemberVO / TeamMemberPageVO / TeamProfitVO / TeamTransactionVO / TeamGameRecordVO / InviteLinkVO / AgentReferralVO
- `announcement/`: AnnouncementVO / SiteNotificationVO / AnnouncementUnreadCountVO

**Request bodies**: CreateDepositRequest / ApplyWithdrawRequest / SendRoomMessageRequest / SendPeerMessageRequest / RegisterDownlineRequest / ChangePasswordRequest

**Repo 補**
- `refreshChatUnread()` — `/chat/unread` 串到 chatUnread Flow
- LobbyScreen WS open 時補拉一次

### ✅ 已完成（v0.0.3）

**Dialog 系統 — 三大主 dialog 殼 + 入口串好**
- **MemberCenter dialog**（左 rail + 右 pane + 6 個 panel）— MyAccount 串到 Repo.member 顯示真實資料；Deposit 有 method tab + amount + channel placeholder；其他 4 panel 殼 + TODO
- **AgentCenter dialog**（5 個 tab × placeholder panel）— PRD §2-7 對齊 tab list
- **Chat dialog**（top tab + master/detail + LazyColumn 訊息）— ChatCtrl 訂閱 WsHub 8 條流；sendText 樂觀插入 pending + WS publish；mock conversations + mock messages

**共用元件**
- **CTabList<T>** — Member/Agent/Setting 共用左 rail（active 米黃、inactive 暗棕、active 突出 13.dp、subtitle / trailing slot）
- **MemberSectionTitle** — 綠寶石 dot + 金字 heading（用 `icon_section_dot.png`）

**Lobby 特效（v0.0.2 省略的全部補上）**
- **TapScale**（`Modifier.tapScale`）— 點下 0.96 → 回彈 1.0
- **DebounceClickable**（`Modifier.debounceClickable`）— 450ms 重複點擊忽略
- **TapScaleDebounced** — 合用版（圓鈕 / 卡片用）
- **ShimmerSweep**（`Modifier.shimmerSweep`）— BlendMode.SrcAtop 斜掃亮帶，GameCard NEW 徽章用
- **SparkleOverlay** — 7 顆隨機四芒星閃爍，SHOP 捲軸用
- **CometBorder** — `PathMeasure.getPosition` 沿圓角矩形邊框 16 顆粒子等線速繞圈（Sidebar 選中 item）+ 頭部三層柔光

**Lobby 串入**
- Member chip 點擊 → MemberCenter / Auth
- SHOP 點擊 → MemberCenter (deposit) / Auth
- 提款鈕 → MemberCenter (withdrawal)
- 客服 / 聊天 點擊 → Chat dialog / Auth
- 設定齒輪 → Agent dialog（暫代）

### ⚠️ 還沒做（v0.0.3 後續）

下面這些 panel 是 placeholder 殼，需要分別補：
- **MemberCenter**：Withdrawal 表單（銀行卡 + 流水檢驗）、BetRecords / AccountRecords / ProfitLoss（要先有 `CStreamPageListView<T>` + `DateRangeFilter`）
- **AgentCenter**：所有 5 panel 真實內容（最重 — 完整代理體系涉及 register-downline + invite-link + team-members + team-stats + team-game-records + team-profit-report）
- **Chat**：contacts tree（公眾號 / 上級 / 群組 / 下級 accordion）、圖片附件、emoji picker、創建群組 / 群發子對話
- **Announcement / Setting / HelpCenter / CustomerService / Download dialog**
- **GamePlay + WebView expect/actual**

### ⚠️ 為了 v0.0.2 範圍刻意省略的視覺效果（要動 Compose Canvas / 自繪）
這幾個原 Flutter 自繪 / 著色器特效在 KMP 是 Canvas + Shader 工程，先用簡化
版替代，後續一條一條補齊：

| Effect | 原 Flutter 位置 | 簡化版做法 | 復原成本 |
|---|---|---|---|
| Sidebar 「墨暈綻放」radial reveal | `_SidebarItem._selectedLayer` | **直接切圖**（流光已補，墨暈未補）| v0.0.3 仍待補 — `BlendMode.DstIn` + radialGradient |
| Sidebar 「彗星尾流光描邊」16 顆粒子常駐繞圈 | `_RunningBorder._CometBorderPainter` | ✅ **v0.0.3 已補**（`CometBorder`） | — |
| `TapScale`（點擊下壓 0.96 回彈）| `widgets/effects/tap_scale.dart` | ✅ **v0.0.3 已補**（`Modifier.tapScale`） | — |
| `DebounceInkWell` | `widgets/debounce_inkwell.dart` | ✅ **v0.0.3 已補**（`Modifier.debounceClickable` + `tapScaleDebounced`） | — |
| `ShimmerSweep`（NEW 徽章閃光帶）| `widgets/effects/shimmer_sweep.dart` | ✅ **v0.0.3 已補**（`Modifier.shimmerSweep`） | — |
| 收藏愛心按讚爆裂（7 顆心向外飛）| `_HeartButtonState._burst` | 沒做 | 中 — Canvas + transform |
| GameCard 標題雙層 stroke + ShaderMask 漸層 fill | `_StrokedGameTitle` | 單層金字 | 中 — drawText with stroke + ShaderMask |
| SHOP 捲軸 7 顆閃爍星 SparkleOverlay | `widgets/effects/sparkle_overlay.dart` | ✅ **v0.0.3 已補**（`SparkleOverlay`） | — |
| Lobby cover image precache | `splash_page.dart::imageWarm` | 拿掉 | 中 — 跑 Coil ImageLoader.execute |

### 🚧 還沒做的整套模組（依優先序）

1. **MemberCenter dialog**（8 個 tab × 多 panel：個人資料 / 存款 / 提款 / 帳變 / 投注 / 損益 / 收支記錄 / 變更密碼）
2. **AgentCenter dialog**（5 個 tab：account / team users / team report / team ledger / team games）
3. **Chat dialog**（top tab + master/detail，conversation list + contacts accordion）
4. **Announcement dialog**（左 list + 右 body）
5. **Help Center dialog**（8 chapter，sealed `HelpBlock` heading / paragraph / bullets）
6. **Setting dialog**（音效 / 語系 / 切帳 / 登出）
7. **CustomerService / Download dialog**（iframe / WebView）
8. **GamePlay page** + WebView expect/actual（Android WebView / WKWebView / JCEF / HTMLIframeElement）
9. **CStreamPageListView<T>**（分頁清單元件，對應 Flutter 同名）+ `DateRangeFilter` / `DateRangeDropdown` / `DateRangeDisplay`
10. **Orientation lock service**（Android + iOS）
11. **lobby 真實 API 接線**（`/game/list` / `/game/categories?showInMainMenu=true` / `/chat/unread`）
12. **遊戲商 picker dialog**、**搜尋頁 search_page**
13. **enums 大全**：WithdrawStatus / DepositStatus / TxType / AccountType / ApiGameCategory / GameDevice / KycStatus / InviteLinkStatus / CommissionStatus / FeeType / PaymentDirection / PaymentChannelForm / TeamTxType...
14. **更多 request / response models**（每個 endpoint 一份）
15. **所有 panel 的 `ui_state/` transformer 純函數**（KPI grids / report / KPI cards）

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
| `.w` / `.sp`（ScreenUtil）| `DesignCanvas` 932×430 letter-box scaler（覆蓋整棵 Voyager 樹）|
| `@JsonSerializable` | `@Serializable` |
| `@RestApi` retrofit | 手寫 Ktor ext functions |
| `sealed class WsInbound` | 同名 sealed class |
| `expect / actual` | 同上 |
