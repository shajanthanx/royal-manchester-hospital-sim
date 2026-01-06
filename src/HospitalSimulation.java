/**
 * Main hospital simulation for Royal Manchester Hospital A&E Department.
 * Demonstrates concurrent patient management with multiple consultants and shift rotation.
 *
 * This simulation implements a Producer-Consumer concurrency pattern to model:
 * - Continuous patient arrivals (Producer)
 * - Multiple consultants treating patients simultaneously (Consumers)
 * - Automated day/night shift rotation
 * - Thread-safe queue management with no data corruption
 *
 * Concurrency Architecture:
 * - 1 Producer thread: PatientArrival generates patients continuously
 * - 3 Consumer threads per shift: One consultant per specialty (Paediatrics, Surgery, Cardiology)
 * - 3 Shared resources: One LinkedBlockingQueue per specialty (thread-safe)
 * - 1 Coordinator: ShiftManager handles shift rotation
 *
 * Simulation Configuration (modifiable):
 * - TOTAL_PATIENTS: Number of patients to generate (default: 50)
 * - SHIFT_DURATION_MS: Duration of each shift in milliseconds (default: 30000 = 30 seconds)
 * - NUM_SHIFTS: Number of shifts to simulate (default: 2 = one day/night cycle)
 *
 * Thread-Safety Features:
 * - LinkedBlockingQueue: Thread-safe queue with blocking operations
 * - AtomicInteger: Lock-free counters for patient IDs and statistics
 * - volatile boolean: Visible flags for thread coordination
 * - Thread interruption: Graceful shutdown mechanism
 * - Thread joining: Synchronization points for shift handover
 *
 * Expected Output:
 * - Patient arrival events (with queue sizes)
 * - Treatment events (with waiting times)
 * - Shift start/end events (with statistics)
 * - Final summary (patients generated, remaining in queues)
 *
 * Coursework Requirements Satisfied:
 * 1. Continuous Patient Arrivals (10 marks)
 *    - Random arrivals throughout day/night
 *    - Arrivals continue while consultants work
 *    - Three specialties supported
 *
 * 2. Automated Shift Management (10 marks)
 *    - Day shift with 3 consultants (12-hour simulation)
 *    - Night shift with 3 consultants (12-hour simulation)
 *    - Automatic rotation between shifts
 *    - Smooth handover without patient loss
 *
 * 3. Concurrent Processing (10 marks)
 *    - Multiple consultants work simultaneously
 *    - Each consultant treats matching specialty only
 *    - Thread-safe queue management
 *    - No data corruption during concurrent access
 */
public class HospitalSimulation {
    /**
     * Main entry point for the hospital simulation.
     * Sets up the concurrent system and runs the simulation.
     *
     * Execution Flow:
     * 1. Initialize three specialty queues (Paediatrics, Surgery, Cardiology)
     * 2. Start patient arrival thread (producer)
     * 3. Run multiple shifts via ShiftManager (consumers + coordinator)
     * 4. Stop patient arrivals
     * 5. Display final statistics
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("======================================");
        System.out.println("ROYAL MANCHESTER HOSPITAL");
        System.out.println("A&E Patient Management System");
        System.out.println("======================================\n");

        // Configuration
        final int TOTAL_PATIENTS = 50;
        final long SHIFT_DURATION_MS = 30000; // 30 seconds per shift (simulating 12 hours)
        final int NUM_SHIFTS = 2;

        // Initialize queues for each specialty
        PatientQueue[] queues = new PatientQueue[3];
        queues[0] = new PatientQueue("Paediatrics");
        queues[1] = new PatientQueue("Surgery");
        queues[2] = new PatientQueue("Cardiology");

        // Start patient arrival thread
        PatientArrival patientArrival = new PatientArrival(queues, TOTAL_PATIENTS);
        Thread arrivalThread = new Thread(patientArrival);
        arrivalThread.start();

        // Initialize shift manager
        ShiftManager shiftManager = new ShiftManager(queues);

        try {
            // Run shifts
            for (int i = 0; i < NUM_SHIFTS; i++) {
                String shiftType = (i % 2 == 0) ? "DAY" : "NIGHT";
                shiftManager.startShift(shiftType, SHIFT_DURATION_MS);
            }

            // Stop patient arrivals
            patientArrival.stop();
            arrivalThread.interrupt();
            arrivalThread.join();

            System.out.println("\n======================================");
            System.out.println("SIMULATION COMPLETE");
            System.out.println("======================================");
            System.out.println("Total patients generated: " + patientArrival.getPatientsGenerated());
            System.out.println("\nPatients remaining in queues:");
            for (PatientQueue queue : queues) {
                System.out.println("  - " + queue.getSpecialty() + ": " +
                                           queue.getSize() + " patients waiting");
            }

        } catch (InterruptedException e) {
            System.err.println("Simulation interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}