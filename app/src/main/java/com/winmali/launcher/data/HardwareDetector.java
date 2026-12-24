package com.winmali.launcher.data;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.FeatureInfo;
import android.content.pm.PackageManager;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.os.Build;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Locale;

public class HardwareDetector {

    public enum ChipFamily {
        MEDIATEK_HELIO_G8X("MediaTek Helio G81/G85/G91 (Mali-G52)", true),
        MEDIATEK_HELIO_G9X("MediaTek Helio G95/G96/G99 (Mali)", true),
        MEDIATEK_DIMENSITY("MediaTek Dimensity (Mali / Immortalis)", true),
        UNISOC_MALI("Unisoc Tiger (Mali)", true),
        EXYNOS_MALI("Samsung Exynos (Mali)", true),
        EXYNOS_XCLIPSE("Samsung Exynos (Xclipse RDNA)", false),
        SNAPDRAGON_ADRENO("Qualcomm Snapdragon (Adreno)", false),
        OTHER_MALI("ARM Mali (Otro SoC)", true),
        OTHER("Otro procesador", false);

        public final String displayName;
        public final boolean isMali;

        ChipFamily(String displayName, boolean isMali) {
            this.displayName = displayName;
            this.isMali = isMali;
        }
    }

    public static class DeviceInfo {
        public String deviceModel = "";
        public String socName = "";
        public String gpuRenderer = "Desconocida";
        public String gpuVendor = "";
        public String vulkanVersion = "No detectada";
        public int cpuCores = 0;
        public long ramTotalMb = 0;
        public String primaryAbi = "";
        public String androidVersion = "";
        public ChipFamily family = ChipFamily.OTHER;
        public String recommendedPresetId = "helio_g85_stable";
        public String compatibilityNote = "";
    }

    public static DeviceInfo detect(Context context) {
        DeviceInfo info = new DeviceInfo();
        info.deviceModel = Build.MANUFACTURER + " " + Build.MODEL;
        info.androidVersion = "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
        info.cpuCores = Runtime.getRuntime().availableProcessors();
        info.primaryAbi = Build.SUPPORTED_ABIS.length > 0 ? Build.SUPPORTED_ABIS[0] : "desconocida";

        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (am != null) {
            ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(mi);
            info.ramTotalMb = mi.totalMem / (1024L * 1024L);
        }

        String socModel = "";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            socModel = Build.SOC_MODEL != null ? Build.SOC_MODEL : "";
        }
        String cpuHardware = readCpuHardware();
        String combined = (socModel + " | " + Build.HARDWARE + " | " + Build.BOARD + " | " + cpuHardware).trim();
        info.socName = !socModel.isEmpty() && !"unknown".equalsIgnoreCase(socModel)
                ? socModel
                : (!cpuHardware.isEmpty() ? cpuHardware : Build.HARDWARE + " (" + Build.BOARD + ")");

        // Query GLES renderer via offscreen pbuffer context
        String[] gl = queryGlesRenderer();
        info.gpuVendor = gl[0];
        info.gpuRenderer = gl[1];

