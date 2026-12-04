@echo off
setlocal
where mvn >nul 2>nul
if not errorlevel 1 goto systemMaven

set MAVEN_VERSION=3.9.12
set WRAPPER_DIR=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%
set MAVEN_HOME=%WRAPPER_DIR%\apache-maven-%MAVEN_VERSION%
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
  echo Maven is not installed. Downloading Apache Maven %MAVEN_VERSION%...
  if not exist "%WRAPPER_DIR%" mkdir "%WRAPPER_DIR%"
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $zip=Join-Path $env:TEMP 'apache-maven-%MAVEN_VERSION%-bin.zip'; Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip' -OutFile $zip; Expand-Archive -Path $zip -DestinationPath '%WRAPPER_DIR%' -Force; Remove-Item $zip -Force"
  if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
    echo Could not download Maven. Install Maven manually and try again.
    exit /b 1
  )
)
call "%MAVEN_HOME%\bin\mvn.cmd" %*
exit /b %ERRORLEVEL%

:systemMaven
call mvn %*
exit /b %ERRORLEVEL%
