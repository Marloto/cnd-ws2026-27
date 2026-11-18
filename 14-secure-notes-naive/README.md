# secure-notes-naive

Kleine Notes-API (Express) - so, wie sie in vielen Tutorials aussieht. Sie funktioniert, ist aber
**nicht** für den Betrieb geeignet. Ausgangspunkt für die Analyse im Abschnitt "Sichere Images".

```bash
docker build -t notes-naive .
docker run -d --name notes -p 3000:3000 notes-naive
curl -X POST localhost:3000/notes -H 'content-type: application/json' -d '{"text":"hi"}'
curl localhost:3000/notes
./check.sh notes
docker rm -f notes
```

## Aufgabe

Führen Sie `check.sh` aus und notieren Sie für jede Prüfung:

- Was beobachten Sie?
- Warum ist das ein Problem, wenn ein Angreifer Code in diesem Dienst ausführen kann?
- Liegt das Problem im **Image** oder in der Art, wie der Container **gestartet** wird?