@REM Maven wrapper for Windows
@echo off
setlocal enabledelayedexpansion

set MAVEN_VERSION=3.9.5
set MAVEN_URL=https://archive.apache.org/dist/maven/maven-3/%MAVEN_VERSION%/binaries/apache-maven-%MAVEN_VERSION%-bin.zip
set MAVEN_HOME=%~dp0.mvn\maven-%MAVEN_VERSION%

if not exist "%MAVEN_HOME%" (
    echo Downloading Maven %MAVEN_VERSION%...
    if not exist "%~dp0.mvn" mkdir "%~dp0.mvn"
    powershell -Command "(New-Object Net.WebClient).DownloadFile('%MAVEN_URL%', '%~dp0.mvn\maven.zip')"
    powershell -Command "Expand-Archive -Path '%~dp0.mvn\maven.zip' -DestinationPath '%~dp0.mvn'"
    del "%~dp0.mvn\maven.zip"
)

set JAVA_HOME=
for /f "tokens=*" %%i in ('where java') do (
    set JAVA_HOME=%%i
    goto :found_java
)

:found_java
if not defined JAVA_HOME (
    echo Java not found. Please install Java 17 or later.
    exit /b 1
)

"%MAVEN_HOME%\bin\mvn.cmd" %*
