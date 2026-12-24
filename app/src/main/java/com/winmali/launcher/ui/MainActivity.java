package com.winmali.launcher.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.winmali.launcher.R;
import com.winmali.launcher.data.HardwareDetector;
import com.winmali.launcher.data.PresetLibrary;
import com.winmali.launcher.data.RuntimeChecker;
import com.winmali.launcher.data.StorageRepository;
import com.winmali.launcher.model.ContainerConfig;
import com.winmali.launcher.model.GamepadProfile;

import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private HardwareDetector.DeviceInfo deviceInfo;
    private StorageRepository repo;
    private List<ContainerConfig> containers;
    private List<GamepadProfile> gamepadProfiles;
    private List<RuntimeChecker.RuntimeEngine> runtimes;

    private LinearLayout contentContainer;
    private TextView tvRuntimeStatusChip;
    private BottomNavigationView bottomNav;
    private int currentTabId = R.id.nav_home;

    private static final String[] RESOLUTIONS = {"640x480", "800x600", "960x540", "1024x576", "1280x720"};
    private static final String[] DRIVERS = {"WineD3D / Wrapper", "Vortek (Vulkan 1.0)", "Wrapper (Bionic Mali)", "VirGL / WineD3D", "Turnip (Adreno)"};
    private static final String[] DX_WRAPPERS = {"WineD3D (OpenGL/GLES)", "DXVK 1.10.3 Sarek (async)", "DXVK 2.3.1 / Sarek", "DXML (Experimental Mali)", "DXVK 2.4.1"};
    private static final String[] BCN_MODES = {"ASTC (Cache en disco)", "ETC2 (Fallback rápido)", "Nativo (desactivado)"};
    private static final String[] BOX64_PRESETS = {"COMPATIBILITY", "STABILITY", "INTERMEDIATE", "PERFORMANCE"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        repo = new StorageRepository(this);
        deviceInfo = HardwareDetector.detect(this);
        containers = repo.loadContainers(deviceInfo);
        gamepadProfiles = repo.loadGamepadProfiles();
        runtimes = RuntimeChecker.checkAll(this);

        contentContainer = findViewById(R.id.contentContainer);
        tvRuntimeStatusChip = findViewById(R.id.tvRuntimeStatusChip);
        bottomNav = findViewById(R.id.bottomNav);

        updateHeaderChip();

        bottomNav.setOnItemSelectedListener(item -> {
            currentTabId = item.getItemId();
            renderCurrentTab();
            return true;
        });

        renderCurrentTab();
    }

    @Override
    protected void onResume() {
        super.onResume();
        gamepadProfiles = repo.loadGamepadProfiles();
        runtimes = RuntimeChecker.checkAll(this);
        updateHeaderChip();
        renderCurrentTab();
    }

    private void updateHeaderChip() {
        RuntimeChecker.RuntimeEngine installed = findFirstInstalledRuntime();
        if (installed != null) {
            tvRuntimeStatusChip.setText("Motor listo");
            tvRuntimeStatusChip.setTextColor(ContextCompat.getColor(this, R.color.accent_emerald));
        } else {
            tvRuntimeStatusChip.setText("Falta motor");
            tvRuntimeStatusChip.setTextColor(ContextCompat.getColor(this, R.color.accent_amber));
        }
    }

    private RuntimeChecker.RuntimeEngine findFirstInstalledRuntime() {
        for (RuntimeChecker.RuntimeEngine r : runtimes) {
            if (r.isInstalled()) return r;
        }
        return null;
    }

    private void renderCurrentTab() {
        contentContainer.removeAllViews();
        if (currentTabId == R.id.nav_home) {
            renderHome();
        } else if (currentTabId == R.id.nav_containers) {
            renderContainers();
        } else if (currentTabId == R.id.nav_gamepad) {
            renderGamepadTab();
        } else if (currentTabId == R.id.nav_runtimes) {
            renderRuntimes();
        }
    }

    // ==================== HOME TAB ====================
    private void renderHome() {
        // Honest runtime notice banner
        LinearLayout notice = new LinearLayout(this);
        notice.setOrientation(LinearLayout.VERTICAL);
        notice.setBackgroundResource(R.drawable.bg_notice_banner);
        notice.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams noticeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noticeLp.setMargins(0, dp(4), 0, dp(12));
        notice.setLayoutParams(noticeLp);

        RuntimeChecker.RuntimeEngine installed = findFirstInstalledRuntime();
        TextView nTitle = makeText(
                installed != null
                        ? "Motor detectado: " + installed.title
                        : "Aviso: este APK no incluye Wine + Box64 (~150–500 MB)",
                13, true, ContextCompat.getColor(this, installed != null ? R.color.accent_emerald : R.color.accent_amber));
        TextView nBody = makeText(
                installed != null
                        ? "Usa los perfiles optimizados para tu procesador y tu Gamepad Virtual, y copia/aplica los ajustes en " + installed.title + "."
                        : "WinMali te da detección de SoC/GPU, perfiles listos para Helio G81 Ultra / G85, Unisoc y Exynos, y gamepad virtual editable. Para ejecutar archivos .exe, instala Orion Emu o Winlator Mali desde la pestaña Motores.",
                12, false, ContextCompat.getColor(this, R.color.text_primary));
        nBody.setPadding(0, dp(4), 0, 0);
        notice.addView(nTitle);
        notice.addView(nBody);
        contentContainer.addView(notice);

        // Hardware diagnostic card
        MaterialCardView hwCard = makeCard();
        LinearLayout hwBox = makeCardInner();
        hwBox.addView(makeSectionBadge(deviceInfo.family.displayName,
                deviceInfo.family.isMali ? R.color.accent_cyan : R.color.accent_emerald));

        TextView tvModel = makeText(deviceInfo.deviceModel, 17, true, ContextCompat.getColor(this, R.color.text_primary));
        tvModel.setPadding(0, dp(8), 0, dp(4));
        hwBox.addView(tvModel);

        hwBox.addView(makeKeyValue("SoC", deviceInfo.socName));
        hwBox.addView(makeKeyValue("GPU", deviceInfo.gpuRenderer));
        hwBox.addView(makeKeyValue("Vulkan", deviceInfo.vulkanVersion));
        hwBox.addView(makeKeyValue("CPU / RAM", deviceInfo.cpuCores + " núcleos  •  " + (deviceInfo.ramTotalMb / 1024f >= 1 ? String.format(java.util.Locale.US, "%.1f GB", deviceInfo.ramTotalMb / 1024f) : deviceInfo.ramTotalMb + " MB")));
        hwBox.addView(makeKeyValue("ABI / OS", deviceInfo.primaryAbi + "  •  " + deviceInfo.androidVersion));

        TextView tvRec = makeText(deviceInfo.compatibilityNote, 12, false, ContextCompat.getColor(this, R.color.text_secondary));
        tvRec.setPadding(0, dp(10), 0, 0);
        hwBox.addView(tvRec);

        LinearLayout hwActions = makeRow(dp(12));
        MaterialButton btnApplyPreset = makePrimaryButton("Crear perfil recomendado");
        btnApplyPreset.setOnClickListener(v -> {
            ContainerConfig preset = PresetLibrary.createPreset(deviceInfo.recommendedPresetId);
            containers.add(0, preset);
            repo.saveContainers(containers);
            Toast.makeText(this, "Creado: " + preset.name, Toast.LENGTH_SHORT).show();
            bottomNav.setSelectedItemId(R.id.nav_containers);
        });
        MaterialButton btnTestPad = makeOutlineButton("Probar Gamepad");
        btnTestPad.setOnClickListener(v -> openGamepad(repo.getActiveGamepadName(), false));

        hwActions.addView(btnApplyPreset, weightedParams(1f, 0, 0, dp(6), 0));
        hwActions.addView(btnTestPad, weightedParams(0.85f, dp(6), 0, 0, 0));
        hwBox.addView(hwActions);
        hwCard.addView(hwBox);
        contentContainer.addView(hwCard);

        // Quick Presets Section
        contentContainer.addView(makeHeading("Perfiles rápidos por procesador"));
        for (PresetLibrary.PresetMeta meta : PresetLibrary.getPresetMetas()) {
            MaterialCardView pc = makeCard();
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14), dp(12), dp(14), dp(12));

            LinearLayout infoCol = new LinearLayout(this);
            infoCol.setOrientation(LinearLayout.VERTICAL);
            infoCol.addView(makeText(meta.title, 14, true, ContextCompat.getColor(this, R.color.text_primary)));
            TextView sub = makeText(meta.subtitle, 11, false, ContextCompat.getColor(this, R.color.text_secondary));
            sub.setPadding(0, dp(2), 0, 0);
            infoCol.addView(sub);

            row.addView(infoCol, weightedParams(1f, 0, 0, dp(8), 0));

            MaterialButton addBtn = makeOutlineButton("+ Crear");
            addBtn.setOnClickListener(v -> {
                ContainerConfig c = PresetLibrary.createPreset(meta.id);
                containers.add(0, c);
                repo.saveContainers(containers);
                Toast.makeText(this, "Agregado: " + c.name, Toast.LENGTH_SHORT).show();
                bottomNav.setSelectedItemId(R.id.nav_containers);
            });
            row.addView(addBtn);
            pc.addView(row);
            contentContainer.addView(pc);
        }
    }

    // ==================== CONTAINERS TAB ====================
    private void renderContainers() {
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams topLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        topLp.setMargins(0, dp(6), 0, dp(10));
        topRow.setLayoutParams(topLp);

        topRow.addView(makeText("Mis contenedores (" + containers.size() + ")", 16, true, ContextCompat.getColor(this, R.color.text_primary)),
                weightedParams(1f, 0, 0, dp(8), 0));

        MaterialButton btnNew = makePrimaryButton("+ Nuevo");
        btnNew.setOnClickListener(v -> showPresetPickerForNewContainer());
        topRow.addView(btnNew);
        contentContainer.addView(topRow);

        if (containers.isEmpty()) {
            contentContainer.addView(makeText("No hay contenedores todavía. Toca '+ Nuevo' para crear uno.", 13, false, ContextCompat.getColor(this, R.color.text_secondary)));
            return;
        }

        for (int i = 0; i < containers.size(); i++) {
            final int index = i;
            final ContainerConfig c = containers.get(i);
            MaterialCardView card = makeCard();
            LinearLayout box = makeCardInner();

            box.addView(makeText(c.name, 16, true, ContextCompat.getColor(this, R.color.text_primary)));
            TextView exe = makeText(c.exePath + (c.execArgs.isEmpty() ? "" : " " + c.execArgs), 11, false, ContextCompat.getColor(this, R.color.accent_cyan));
            exe.setPadding(0, dp(2), 0, dp(6));
            box.addView(exe);

            box.addView(makeKeyValue("Resolución", c.resolution + "  •  VRAM " + c.videoMemoryMb + " MB  •  " + (c.fpsLimit == 0 ? "Sin límite" : c.fpsLimit + " FPS")));
            box.addView(makeKeyValue("Driver / DX", c.graphicsDriver + "  •  " + c.dxWrapper));
            box.addView(makeKeyValue("Mali BCn / Box64", c.bcnEmulation + "  •  " + c.box64Preset));
            box.addView(makeKeyValue("Gamepad", c.gamepadProfileName));

            LinearLayout btnRow1 = makeRow(dp(10));
            MaterialButton btnRun = makePrimaryButton("Lanzar / Motor");
            btnRun.setOnClickListener(v -> launchContainerFlow(c));
            MaterialButton btnEdit = makeOutlineButton("Editar");
            btnEdit.setOnClickListener(v -> showContainerEditDialog(c));
            MaterialButton btnPad = makeOutlineButton("Gamepad");
            btnPad.setOnClickListener(v -> openGamepad(c.gamepadProfileName, false));

            btnRow1.addView(btnRun, weightedParams(1.1f, 0, 0, dp(4), 0));
            btnRow1.addView(btnEdit, weightedParams(0.8f, dp(4), 0, dp(4), 0));
            btnRow1.addView(btnPad, weightedParams(0.85f, dp(4), 0, 0, 0));
            box.addView(btnRow1);

            LinearLayout btnRow2 = makeRow(dp(6));
            MaterialButton btnCopy = makeTextButton("Copiar", R.color.accent_cyan);
            btnCopy.setOnClickListener(v -> {
                copyToClipboard("WinMali Config", c.toWinlatorSummaryText());
                Toast.makeText(this, "Configuración copiada al portapapeles", Toast.LENGTH_SHORT).show();
            });
            MaterialButton btnShare = makeTextButton("Compartir", R.color.text_secondary);
            btnShare.setOnClickListener(v -> shareText(c.name, c.toWinlatorSummaryText()));
            MaterialButton btnDup = makeTextButton("Duplicar", R.color.text_secondary);
            btnDup.setOnClickListener(v -> {
                containers.add(index + 1, c.copyWithNewId(c.name + " (copia)"));
                repo.saveContainers(containers);
                renderContainers();
            });
            MaterialButton btnDel = makeTextButton("Borrar", R.color.accent_rose);
            btnDel.setOnClickListener(v -> new AlertDialog.Builder(this)
                    .setTitle("¿Eliminar contenedor?")
                    .setMessage(c.name)
                    .setPositiveButton("Eliminar", (d, w) -> {
                        containers.remove(index);
                        repo.saveContainers(containers);
                        renderContainers();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show());

            btnRow2.addView(btnCopy);
            btnRow2.addView(btnShare);
            btnRow2.addView(btnDup);
            btnRow2.addView(btnDel);
            box.addView(btnRow2);

            card.addView(box);
            contentContainer.addView(card);
        }
    }

    // ==================== GAMEPAD TAB ====================
    private void renderGamepadTab() {
        contentContainer.addView(makeHeading("Perfiles de Gamepad Virtual"));
        TextView desc = makeText(
                "Prueba y edita controles multitáctiles en pantalla horizontal: sticks analógicos, cruceta 8 direcciones, ABXY, L1/L2/R1/R2, teclas PC y trackpad mouse. También detecta mandos físicos USB/Bluetooth.",
                12, false, ContextCompat.getColor(this, R.color.text_secondary));
        desc.setPadding(0, 0, 0, dp(10));
        contentContainer.addView(desc);

        String activeName = repo.getActiveGamepadName();
        for (GamepadProfile p : gamepadProfiles) {
            MaterialCardView card = makeCard();
            LinearLayout box = makeCardInner();

            LinearLayout header = new LinearLayout(this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.addView(makeText(p.name, 15, true, ContextCompat.getColor(this, R.color.text_primary)),
                    weightedParams(1f, 0, 0, dp(8), 0));
            if (p.name.equals(activeName)) {
                header.addView(makeSectionBadge("ACTIVO", R.color.accent_emerald));
            }
            box.addView(header);

            TextView meta = makeText(p.elements.size() + " controles  •  Opacidad " + Math.round(p.opacity * 100) + "%",
                    12, false, ContextCompat.getColor(this, R.color.text_secondary));
            meta.setPadding(0, dp(4), 0, dp(8));
            box.addView(meta);

            LinearLayout row = makeRow(dp(4));
            MaterialButton btnPlay = makePrimaryButton("Probar");
            btnPlay.setOnClickListener(v -> {
                repo.setActiveGamepadName(p.name);
                openGamepad(p.name, false);
            });
            MaterialButton btnEdit = makeOutlineButton("Editar diseño");
            btnEdit.setOnClickListener(v -> {
                repo.setActiveGamepadName(p.name);
                openGamepad(p.name, true);
            });
            MaterialButton btnJson = makeTextButton("JSON", R.color.accent_cyan);
            btnJson.setOnClickListener(v -> {
                try {
                    copyToClipboard("Gamepad JSON", p.toJson().toString(2));
                    Toast.makeText(this, "Layout JSON copiado", Toast.LENGTH_SHORT).show();
                } catch (JSONException e) {
                    Toast.makeText(this, "Error exportando JSON", Toast.LENGTH_SHORT).show();
                }
            });

            row.addView(btnPlay, weightedParams(0.9f, 0, 0, dp(4), 0));
            row.addView(btnEdit, weightedParams(1.1f, dp(4), 0, dp(4), 0));
            row.addView(btnJson);
            box.addView(row);

            card.addView(box);
            contentContainer.addView(card);
        }

        MaterialButton btnReset = makeOutlineButton("Restaurar perfiles por defecto");
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, dp(8), 0, 0);
        btnReset.setLayoutParams(rlp);
        btnReset.setOnClickListener(v -> {
            gamepadProfiles = PresetLibrary.createDefaultGamepadProfiles();
            repo.saveGamepadProfiles(gamepadProfiles);
            repo.setActiveGamepadName(gamepadProfiles.get(0).name);
            Toast.makeText(this, "Perfiles restaurados", Toast.LENGTH_SHORT).show();
            renderGamepadTab();
        });
        contentContainer.addView(btnReset);
    }

    // ==================== RUNTIMES TAB ====================
    private void renderRuntimes() {
        contentContainer.addView(makeHeading("Motores Windows reales (Wine + Box64)"));
        TextView intro = makeText(
                "Para ejecutar juegos .exe en Android se necesita un motor real (APK de ~150–500 MB con Wine, Box64 y rootfs Linux). WinMali detecta si ya tienes uno instalado:",
                12, false, ContextCompat.getColor(this, R.color.text_secondary));
        intro.setPadding(0, 0, 0, dp(10));
        contentContainer.addView(intro);

        for (RuntimeChecker.RuntimeEngine engine : runtimes) {
            MaterialCardView card = makeCard();
            LinearLayout box = makeCardInner();

            LinearLayout header = new LinearLayout(this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.addView(makeText(engine.title, 15, true, ContextCompat.getColor(this, R.color.text_primary)),
                    weightedParams(1f, 0, 0, dp(8), 0));
            header.addView(makeSectionBadge(
                    engine.isInstalled() ? "INSTALADO" : "NO INSTALADO",
                    engine.isInstalled() ? R.color.accent_emerald : R.color.accent_amber));
            box.addView(header);

            TextView sub = makeText(engine.subtitle, 12, false, ContextCompat.getColor(this, R.color.text_secondary));
            sub.setPadding(0, dp(4), 0, 0);
            box.addView(sub);

            TextView rec = makeText("Recomendado para: " + engine.recommendedFor, 11, false, ContextCompat.getColor(this, R.color.accent_cyan));
            rec.setPadding(0, dp(4), 0, dp(8));
            box.addView(rec);

            LinearLayout actions = makeRow(dp(4));
            if (engine.isInstalled()) {
                MaterialButton openBtn = makePrimaryButton("Abrir " + engine.installedPackage);
                openBtn.setOnClickListener(v -> {
                    Intent launch = RuntimeChecker.getLaunchIntent(this, engine.installedPackage);
                    if (launch != null) startActivity(launch);
                });
                actions.addView(openBtn, weightedParams(1f, 0, 0, dp(6), 0));
            }
            MaterialButton webBtn = makeOutlineButton("GitHub Releases");
            webBtn.setOnClickListener(v -> openUrl(engine.releaseUrl));
            actions.addView(webBtn, weightedParams(engine.isInstalled() ? 0.7f : 1f, engine.isInstalled() ? dp(6) : 0, 0, 0, 0));
            box.addView(actions);

            card.addView(box);
            contentContainer.addView(card);
        }

        // Practical guide card for Helio G81 Ultra / G85, Unisoc, Exynos
        MaterialCardView guide = makeCard();
        LinearLayout gBox = makeCardInner();
        gBox.addView(makeText("Guía rápida para Helio G81 Ultra / G85, Unisoc y Exynos", 14, true, ContextCompat.getColor(this, R.color.accent_cyan)));
        String tips =
                "1. Por qué fallan texturas en Mali: las GPUs ARM Mali no soportan BC1–BC7 nativamente. En Winlator Mali u Orion activa emulación BCn → ASTC (o ETC2).\n\n"
                        + "2. Si un juego da pantalla negra con Vortek: baja la versión máxima de Vulkan a 1.0 y usa DXVK 1.10.3 Sarek, o cambia a WineD3D / VirGL.\n\n"
                        + "3. Resolución ideal en Helio G81 Ultra / G85 (Mali-G52 MC2) y Unisoc: 800×600 (o 640×480) con límite de 30 FPS.\n\n"
                        + "4. Juegos hechos en Unity: añade -force-gfx-direct en argumentos y usa Box64 COMPATIBILITY o STABILITY.\n\n"
                        + "5. Audio cortado: sube la latencia ALSA a 90 ms.";
        TextView tvTips = makeText(tips, 12, false, ContextCompat.getColor(this, R.color.text_primary));
        tvTips.setPadding(0, dp(6), 0, 0);
        gBox.addView(tvTips);
        guide.addView(gBox);
        contentContainer.addView(guide);
    }

    // ==================== DIALOGS & ACTIONS ====================
    private void showPresetPickerForNewContainer() {
        List<PresetLibrary.PresetMeta> metas = PresetLibrary.getPresetMetas();
        String[] labels = new String[metas.size()];
        for (int i = 0; i < metas.size(); i++) {
            labels[i] = metas.get(i).title + "\n" + metas.get(i).subtitle;
        }
        new AlertDialog.Builder(this)
                .setTitle("Elige una plantilla")
                .setItems(labels, (d, which) -> {
                    ContainerConfig c = PresetLibrary.createPreset(metas.get(which).id);
                    containers.add(0, c);
                    repo.saveContainers(containers);
                    renderContainers();
                    showContainerEditDialog(c);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showContainerEditDialog(ContainerConfig c) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_container_edit, null);
        EditText etName = view.findViewById(R.id.etName);
        EditText etExePath = view.findViewById(R.id.etExePath);
        EditText etArgs = view.findViewById(R.id.etArgs);
        Spinner spRes = view.findViewById(R.id.spResolution);
        Spinner spDriver = view.findViewById(R.id.spDriver);
        Spinner spDx = view.findViewById(R.id.spDxWrapper);
        Spinner spBcn = view.findViewById(R.id.spBcn);
        Spinner spBox = view.findViewById(R.id.spBox64);
        Spinner spPad = view.findViewById(R.id.spGamepad);
        EditText etVulkan = view.findViewById(R.id.etVulkan);
        EditText etFps = view.findViewById(R.id.etFps);
        EditText etVram = view.findViewById(R.id.etVram);
        CheckBox cbFs = view.findViewById(R.id.cbFullscreen);
        EditText etEnv = view.findViewById(R.id.etEnvVars);

        etName.setText(c.name);
        etExePath.setText(c.exePath);
        etArgs.setText(c.execArgs);
        etVulkan.setText(c.vulkanMaxVersion);
        etFps.setText(String.valueOf(c.fpsLimit));
        etVram.setText(String.valueOf(c.videoMemoryMb));
        cbFs.setChecked(c.forceFullscreen);
        etEnv.setText(c.envVars);

        setupSpinner(spRes, RESOLUTIONS, c.resolution);
        setupSpinner(spDriver, DRIVERS, c.graphicsDriver);
        setupSpinner(spDx, DX_WRAPPERS, c.dxWrapper);
        setupSpinner(spBcn, BCN_MODES, c.bcnEmulation);
        setupSpinner(spBox, BOX64_PRESETS, c.box64Preset);

        String[] padNames = new String[gamepadProfiles.size()];
        for (int i = 0; i < gamepadProfiles.size(); i++) padNames[i] = gamepadProfiles.get(i).name;
        setupSpinner(spPad, padNames, c.gamepadProfileName);

        new AlertDialog.Builder(this)
                .setTitle("Editar contenedor")
                .setView(view)
                .setPositiveButton("Guardar", (d, w) -> {
                    c.name = etName.getText().toString().trim();
                    if (c.name.isEmpty()) c.name = "Contenedor Mali";
                    c.exePath = etExePath.getText().toString().trim();
                    c.execArgs = etArgs.getText().toString().trim();
                    c.resolution = spRes.getSelectedItem().toString();
                    c.graphicsDriver = spDriver.getSelectedItem().toString();
                    c.dxWrapper = spDx.getSelectedItem().toString();
                    c.bcnEmulation = spBcn.getSelectedItem().toString();
                    c.box64Preset = spBox.getSelectedItem().toString();
                    c.gamepadProfileName = spPad.getSelectedItem().toString();
                    c.vulkanMaxVersion = etVulkan.getText().toString().trim();
                    c.fpsLimit = parseIntSafe(etFps.getText().toString(), 30);
                    c.videoMemoryMb = parseIntSafe(etVram.getText().toString(), 1024);
                    c.forceFullscreen = cbFs.isChecked();
                    c.envVars = etEnv.getText().toString();
                    repo.saveContainers(containers);
                    renderCurrentTab();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void launchContainerFlow(ContainerConfig c) {
        copyToClipboard("WinMali Config", c.toWinlatorSummaryText());
        RuntimeChecker.RuntimeEngine engine = findFirstInstalledRuntime();
        if (engine != null) {
            new AlertDialog.Builder(this)
                    .setTitle("Configuración copiada")
                    .setMessage("Se copió la configuración optimizada de \"" + c.name + "\" al portapapeles.\n\n¿Abrir " + engine.title + " ahora?")
                    .setPositiveButton("Abrir motor", (d, w) -> {
                        Intent launch = RuntimeChecker.getLaunchIntent(this, engine.installedPackage);
                        if (launch != null) startActivity(launch);
                    })
                    .setNegativeButton("Solo probar Gamepad", (d, w) -> openGamepad(c.gamepadProfileName, false))
                    .show();
        } else {
            new AlertDialog.Builder(this)
                    .setTitle("Falta motor Wine + Box64")
                    .setMessage("Tu configuración de \"" + c.name + "\" ya se copió al portapapeles.\n\nEste APK no incluye Wine/Box64. Instala Orion Emu o Winlator Mali desde la pestaña Motores para ejecutar archivos .exe.")
                    .setPositiveButton("Ir a Motores", (d, w) -> bottomNav.setSelectedItemId(R.id.nav_runtimes))
                    .setNegativeButton("Probar Gamepad", (d, w) -> openGamepad(c.gamepadProfileName, false))
                    .show();
        }
    }

    private void openGamepad(String profileName, boolean startEdit) {
        Intent intent = new Intent(this, GamepadActivity.class);
        intent.putExtra(GamepadActivity.EXTRA_PROFILE_NAME, profileName);
        intent.putExtra(GamepadActivity.EXTRA_START_EDIT, startEdit);
        startActivity(intent);
    }

    private void setupSpinner(Spinner spinner, String[] items, String selected) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, items);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        for (int i = 0; i < items.length; i++) {
            if (items[i].equals(selected)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void copyToClipboard(String label, String text) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, text));
        }
    }

    private void shareText(String title, String body) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_SUBJECT, title);
        i.putExtra(Intent.EXTRA_TEXT, body);
        startActivity(Intent.createChooser(i, "Compartir configuración"));
    }

    private void openUrl(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo abrir el enlace", Toast.LENGTH_SHORT).show();
        }
    }

    private int parseIntSafe(String s, int fallback) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return fallback;
        }
    }

    // ==================== UI HELPERS ====================
    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }

    private MaterialCardView makeCard() {
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.surface_card));
        card.setRadius(dp(16));
        card.setCardElevation(0);
        card.setStrokeColor(ContextCompat.getColor(this, R.color.stroke_subtle));
        card.setStrokeWidth(dp(1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(lp);
        return card;
    }

    private LinearLayout makeCardInner() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(dp(16), dp(14), dp(16), dp(14));
        return ll;
    }

    private LinearLayout makeRow(int topMarginPx) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, topMarginPx, 0, 0);
        row.setLayoutParams(lp);
        return row;
    }

    private LinearLayout.LayoutParams weightedParams(float weight, int l, int t, int r, int b) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight);
        lp.setMargins(l, t, r, b);
        return lp;
    }

    private TextView makeHeading(String text) {
        TextView tv = makeText(text, 15, true, ContextCompat.getColor(this, R.color.text_primary));
        tv.setPadding(0, dp(8), 0, dp(8));
        return tv;
    }

    private TextView makeSectionBadge(String text, int colorRes) {
        TextView tv = makeText(text, 11, true, ContextCompat.getColor(this, colorRes));
        tv.setBackgroundResource(R.drawable.bg_pill);
        tv.setPadding(dp(10), dp(4), dp(10), dp(4));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tv.setLayoutParams(lp);
        return tv;
    }

    private View makeKeyValue(String key, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(2), 0, dp(2));
        TextView k = makeText(key + ": ", 12, true, ContextCompat.getColor(this, R.color.text_muted));
        TextView v = makeText(value, 12, false, ContextCompat.getColor(this, R.color.text_primary));
        row.addView(k);
        row.addView(v, weightedParams(1f, 0, 0, 0, 0));
        return row;
    }

    private TextView makeText(String text, float sp, boolean bold, int color) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

    private MaterialButton makePrimaryButton(String text) {
        MaterialButton btn = new MaterialButton(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextSize(12);
        btn.setCornerRadius(dp(10));
        btn.setBackgroundColor(ContextCompat.getColor(this, R.color.accent_cyan));
        btn.setTextColor(Color.parseColor("#04101B"));
        btn.setInsetTop(0);
        btn.setInsetBottom(0);
        return btn;
    }

    private MaterialButton makeOutlineButton(String text) {
        MaterialButton btn = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextSize(12);
        btn.setCornerRadius(dp(10));
        btn.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        btn.setInsetTop(0);
        btn.setInsetBottom(0);
        return btn;
    }

    private MaterialButton makeTextButton(String text, int colorRes) {
        MaterialButton btn = new MaterialButton(this, null, com.google.android.material.R.attr.borderlessButtonStyle);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextSize(11);
        btn.setMinWidth(0);
        btn.setMinimumWidth(0);
        btn.setPadding(dp(8), 0, dp(8), 0);
        btn.setTextColor(ContextCompat.getColor(this, colorRes));
        return btn;
    }
}
