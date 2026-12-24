package com.winmali.launcher.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;

import com.winmali.launcher.model.GamepadElement;
import com.winmali.launcher.model.GamepadProfile;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class VirtualGamepadView extends View {

    public interface OnStateListener {
        void onStateChanged(String activeSummary);
        void onElementSelected(GamepadElement element);
    }

    private GamepadProfile profile;
    private boolean editMode = false;
    private GamepadElement selectedElement = null;
    private OnStateListener listener;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // Active pointer tracking
    private final Map<Integer, String> pointerToElementId = new HashMap<>();
    private final Map<String, float[]> stickOffsets = new HashMap<>(); // id -> [dx, dy] normalized -1..1
    private final Map<String, String> dpadStates = new HashMap<>();
    private final Map<String, float[]> lastTrackpadPos = new HashMap<>();
    private final Map<String, String> trackpadDeltas = new HashMap<>();
    private final Set<String> pressedButtons = new HashSet<>();

    private float editDragStartX;
    private float editDragStartY;
    private float editElStartX;
    private float editElStartY;
    private int editDragPointerId = MotionEvent.INVALID_POINTER_ID;

    public VirtualGamepadView(Context context) {
        super(context);
        init();
    }

    public VirtualGamepadView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        strokePaint.setStyle(Paint.Style.STROKE);
        textPaint.setColor(0xFFF1F5F9);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setFakeBoldText(true);
        subTextPaint.setColor(0xCC94A3B8);
        subTextPaint.setTextAlign(Paint.Align.CENTER);
        gridPaint.setColor(0x2238BDF8);
        gridPaint.setStrokeWidth(dp(1));
    }

    public void setProfile(GamepadProfile profile) {
        this.profile = profile;
        this.selectedElement = null;
        clearStates();
        invalidate();
    }

    public GamepadProfile getProfile() {
        return profile;
    }

    public void setEditMode(boolean editMode) {
        this.editMode = editMode;
        if (!editMode) {
            selectedElement = null;
        }
        clearStates();
        invalidate();
    }

    public boolean isEditMode() {
        return editMode;
    }

    public void setOpacity(float opacity) {
        if (profile != null) {
            profile.opacity = Math.max(0.25f, Math.min(1f, opacity));
            invalidate();
        }
    }

    public void resizeSelected(float deltaDp) {
        if (selectedElement != null) {
            selectedElement.sizeDp = Math.max(34f, Math.min(190f, selectedElement.sizeDp + deltaDp));
            invalidate();
        }
    }

    public void setOnStateListener(OnStateListener listener) {
        this.listener = listener;
    }

    private void clearStates() {
        pointerToElementId.clear();
        stickOffsets.clear();
        dpadStates.clear();
        lastTrackpadPos.clear();
        trackpadDeltas.clear();
        pressedButtons.clear();
        notifyState();
    }

    private float dp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }

    private float cx(GamepadElement el) {
        return el.xRatio * getWidth();
    }

    private float cy(GamepadElement el) {
        return el.yRatio * getHeight();
    }

    private float radius(GamepadElement el) {
        return dp(el.sizeDp) * 0.5f;
    }

    private int applyAlpha(int color, float factor) {
        int baseAlpha = Color.alpha(color);
        int newAlpha = Math.max(0, Math.min(255, Math.round(baseAlpha * factor)));
        return Color.argb(newAlpha, Color.red(color), Color.green(color), Color.blue(color));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w == 0 || h == 0 || profile == null) return;

        if (editMode) {
            float step = dp(32);
            for (float x = step; x < w; x += step) {
                canvas.drawLine(x, 0, x, h, gridPaint);
            }
            for (float y = step; y < h; y += step) {
                canvas.drawLine(0, y, w, y, gridPaint);
            }
        }

        float op = profile.opacity;
        for (GamepadElement el : profile.elements) {
            boolean isSelected = editMode && el == selectedElement;
            switch (el.type) {
                case STICK_LEFT:
                case STICK_RIGHT:
                    drawStick(canvas, el, op, isSelected);
                    break;
                case DPAD:
                    drawDpad(canvas, el, op, isSelected);
                    break;
                case TRACKPAD:
                    drawTrackpad(canvas, el, op, isSelected);
                    break;
                case BUTTON:
                default:
                    drawButton(canvas, el, op, isSelected);
                    break;
            }
        }
    }

    private void drawButton(Canvas canvas, GamepadElement el, float op, boolean selected) {
        float x = cx(el);
        float y = cy(el);
        float r = radius(el);
        boolean pressed = pressedButtons.contains(el.id);

        fillPaint.setColor(pressed ? applyAlpha(el.colorHex, op * 0.85f) : applyAlpha(0xFF0F172A, op * 0.72f));
        canvas.drawCircle(x, y, pressed ? r * 0.94f : r, fillPaint);

        strokePaint.setStrokeWidth(dp(selected ? 3f : 2f));
        strokePaint.setColor(selected ? 0xFFFFFFFF : applyAlpha(el.colorHex, op * (pressed ? 1f : 0.88f)));
        canvas.drawCircle(x, y, pressed ? r * 0.94f : r, strokePaint);

        textPaint.setTextSize(dp(Math.max(11f, el.sizeDp * 0.28f)));
        textPaint.setColor(applyAlpha(0xFFF1F5F9, Math.max(0.55f, op)));
        float textY = y - (textPaint.descent() + textPaint.ascent()) / 2f;
        canvas.drawText(el.label, x, textY, textPaint);

        if (editMode) {
            subTextPaint.setTextSize(dp(9));
            canvas.drawText(el.binding, x, y + r + dp(12), subTextPaint);
        }
    }

    private void drawStick(Canvas canvas, GamepadElement el, float op, boolean selected) {
        float x = cx(el);
        float y = cy(el);
        float r = radius(el);
        float[] off = stickOffsets.get(el.id);
        float ox = off != null ? off[0] * r * 0.56f : 0f;
        float oy = off != null ? off[1] * r * 0.56f : 0f;
        boolean active = off != null && (Math.abs(off[0]) > 0.05f || Math.abs(off[1]) > 0.05f);

        fillPaint.setColor(applyAlpha(0xFF0F172A, op * 0.55f));
        canvas.drawCircle(x, y, r, fillPaint);

        strokePaint.setStrokeWidth(dp(selected ? 3f : 1.8f));
        strokePaint.setColor(selected ? 0xFFFFFFFF : applyAlpha(el.colorHex, op * (active ? 0.95f : 0.55f)));
        canvas.drawCircle(x, y, r, strokePaint);

        // Crosshair
        strokePaint.setStrokeWidth(dp(1));
        strokePaint.setColor(applyAlpha(0xFF94A3B8, op * 0.35f));
        canvas.drawLine(x - r * 0.65f, y, x + r * 0.65f, y, strokePaint);
        canvas.drawLine(x, y - r * 0.65f, x, y + r * 0.65f, strokePaint);

        // Thumb knob
        float knobR = r * 0.42f;
        fillPaint.setColor(active ? applyAlpha(el.colorHex, op * 0.85f) : applyAlpha(0xFF1E293B, op * 0.90f));
        canvas.drawCircle(x + ox, y + oy, knobR, fillPaint);

        strokePaint.setStrokeWidth(dp(2));
        strokePaint.setColor(applyAlpha(el.colorHex, op));
        canvas.drawCircle(x + ox, y + oy, knobR, strokePaint);

        textPaint.setTextSize(dp(11));
        textPaint.setColor(applyAlpha(0xFFF1F5F9, Math.max(0.6f, op)));
        canvas.drawText(el.label, x + ox, y + oy - (textPaint.descent() + textPaint.ascent()) / 2f, textPaint);
    }

    private void drawDpad(Canvas canvas, GamepadElement el, float op, boolean selected) {
        float x = cx(el);
        float y = cy(el);
        float r = radius(el);
        float arm = r * 0.36f;
        String state = dpadStates.get(el.id);

        RectF vert = new RectF(x - arm, y - r, x + arm, y + r);
        RectF horiz = new RectF(x - r, y - arm, x + r, y + arm);

        fillPaint.setColor(applyAlpha(0xFF0F172A, op * 0.72f));
        canvas.drawRoundRect(vert, dp(8), dp(8), fillPaint);
        canvas.drawRoundRect(horiz, dp(8), dp(8), fillPaint);

        strokePaint.setStrokeWidth(dp(selected ? 3f : 1.8f));
        strokePaint.setColor(selected ? 0xFFFFFFFF : applyAlpha(el.colorHex, op * 0.80f));
        canvas.drawRoundRect(vert, dp(8), dp(8), strokePaint);
        canvas.drawRoundRect(horiz, dp(8), dp(8), strokePaint);

        if (state != null) {
            fillPaint.setColor(applyAlpha(0xFF38BDF8, op * 0.78f));
            if (state.contains("↑")) canvas.drawCircle(x, y - r * 0.65f, arm * 0.55f, fillPaint);
            if (state.contains("↓")) canvas.drawCircle(x, y + r * 0.65f, arm * 0.55f, fillPaint);
            if (state.contains("←")) canvas.drawCircle(x - r * 0.65f, y, arm * 0.55f, fillPaint);
            if (state.contains("→")) canvas.drawCircle(x + r * 0.65f, y, arm * 0.55f, fillPaint);
        }

        textPaint.setTextSize(dp(12));
        textPaint.setColor(applyAlpha(0xFFE2E8F0, op));
        canvas.drawText("▲", x, y - r * 0.58f, textPaint);
        canvas.drawText("▼", x, y + r * 0.75f, textPaint);
        canvas.drawText("◀", x - r * 0.68f, y + dp(4), textPaint);
        canvas.drawText("▶", x + r * 0.68f, y + dp(4), textPaint);
    }

    private void drawTrackpad(Canvas canvas, GamepadElement el, float op, boolean selected) {
        float x = cx(el);
        float y = cy(el);
        float hw = radius(el) * 1.15f;
        float hh = radius(el) * 0.78f;
        RectF rect = new RectF(x - hw, y - hh, x + hw, y + hh);
        boolean active = lastTrackpadPos.containsKey(el.id);

        fillPaint.setColor(active ? applyAlpha(el.colorHex, op * 0.25f) : applyAlpha(0xFF0F172A, op * 0.50f));
        canvas.drawRoundRect(rect, dp(16), dp(16), fillPaint);

        strokePaint.setStrokeWidth(dp(selected ? 3f : 1.8f));
        strokePaint.setColor(selected ? 0xFFFFFFFF : applyAlpha(el.colorHex, op * 0.78f));
        canvas.drawRoundRect(rect, dp(16), dp(16), strokePaint);

        textPaint.setTextSize(dp(11));
        textPaint.setColor(applyAlpha(0xFFCBD5E1, op));
        canvas.drawText("TRACKPAD MOUSE", x, y - dp(4), textPaint);
        subTextPaint.setTextSize(dp(9));
        String d = trackpadDeltas.get(el.id);
        canvas.drawText(d != null ? d : "Deslizar para mover cursor", x, y + dp(12), subTextPaint);
    }

    private GamepadElement hitTest(float tx, float ty) {
        if (profile == null) return null;
        // Iterate in reverse so topmost elements catch touches first
        for (int i = profile.elements.size() - 1; i >= 0; i--) {
            GamepadElement el = profile.elements.get(i);
            float dx = tx - cx(el);
            float dy = ty - cy(el);
            float r = radius(el);
            if (el.type == GamepadElement.Type.TRACKPAD) {
                if (Math.abs(dx) <= r * 1.15f && Math.abs(dy) <= r * 0.78f) {
                    return el;
                }
            } else {
                float hitR = el.type == GamepadElement.Type.BUTTON ? r * 1.18f : r * 1.08f;
                if (dx * dx + dy * dy <= hitR * hitR) {
                    return el;
                }
            }
        }
        return null;
    }

    private GamepadElement findById(String id) {
        if (profile == null || id == null) return null;
        for (GamepadElement el : profile.elements) {
            if (el.id.equals(id)) return el;
        }
        return null;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (profile == null || getWidth() == 0 || getHeight() == 0) return false;
        int action = event.getActionMasked();
        int idx = event.getActionIndex();
        int pid = event.getPointerId(idx);

        if (editMode) {
            return handleEditTouch(event, action, idx, pid);
        }

        switch (action) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_POINTER_DOWN: {
                float tx = event.getX(idx);
                float ty = event.getY(idx);
                GamepadElement el = hitTest(tx, ty);
                if (el != null) {
                    pointerToElementId.put(pid, el.id);
                    if (el.type == GamepadElement.Type.BUTTON) {
                        pressedButtons.add(el.id);
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    } else if (el.type == GamepadElement.Type.STICK_LEFT || el.type == GamepadElement.Type.STICK_RIGHT) {
                        updateStick(el, tx, ty);
                    } else if (el.type == GamepadElement.Type.DPAD) {
                        updateDpad(el, tx, ty);
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    } else if (el.type == GamepadElement.Type.TRACKPAD) {
                        lastTrackpadPos.put(el.id, new float[]{tx, ty});
                    }
                    notifyState();
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                boolean changed = false;
                for (int i = 0; i < event.getPointerCount(); i++) {
                    int p = event.getPointerId(i);
                    String elId = pointerToElementId.get(p);
                    if (elId == null) continue;
                    GamepadElement el = findById(elId);
                    if (el == null) continue;
                    float tx = event.getX(i);
                    float ty = event.getY(i);
                    if (el.type == GamepadElement.Type.STICK_LEFT || el.type == GamepadElement.Type.STICK_RIGHT) {
                        updateStick(el, tx, ty);
                        changed = true;
                    } else if (el.type == GamepadElement.Type.DPAD) {
                        updateDpad(el, tx, ty);
                        changed = true;
                    } else if (el.type == GamepadElement.Type.TRACKPAD) {
                        float[] prev = lastTrackpadPos.get(el.id);
                        if (prev != null) {
                            int mdx = Math.round(tx - prev[0]);
                            int mdy = Math.round(ty - prev[1]);
                            trackpadDeltas.put(el.id, String.format(Locale.US, "Δ(%+d,%+d)", mdx, mdy));
                            prev[0] = tx;
                            prev[1] = ty;
                            changed = true;
                        }
                    }
                }
                if (changed) {
                    notifyState();
                    invalidate();
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_CANCEL: {
                if (action == MotionEvent.ACTION_CANCEL) {
                    clearStates();
                } else {
                    String elId = pointerToElementId.remove(pid);
                    if (elId != null) {
                        pressedButtons.remove(elId);
                        stickOffsets.remove(elId);
                        dpadStates.remove(elId);
                        lastTrackpadPos.remove(elId);
                        trackpadDeltas.remove(elId);
                        notifyState();
                    }
                }
                invalidate();
                return true;
            }
        }
        return super.onTouchEvent(event);
    }

    private boolean handleEditTouch(MotionEvent event, int action, int idx, int pid) {
        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                float tx = event.getX(idx);
                float ty = event.getY(idx);
                GamepadElement el = hitTest(tx, ty);
                selectedElement = el;
                if (el != null) {
                    editDragPointerId = pid;
                    editDragStartX = tx;
                    editDragStartY = ty;
                    editElStartX = cx(el);
                    editElStartY = cy(el);
                }
                if (listener != null) listener.onElementSelected(el);
                invalidate();
                return true;
            }
            case MotionEvent.ACTION_MOVE: {
                if (selectedElement != null && editDragPointerId != MotionEvent.INVALID_POINTER_ID) {
                    int pIdx = event.findPointerIndex(editDragPointerId);
                    if (pIdx >= 0) {
                        float nx = editElStartX + (event.getX(pIdx) - editDragStartX);
                        float ny = editElStartY + (event.getY(pIdx) - editDragStartY);
                        float pad = dp(22);
                        nx = Math.max(pad, Math.min(getWidth() - pad, nx));
                        ny = Math.max(pad, Math.min(getHeight() - pad, ny));
                        selectedElement.xRatio = nx / getWidth();
                        selectedElement.yRatio = ny / getHeight();
                        invalidate();
                    }
                }
                return true;
            }
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                editDragPointerId = MotionEvent.INVALID_POINTER_ID;
                return true;
        }
        return true;
    }

    private void updateStick(GamepadElement el, float tx, float ty) {
        float r = radius(el);
        float dx = (tx - cx(el)) / r;
        float dy = (ty - cy(el)) / r;
        float mag = (float) Math.hypot(dx, dy);
        if (mag > 1f) {
            dx /= mag;
            dy /= mag;
        }
        if (mag < 0.08f) {
            dx = 0f;
            dy = 0f;
        }
        stickOffsets.put(el.id, new float[]{dx, dy});
    }

    private void updateDpad(GamepadElement el, float tx, float ty) {
        float dx = tx - cx(el);
        float dy = ty - cy(el);
        float r = radius(el) * 0.25f;
        StringBuilder sb = new StringBuilder();
        if (dy < -r) sb.append("↑");
        if (dy > r) sb.append("↓");
        if (dx < -r) sb.append("←");
        if (dx > r) sb.append("→");
        dpadStates.put(el.id, sb.length() > 0 ? sb.toString() : "•");
    }

    private void notifyState() {
        if (listener == null) return;
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, float[]> e : stickOffsets.entrySet()) {
            appendSep(sb);
            sb.append(e.getKey().toUpperCase(Locale.US))
                    .append(String.format(Locale.US, "(%.1f,%.1f)", e.getValue()[0], e.getValue()[1]));
        }
        for (String d : dpadStates.values()) {
            appendSep(sb);
            sb.append("DPAD ").append(d);
        }
        for (String td : trackpadDeltas.values()) {
            appendSep(sb);
            sb.append("Mouse ").append(td);
        }
        for (String b : pressedButtons) {
            GamepadElement el = findById(b);
            appendSep(sb);
            sb.append(el != null ? el.label : b);
        }
        listener.onStateChanged(sb.length() == 0 ? "Listo — toca botones o conecta un mando USB/BT" : sb.toString());
    }

    private void appendSep(StringBuilder sb) {
        if (sb.length() > 0) sb.append("  •  ");
    }
}
