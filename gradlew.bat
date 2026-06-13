@echo off
where gradle >nul 2>nul
if %errorlevel%==0 (
  gradle %*
  exit /b %errorlevel%
)
echo Install Gradle or run this project from macOS/Linux/WSL where ./gradlew can bootstrap Gradle.
exit /b 1
