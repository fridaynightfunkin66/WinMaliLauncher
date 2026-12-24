package com.winmali.launcher.model;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.UUID;

public class ContainerConfig {
    public String id;
    public String name;
    public String presetId;
    public String resolution;
    public String graphicsDriver;
    public String dxWrapper;
    public String bcnEmulation;
    public String box64Preset;
    public String cpuAffinity;
    public String audioDriver;
    public String vulkanMaxVersion;
    public int videoMemoryMb;
    public int fpsLimit;
    public boolean forceFullscreen;
    public String exePath;
    public String execArgs;
    public String envVars;
    public String gamepadProfileName;
    public String notes;

    public ContainerConfig() {
        this.id = UUID.randomUUID().toString();
        this.name = "Contenedor Mali";
        this.presetId = "helio_g85_stable";
        this.resolution = "800x600";
        this.graphicsDriver = "WineD3D / Wrapper";
        this.dxWrapper = "WineD3D (OpenGL/GLES)";
        this.bcnEmulation = "ASTC (Cache en disco)";
        this.box64Preset = "COMPATIBILITY";
        this.cpuAffinity = "4,5,6,7 (Priorizar A75)";
        this.audioDriver = "ALSA (90ms)";
        this.vulkanMaxVersion = "1.0";
        this.videoMemoryMb = 2048;
        this.fpsLimit = 30;
        this.forceFullscreen = true;
        this.exePath = "D:\\Juegos\\juego.exe";
        this.execArgs = "";
        this.envVars = "DXVK_ASYNC=1\nMESA_EXTENSION_MAX_YEAR=2003";
        this.gamepadProfileName = "Estándar Xbox (3D)";
        this.notes = "";
    }

    public ContainerConfig copyWithNewId(String newName) {
        try {
            ContainerConfig copy = fromJson(toJson());
            copy.id = UUID.randomUUID().toString();
            copy.name = newName;
            return copy;
        } catch (JSONException e) {
            ContainerConfig fallback = new ContainerConfig();
            fallback.name = newName;
            return fallback;
        }
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("name", name);
        o.put("presetId", presetId);
        o.put("resolution", resolution);
        o.put("graphicsDriver", graphicsDriver);
        o.put("dxWrapper", dxWrapper);
        o.put("bcnEmulation", bcnEmulation);
        o.put("box64Preset", box64Preset);
        o.put("cpuAffinity", cpuAffinity);
        o.put("audioDriver", audioDriver);
        o.put("vulkanMaxVersion", vulkanMaxVersion);
        o.put("videoMemoryMb", videoMemoryMb);
        o.put("fpsLimit", fpsLimit);
        o.put("forceFullscreen", forceFullscreen);
        o.put("exePath", exePath);
        o.put("execArgs", execArgs);
        o.put("envVars", envVars);
        o.put("gamepadProfileName", gamepadProfileName);
        o.put("notes", notes);
        return o;
    }

    public static ContainerConfig fromJson(JSONObject o) {
        ContainerConfig c = new ContainerConfig();
        c.id = o.optString("id", UUID.randomUUID().toString());
        c.name = o.optString("name", "Contenedor Mali");
        c.presetId = o.optString("presetId", "custom");
        c.resolution = o.optString("resolution", "800x600");
        c.graphicsDriver = o.optString("graphicsDriver", "Vortek");
        c.dxWrapper = o.optString("dxWrapper", "WineD3D");
        c.bcnEmulation = o.optString("bcnEmulation", "ASTC");
        c.box64Preset = o.optString("box64Preset", "COMPATIBILITY");
        c.cpuAffinity = o.optString("cpuAffinity", "4,5,6,7");
        c.audioDriver = o.optString("audioDriver", "ALSA (90ms)");
        c.vulkanMaxVersion = o.optString("vulkanMaxVersion", "1.0");
        c.videoMemoryMb = o.optInt("videoMemoryMb", 2048);
        c.fpsLimit = o.optInt("fpsLimit", 30);
        c.forceFullscreen = o.optBoolean("forceFullscreen", true);
        c.exePath = o.optString("exePath", "D:\\Juegos\\juego.exe");
        c.execArgs = o.optString("execArgs", "");
        c.envVars = o.optString("envVars", "");
        c.gamepadProfileName = o.optString("gamepadProfileName", "Estándar Xbox (3D)");
        c.notes = o.optString("notes", "");
        return c;
    }

    public String toWinlatorSummaryText() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Configuración WinMali / Winlator ===\n");
        sb.append("Nombre: ").append(name).append("\n");
        sb.append("Ejecutable: ").append(exePath);
        if (execArgs != null && !execArgs.trim().isEmpty()) {
            sb.append(" ").append(execArgs.trim());
        }
        sb.append("\n");
        sb.append("Resolución: ").append(resolution).append(forceFullscreen ? " (Forzar pantalla completa)" : "").append("\n");
        sb.append("Driver gráfico: ").append(graphicsDriver).append("\n");
        sb.append("Wrapper DirectX: ").append(dxWrapper).append("\n");
        sb.append("Emulación BCn (Mali): ").append(bcnEmulation).append("\n");
        sb.append("Vulkan máx.: ").append(vulkanMaxVersion).append("\n");
        sb.append("VRAM reportada: ").append(videoMemoryMb).append(" MB\n");
        sb.append("Preset Box64: ").append(box64Preset).append("\n");
        sb.append("Afinidad CPU: ").append(cpuAffinity).append("\n");
        sb.append("Audio: ").append(audioDriver).append("\n");
        sb.append("Límite FPS: ").append(fpsLimit == 0 ? "Sin límite" : fpsLimit + " FPS").append("\n");
        sb.append("Perfil Gamepad: ").append(gamepadProfileName).append("\n");
        if (envVars != null && !envVars.trim().isEmpty()) {
            sb.append("\n--- Variables de entorno ---\n").append(envVars.trim()).append("\n");
        }
        if (notes != null && !notes.trim().isEmpty()) {
            sb.append("\n--- Notas ---\n").append(notes.trim()).append("\n");
        }
        return sb.toString();
    }
}
