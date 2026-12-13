#!/bin/sh
cd "$(dirname "$0")"
echo "Iniciando VerdeHubSkills em http://localhost:8080 ..."
(sleep 1 && (xdg-open http://localhost:8080 2>/dev/null || open http://localhost:8080 2>/dev/null)) &
python3 server/mock_api.py
