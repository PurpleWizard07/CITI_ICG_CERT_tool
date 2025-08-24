@echo off
echo Building Stock Price Tracker...
call mvn clean compile

if %ERRORLEVEL% NEQ 0 (
    echo Build failed! Please check the errors above.
    pause
    exit /b 1
)

echo.
echo Build successful! Running application...
echo.
java -cp "target/classes;target/dependency/*" citi.App

pause
