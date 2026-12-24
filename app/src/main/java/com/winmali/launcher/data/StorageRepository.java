package com.winmali.launcher.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.winmali.launcher.model.ContainerConfig;
import com.winmali.launcher.model.GamepadProfile;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class StorageRepository {
    private static final String PREFS = "winmali_store";
    private static final String KEY_CONTAINERS = "containers_json";
    private static final String KEY_GAMEPADS = "gamepads_json";
    private static final String KEY_ACTIVE_GAMEPAD = "active_gamepad_name";

    private final SharedPreferences prefs;

    public StorageRepository(Context context) {
        this.prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public List<ContainerConfig> loadContainers(HardwareDetector.DeviceInfo info) {
        String raw = prefs.getString(KEY_CONTAINERS, null);
        if (raw == null || raw.isEmpty()) {
            List<ContainerConfig> defaults = new ArrayList<>();
            defaults.add(PresetLibrary.createPreset(info.recommendedPresetId));
            if (!"helio_g85_dxvk".equals(info.recommendedPresetId)) {
                defaults.add(PresetLibrary.createPreset("helio_g85_dxvk"));
            }
            saveContainers(defaults);
            return defaults;
        }
        List<ContainerConfig> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) list.add(ContainerConfig.fromJson(o));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public void saveContainers(List<ContainerConfig> list) {
        JSONArray arr = new JSONArray();
        for (ContainerConfig c : list) {
            try {
                arr.put(c.toJson());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_CONTAINERS, arr.toString()).apply();
    }

    public List<GamepadProfile> loadGamepadProfiles() {
        String raw = prefs.getString(KEY_GAMEPADS, null);
        if (raw == null || raw.isEmpty()) {
            List<GamepadProfile> defaults = PresetLibrary.createDefaultGamepadProfiles();
            saveGamepadProfiles(defaults);
            return defaults;
        }
        List<GamepadProfile> list = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o != null) list.add(GamepadProfile.fromJson(o));
            }
        } catch (JSONException ignored) {
        }
        if (list.isEmpty()) {
            list = PresetLibrary.createDefaultGamepadProfiles();
            saveGamepadProfiles(list);
        }
        return list;
    }

    public void saveGamepadProfiles(List<GamepadProfile> profiles) {
        JSONArray arr = new JSONArray();
        for (GamepadProfile p : profiles) {
            try {
                arr.put(p.toJson());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_GAMEPADS, arr.toString()).apply();
    }

    public String getActiveGamepadName() {
        return prefs.getString(KEY_ACTIVE_GAMEPAD, "Estándar Xbox (3D)");
    }

    public void setActiveGamepadName(String name) {
        prefs.edit().putString(KEY_ACTIVE_GAMEPAD, name).apply();
    }
}
