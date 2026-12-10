# Orca KeepAlive (LSPosed Module)

[中文说明](#中文说明) | [English](#english)

---

## 中文说明

一个极简的 **LSPosed 模块**，用于解决 [Orca Mobile](https://github.com/stablyai/orca)（`dev.orca.app`）在 Android 切到后台约 **30 秒后自动断开主机连接**、每次切回都需要重新连接的问题。

### 为什么会掉线？
查看 `stablyai/orca` 源码可确认两个直接原因：
1. `mobile/src/transport/relay/mobile-relay-background-grace.ts` 中固定了 `RELAY_BACKGROUND_GRACE_MS = 30_000`（30 秒），App 切入后台满 30 秒会主动调用 `suspendRelay()` 断开中转连接；
2. React Native 在 Android 上退后台时会触发 `JavaTimerManager.onHostPause()` 暂停 JS 定时器，导致 Orca 内置的 15 秒探活心跳与租约续期停止。

### 本模块做了什么（仅作用 `dev.orca.app`，不碰系统框架）
1. Hook `com.facebook.react.modules.appstate.AppStateModule.onHostPause()` 与 `onWindowFocusChange(false)`，阻止发送 `background` 状态；
2. 兜底 Hook `com.facebook.react.bridge.ReactContext.emitDeviceEvent("appStateDidChange", ...)`，过滤 `background / inactive` 事件；
3. Hook `com.facebook.react.modules.core.JavaTimerManager.onHostPause()`，让后台 JS 心跳定时器继续运行。

**优点**：直接作用于官方原版 Orca APK，无需重新编译/重签名官方 App，不影响官方版本更新，也无需关闭系统全局「暂停执行已缓存的应用」。

### 实测记录（Verified Test Report）
| 项目 | 实测详情 |
| --- | --- |
| **测试机型** | 一加 13（OnePlus 13） |
| **系统版本** | ColorOS 16（Android 16，已 Root + LSPosed） |
| **系统配合设置** | 仅对 Orca 关闭电池优化 / 允许完全后台行为 + 多任务锁卡片（未关开发者选项全局缓存冻结、未装额外第三方墓碑模块） |
| **实测场景与结果** | 1. **亮屏切后台 3 分钟**（切桌面与其他 App 正常使用）→ 切回 Orca 连接保持在线，无重连。<br>2. **10+ 分钟混合实测**（切后台使用其他 App 数分钟 + 在其他 App 界面锁屏息屏数分钟后亮屏返回）→ 切回 Orca 连接依然保持在线，零断开重连。 |

### 版本选择（Releases 同时提供两版，核心 Hook 完全一致）
从 [Releases](https://github.com/czc6666/orca-keep-alive/releases) 按个人喜好二选一即可：
- **`OrcaKeepAlive-v1.1.0-headless.apk`（无图标极简版）**：安装后不在桌面生成图标（安装时系统提示“无启动图标”属正常现象），在 LSPosed 模块列表里可见，适合追求桌面干净的用户。
- **`OrcaKeepAlive-v1.1.0-launcher.apk`（带图标版）**：安装后在桌面显示专属图标，点击可查看 Orca 检测状态、启用步骤及一键打开 Orca。

> 注：两版使用同一包名 `dev.czc.orcakeepalive`，切换版本前先卸载旧版再安装即可。

### 安装与使用
1. 从 [Releases](https://github.com/czc6666/orca-keep-alive/releases) 下载对应版本的 APK 安装。
2. 打开 **LSPosed 管理器 → 模块 → 启用「Orca KeepAlive」**，作用域仅勾选 **`Orca (dev.orca.app)`**。
3. 在系统电池设置里将 Orca 设为「允许完全后台行为 / 不优化电池」，并在多任务界面锁定 Orca 卡片。
4. **强行停止一次 Orca 后重新打开**即可生效（无需重启手机）。
5. 可在 LSPosed 日志中搜索 `OrcaKeepAlive` 确认 4 条 `Hooked ...` 日志。

### 注意事项
- 保持后台长连接会略微增加手机耗电。
- 由于 Orca 认为自身处于前台，部分仅在后台触发的系统推送通知可能减少。
- 不同手机 ROM 对长时间息屏后的后台网络管控策略不同，如在极端长时间息屏后仍被系统内核冻结，可配合对应 ROM 的单应用防冻结白名单。

---

## English

A minimal **LSPosed module** that keeps [Orca Mobile](https://github.com/stablyai/orca) (`dev.orca.app`) connected in the background on rooted Android devices instead of suspending the relay after ~30 seconds.

### Why it disconnects
- Orca Mobile suspends its relay after `RELAY_BACKGROUND_GRACE_MS = 30_000` when `AppState` enters `background`.
- React Native's `JavaTimerManager.onHostPause()` pauses JS timers in the background, halting Orca's built-in 15s liveness heartbeat and lease rotation.

### What this module hooks (scoped strictly to `dev.orca.app`)
- `AppStateModule.onHostPause()` & `onWindowFocusChange(false)`
- `ReactContext.emitDeviceEvent("appStateDidChange", ...)` fallback filter for `background` / `inactive`
- `JavaTimerManager.onHostPause()` to keep background JS heartbeat timers running

### Verified Real-World Test
- **Device / OS**: OnePlus 13 · ColorOS 16 (Android 16, Root + LSPosed)
- **Settings**: Battery optimization disabled & recents locked for Orca only (no global developer-option freezer tweaks, no extra third-party freezer modules)
- **Result**: Verified **10+ minutes** of mixed app switching + several minutes of screen-off lock screen; returning to Orca stays connected immediately with zero reconnect delay.

### Release Flavors
Both flavors share identical hook logic (`dev.czc.orcakeepalive`) and include a custom adaptive module icon:
- **`OrcaKeepAlive-v1.1.0-headless.apk`**: Pure LSPosed module with no launcher icon.
- **`OrcaKeepAlive-v1.1.0-launcher.apk`**: Includes a desktop launcher icon & minimalist status/guide screen.

### Usage
1. Download your preferred APK from [Releases](https://github.com/czc6666/orca-keep-alive/releases) and install it.
2. Enable **Orca KeepAlive** in LSPosed Manager and scope it to **Orca (`dev.orca.app`)** only.
3. Disable battery optimization for Orca, lock it in Recents, then force-stop and reopen Orca.

### License
MIT
