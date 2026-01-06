/**
 * Shift manager - handles automated day/night shift rotation with smooth handover.
 * This class acts as a COORDINATOR in the concurrent system.
 *
 * Responsibilities:
 * - Creates and starts consultant threads at shift start
 * - Manages shift duration timing
 * - Stops consultant threads at shift end
 * - Ensures smooth handover between shifts
 * - Provides shift statistics
 *
 * Shift Behavior:
 * - Day shift: Dr. Smith (Paediatrics), Dr. Johnson (Surgery), Dr. Williams (Cardiology)
 * - Night shift: Dr. Brown (Paediatrics), Dr. Davis (Surgery), Dr. Miller (Cardiology)
 * - Each shift runs for specified duration (simulating 12 hours)
 * - Patient queues persist across shifts (smooth handover, no patient loss)
 * - Only consultant threads are stopped/started, not queues
 *
 * Concurrency Notes:
 * - NOT a producer or consumer - acts as a coordinator
 * - Manages thread lifecycle (start, stop, join)
 * - Uses thread interruption for graceful shutdown
 * - Ensures all threads complete before starting next shift
 */
public class ShiftManager {
    /** Array of patient queues (one per specialty) shared across all shifts */
    private final PatientQueue[] queues;

    /** Current shift's consultant threads (created fresh for each shift) */
    private Thread[] consultantThreads;

    /** Current shift's consultant objects (created fresh for each shift) */
    private Consultant[] consultants;

    /**
     * Constructs a new ShiftManager.
     *
     * @param queues array of PatientQueue objects that persist across shifts
     */
    public ShiftManager(PatientQueue[] queues) {
        this.queues = queues;
    }

    /**
     * Starts a new shift with three consultants (one per specialty).
     * Runs the shift for the specified duration, then ends it gracefully.
     *
     * Shift Flow:
     * 1. Logs shift start
     * 2. Creates three new consultant objects with appropriate names
     * 3. Starts three concurrent consultant threads
     * 4. Waits for shift duration (simulating 12 hours)
     * 5. Calls endShift() to stop consultants and show statistics
     *
     * Thread-Safety:
     * - Creates new threads for each shift (no thread reuse)
     * - Queues are NOT reset - patients remain for next shift
     * - Uses interrupt() and join() for clean shutdown
     *
     * @param shiftType "DAY" or "NIGHT" - determines consultant names
     * @param durationMillis how long the shift runs in milliseconds
     * @throws InterruptedException if shift is interrupted
     */
    public void startShift(String shiftType, long durationMillis) throws InterruptedException {
        System.out.println("\n[SHIFT] ========== " + shiftType + " SHIFT STARTING ==========");

        // Create consultant threads for this shift
        consultants = new Consultant[3];
        consultantThreads = new Thread[3];

        String[] names = shiftType.equals("DAY")
                                 ? new String[]{"Dr. Smith", "Dr. Johnson", "Dr. Williams"}
                                 : new String[]{"Dr. Brown", "Dr. Davis", "Dr. Miller"};

        for (int i = 0; i < 3; i++) {
            consultants[i] = new Consultant(names[i], queues[i].getSpecialty(), queues[i]);
            consultantThreads[i] = new Thread(consultants[i]);
            consultantThreads[i].start();
        }

        // Let shift run for specified duration
        Thread.sleep(durationMillis);

        // End shift
        endShift(shiftType);
    }

    /**
     * Ends the current shift gracefully.
     *
     * Shutdown Process:
     * 1. Logs shift ending
     * 2. Calls stop() on each consultant (sets running flag to false)
     * 3. Interrupts each consultant thread (wakes from blocking operations)
     * 4. Joins all threads (waits for them to complete)
     * 5. Prints shift summary with treatment statistics
     *
     * Thread-Safety:
     * - Uses interrupt() to wake threads from queue.take() or sleep()
     * - Uses join() to ensure all threads terminate before proceeding
     * - Patient queues remain intact (not cleared or reset)
     * - Any patients in queues will be available for next shift
     *
     * Note: If a consultant is interrupted mid-treatment, that patient
     * is not returned to the queue (acceptable simulation edge case).
     *
     * @param shiftType "DAY" or "NIGHT" for logging purposes
     * @throws InterruptedException if interrupted while waiting for threads to join
     */
    private void endShift(String shiftType) throws InterruptedException {
        System.out.println("\n[SHIFT] ========== " + shiftType + " SHIFT ENDING ==========");

        // Stop all consultants
        for (int i = 0; i < consultantThreads.length; i++) {
            consultants[i].stop();
            consultantThreads[i].interrupt();
        }

        // Wait for all consultants to finish
        for (Thread thread : consultantThreads) {
            thread.join();
        }

        // Print shift summary
        System.out.println("[SHIFT] Shift summary:");
        for (Consultant consultant : consultants) {
            System.out.println("  - " + consultant.getName() + " treated " +
                                       consultant.getPatientsTreated() + " patients");
        }
    }
}