package dev.czc.orcakeepalive;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {
    private static final String TARGET_PKG = "dev.orca.app";
    private static final String TAG = "[OrcaKeepAlive] ";

    @Override
    public void handleLoadPackage(final XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PKG.equals(lpparam.packageName)) {
            return;
        }
        XposedBridge.log(TAG + "Loaded into " + lpparam.packageName + " (" + lpparam.processName + ")");
        ClassLoader cl = lpparam.classLoader;

        // 1. Suppress AppStateModule.onHostPause() so JS never receives "background" (prevents 30s suspendRelay)
        try {
            XposedHelpers.findAndHookMethod(
                "com.facebook.react.modules.appstate.AppStateModule",
                cl,
                "onHostPause",
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        XposedBridge.log(TAG + "Blocked AppStateModule.onHostPause()");
                        param.setResult(null);
                    }
                }
            );
            XposedBridge.log(TAG + "Hooked AppStateModule.onHostPause");
        } catch (Throwable t) {
            XposedBridge.log(TAG + "AppStateModule.onHostPause hook failed: " + t);
        }

        // 2. Suppress AppStateModule.onWindowFocusChange(false)
        try {
            XposedHelpers.findAndHookMethod(
                "com.facebook.react.modules.appstate.AppStateModule",
                cl,
                "onWindowFocusChange",
                boolean.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        if (Boolean.FALSE.equals(param.args[0])) {
                            param.setResult(null);
                        }
                    }
                }
            );
            XposedBridge.log(TAG + "Hooked AppStateModule.onWindowFocusChange");
        } catch (Throwable t) {
            XposedBridge.log(TAG + "AppStateModule.onWindowFocusChange hook failed: " + t);
        }

        // 3. Fallback guard: block ReactContext.emitDeviceEvent("appStateDidChange", background/inactive)
        try {
            XposedHelpers.findAndHookMethod(
                "com.facebook.react.bridge.ReactContext",
                cl,
                "emitDeviceEvent",
                String.class,
                Object.class,
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        String eventName = (String) param.args[0];
                        if (!"appStateDidChange".equals(eventName) || param.args[1] == null) {
                            return;
                        }
                        String state = null;
                        try {
                            Object s = XposedHelpers.callMethod(param.args[1], "getString", "app_state");
                            if (s != null) {
                                state = String.valueOf(s).toLowerCase();
                            }
                        } catch (Throwable ignored) {
                            state = String.valueOf(param.args[1]).toLowerCase();
                        }
                        if (state != null && (state.contains("background") || state.contains("inactive"))) {
                            XposedBridge.log(TAG + "Blocked emitDeviceEvent appStateDidChange=" + state);
                            param.setResult(null);
                        }
                    }
                }
            );
            XposedBridge.log(TAG + "Hooked ReactContext.emitDeviceEvent");
        } catch (Throwable t) {
            XposedBridge.log(TAG + "ReactContext.emitDeviceEvent hook failed: " + t);
        }

        // 4. Keep React Native JS timers ticking in background so Orca's 15s heartbeat & lease rotation continue
        try {
            XposedHelpers.findAndHookMethod(
                "com.facebook.react.modules.core.JavaTimerManager",
                cl,
                "onHostPause",
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        XposedBridge.log(TAG + "Blocked JavaTimerManager.onHostPause()");
                        param.setResult(null);
                    }
                }
            );
            XposedBridge.log(TAG + "Hooked JavaTimerManager.onHostPause");
        } catch (Throwable t) {
            XposedBridge.log(TAG + "JavaTimerManager.onHostPause hook failed: " + t);
        }
    }
}
