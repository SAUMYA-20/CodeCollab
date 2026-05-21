@echo off
if "%JAVA_HOME%"=="" (
  if exist "C:\Program Files\Java\jdk-23\bin\java.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-23"
  if exist "C:\Program Files\Java\jdk-21\bin\java.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-21"
  if exist "C:\Program Files\Java\jdk-17\bin\java.exe" set "JAVA_HOME=C:\Program Files\Java\jdk-17"
)
if "%JAVA_HOME%"=="" (
  echo ERROR: Set JAVA_HOME to your JDK 17+ installation.
  exit /b 1
)
cd /d "%~dp0"
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
