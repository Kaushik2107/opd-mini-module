@echo off
rem Starts the optional H2 backend without MySQL.
cd /d "%~dp0backend"
if exist target\opd-1.0.0.jar (
    java -jar target\opd-1.0.0.jar --spring.profiles.active=demo
    exit /b
)
call mvn spring-boot:run -Dspring-boot.run.profiles=demo
