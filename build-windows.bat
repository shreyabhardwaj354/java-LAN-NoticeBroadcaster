@echo off
setlocal
cd /d "%~dp0"

echo ======================================
echo       NoticeApp Windows Builder
echo ======================================

where javac >nul 2>nul
if errorlevel 1 (
  echo ERROR: JDK not found. Install JDK 21 and add its bin folder to PATH.
  pause
  exit /b 1
)

where jpackage >nul 2>nul
if errorlevel 1 (
  echo ERROR: jpackage not found. Install a full JDK 21, not only a JRE.
  pause
  exit /b 1
)

where candle >nul 2>nul
if errorlevel 1 (
  echo ERROR: WiX Toolset 3.x not found on PATH.
  echo Install WiX Toolset 3.14 and add its bin folder to PATH.
  pause
  exit /b 1
)

if exist build rmdir /s /q build
if exist dist rmdir /s /q dist
mkdir build\classes
mkdir dist

echo [1/3] Compiling Java source...
javac -encoding UTF-8 -d build\classes src\common\*.java src\server\*.java src\client\*.java
if errorlevel 1 goto failed

echo [2/3] Creating application JAR...
jar --create --file build\NoticeApp.jar -C build\classes .
if errorlevel 1 goto failed

echo [3/3] Creating Admin and Client installers...
jpackage --type exe --name "NoticeApp Admin" --input build --main-jar NoticeApp.jar --main-class server.Server --dest dist --app-version 1.0.0 --vendor "NoticeApp" --description "NoticeApp LAN notification server and admin dashboard" --win-shortcut --win-menu --win-menu-group "NoticeApp" --win-per-user-install
if errorlevel 1 goto failed

jpackage --type exe --name "NoticeApp Client" --input build --main-jar NoticeApp.jar --main-class client.Client --dest dist --app-version 1.0.0 --vendor "NoticeApp" --description "NoticeApp LAN notification client" --win-shortcut --win-menu --win-menu-group "NoticeApp" --win-per-user-install
if errorlevel 1 goto failed

echo.
echo SUCCESS! Installers are available in the dist folder:
dir dist\*.exe
echo.
echo Install NoticeApp Admin on the computer that will host notifications.
echo Install NoticeApp Client on each receiving computer.
pause
exit /b 0

:failed
echo.
echo BUILD FAILED. Read the error above.
pause
exit /b 1
