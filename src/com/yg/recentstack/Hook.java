package com.yg.recentstack;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodReplacement;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage.LoadPackageParam;

public class Hook implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(LoadPackageParam lpparam) throws Throwable {
        if (!"com.android.launcher".equals(lpparam.packageName)) return;
        try {
            XposedHelpers.findAndHookMethod(
                "com.oplus.quickstep.common.settingsvalue.a",
                lpparam.classLoader,
                "d",
                XC_MethodReplacement.returnConstant(Boolean.TRUE)
            );
            XposedBridge.log("[RecentStack] hooked settingsvalue.a.d -> true");
        } catch (Throwable t) {
            XposedBridge.log("[RecentStack] hook failed: " + t);
        }
    }
}
