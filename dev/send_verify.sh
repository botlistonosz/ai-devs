#!/bin/bash
# 1. Export your API token
API_TOKEN=${AI_DEV_API_TOKEN}
# 2. Grab the newest declaration file automatically
DECL_FILE=$(ls -t src/main/resources/modules/s1e4/declarations/*.txt 2>/dev/null | head -n 1)

if [ -z "$DECL_FILE" ]; then
    echo "No declaration files found!" >&2
    exit 1
fi

echo "Sending $DECL_FILE ..." >&2

# 3. Use python to safely serialize the txt content and POST it via curl
python3 -c '
import json, sys, os
token = os.environ.get("AI_DEV_API_TOKEN", "")
try:
    with open(sys.argv[1], "r") as f:
        content = f.read()
except FileNotFoundError:
    print("Error: Declaration file not found at " + sys.argv[1], file=sys.stderr)
    sys.exit(1)

payload = {
    "apikey": token,
    "task": "sendit",
    "answer": {
        "declaration": content
    }
}
print(json.dumps(payload))
' "$DECL_FILE" | curl -s -X POST "https://hub.ag3nts.org/verify" \
     -H "Content-Type: application/json" \
     -d @-
echo ""
