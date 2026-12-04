# Arquitectura

```text
Browser / Android TV
        |
        v
   Garyflix API
    |       |
    v       v
PostgreSQL  Addon Engine ---> HTTP/JSON addons
    |
    +--> users
    +--> library
    +--> history
    +--> installed addons
```

El motor implementa el patrón de recursos del protocolo de addons: manifest, catalog, meta, stream y subtitles.

## Flujo

1. Login -> access token + refresh token.
2. Frontend guarda tokens en almacenamiento local.
3. API valida JWT.
4. Biblioteca e historial se persisten en PostgreSQL.
5. Al instalar un addon se descarga y valida `manifest.json`.
6. Las solicitudes de recursos se hacen server-side desde el backend.
7. El frontend recibe metadatos/streams y el reproductor reproduce una URL autorizada.

## Producción

Para una instalación pública:
- HTTPS obligatorio.
- cookies HttpOnly/Secure para refresh tokens.
- rate limiting.
- CSRF protection si se usan cookies.
- SSRF protection por resolución DNS/IP y allowlists.
- límites de tamaño/tiempo en addons.
- observabilidad y logs.
- secret manager.
