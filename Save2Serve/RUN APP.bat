@echo off
setlocal

:: Define the path to the main application class
set MAIN_CLASS=newfoodapp

echo --- Compiling all Java source files...
:: Compile all .java files in the current directory
javac *.java

:: Check the exit code of the last command (javac)
if %errorlevel% neq 0 (
    echo.
    echo ❌ COMPILATION FAILED! Check the errors above.
    echo.
    pause
    exit /b %errorlevel%
)

:: This line launches the app silently (javaw = Java Windows)
:: Your login screen will appear right after this command is executed.
javaw %MAIN_CLASS%

endlocal
:: The batch file will exit immediately after launching the app
exit