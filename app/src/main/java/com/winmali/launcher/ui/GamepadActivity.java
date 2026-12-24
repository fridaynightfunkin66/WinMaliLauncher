package com.winmali.launcher.ui;

import android.os.Bundle;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.winmali.launcher.R;
import com.winmali.launcher.data.StorageRepository;
import com.winmali.launcher.model.GamepadElement;
import com.winmali.launcher.model.GamepadProfile;

import java.util.List;
import java.util.Locale;

public class GamepadActivity extends AppCompatActivity {

    public static final String EXTRA_PROFILE_NAME = "profile_name";
    public static final String EXTRA_START_EDIT = "start_edit";

    private StorageRepository repo;
    private List<GamepadProfile> allProfiles;
    private GamepadProfile activeProfile;

    private VirtualGamepadView gamepadView;
    private TextView tvInputStatus;
    private TextView tvProfileName;
    private TextView tvSelectedEl;
    private LinearLayout editPanel;
    private MaterialButton btnEditToggle;
    private SeekBar seekOpacity;

    private GamepadElement selectedElement;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gamepad);
        hideSystemBars();

        repo = new StorageRepository(this);
        allProfiles = repo.loadGamepadProfiles();

        String requestedName = getIntent().getStringExtra(EXTRA_PROFILE_NAME);
        if (requestedName == null) requestedName = repo.getActiveGamepadName();
        activeProfile = findProfile(requestedName);
        if (activeProfile == null) activeProfile = allProfiles.get(0);

        gamepadView = findViewById(R.id.gamepadView);
        tvInputStatus = findViewById(R.id.tvInputStatus);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvSelectedEl = findViewById(R.id.tvSelectedEl);
        editPanel = findViewById(R.id.editPanel);
        btnEditToggle = findViewById(R.id.btnEditToggle);
        seekOpacity = findViewById(R.id.seekOpacity);

        tvProfileName.setText(activeProfile.name);
        gamepadView.setProfile(activeProfile);
        seekOpacity.setProgress(Math.round((activeProfile.opacity - 0.25f) * 100f));

        gamepadView.setOnStateListener(new VirtualGamepadView.OnStateListener() {
            @Override
            public void onStateChanged(String activeSummary) {
                tvInputStatus.setText(activeSummary);
            }

            @Override
            public void onElementSelected(GamepadElement element) {
                selectedElement = element;
                updateSelectedLabel();
            }
        });

        btnEditToggle.setOnClickListener(v -> toggleEditMode());
        findViewById(R.id.btnClose).setOnClickListener(v -> finish());
        findViewById(R.id.btnSizeMinus).setOnClickListener(v -> {
            gamepadView.resizeSelected(-6f);
            updateSelectedLabel();
        });
        findViewById(R.id.btnSizePlus).setOnClickListener(v -> {
            gamepadView.resizeSelected(6f);
            updateSelectedLabel();
        });
        findViewById(R.id.btnSaveLayout).setOnClickListener(v -> {
            repo.saveGamepadProfiles(allProfiles);
            repo.setActiveGamepadName(activeProfile.name);
            Toast.makeText(this, "Diseño guardado: " + activeProfile.name, Toast.LENGTH_SHORT).show();
            toggleEditMode();
        });

        seekOpacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    gamepadView.setOpacity(0.25f + (progress / 100f));
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        if (getIntent().getBooleanExtra(EXTRA_START_EDIT, false)) {
            toggleEditMode();
        }
    }

    private void updateSelectedLabel() {
        if (selectedElement == null) {
            tvSelectedEl.setText("Arrastra un botón");
        } else {
            tvSelectedEl.setText(selectedElement.label + " (" + Math.round(selectedElement.sizeDp) + "dp)");
        }
    }

    private void toggleEditMode() {
        boolean next = !gamepadView.isEditMode();
        gamepadView.setEditMode(next);
        editPanel.setVisibility(next ? View.VISIBLE : View.GONE);
        btnEditToggle.setText(next ? "Probar" : "Editar");
        tvInputStatus.setText(next ? "Modo edición: arrastra los botones y ajusta tamaño/opacidad" : "Listo — toca botones o conecta un mando USB/BT");
    }

    private GamepadProfile findProfile(String name) {
        if (name == null) return null;
        for (GamepadProfile p : allProfiles) {
            if (p.name.equals(name)) return p;
        }
        return null;
    }

    @Override
    public boolean onGenericMotionEvent(MotionEvent event) {
        if ((event.getSource() & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK
                && event.getAction() == MotionEvent.ACTION_MOVE) {
            float lx = event.getAxisValue(MotionEvent.AXIS_X);
            float ly = event.getAxisValue(MotionEvent.AXIS_Y);
            float rx = event.getAxisValue(MotionEvent.AXIS_Z);
            float ry = event.getAxisValue(MotionEvent.AXIS_RZ);
            float lt = event.getAxisValue(MotionEvent.AXIS_LTRIGGER);
            float rt = event.getAxisValue(MotionEvent.AXIS_RTRIGGER);
            String msg = String.format(Locale.US,
                    "Mando físico: L(%.2f,%.2f) R(%.2f,%.2f) LT=%.1f RT=%.1f",
                    lx, ly, rx, ry, lt, rt);
            tvInputStatus.setText(msg);
            return true;
        }
        return super.onGenericMotionEvent(event);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if ((event.getSource() & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD
                || (event.getSource() & InputDevice.SOURCE_DPAD) == InputDevice.SOURCE_DPAD) {
            tvInputStatus.setText("Mando físico tecla: " + KeyEvent.keyCodeToString(keyCode));
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                controller.hide(WindowInsets.Type.statusBars() | WindowInsets.Type.navigationBars());
                controller.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            );
        }
    }
}
