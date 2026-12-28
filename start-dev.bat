@echo off
rem 백엔드와 프론트엔드 개발 서버를 각각 새 창으로 켠다. 끌 때는 stop-dev.bat을 쓴다.
setlocal
chcp 65001 >nul
set "ROOT=%~dp0"

if not exist "%ROOT%backend\.env" (
    echo [안내] backend\.env가 없어 시험용 Docker DB에 접속합니다.
    echo        DB가 꺼져 있으면 먼저 docker compose up -d --wait 를 실행하세요.
    echo.
)

call :listening 8080
if not errorlevel 1 (
    echo 백엔드: 8080 포트를 이미 쓰고 있어 새로 켜지 않습니다.
) else (
    echo 백엔드: 켜는 중
    start "LottoMate backend" cmd /c "cd /d "%ROOT%backend" && .\gradlew.bat bootRun || pause"
)

call :listening 5173
if not errorlevel 1 (
    echo 프론트엔드: 5173 포트를 이미 쓰고 있어 새로 켜지 않습니다.
) else if exist "%ROOT%frontend\node_modules" (
    echo 프론트엔드: 켜는 중
    start "LottoMate frontend" cmd /c "cd /d "%ROOT%frontend" && npm run dev || pause"
) else (
    echo 프론트엔드: 라이브러리를 설치하고 켜는 중
    start "LottoMate frontend" cmd /c "cd /d "%ROOT%frontend" && npm install && npm run dev || pause"
)

echo.
echo 준비될 때까지 기다립니다. 보통 1분 안에 끝납니다.
call :wait "백엔드" http://localhost:8080/actuator/health
call :wait "프론트엔드" http://localhost:5173
echo.
echo 화면      http://localhost:5173
echo API 문서  http://localhost:8080/swagger-ui.html
echo.
pause
exit /b 0

rem 포트를 쓰는 프로그램이 있으면 0을 돌려준다.
:listening
netstat -ano | findstr /r /c:":%1 .*LISTENING" >nul
exit /b %errorlevel%

rem 응답이 올 때까지 1초마다 확인하고, 2분이 지나면 그만둔다.
:wait
powershell -NoProfile -Command "$end = (Get-Date).AddMinutes(2); while ((Get-Date) -lt $end) { curl.exe -sf -o nul -m 2 '%2'; if ($LASTEXITCODE -eq 0) { exit 0 }; Start-Sleep 1 }; exit 1"
if errorlevel 1 (
    echo %~1: 아직 준비되지 않았습니다. 새로 열린 창의 오류를 확인하세요.
) else (
    echo %~1: 준비됨
)
exit /b 0
