@echo off
rem 이 폴더에서 켠 백엔드와 프론트엔드 개발 서버를 끈다.
rem 포트가 아니라 실행 경로로 찾으므로 같은 포트를 쓰는 다른 프로그램은 끄지 않는다.
setlocal
chcp 65001 >nul
set "ROOT=%~dp0"

call :stop "백엔드" java.exe "backend\build\classes" "com.lottomate.LottomateApplication" "backend" "gradlew.bat bootRun"
call :stop "프론트엔드" node.exe "frontend\node_modules" "vite\bin\vite.js" "frontend" "npm run dev"
echo.
pause
exit /b 0

rem 이름, 서버 프로그램, 서버의 경로와 실행 내용, start-dev.bat이 연 창의 경로와 실행 내용
:stop
set "NAME=%~1"
set "EXE=%~2"
set "PATH1=%ROOT%%~3"
set "TEXT1=%~4"
set "PATH2=%ROOT%%~5"
set "TEXT2=%~6"
powershell -NoProfile -Command "function Find($exe, $path, $text) { Get-CimInstance Win32_Process | Where-Object { $_.Name -eq $exe -and $_.CommandLine -and $_.CommandLine.ToLower().Contains($path.ToLower()) -and $_.CommandLine.Contains($text) } }; $servers = @(Find $env:EXE $env:PATH1 $env:TEXT1); $windows = @(Find 'cmd.exe' $env:PATH2 $env:TEXT2); if ($servers.Count + $windows.Count -eq 0) { $env:NAME + ': 켜져 있지 않습니다.'; exit }; $windows | ForEach-Object { taskkill /pid $_.ProcessId /t /f 2>&1 | Out-Null }; $servers | ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }; $env:NAME + ': 껐습니다.'"
exit /b 0
