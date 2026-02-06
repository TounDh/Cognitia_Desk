@echo off
echo Running JavaFX application...

REM Check if JavaFX SDK path is set
if "%JAVAFX_SDK_PATH%"=="" (
    echo JAVAFX_SDK_PATH environment variable is not set.
    echo Please set it to the path of your JavaFX SDK lib directory.
    echo For example: set JAVAFX_SDK_PATH=C:\path\to\javafx-sdk-17.0.11\lib
    echo.
    echo Attempting to find JavaFX SDK in the current directory...
    
    if exist "javafx-sdk\javafx-sdk-17.0.11-windows\lib" (
        set JAVAFX_SDK_PATH=javafx-sdk\javafx-sdk-17.0.11-windows\lib
        echo Found JavaFX SDK at %JAVAFX_SDK_PATH%
    ) else (
        echo JavaFX SDK not found. Please download it using download_javafx_sdk.bat
        pause
        exit /b 1
    )
)

REM Run the application with the correct VM arguments
java --module-path "%JAVAFX_SDK_PATH%" --add-modules javafx.controls,javafx.fxml -cp target\classes;target\dependency\* tn.esprit.test.Main

pause
