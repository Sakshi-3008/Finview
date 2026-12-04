@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    https://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM ----------------------------------------------------------------------------
@REM Maven Start Up Batch script for Windows
@REM ----------------------------------------------------------------------------

@if "%MAVEN_BATCH_ECHO%" == "on"  echo %MAVEN_BATCH_ECHO%
@if not "%MAVEN_BATCH_ECHO%" == "on"  echo off

setlocal

set "MAVEN_BASEDIR=%~dp0"
if "%MAVEN_BASEDIR:~-1%"=="\" set "MAVEN_BASEDIR=%MAVEN_BASEDIR:~0,-1%"

cd /d "%MAVEN_BASEDIR%"

if not "%JAVA_HOME%" == "" goto OkJHome
for %%i in (java.exe) do set "JAVACMD=%%~$PATH:i"
goto checkJavaCmd

:OkJHome
set "JAVACMD=%JAVA_HOME%\bin\java.exe"

:checkJavaCmd
if exist "%JAVACMD%" goto runWrapper

echo ERROR: JAVA_HOME is set to an invalid directory or java.exe is not in PATH. 1>&2
echo JAVA_HOME = "%JAVA_HOME%" 1>&2
echo Please set the JAVA_HOME variable in your environment to match the 1>&2
echo location of your Java installation. 1>&2
goto error

:runWrapper
set "WRAPPER_JAR=%MAVEN_BASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set "WRAPPER_PROPERTIES=%MAVEN_BASEDIR%\.mvn\wrapper\maven-wrapper.properties"

if exist "%WRAPPER_JAR%" goto run

echo Downloading Maven Wrapper JAR...
powershell -Command "[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12; (New-Object Net.WebClient).DownloadFile('https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar', '%WRAPPER_JAR%')"

if exist "%WRAPPER_JAR%" goto run

echo Compiling MavenWrapperDownloader fallback...
if not exist "%MAVEN_BASEDIR%\.mvn\wrapper\MavenWrapperDownloader.class" (
    "%JAVA_HOME%\bin\javac.exe" -d "%MAVEN_BASEDIR%\.mvn\wrapper" "%MAVEN_BASEDIR%\.mvn\wrapper\MavenWrapperDownloader.java"
)

"%JAVACMD%" -cp "%MAVEN_BASEDIR%\.mvn\wrapper" org.apache.maven.wrapper.MavenWrapperDownloader "%MAVEN_BASEDIR%"

:run
"%JAVACMD%" %MAVEN_OPTS% -classpath "%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%MAVEN_BASEDIR%" org.apache.maven.wrapper.MavenWrapperMain %*
if ERRORLEVEL 1 goto error
goto end

:error
set ERROR_CODE=1

:end
@if "%MAVEN_BATCH_PAUSE%" == "on" pause
exit /B %ERROR_CODE%
