Este directorio contiene el manifest de un addon propio de ejemplo.

Para probar un addon real, sirve este directorio desde un servidor HTTP y usa:
http://TU_HOST/manifest.json

El servidor debe responder también a:
GET /catalog/movie/garyflix-demo.json
GET /meta/movie/<id>.json
GET /stream/movie/<id>.json

No se añaden aquí fuentes de streaming de terceros no autorizadas.
