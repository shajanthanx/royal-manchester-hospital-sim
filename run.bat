@echo off
echo ======================================
echo   Running Hospital Simulation
echo ======================================
echo.

REM Check if bin directory exists
if not exist bin (
    echo ERROR: bin directory not found!
    echo Please run compile.bat first.
    echo.
    pause
    exit /b 1
)

REM Check if HospitalSimulation.class exists
if not exist bin\HospitalSimulation.class (
    echo ERROR: HospitalSimulation.class not found!
    echo Please run compile.bat first.
    echo.
    pause
    exit /b 1
)

REM Run the simulation
java -cp bin HospitalSimulation

echo.
echo ======================================
echo   Simulation Completed
echo ======================================
echo.
pause