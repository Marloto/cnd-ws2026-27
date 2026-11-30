# Naive Variante: funktioniert - ist aber nicht fuer den Betrieb geeignet
FROM node:22
WORKDIR /app
COPY . .
RUN npm install
ENV DB_PASSWORD=supersecret
EXPOSE 3000
CMD ["node", "server.js"]