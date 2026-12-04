# Garyflix

Clon funcional de plataforma de streaming inspirado en Stremio, con identidad propia.

Incluye:
- Frontend Next.js + React + Tailwind
- Backend Express + TypeScript
- PostgreSQL + Prisma
- Registro/login con JWT + refresh token
- Biblioteca, favoritos, historial y progreso
- Reproductor HTML5/HLS.js
- Motor de addons compatible con el protocolo HTTP/JSON de Stremio
- Instalación de addons por URL/manifest.json
- Catálogo local de addons propios
- Docker Compose
- Aplicación Android TV nativa con Jetpack Compose for TV

## Requisitos

- Docker + Docker Compose
- Node.js 20+ (solo si quieres desarrollar fuera de Docker)
- Android Studio (para Android TV)

## Arranque rápido

```bash
cp .env.example .env
docker compose up --build
```

Web: http://localhost:3000
API: http://localhost:4000
Health: http://localhost:4000/health

Usuario demo:
- email: demo@garyflix.local
- password: Demo123!

El usuario demo se crea automáticamente al arrancar el backend.

## Addons

En la sección Complementos puedes instalar un addon escribiendo la URL de su `manifest.json`.

Garyflix entiende:
- `/manifest.json`
- `/catalog/{type}/{id}.json`
- `/meta/{type}/{id}.json`
- `/stream/{type}/{id}.json`
- `/subtitles/{type}/{id}.json`

También admite `extra` para búsquedas/paginación en catálogos.

Por seguridad, el backend aplica una lista de bloqueos básicos contra localhost/loopback y esquemas no HTTP(S). Para producción añade allowlists, SSRF protection más estricta, timeouts y límites de respuesta.

## Android TV

Abre `android-tv/` en Android Studio y configura:

```text
GARYFLIX_API_BASE_URL=http://10.0.2.2:4000
```

Para un dispositivo físico usa la IP LAN de tu ordenador, por ejemplo:

```text
http://192.168.1.50:4000
```

El cliente Android TV consume el mismo backend, muestra Home/Biblioteca/Addons y abre streams HTTP/HLS en ExoPlayer.

## Producción

Cambia obligatoriamente:
- JWT_SECRET
- REFRESH_TOKEN_SECRET
- DATABASE_URL
- CORS_ORIGIN
- credenciales demo
- configuración de proxy/SSRF

No se incluyen fuentes de contenido que infrinjan derechos de autor. El motor de addons permite integrar servicios y fuentes que tengas derecho a utilizar.
