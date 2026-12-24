package com.winmali.launcher.data;

import com.winmali.launcher.model.ContainerConfig;
import com.winmali.launcher.model.GamepadElement;
import com.winmali.launcher.model.GamepadProfile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PresetLibrary {

    public static class PresetMeta {
        public final String id;
        public final String title;
        public final String subtitle;

        public PresetMeta(String id, String title, String subtitle) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    public static List<PresetMeta> getPresetMetas() {
        return Arrays.asList(
                new PresetMeta("helio_g85_stable", "Helio G81 Ultra / G85", "Mali-G52 MC2 • 800×600 • WineD3D / Vortek VK1.0"),
                new PresetMeta("helio_g85_dxvk", "Helio G85 (DX9 Sarek)", "Mali-G52 MC2 • Vortek 1.0 • DXVK 1.10.3 Sarek"),
                new PresetMeta("unisoc_lite", "Unisoc T606–T620 / T700", "Low-overhead • 800×600 • VirGL / WineD3D"),
                new PresetMeta("exynos_balanced", "Samsung Exynos (Mali)", "960×540 • Wrapper / Vortek • BCn→ASTC"),
                new PresetMeta("helio_g99_dimensity", "Helio G99 / Dimensity", "960×540 • Wrapper • DXVK 2.x / Sarek"),
                new PresetMeta("adreno_turnip", "Snapdragon (Adreno)", "1280×720 • Turnip • DXVK")
        );
    }

    public static ContainerConfig createPreset(String presetId) {
        ContainerConfig c = new ContainerConfig();
        c.presetId = presetId;
        switch (presetId) {
            case "helio_g85_dxvk":
                c.name = "Helio G85 — DX9 Sarek";
                c.resolution = "800x600";
                c.graphicsDriver = "Vortek (Vulkan 1.0)";
                c.dxWrapper = "DXVK 1.10.3 Sarek (async)";
                c.bcnEmulation = "ASTC (Cache en disco)";
                c.box64Preset = "COMPATIBILITY";
                c.cpuAffinity = "6,7 (2× Cortex-A75)";
                c.audioDriver = "ALSA (90ms)";
                c.vulkanMaxVersion = "1.0";
                c.videoMemoryMb = 1024;
                c.fpsLimit = 30;
                c.forceFullscreen = true;
                c.envVars = "DXVK_ASYNC=1\nDXVK_HUD=fps\nBOX64_DYNAREC_SAFEFLAGS=2\nBOX64_DYNAREC_BIGBLOCK=1";
                c.notes = "Ideal para juegos DirectX 9 en Helio G81 Ultra / G85 si tu driver Mali falla con Vulkan 1.1+.";
                break;

            case "unisoc_lite":
                c.name = "Unisoc — Ligero Estable";
                c.resolution = "800x600";
                c.graphicsDriver = "VirGL / WineD3D";
                c.dxWrapper = "WineD3D (GLES)";
                c.bcnEmulation = "ETC2 (Fallback rápido)";
                c.box64Preset = "COMPATIBILITY";
                c.cpuAffinity = "6,7 (Núcleos grandes)";
                c.audioDriver = "ALSA (90ms)";
                c.vulkanMaxVersion = "1.0";
                c.videoMemoryMb = 1024;
                c.fpsLimit = 30;
                c.forceFullscreen = true;
                c.envVars = "MESA_EXTENSION_MAX_YEAR=2003\nBOX64_DYNAREC_SAFEFLAGS=2";
                c.notes = "Perfil de bajo consumo para Unisoc T606/T612/T616/T620 con 3–4 GB RAM.";
                break;

            case "exynos_balanced":
                c.name = "Exynos Mali — Equilibrado";
                c.resolution = "960x540";
                c.graphicsDriver = "Wrapper / Vortek";
                c.dxWrapper = "DXVK 1.10.3 Sarek";
                c.bcnEmulation = "ASTC (Cache en disco)";
                c.box64Preset = "INTERMEDIATE";
                c.cpuAffinity = "4,5,6,7 (Núcleos grandes)";
                c.audioDriver = "PulseAudio (60ms)";
                c.vulkanMaxVersion = "1.1";
                c.videoMemoryMb = 2048;
                c.fpsLimit = 45;
                c.forceFullscreen = true;
                c.envVars = "DXVK_ASYNC=1\nBOX64_DYNAREC_FASTNAN=1";
                c.notes = "Recomendado para Samsung Exynos (Mali-G52 / G68 / G77) en Winlator Mali u Orion.";
                break;

            case "helio_g99_dimensity":
                c.name = "Helio G99 / Dimensity";
                c.resolution = "960x540";
                c.graphicsDriver = "Wrapper (Bionic Mali)";
                c.dxWrapper = "DXVK 2.3.1 / Sarek";
                c.bcnEmulation = "ASTC (Cache en disco)";
                c.box64Preset = "INTERMEDIATE";
                c.cpuAffinity = "6,7 (Big cores)";
                c.audioDriver = "PulseAudio (60ms)";
                c.vulkanMaxVersion = "1.2";
                c.videoMemoryMb = 2048;
                c.fpsLimit = 60;
                c.forceFullscreen = true;
                c.envVars = "DXVK_ASYNC=1\nBOX64_DYNAREC_BIGBLOCK=2\nBOX64_DYNAREC_STRONGMEM=1";
                c.notes = "Optimizado para GPUs Mali-G57/G68/G610 y Dimensity en Orion o Winlator Mali.";
                break;

            case "adreno_turnip":
                c.name = "Snapdragon — Turnip + DXVK";
                c.resolution = "1280x720";
                c.graphicsDriver = "Turnip (Adreno)";
                c.dxWrapper = "DXVK 2.4.1";
                c.bcnEmulation = "Nativo (desactivado)";
                c.box64Preset = "PERFORMANCE";
                c.cpuAffinity = "4,5,6,7";
                c.audioDriver = "PulseAudio (60ms)";
                c.vulkanMaxVersion = "1.3";
                c.videoMemoryMb = 4096;
                c.fpsLimit = 60;
                c.forceFullscreen = true;
                c.envVars = "TU_DEBUG=noconform\nDXVK_ASYNC=1";
                c.notes = "Solo para GPUs Qualcomm Adreno.";
                break;

            case "helio_g85_stable":
            default:
                c.name = "Helio G81 Ultra / G85";
                c.presetId = "helio_g85_stable";
                c.resolution = "800x600";
                c.graphicsDriver = "WineD3D / Wrapper";
                c.dxWrapper = "WineD3D (OpenGL/GLES)";
                c.bcnEmulation = "ASTC (Cache en disco)";
                c.box64Preset = "COMPATIBILITY";
                c.cpuAffinity = "6,7 (2× Cortex-A75)";
                c.audioDriver = "ALSA (90ms)";
                c.vulkanMaxVersion = "1.0";
                c.videoMemoryMb = 1024;
                c.fpsLimit = 30;
                c.forceFullscreen = true;
                c.envVars = "MESA_EXTENSION_MAX_YEAR=2003\nBOX64_DYNAREC_SAFEFLAGS=2\nWINEESYNC=0";
                c.notes = "Perfil más estable para juegos DX7/DX8/DX9 ligeros e indies en Mali-G52 MC2 (Helio G81 Ultra / G85). Si un juego pide Unity usa -force-gfx-direct.";
                break;
        }
        return c;
    }

    public static List<GamepadProfile> createDefaultGamepadProfiles() {
        List<GamepadProfile> profiles = new ArrayList<>();
        profiles.add(createXbox3DProfile());
        profiles.add(createPcClassicProfile());
        profiles.add(createIndie2DProfile());
        return profiles;
    }

    public static GamepadProfile createXbox3DProfile() {
        List<GamepadElement> els = new ArrayList<>();
        els.add(new GamepadElement("l1", "L1", GamepadElement.Type.BUTTON, 0.10f, 0.14f, 46, "LB / Q", 0xFF64748B));
        els.add(new GamepadElement("l2", "L2", GamepadElement.Type.BUTTON, 0.21f, 0.14f, 46, "LT / Mouse R", 0xFF475569));
        els.add(new GamepadElement("r1", "R1", GamepadElement.Type.BUTTON, 0.79f, 0.14f, 46, "RB / E", 0xFF64748B));
        els.add(new GamepadElement("r2", "R2", GamepadElement.Type.BUTTON, 0.90f, 0.14f, 46, "RT / Mouse L", 0xFF475569));

        els.add(new GamepadElement("esc", "ESC", GamepadElement.Type.BUTTON, 0.37f, 0.11f, 40, "ESC", 0xFF334155));
        els.add(new GamepadElement("select", "SEL", GamepadElement.Type.BUTTON, 0.45f, 0.11f, 40, "TAB", 0xFF334155));
        els.add(new GamepadElement("start", "STA", GamepadElement.Type.BUTTON, 0.55f, 0.11f, 40, "ENTER", 0xFF334155));
        els.add(new GamepadElement("f5", "F5", GamepadElement.Type.BUTTON, 0.63f, 0.11f, 40, "F5", 0xFF334155));

        els.add(new GamepadElement("ls", "LS", GamepadElement.Type.STICK_LEFT, 0.15f, 0.62f, 118, "WASD / LStick", 0xFF38BDF8));
        els.add(new GamepadElement("dpad", "DPAD", GamepadElement.Type.DPAD, 0.29f, 0.80f, 96, "Flechas", 0xFF94A3B8));

        els.add(new GamepadElement("rs", "RS", GamepadElement.Type.STICK_RIGHT, 0.68f, 0.80f, 102, "Cámara / Mouse", 0xFFA78BFA));

        els.add(new GamepadElement("y", "Y", GamepadElement.Type.BUTTON, 0.84f, 0.48f, 52, "Y / I", 0xFFFBBF24));
        els.add(new GamepadElement("x", "X", GamepadElement.Type.BUTTON, 0.77f, 0.61f, 52, "X / R", 0xFF38BDF8));
        els.add(new GamepadElement("b", "B", GamepadElement.Type.BUTTON, 0.91f, 0.61f, 52, "B / C", 0xFFFB7185));
        els.add(new GamepadElement("a", "A", GamepadElement.Type.BUTTON, 0.84f, 0.74f, 52, "A / SPACE", 0xFF34D399));

        return new GamepadProfile("Estándar Xbox (3D)", 0.80f, els);
    }

    public static GamepadProfile createPcClassicProfile() {
        List<GamepadElement> els = new ArrayList<>();
        els.add(new GamepadElement("esc", "ESC", GamepadElement.Type.BUTTON, 0.08f, 0.12f, 42, "ESC", 0xFF334155));
        els.add(new GamepadElement("tab", "TAB", GamepadElement.Type.BUTTON, 0.17f, 0.12f, 42, "TAB", 0xFF334155));
        els.add(new GamepadElement("f1", "F1", GamepadElement.Type.BUTTON, 0.83f, 0.12f, 42, "F1", 0xFF334155));
        els.add(new GamepadElement("enter", "ENT", GamepadElement.Type.BUTTON, 0.92f, 0.12f, 42, "ENTER", 0xFF334155));

        els.add(new GamepadElement("ls", "WASD", GamepadElement.Type.STICK_LEFT, 0.14f, 0.64f, 122, "WASD", 0xFF38BDF8));
        els.add(new GamepadElement("shift", "SHF", GamepadElement.Type.BUTTON, 0.09f, 0.36f, 46, "SHIFT", 0xFF64748B));
        els.add(new GamepadElement("ctrl", "CTL", GamepadElement.Type.BUTTON, 0.25f, 0.84f, 46, "CTRL", 0xFF64748B));

        els.add(new GamepadElement("pad", "PAD", GamepadElement.Type.TRACKPAD, 0.64f, 0.56f, 146, "Mouse Move", 0xFF38BDF8));
        els.add(new GamepadElement("ml", "M1", GamepadElement.Type.BUTTON, 0.88f, 0.54f, 58, "Click Izq", 0xFF34D399));
        els.add(new GamepadElement("mr", "M2", GamepadElement.Type.BUTTON, 0.88f, 0.72f, 52, "Click Der", 0xFFFB7185));
        els.add(new GamepadElement("e", "E", GamepadElement.Type.BUTTON, 0.78f, 0.36f, 48, "E", 0xFFFBBF24));
        els.add(new GamepadElement("space", "SPC", GamepadElement.Type.BUTTON, 0.78f, 0.84f, 52, "SPACE", 0xFFA78BFA));
        els.add(new GamepadElement("r", "R", GamepadElement.Type.BUTTON, 0.89f, 0.36f, 46, "R", 0xFF60A5FA));

        return new GamepadProfile("Clásico PC (FPS / Mouse)", 0.78f, els);
    }

    public static GamepadProfile createIndie2DProfile() {
        List<GamepadElement> els = new ArrayList<>();
        els.add(new GamepadElement("esc", "ESC", GamepadElement.Type.BUTTON, 0.42f, 0.12f, 42, "ESC", 0xFF334155));
        els.add(new GamepadElement("enter", "ENT", GamepadElement.Type.BUTTON, 0.58f, 0.12f, 42, "ENTER", 0xFF334155));
        els.add(new GamepadElement("dpad", "DPAD", GamepadElement.Type.DPAD, 0.16f, 0.66f, 128, "Flechas", 0xFF38BDF8));
        els.add(new GamepadElement("l1", "Q", GamepadElement.Type.BUTTON, 0.10f, 0.28f, 48, "Q", 0xFF64748B));
        els.add(new GamepadElement("r1", "E", GamepadElement.Type.BUTTON, 0.90f, 0.28f, 48, "E", 0xFF64748B));
        els.add(new GamepadElement("z", "Z", GamepadElement.Type.BUTTON, 0.76f, 0.70f, 58, "Z / Confirmar", 0xFF34D399));
        els.add(new GamepadElement("x", "X", GamepadElement.Type.BUTTON, 0.88f, 0.60f, 58, "X / Cancelar", 0xFFFB7185));
        els.add(new GamepadElement("space", "SPC", GamepadElement.Type.BUTTON, 0.83f, 0.82f, 54, "SPACE", 0xFFFBBF24));

        return new GamepadProfile("RPG / Indie 2D", 0.84f, els);
    }
}
