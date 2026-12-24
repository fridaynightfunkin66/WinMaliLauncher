# WinMali Launcher (`.apk`)

> **Descarga directa (v1.0.0):** [Descargar WinMali-v1.0.0.apk](https://github.com/fridaynightfunkin66/WinMaliLauncher/raw/main/releases/WinMali-v1.0.0.apk) (`4.6 MB`)

App Android estilo launcher/configurador inspirada en **Winlator** y pensada para teléfonos con **MediaTek (Helio G81 Ultra, G85, G99, Dimensity)**, **Unisoc (T606–T620, T700+)** y **Samsung Exynos** con GPUs **ARM Mali**.

> **Nota importante:** Este APK **no incluye Wine, Box64 ni el `rootfs` Linux (~150–500 MB)**, por lo que **no ejecuta archivos `.exe` por sí solo**. Para ejecutar juegos y apps reales de Windows necesitas instalar un motor real como **Orion Emu**, **Winlator Mali (Bionic 1.2.1)** o **Winlator Oficial (v11.x)** (la app los detecta automáticamente y abre sus páginas oficiales de GitHub Releases).

## Funciones incluidas

- **Diagnóstico real de hardware**: detecta modelo, SoC, GPU (`GLES_RENDERER` vía EGL), versión de Vulkan, núcleos de CPU, RAM y ABI (`arm64-v8a`).
- **Perfiles optimizados por procesador**:
  - **Helio G81 Ultra / G85 (Mali-G52 MC2)** — `800×600`, `WineD3D / Wrapper` o `Vortek (Vulkan 1.0)` + `DXVK 1.10.3 Sarek`, emulación `BCn → ASTC`, Box64 `COMPATIBILITY`.
  - **Unisoc T606–T620 / T700** — bajo consumo (`VirGL / WineD3D`, `ETC2`, `800×600`).
  - **Samsung Exynos (Mali)** — `960×540`, `Wrapper / Vortek`, `DXVK 1.10.3 Sarek`, `BCn → ASTC`.
  - **Helio G99 / Dimensity** — `960×540`, `Wrapper (Bionic Mali)`, `DXVK 2.3.1 / Sarek`.
  - **Snapdragon (Adreno)** — `1280×720`, `Turnip + DXVK`.
- **Gestor de contenedores**: crear, editar, duplicar, eliminar, copiar y compartir configuración (incluye variables de entorno Box64/DXVK y argumentos como `-force-gfx-direct`).
- **Gamepad Virtual multitáctil editable (pantalla horizontal)**:
  - Sticks analógicos (izquierdo y derecho), cruceta 8 direcciones, ABXY, L1/L2/R1/R2, teclas rápidas PC (`ESC`, `TAB`, `ENTER`, `SPACE`, `SHIFT`, `CTRL`, `F1`, `F5`) y **trackpad de mouse**.
  - 3 perfiles iniciales: *Estándar Xbox (3D)*, *Clásico PC (FPS / Mouse)* y *RPG / Indie 2D*.
  - **Modo edición**: arrastrar botones, cambiar tamaño (`-`/`+`), ajustar opacidad, guardar localmente y exportar JSON.
  - Detección de mandos físicos **USB / Bluetooth**.
- **Detector de motores reales**: detecta si ya tienes instalados **Orion Emu**, **Winlator Mali** o **Winlator Oficial**, permite abrirlos directamente o ir a sus lanzamientos oficiales en GitHub.

## Compilar manualmente

```bash
gradle assembleDebug assembleRelease --no-daemon
```

Los APK generados quedan en:
- `app/build/outputs/apk/release/app-release.apk` (firmado con debug keystore, listo para instalar en pruebas)
- `app/build/outputs/apk/debug/app-debug.apk`
