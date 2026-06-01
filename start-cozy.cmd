@echo off
chcp 65001 >nul
title 栖 · 专注小窝
cd /d "%~dp0"
set PORT=4173
echo.
echo    栖 · 专注小窝 — 正在本地启动…
echo    即将打开 http://localhost:%PORT%/
echo.
rem 在一个最小化的小窗口里跑本地服务(关闭那个窗口即停止)
rem 依次尝试 py / python / node(npx serve),哪个有用哪个
start "栖 server - 关闭此窗口即停止" /min cmd /c "cd /d ""%~dp0"" & py -m http.server %PORT% 2>nul || python -m http.server %PORT% 2>nul || npx --yes serve -l %PORT%"
timeout /t 2 >nul
start "" http://localhost:%PORT%/index.html
echo.
echo    已在最小化的小窗口中运行;需要停止时,关闭那个窗口即可。
echo    本窗口可以直接关掉。
echo.
timeout /t 5 >nul
