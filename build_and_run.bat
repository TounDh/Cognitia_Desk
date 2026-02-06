@echo off
echo Building and running the application using Maven...

REM Clean and compile the project
call mvn clean compile

REM Run the application
call mvn javafx:run

pause
