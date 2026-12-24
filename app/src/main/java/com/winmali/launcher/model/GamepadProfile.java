package com.winmali.launcher.model;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class GamepadProfile {
    public String name;
    public float opacity; // 0.25 .. 1.0
    public List<GamepadElement> elements;

    public GamepadProfile(String name, float opacity, List<GamepadElement> elements) {
        this.name = name;
        this.opacity = opacity;
        this.elements = elements;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("name", name);
        o.put("opacity", opacity);
        JSONArray arr = new JSONArray();
        for (GamepadElement el : elements) {
            arr.put(el.toJson());
        }
        o.put("elements", arr);
        return o;
    }

    public static GamepadProfile fromJson(JSONObject o) {
        String name = o.optString("name", "Perfil Personalizado");
        float opacity = (float) o.optDouble("opacity", 0.78);
        List<GamepadElement> list = new ArrayList<>();
        JSONArray arr = o.optJSONArray("elements");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject item = arr.optJSONObject(i);
                if (item != null) {
                    list.add(GamepadElement.fromJson(item));
                }
            }
        }
        return new GamepadProfile(name, opacity, list);
    }
}
