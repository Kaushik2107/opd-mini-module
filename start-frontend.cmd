@echo off
rem Starts the Angular frontend from this folder.
cd /d "%~dp0frontend"
if not exist node_modules call npm install
call npm start
