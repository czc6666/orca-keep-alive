# Orca KeepAlive (LSPosed Module)

[中文说明](#中文说明) | [English](#english)

---

## 中文说明

一个极简的 **LSPosed 模块**，用于解决 [Orca Mobile](https://github.com/stablyai/orca)（`dev.orca.app`）在 Android 切到后台 **30 秒后自动断开主机连接**、每次切回都需要重新连接的问题。

### 为什么会掉线？
查看 `stablyai/orca` 源码可确认两个直接原因：
1. `mobile/src/transport/relay/mobile-relay-background-grace.ts` 中固定了 `RELAY_BACKGROUND_GRACE_MS = 30_000`（30 秒），App 切入后台满 30 秒会主动调用 `suspendRelay()` 断开连接；
2. React Native 在 Android 上退后台时会触发 `JavaTimerManager.onHostPause()` 暂停 JS 定时器，导致 Orca 内置的 15 秒探活心跳与租约续期停止。

### 本模块做了什么（仅作用 `dev.orca.app`，不碰系统框架）
1. Hook `com.facebook.react.modules.appstate.AppStateModule.onHostPause()` 与 `onWindowFocusChange(false)`，阻止发送 `background` 状态；
2. 兜底 Hook `com.facebook.react.bridge.ReactContext.emitDeviceEvent("appStateDidChange", ...)`，过滤 `background / inactive` 事件；
3. Hook `com.facebook.react.modules.core.JavaTimerManager.onHostPause()`，让后台 JS 心跳定时器继续运行。

**优点**：直接作用于官方原版 Orca APK，无需重新编译/重签名官方 App，不影响官方版本更新。

### 安装与使用
1. 从 [Releases](https://github.com/czc6666/orca-keep-alive/releases) 下载最新 `OrcaKeepAlive-v*.apk` 并安装（纯模块，无桌面图标）。
2. 打开 **LSPosed 管理器 → 模块 → 启用「Orca KeepAlive」**，作用域仅勾选 **`Orca (dev.orca.app)`**。
3. 在系统设置里将 Orca 设为「允许完全后台行为 / 不优化电池」并锁定后台任务卡片。
4. **强行停止一次 Orca 后重新打开**即可生效（无需重启手机）。
5. 可在 LSPosed 日志中搜索 `OrcaKeepAlive` 确认 Hook 成功。

### 注意事项
- 保持后台长连接会略微增加手机耗电。
- 由于 Orca 认为自身处于前台，部分仅在后台触发的系统推送通知可能减少。
- 部分国产 ROM（如 ColorOS Hans / 小米 Millet）在较长时间息屏或后台后仍可能从内核层冻结进程或网络，如遇此类情况需配合对应 ROM 的防冻结规则使用。

---

## English

A minimal **LSPosed module** that keeps [Orca Mobile](https://github.com/stablyai/orca) (`dev.orca.app`) connected in the background on rooted Android devices instead of suspending the relay after 30 seconds.

### Why it disconnects
- Orca Mobile suspends its relay after `RELAY_BACKGROUND_GRACE_MS = 30_000` when `AppState` enters `background`.
- React Native's `JavaTimerManager.onHostPause()` pauses JS timers in the background, halting Orca's built-in 15s liveness heartbeat and lease rotation.

### What this module hooks (scoped strictly to `dev.orca.app`)
- `AppStateModule.onHostPause()` & `onWindowFocusChange(false)`
- `ReactContext.emitDeviceEvent("appStateDidChange", ...)` fallback filter for `background` / `inactive`
- `JavaTimerManager.onHostPause()` to keep background JS heartbeat timers running

### Usage
1. Download the APK from [Releases](https://github.com/czc6666/orca-keep-alive/releases) and install it.
2. Enable **Orca KeepAlive** in LSPosed Manager and scope it to **Orca (`dev.orca.app`)** only.
3. Disable battery optimization for Orca in Android settings, then force-stop and reopen Orca.

### License
MIT
