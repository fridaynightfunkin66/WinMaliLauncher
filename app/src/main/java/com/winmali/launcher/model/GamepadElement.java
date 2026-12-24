package com.winmali.launcher.model;

import org.json.JSONException;
import org.json.JSONObject;

public class GamepadElement {
    public enum Type {
        BUTTON,
        DPAD,
        STICK_LEFT,
        STICK_RIGHT,
        TRACKPAD
    }

    public String id;
    public String label;
    public Type type;
    public float xRatio; // 0..1 relative to view width
    public float yRatio; // 0..1 relative to view height
    public float sizeDp;
    public String binding; // Key or XInput mapping label
    public int colorHex;

    public GamepadElement(String id, String label, Type type, float xRatio, float yRatio, float sizeDp, String binding, int colorHex) {
        this.id = id;
        this.label = label;
        this.type = type;
        this.xRatio = xRatio;
        this.yRatio = yRatio;
        this.sizeDp = sizeDp;
        this.binding = binding;
        this.colorHex = colorHex;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("id", id);
        o.put("label", label);
        o.put("type", type.name());
        o.put("xRatio", xRatio);
        o.put("yRatio", yRatio);
        o.put("sizeDp", sizeDp);
        o.put("binding", binding);
        o.put("colorHex", colorHex);
        return o;
    }

    public static GamepadElement fromJson(JSONObject o) {
        String id = o.optString("id", "btn");
        String label = o.optString("label", "?");
        Type type;
        try {
            type = Type.valueOf(o.optString("type", "BUTTON"));
        } catch (IllegalArgumentException e) {
            type = Type.BUTTON;
        }
        float xRatio = (float) o.optDouble("xRatio", 0.5);
        float yRatio = (float) o.optDouble("yRatio", 0.5);
        float sizeDp = (float) o.optDouble("sizeDp", 52.0);
        String binding = o.optString("binding", label);
        int colorHex = o.optInt("colorHex", 0xFF38BDF8);
        return new GamepadElement(id, label, type, xRatio, yRatio, sizeDp, binding, colorHex);
    }
}
