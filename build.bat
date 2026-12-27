@echo off
rem Builds the mod. The jar to play with ends up in build\libs, without -dev in its name
setlocal
cd /d "%~dp0"
if exist "%~dp0..\jdk-17-dev\bin\java.exe" set "JAVA_HOME=%~dp0..\jdk-17-dev"
call gradlew.bat build --console=plain
if errorlevel 1 (
  echo.
  echo The build failed. The reason is in the lines above.
) else (
  echo.
  echo Done:
  dir /b build\libs
)
pause
