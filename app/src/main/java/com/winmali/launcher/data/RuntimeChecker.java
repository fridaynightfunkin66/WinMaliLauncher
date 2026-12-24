package com.winmali.launcher.data;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import java.util.ArrayList;
import java.util.List;

public class RuntimeChecker {

    public static class RuntimeEngine {
        public final String title;
        public final String subtitle;
        public final String recommendedFor;
        public final String releaseUrl;
        public final String[] packageCandidates;
        public String installedPackage; // null if not installed

        public RuntimeEngine(String title, String subtitle, String recommendedFor, String releaseUrl, String... packageCandidates) {
            this.title = title;
            this.subtitle = subtitle;
            this.recommendedFor = recommendedFor;
            this.releaseUrl = releaseUrl;
            this.packageCandidates = packageCandidates;
        }

        public boolean isInstalled() {
            return installedPackage != null;
        }
    }

    public static List<RuntimeEngine> checkAll(Context context) {
        PackageManager pm = context.getPackageManager();
        List<RuntimeEngine> list = new ArrayList<>();

        list.add(new RuntimeEngine(
                "Orion Emu (Sucesor de Winlator Mali)",
                "DXVK/VKD3D, WineD3D y capa DXML experimental para GPUs ARM Mali.",
                "MediaTek Helio / Dimensity, Exynos, Unisoc y Snapdragon",
                "https://github.com/GunaCharanTeja/Orion",
                "com.orion.emu"
        ));

        list.add(new RuntimeEngine(
                "Winlator Mali (Bionic 1.2.1)",
                "Emulación BCn→ASTC/ETC2 para evitar texturas negras en Mali. Última versión final.",
                "Helio G81 Ultra / G85, Exynos y Mali en general",
                "https://github.com/GunaCharanTeja/WinlatorMali/releases",
                "com.winlator.mali", "com.winlator.bionic"
        ));

        list.add(new RuntimeEngine(
                "Winlator Oficial (v11.x)",
                "Wine + Box86/Box64 + Vortek (útil en Mali) y Turnip (Adreno). APK ~150 MB.",
                "Uso general, Vortek (Vulkan 1.0/1.1) y Snapdragon",
                "https://github.com/brunodev85/winlator/releases",
                "com.winlator", "com.winlator.glibc", "com.winlator.cmod", "com.winlator.debug"
        ));

        for (RuntimeEngine engine : list) {
            for (String pkg : engine.packageCandidates) {
                if (isPackageInstalled(pm, pkg)) {
                    engine.installedPackage = pkg;
                    break;
                }
            }
        }
        return list;
    }

    private static boolean isPackageInstalled(PackageManager pm, String pkg) {
        try {
            pm.getPackageInfo(pkg, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    public static Intent getLaunchIntent(Context context, String pkg) {
        if (pkg == null) return null;
        return context.getPackageManager().getLaunchIntentForPackage(pkg);
    }
}
