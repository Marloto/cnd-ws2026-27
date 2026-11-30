# Build stage: Alpine + Node + npm, nur zum Installieren der Abhängigkeiten
# Gleiches Basis-Image wie zur Laufzeit: native Module (bcrypt) passen zu musl und Node-Version
FROM alpine:3.24.4 AS deps
RUN apk add --no-cache nodejs npm
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --omit=dev && npm cache clean --force

# Runtime stage: Alpine + nur Node (kein npm)
FROM alpine:3.24.4
RUN apk add --no-cache nodejs \
 && addgroup -S -g 1001 app \
 && adduser -S -D -H -u 1001 -G app -s /sbin/nologin app
WORKDIR /app
# Dateien gehören root: Anwendung kann den Code lesen, aber nicht verändern
COPY --from=deps /app/node_modules ./node_modules
COPY package.json app.js ./
COPY src ./src
ENV NODE_ENV=production
USER 1001:1001
EXPOSE 3001
# wget stammt aus BusyBox (Alpine)
HEALTHCHECK --interval=10s --timeout=5s --start-period=30s --retries=3 \
  CMD wget -q -O /dev/null http://localhost:3001/health || exit 1
CMD ["node", "app.js"]
