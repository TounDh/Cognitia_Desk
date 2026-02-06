@echo off
echo Downloading JavaFX SDK 17.0.11...
mkdir javafx-sdk
cd javafx-sdk

curl -L -o javafx-sdk-17.0.11-windows.zip https://download2.gluonhq.com/openjfx/17.0.11/openjfx-17.0.11_windows-x64_bin-sdk.zip
echo Extracting JavaFX SDK...
powershell -command "Expand-Archive -Force javafx-sdk-17.0.11-windows.zip ."
echo JavaFX SDK downloaded and extracted to %CD%\javafx-sdk-17.0.11-windows

echo.
echo Setting JAVAFX_SDK_PATH environment variable...
setx JAVAFX_SDK_PATH "%CD%\javafx-sdk-17.0.11-windows\lib"

echo Please also set up the PATH_TO_FX variable in IntelliJ IDEA:
echo 1. Go to File ^> Settings ^> Appearance ^& Behavior ^> Path Variables
echo 2. Add a new variable named PATH_TO_FX with the value: %CD%\javafx-sdk-17.0.11-windows\lib
echo.
echo Press any key to exit...
pause > nul
