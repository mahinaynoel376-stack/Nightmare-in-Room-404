@echo off
rem Builds dist\NightmareInRoom404-1.0.exe: ONE file that installs the game, with its own Java inside.
rem Whoever you send it to double-clicks it, and the game is installed with a Start Menu entry, a
rem desktop shortcut and an uninstaller (Settings > Apps). They don't need Java.
rem   1. builds the JAR (build-jar.bat)
rem   2. jpackage wraps it with a small Java runtime (only the parts the game uses) into an installer
rem It needs the WiX Toolset, which jpackage uses to make Windows installers. Install it once:
rem   install the .NET SDK (https://dotnet.microsoft.com/download), then in a new terminal run
rem   dotnet tool install --global wix
rem Double-click this file, or run it from a terminal in the project folder.
setlocal
cd /d "%~dp0"

where wix > nul 2>&1 || where candle > nul 2>&1 || goto :nowix

call "%~dp0build-jar.bat" || goto :error

echo.
echo Making the installer (this takes a minute or two)...
if exist build\installer rmdir /s /q build\installer
mkdir build\installer\input
copy dist\NightmareInRoom404.jar build\installer\input > nul || goto :error
if exist dist\NightmareInRoom404-1.0.exe del dist\NightmareInRoom404-1.0.exe
rem --win-per-user-install: installs into the player's own folder, so Windows doesn't ask for an admin password
jpackage --type exe --name NightmareInRoom404 --app-version 1.0 ^
    --input build\installer\input --main-jar NightmareInRoom404.jar --main-class nightmare404.main.Main ^
    --add-modules java.desktop ^
    --win-per-user-install --win-menu --win-shortcut --win-dir-chooser ^
    --dest dist || goto :error

echo.
echo Built dist\NightmareInRoom404-1.0.exe
echo Send that one file. To play: double-click it, install, then start the game from the desktop or Start Menu.
goto :end

:nowix
echo The WiX Toolset isn't installed, and jpackage needs it to make a Windows installer.
echo Install the .NET SDK (https://dotnet.microsoft.com/download), then in a new terminal run:
echo     dotnet tool install --global wix
echo and run this file again.
exit /b 1

:error
echo.
echo Build failed - see the messages above.
exit /b 1

:end
endlocal
