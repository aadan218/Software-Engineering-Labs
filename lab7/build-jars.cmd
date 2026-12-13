@echo off
rem Builds the server and the client jars into the "jars" folder.
rem Needs Java 17 or newer. Maven is downloaded automatically the first time.
setlocal
cd /d "%~dp0"

set MVN_VERSION=3.9.9
set MVN_HOME=%USERPROFILE%\.m2\apache-maven-%MVN_VERSION%

where java >nul 2>nul
if errorlevel 1 if "%JAVA_HOME%"=="" (
  echo Java was not found. Install Java 17 or newer and open a new terminal.
  exit /b 1
)

if not exist "%MVN_HOME%\bin\mvn.cmd" (
  echo Downloading Maven %MVN_VERSION% ...
  powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $ProgressPreference='SilentlyContinue'; [Net.ServicePointManager]::SecurityProtocol='Tls12'; $zip=Join-Path $env:TEMP 'apache-maven-bin.zip'; Invoke-WebRequest -UseBasicParsing -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MVN_VERSION%/apache-maven-%MVN_VERSION%-bin.zip' -OutFile $zip; Expand-Archive -Path $zip -DestinationPath (Join-Path $env:USERPROFILE '.m2') -Force"
  if errorlevel 1 (
    echo Could not download Maven - check the internet connection.
    exit /b 1
  )
)

call "%MVN_HOME%\bin\mvn.cmd" clean install -Pall-platforms
if errorlevel 1 (
  echo.
  echo Build failed - see the errors above.
  exit /b 1
)

if not exist jars mkdir jars
copy /y "server\target\server-0.0.1-SNAPSHOT-jar-with-dependencies.jar" "jars\TicTacToe-Server.jar" >nul
copy /y "client\target\client-0.0.1-SNAPSHOT.jar" "jars\TicTacToe-Client.jar" >nul
echo.
echo Done. The jars are in the jars folder.
endlocal
