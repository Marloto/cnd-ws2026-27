# Flask REST Example

Requires Python 3.9+.

```bash
python3 -m venv .venv
source .venv/bin/activate      # Windows: .venv\Scripts\activate
pip install -r requirements.txt
python app.py
```

Test:

```bash
curl http://localhost:5000/hello/Alice
curl -L "http://localhost:5000/login?nm=Alice"
curl -L -X POST -d "nm=Alice" http://localhost:5000/login
```
