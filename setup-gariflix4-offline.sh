#!/usr/bin/env bash
set -Eeuo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OFFLINE="$ROOT/.offline"
CACHE="$OFFLINE/npm-cache"
NODE_MIN=20

log(){ printf '\n==> %s\n' "$*"; }
die(){ printf '\nERROR: %s\n' "$*" >&2; exit 1; }

node_version(){ node -p 'process.versions.node.split(".")[0]' 2>/dev/null || echo 0; }
require_tools(){
  command -v node >/dev/null 2>&1 || die "Node.js no está instalado. GARIFLIX4 requiere Node $NODE_MIN+."
  command -v npm >/dev/null 2>&1 || die "npm no está instalado."
  (( $(node_version) >= NODE_MIN )) || die "Node.js $(node -v) es demasiado antiguo; se requiere Node $NODE_MIN+."
}

prepare_project(){
  local dir="$1"
  [[ -f "$dir/package.json" ]] || die "No existe package.json en $dir"
  mkdir -p "$CACHE"
  log "Preparando dependencias offline: ${dir#$ROOT/}"
  (cd "$dir" && npm install --cache "$CACHE" --prefer-offline --no-audit --no-fund)
  (cd "$dir" && npm cache add . --cache "$CACHE" >/dev/null 2>&1 || true)
}

restore_project(){
  local dir="$1"
  [[ -f "$dir/package.json" ]] || die "No existe package.json en $dir"
  [[ -d "$CACHE" ]] || die "No existe la caché offline: $CACHE"
  log "Restaurando dependencias offline: ${dir#$ROOT/}"
  (cd "$dir" && npm ci --offline --cache "$CACHE" --no-audit --no-fund) \
    || (cd "$dir" && npm install --offline --cache "$CACHE" --prefer-offline --no-audit --no-fund)
}

verify(){
  log "Verificando dependencias de GARIFLIX4"
  [[ -x "$ROOT/apps/web/node_modules/.bin/next" ]] || die "Falta Next.js en apps/web/node_modules. Ejecuta primero: $0 prepare"
  [[ -x "$ROOT/desktop/node_modules/.bin/electron-builder" ]] || die "Falta electron-builder en desktop/node_modules. Ejecuta primero: $0 prepare"
  [[ -x "$ROOT/desktop/node_modules/.bin/electron" ]] || die "Falta Electron en desktop/node_modules. Ejecuta primero: $0 prepare"
  echo "Next.js: OK"
  echo "Electron: OK"
  echo "electron-builder: OK"
}

package_offline(){
  log "Empaquetando estado offline"
  mkdir -p "$OFFLINE"
  tar -C "$ROOT" -czf "$OFFLINE/gariflix4-node_modules.tgz" apps/web/node_modules desktop/node_modules
  (cd "$OFFLINE" && sha256sum gariflix4-node_modules.tgz > gariflix4-node_modules.tgz.sha256)
  echo "Paquete: $OFFLINE/gariflix4-node_modules.tgz"
}

restore_bundle(){
  local bundle="$OFFLINE/gariflix4-node_modules.tgz"
  [[ -f "$bundle" ]] || die "No existe $bundle"
  if command -v sha256sum >/dev/null 2>&1 && [[ -f "$bundle.sha256" ]]; then
    (cd "$OFFLINE" && sha256sum -c gariflix4-node_modules.tgz.sha256)
  fi
  rm -rf "$ROOT/apps/web/node_modules" "$ROOT/desktop/node_modules"
  tar -C "$ROOT" -xzf "$bundle"
  verify
}

usage(){
  cat <<USAGE
GARIFLIX4 SteamOS/offline dependency helper

Uso:
  $0 prepare   # requiere conexión; instala y llena la caché npm
  $0 package   # crea .offline/gariflix4-node_modules.tgz + SHA256
  $0 restore   # restaura el paquete sin Internet
  $0 verify    # comprueba Next/Electron/electron-builder

Nota: la primera preparación necesita acceso a npm. Después, package/restore
permiten trasladar el entorno de dependencias a una máquina SteamOS offline.
USAGE
}

require_tools
case "${1:-}" in
  prepare)
    prepare_project "$ROOT/apps/web"
    prepare_project "$ROOT/desktop"
    verify
    ;;
  package)
    verify
    package_offline
    ;;
  restore)
    restore_bundle
    ;;
  verify)
    verify
    ;;
  *) usage; exit 2;;
esac
