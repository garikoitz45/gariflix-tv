# Garyflix Android (móvil + Android TV)

App nativa (Kotlin + Jetpack Compose + Media3/ExoPlayer). Mismo menú y skin que la web:
**Inicio · Biblioteca · Complementos · Ajustes**, negro `#070707` y rojo `#E31B23`.

## Qué hace
- Funciona sin cuenta; con **login/registro** sincroniza entre dispositivos biblioteca, progreso ("Continuar viendo") y complementos.
- Complementos con el protocolo Stremio (`manifest.json`, `catalog`, `meta`, `stream`), búsqueda y series con episodios.
- Reproductor HLS/MP4 con reanudación y guardado de progreso cada 15 s.
- Mando a distancia (D-pad) con foco visible en rojo, y pantalla táctil.
- HTTP plano permitido (streams tipo `http://IP:puerto/...m3u8`).
- Streams HTTP/HLS se reproducen internamente.
- `externalUrl`, enlaces `magnet` y torrents (`infoHash`) se abren con una app compatible instalada.

## Compilar el APK
**Opción A – GitHub (sin instalar nada):** sube el proyecto a un repo → pestaña *Actions* → *Compilar APK* → *Run workflow*.
El APK aparece en *Artifacts → Garyflix-apk*. Con un tag `v2.0.0` además se publica en *Releases*.

**Opción B – local:** JDK 17 + Android SDK 35 + Gradle 8.9:
```bash
cd android-tv && gradle :app:assembleRelease
# android-tv/app/build/outputs/apk/release/app-release.apk
```
Sin keystore propia se firma con la de depuración (instalable). Para firma propia define
`GARYFLIX_KEYSTORE`, `GARYFLIX_KEYSTORE_PASSWORD`, `GARYFLIX_KEY_ALIAS`, `GARYFLIX_KEY_PASSWORD`.

## Servidor para el login
La API (`docker compose up --build`) debe ser alcanzable desde el móvil/TV (IP de tu LAN o dominio, p. ej. `http://192.168.1.50:4000`).
Escribe esa URL en **Ajustes → Servidor** o en la pantalla de login (o fíjala al compilar con la variable `GARYFLIX_API_BASE_URL`).
