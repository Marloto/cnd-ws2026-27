# Alpine + nur nginx, keine Module, kein Default-Content
FROM alpine:3.24.4
RUN apk add --no-cache nginx \
 && rm -rf /etc/nginx/http.d /var/lib/nginx/html \
 && addgroup -S -g 1001 app \
 && adduser -S -D -H -u 1001 -G app -s /sbin/nologin app
COPY nginx.conf /etc/nginx/nginx.conf
# Dateien gehören root: nginx kann ausliefern, aber nichts verändern
COPY index.html /usr/share/nginx/html/
COPY css/ /usr/share/nginx/html/css/
COPY js/ /usr/share/nginx/html/js/
USER 1001:1001
EXPOSE 8080
HEALTHCHECK --interval=10s --timeout=5s --start-period=5s --retries=3 \
  CMD wget -q -O /dev/null http://127.0.0.1:8080/ || exit 1
# -e: Fehlerlog schon vor dem Lesen der Konfiguration auf stderr
CMD ["nginx", "-e", "/dev/stderr", "-g", "daemon off;"]
