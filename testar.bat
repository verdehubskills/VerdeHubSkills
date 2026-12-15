@echo off
cd /d %~dp0
set PORT=8081
set VERDEHUB_MOCK_SHOW_CODES=true
echo VerdeHubSkills IA Gemini em http://localhost:8081
echo Se quiser IA de verdade, feche e rode: set GEMINI_API_KEY=sua_chave ^& testar.bat
start "" http://localhost:8081
python server\mock_api.py
pause
