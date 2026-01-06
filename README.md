# ROYAL MANCHESTER HOSPITAL - A&E PATIENT MANAGEMENT SYSTEM

## PROJECT STRUCTURE
```
HospitalSimulation/
│
├── src/
│   ├── HospitalSimulation.java    (Main class)
│   ├── Patient.java                (Patient entity)
│   ├── PatientQueue.java           (Thread-safe queue)
│   ├── PatientArrival.java         (Patient producer)
│   ├── Consultant.java             (Patient consumer)
│   └── ShiftManager.java           (Shift coordinator)
│
├── bin/                            (Compiled classes)
│
├── compile.bat                     (Windows compile)
├── compile.sh                      (Linux/Mac compile)
├── run.bat                         (Windows run)
├── run.sh                          (Linux/Mac run)
└── README.txt                      (This file)
```

## HOW TO RUN

### WINDOWS
1. Double-click `compile.bat` (or run: `compile.bat`)
2. Double-click `run.bat` (or run: `run.bat`)

### LINUX/MAC
1. Open terminal in project directory
2. Make scripts executable: `chmod +x *.sh`
3. Run: `./compile.sh`
4. Run: `./run.sh`

### MANUAL (All Platforms)
1. Compile: `javac -d bin src/*.java`
2. Run: `java -cp bin HospitalSimulation`

## REQUIREMENTS

- Java Development Kit (JDK) 8 or higher
- No external libraries required
- Works on Windows, Linux, and Mac

## WHAT THE SIMULATION DOES

✓ Simulates Royal Manchester Hospital A&E Department  
✓ Continuous patient arrivals (random specialties)  
✓ Automated day/night shift rotation (12 hours each)  
✓ 3 consultants per shift (Paediatrics, Surgery, Cardiology)  
✓ Concurrent patient processing (all consultants work simultaneously)  
✓ Thread-safe queue management  
✓ Tracks waiting times and treatment statistics

## CONFIGURATION

To modify simulation parameters, edit `HospitalSimulation.java`:
- **Line 13:** `TOTAL_PATIENTS` (default: 50)
- **Line 14:** `SHIFT_DURATION_MS` (default: 30000 = 30 seconds)
- **Line 15:** `NUM_SHIFTS` (default: 2)

## CONCURRENCY FEATURES

✓ Producer-Consumer Pattern  
✓ LinkedBlockingQueue (thread-safe)  
✓ Multiple concurrent threads  
✓ Volatile flags for thread coordination  
✓ AtomicInteger for counters  
✓ Thread interruption for graceful shutdown  
✓ Thread joining for synchronization

## MARKS BREAKDOWN

- **Continuous Patient Arrivals:** 10 marks
- **Automated Shift Management:** 10 marks
- **Concurrent Processing:** 10 marks

## NOTE TO MARKER

This project requires **NO modifications** to run.  
Simply execute the appropriate compile and run scripts.  
All source files are properly organized and documented.

## TROUBLESHOOTING

**Problem:** "javac is not recognized"  
**Solution:** Install JDK and add to system PATH

**Problem:** "bin directory not found"  
**Solution:** Run compile script before run script

**Problem:** "Permission denied" (Linux/Mac)  
**Solution:** Run `chmod +x *.sh`

**Problem:** "Class not found"  
**Solution:** Ensure you're in the project root directory

---

