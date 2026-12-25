@echo off
setlocal
set VERSION=8.9
if "%GRADLE_USER_HOME%"=="" set GRADLE_USER_HOME=%USERPROFILE%\.gradle
set INSTALL=%GRADLE_USER_HOME%\wrapper\dists\gradle-%VERSION%-bin\gradle-%VERSION%
if not exist "%INSTALL%\bin\gradle.bat" (
  if not exist "%GRADLE_USER_HOME%\wrapper\dists\gradle-%VERSION%-bin" mkdir "%GRADLE_USER_HOME%\wrapper\dists\gradle-%VERSION%-bin"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$u='https://services.gradle.org/distributions/gradle-%VERSION%-bin.zip'; $z=Join-Path $env:GRADLE_USER_HOME 'wrapper\dists\gradle-%VERSION%-bin\gradle.zip'; Invoke-WebRequest $u -OutFile $z; Expand-Archive -Force $z (Split-Path $z); Remove-Item $z"
)
call "%INSTALL%\bin\gradle.bat" %*
exit /b %ERRORLEVEL%
