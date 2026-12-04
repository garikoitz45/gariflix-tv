# Garyflix — build de distribución

## Android APK

Requisitos: JDK 17+, Android SDK 36 y Gradle 8.13+.

Para firmar el APK release, define:
- `GARYFLIX_KEYSTORE`
- `GARYFLIX_KEYSTORE_PASSWORD`
- `GARYFLIX_KEY_ALIAS`
- `GARYFLIX_KEY_PASSWORD`

Sin esas variables, Gradle puede producir un release sin firma válida para distribución; para publicar, usa siempre una keystore de producción.

```bash
cd android-tv
gradle :app:assembleRelease
```

Salida: `android-tv/app/build/outputs/apk/release/app-release.apk`

## AppImage / EXE

El frontend se exporta como HTML estático para escritorio y se empaqueta con Electron. La API sigue siendo configurable mediante `NEXT_PUBLIC_API_URL` durante la compilación.

```bash
cd desktop
npm install
npm run dist:linux
npm run dist:win
```

Los artefactos aparecen en `dist/`.

### Nota sobre producción

El cliente web necesita una API accesible. Antes de distribuir, cambia `NEXT_PUBLIC_API_URL` de `http://localhost:4000` a la URL HTTPS pública de tu API.
