const express = require('express');
const fs = require('fs');
const path = require('path');

const PORT = process.env.PORT || 3000;
const DATA_DIR = process.env.DATA_DIR || path.join(__dirname, 'data');
const DATA = path.join(DATA_DIR, 'notes.json');

// Secrets: bevorzugt aus Datei (/run/secrets/...), Fallback ENV (nur naive Variante)
const dbPassword = process.env.DB_PASSWORD_FILE
  ? fs.readFileSync(process.env.DB_PASSWORD_FILE, 'utf8').trim()
  : process.env.DB_PASSWORD;
console.log(`db password configured: ${dbPassword ? 'yes' : 'no'}`);

const load = () => (fs.existsSync(DATA) ? JSON.parse(fs.readFileSync(DATA)) : []);

const app = express();
app.use(express.json({ limit: '10kb' }));

app.get('/health', (req, res) => res.send('ok'));

app.get('/notes', (req, res) => res.json(load()));

app.post('/notes', (req, res) => {
  const notes = load();
  notes.push({ text: String(req.body.text ?? ''), at: new Date() });
  fs.mkdirSync(DATA_DIR, { recursive: true });
  fs.writeFileSync(DATA, JSON.stringify(notes));
  res.status(201).end();
});

const server = app.listen(PORT, () => console.log(`listening on ${PORT}`));

// SIGTERM sauber behandeln (docker stop / kubectl delete)
process.on('SIGTERM', () => server.close(() => process.exit(0)));