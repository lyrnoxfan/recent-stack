package com.yg.recentstack;

import android.view.View;
import android.view.ViewGroup;
import android.util.SparseBooleanArray;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class Hook implements IXposedHookLoadPackage {
    private static final String TAG = "[RecentStack] ";
    private static final String TASK_VIEW = "com.android.quickstep.views.c";

    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.launcher".equals(lpparam.packageName)) return;
        ClassLoader cl = lpparam.classLoader;

        // 1) 强制开启堆叠式最近任务
        try {
            XposedHelpers.findAndHookMethod(
                "com.oplus.quickstep.common.settingsvalue.a",
                cl,
                "d",
                XC_MethodReplacement.returnConstant(Boolean.TRUE)
            );
            log("stack flag -> true");
        } catch (Throwable t) {
            log("flag hook failed: " + t);
        }

        try {
            final Class<?> fallback = XposedHelpers.findClass(
                    "com.android.quickstep.fallback.FallbackRecentsView", cl);
            final Class<?> task = XposedHelpers.findClass(TASK_VIEW, cl);
            // RMX8899: ws7.C2 clears B1 when the gesture animation ends.
            final java.lang.reflect.Field animating = fallback.getField("B1");
            XC_MethodHook order = new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    ViewGroup panel = (ViewGroup) param.thisObject;
                    if (animating.getBoolean(panel)) return;
                    int rank = 0;
                    for (int i = panel.getChildCount() - 1; i >= 0; --i) {
                        View card = panel.getChildAt(i);
                        if (task.isInstance(card)) card.setTranslationZ(100f + 10f * rank++);
                    }
                }
            };
            XposedHelpers.findAndHookMethod(fallback, "onLayout", boolean.class,
                    int.class, int.class, int.class, int.class, order);
            XposedBridge.hookAllMethods(fallback, "onStateTransitionComplete", order);

            XposedHelpers.findAndHookMethod(fallback.getSuperclass(), "B2", new XC_MethodHook() {
                @Override protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                    if (!fallback.isInstance(param.thisObject)) return;
                    ViewGroup panel = (ViewGroup) param.thisObject;
                    if (animating.getBoolean(panel) || !panel.isShown()) return;
                    // While the live app surface is visible, its snapshot is deliberately
                    // hidden. Binding it or overriding its alpha draws the app twice.
                    Object liveCard = XposedHelpers.callMethod(panel, "getRunningTaskView");
                    boolean hidingLive = Boolean.TRUE.equals(
                            XposedHelpers.callMethod(panel, "getRunningTaskTileHidden"));
                    if (hidingLive && liveCard == null) return;
                    SparseBooleanArray bound = (SparseBooleanArray)
                            XposedHelpers.getObjectField(panel, "C1");
                    for (int i = 0; i < panel.getChildCount(); ++i) {
                        View card = panel.getChildAt(i);
                        if (!task.isInstance(card) || card == liveCard) continue;
                        Object model = XposedHelpers.callMethod(card, "getTask");
                        if (model == null) continue;
                        XposedHelpers.callMethod(card, "Y", 3, true);
                        card.setAlpha(1f);
                        Object key = XposedHelpers.getObjectField(model, "key");
                        if (key != null) bound.put(XposedHelpers.getIntField(key, "id"), true);
                    }
                }
            });
            log("fallback card drawing restored");
        } catch (Throwable t) {
            log("fallback hook unavailable: " + t);
        }
    }

    private static void log(String str) {
        XposedBridge.log(TAG + str);
    }
}
