@echo off
echo ======================================
echo   Compiling Hospital Simulation
echo ======================================
echo.

REM Create bin directory if it doesn't exist
if not exist bin mkdir bin

REM Compile all Java files
echo Compiling source files...
javac -d bin src\*.java

REM Check compilation result
if %errorlevel% == 0 (
    echo.
    echo ======================================
    echo   Compilation Successful!
    echo ======================================
    echo.
    echo You can now run: run.bat
) else (
    echo.
    echo ======================================
    echo   Compilation Failed!
    echo ======================================
    echo Please check the error messages above.
)
echo.
pause