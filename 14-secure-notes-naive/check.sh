#!/bin/sh
# Prueft einen laufenden Container auf typische Schwachstellen.
#   ./check.sh <name|id>  (Default: notes, z.B. aus "docker run --name notes ...")
# Ein Hilfscontainer im PID-Namespace des Ziels liest /proc/1 - das funktioniert
# auch fuer Images ohne Shell (distroless).

C=${1:-notes}
[ -z "$C" ] && { echo "kein Container gefunden"; exit 1; }
IMAGE=$(docker inspect --format '{{.Image}}' "$C")
DEBUG="docker run --rm --pid=container:$C --cap-add SYS_PTRACE alpine:3.22"
# node liegt bei distroless nicht im PATH
NODE=node; docker exec "$C" node -v >/dev/null 2>&1 || NODE=/nodejs/bin/node

line() { printf '\n== %s\n' "$1"; }

line "1. Image-Groesse"
echo "$(( $(docker image inspect --format '{{.Size}}' "$IMAGE") / 1000000 )) MB"

line "2. User des Prozesses (PID 1 im Container)"
$DEBUG sh -c 'grep -E "^(Uid|Gid)" /proc/1/status'

line "3. Secrets im Image (ENV / History / Dateien)"
docker image inspect --format '{{json .Config.Env}}' "$IMAGE"
docker history --no-trunc --format '{{.CreatedBy}}' "$IMAGE" | grep -i -E 'password|secret|token' || echo "History: keine Treffer"
$DEBUG sh -c 'ls /proc/1/root/app/.env 2>/dev/null && echo ".env im Container!" || echo ".env: nicht vorhanden"'

line "4. Inhalt von /app"
$DEBUG sh -c 'ls -a /proc/1/root/app'

line "5. Kann die Anwendung ihren eigenen Code aendern?"
# prueft nur die Schreibrechte - veraendert nichts (Bind-Mount!)
docker exec "$C" $NODE -e "try{require('fs').accessSync('/app/server.js',require('fs').constants.W_OK);console.log('JA - Code veraenderbar')}catch(e){console.log('nein - '+e.code)}"

line "6. Werkzeuge fuer Angreifer (Shell, Paketmanager, curl)"
docker exec "$C" sh -c 'which sh apt apk curl wget' 2>&1

line "7. Capabilities und NoNewPrivs"
$DEBUG sh -c 'grep -E "^(CapEff|CapBnd|NoNewPrivs)" /proc/1/status'

line "8. Ressourcen-Limits"
docker stats --no-stream --format 'MEM {{.MemUsage}}  PIDs {{.PIDs}}' "$C"
docker inspect --format 'PidsLimit={{.HostConfig.PidsLimit}} ReadonlyRootfs={{.HostConfig.ReadonlyRootfs}}' "$C"

line "9. Netzwerk: erreicht der Container das Internet?"
docker exec "$C" $NODE -e "fetch('https://example.com',{signal:AbortSignal.timeout(3000)}).then(()=>console.log('JA - Internet erreichbar')).catch(()=>console.log('nein'))"

line "10. Publizierte Ports"
docker port "$C" || true

line "11. Mounts"
docker inspect --format '{{range .Mounts}}{{.Type}} {{.Source}} -> {{.Destination}} rw={{.RW}}{{"\n"}}{{end}}' "$C"

line "12. Veraenderungen im Container-Layer (docker diff)"
DIFF=$(docker diff "$C")
[ -n "$DIFF" ] && echo "$DIFF" | head -10 || echo "keine Aenderungen"