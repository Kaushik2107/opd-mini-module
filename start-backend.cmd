@echo off
rem Starts the MySQL backend; configure DB_PASSWORD first.
cd /d "%~dp0backend"
if exist target\opd-1.0.0.jar (
    java -jar target\opd-1.0.0.jar
    exit /b
)
call mvn spring-boot:run