        info.vulkanVersion = queryVulkanVersion(context.getPackageManager());
        classify(info, (combined + " " + info.gpuRenderer + " " + info.gpuVendor).toLowerCase(Locale.ROOT));
        return info;
    }

    private static void classify(DeviceInfo info, String sig) {
        if (sig.contains("adreno") || sig.contains("qcom") || sig.contains("qualcomm") || sig.contains("snapdragon")) {
            info.family = ChipFamily.SNAPDRAGON_ADRENO;
            info.recommendedPresetId = "adreno_turnip";
            info.compatibilityNote = "Tu GPU Adreno soporta drivers Turnip + DXVK para máximo rendimiento en Winlator.";
        } else if (sig.contains("xclipse") || sig.contains("s5e9925") || sig.contains("s5e9945")) {
            info.family = ChipFamily.EXYNOS_XCLIPSE;
            info.recommendedPresetId = "exynos_balanced";
            info.compatibilityNote = "GPU Xclipse (RDNA): prueba Wrapper/Vortek con DXVK 2.x o WineD3D para juegos antiguos.";
        } else if (sig.contains("mt6769") || sig.contains("mt6768") || sig.contains("helio g8")
                || sig.contains("g81") || sig.contains("g85") || sig.contains("g80") || sig.contains("g91")) {
            info.family = ChipFamily.MEDIATEK_HELIO_G8X;
            info.recommendedPresetId = "helio_g85_stable";
            info.compatibilityNote = "Mali-G52 MC2 detectada. Ideal para juegos DX7–DX9 e indies en 800x600 con WineD3D o Vortek (Vulkan 1.0) + emulación BCn→ASTC.";
        } else if (sig.contains("mt6789") || sig.contains("mt6785") || sig.contains("mt6781")
                || sig.contains("helio g99") || sig.contains("helio g96") || sig.contains("helio g95")) {
            info.family = ChipFamily.MEDIATEK_HELIO_G9X;
            info.recommendedPresetId = "helio_g99_dimensity";
            info.compatibilityNote = "Helio serie G9x (Mali). Prueba Wrapper/Vortek + DXVK 1.10.3 Sarek y BCn→ASTC en 800x600 o 960x540.";
        } else if (sig.contains("dimensity") || sig.contains("mt68") || sig.contains("mt69") || sig.contains("immortalis")) {
            info.family = ChipFamily.MEDIATEK_DIMENSITY;
            info.recommendedPresetId = "helio_g99_dimensity";
            info.compatibilityNote = "MediaTek Dimensity (Mali/Immortalis). Recomendado Winlator Mali o Orion con Wrapper/Vortek + BCn→ASTC.";
        } else if (sig.contains("unisoc") || sig.contains("sprd") || sig.contains("ums") || sig.contains("t606")
                || sig.contains("t612") || sig.contains("t616") || sig.contains("t620") || sig.contains("t700") || sig.contains("t820")) {
            info.family = ChipFamily.UNISOC_MALI;
            info.recommendedPresetId = "unisoc_lite";
            info.compatibilityNote = "Unisoc detectado. Usa resolución 800x600, WineD3D o VirGL y Box64 Compatibility para mayor estabilidad.";
        } else if (sig.contains("exynos") || sig.contains("s5e") || sig.contains("samsung")) {
            info.family = ChipFamily.EXYNOS_MALI;
            info.recommendedPresetId = "exynos_balanced";
            info.compatibilityNote = "Exynos con GPU Mali. Activa emulación BCn→ASTC y prueba Vortek o Wrapper (DXVK 1.10.3 Sarek).";
        } else if (sig.contains("mali")) {
            info.family = ChipFamily.OTHER_MALI;
            info.recommendedPresetId = "helio_g85_stable";
            info.compatibilityNote = "GPU ARM Mali detectada. Sin soporte nativo BC1–BC7: usa emulación ASTC/ETC2 en Winlator Mali u Orion.";
        } else {
            info.family = ChipFamily.OTHER;
            info.recommendedPresetId = "helio_g85_stable";
            info.compatibilityNote = "Empieza con el perfil compatible 800x600 + WineD3D para probar estabilidad.";
        }

        if (info.ramTotalMb > 0 && info.ramTotalMb <= 4200) {
            info.compatibilityNote += " (RAM ≤ 4 GB: mantén VRAM en 1024–2048 MB y evita juegos DX11 pesados).";
        }
    }

    private static String readCpuHardware() {
        try (BufferedReader br = new BufferedReader(new FileReader("/proc/cpuinfo"))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("Hardware")) {
                    int idx = line.indexOf(':');
                    if (idx >= 0) {
                        return line.substring(idx + 1).trim();
                    }
                }
            }
        } catch (IOException ignored) {
        }
        return "";
    }

    private static String queryVulkanVersion(PackageManager pm) {
        if (pm == null) return "No detectada";
        try {
            FeatureInfo[] features = pm.getSystemAvailableFeatures();
            if (features == null) return "No detectada";
            for (FeatureInfo fi : features) {
                if (PackageManager.FEATURE_VULKAN_HARDWARE_VERSION.equals(fi.name)) {
                    int v = fi.version;
                    int major = (v >> 22) & 0x3FF;
                    int minor = (v >> 12) & 0x3FF;
                    int patch = v & 0xFFF;
                    return major + "." + minor + "." + patch;
                }
            }
        } catch (Exception ignored) {
        }
        return "No reportada";
    }

    private static String[] queryGlesRenderer() {
        String[] result = new String[]{"Desconocido", "Desconocida"};
        EGLDisplay display = EGL14.EGL_NO_DISPLAY;
        EGLContext context = EGL14.EGL_NO_CONTEXT;
        EGLSurface surface = EGL14.EGL_NO_SURFACE;
        try {
            display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
            if (display == EGL14.EGL_NO_DISPLAY) return result;
            int[] version = new int[2];
            if (!EGL14.eglInitialize(display, version, 0, version, 1)) return result;

            int[] configAttribs = {
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                    EGL14.EGL_RED_SIZE, 8,
                    EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8,
                    EGL14.EGL_NONE
            };
            EGLConfig[] configs = new EGLConfig[1];
            int[] numConfigs = new int[1];
            if (!EGL14.eglChooseConfig(display, configAttribs, 0, configs, 0, 1, numConfigs, 0) || numConfigs[0] == 0) {
                return result;
            }
            int[] ctxAttribs = {EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE};
            context = EGL14.eglCreateContext(display, configs[0], EGL14.EGL_NO_CONTEXT, ctxAttribs, 0);
            int[] surfAttribs = {EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE};
            surface = EGL14.eglCreatePbufferSurface(display, configs[0], surfAttribs, 0);
            if (context == EGL14.EGL_NO_CONTEXT || surface == EGL14.EGL_NO_SURFACE) return result;
            if (!EGL14.eglMakeCurrent(display, surface, surface, context)) return result;

            String vendor = GLES20.glGetString(GLES20.GL_VENDOR);
            String renderer = GLES20.glGetString(GLES20.GL_RENDERER);
            if (vendor != null && !vendor.isEmpty()) result[0] = vendor;
            if (renderer != null && !renderer.isEmpty()) result[1] = renderer;
        } catch (Exception ignored) {
        } finally {
            if (display != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
                if (surface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, surface);
                if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context);
                EGL14.eglTerminate(display);
            }
        }
        return result;
    }
}
