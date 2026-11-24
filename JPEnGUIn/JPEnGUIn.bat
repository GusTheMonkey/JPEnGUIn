@echo off
rem Launches JPEnGUIn. This file can sit on the Desktop (or inside the game
rem folder). It uses the first folder below that has Jpenguin.class in it.

set "GAME_DIR="

if exist "%~dp0Jpenguin.class" set "GAME_DIR=%~dp0"

if not defined GAME_DIR if exist "%USERPROFILE%\Desktop\Jpenguin\Jpenguin.class" set "GAME_DIR=%USERPROFILE%\Desktop\Jpenguin\"

if not defined GAME_DIR (
    echo Could not find the game folder.
    echo Expected a folder named Jpenguin on your Desktop that contains
    echo Jpenguin.class ^(compile the game with javac first^).
    pause
    exit /b 1
)

cd /d "%GAME_DIR%"

where javaw >nul 2>&1
if errorlevel 1 (
    echo Java was not found. Install a JDK, then try again.
    pause
    exit /b 1
)

rem javaw = no console window. To see errors, swap it for: java
start "" javaw -cp ".;lib\gson-2.15.0.jar" Jpenguin
