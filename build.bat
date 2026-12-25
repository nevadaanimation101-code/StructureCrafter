@echo off
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle was not found. Install Gradle 8.x, then run this file again.
  echo Java 21 is also required.
  pause
  exit /b 1
)
gradle build
if errorlevel 1 (
  echo Build failed. Copy the FIRST red error from this window and send it to ChatGPT.
) else (
  echo.
  echo SUCCESS! Your mod is at build\libs\structurecrafter-1.0.0.jar
)
pause
