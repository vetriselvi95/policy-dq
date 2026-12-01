@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM for additional information regarding copyright ownership.
@REM
@REM Maven Wrapper startup script for Windows
@echo off
setlocal

set MAVEN_WRAPPER_JAR=%~dp0.mvn\wrapper\maven-wrapper.jar

if defined JAVA_HOME (
  set JAVA_CMD=%JAVA_HOME%\bin\java.exe
) else (
  set JAVA_CMD=java.exe
)

%JAVA_CMD% -jar %MAVEN_WRAPPER_JAR% %*
endlocal
