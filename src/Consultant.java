import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Consultant thread - consumes and treats patients from specialty queue.
 * This class implements the CONSUMER role in the Producer-Consumer pattern.
 *
 * Behavior:
 * - Runs as a separate thread (typically 3 per shift, one per specialty)
 * - Continuously retrieves patients from its assigned specialty queue
 * - Blocks when queue is empty (waits for patients to arrive)
 * - Simulates treatment with random duration (5-15 seconds)
 * - Calculates and logs patient waiting times
 * - Processes patients concurrently with other consultants
 *
 * Thread-Safety:
 * - Uses volatile boolean for the running flag (ensures visibility across threads)
 * - Uses AtomicInteger for thread-safe counting of treated patients
 * - Can be safely stopped via stop() method and thread interruption
 * - Each consultant operates on a separate queue (no contention between specialties)
 *
 * Concurrency Notes:
 * - Multiple consultants work simultaneously (concurrent processing)
 * - Each consultant only treats patients matching their specialty
 * - Demonstrates parallel consumer threads in action
 *
 * Lifecycle:
 * - Created and started by ShiftManager at shift start
 * - Stopped via interrupt() at shift end
 * - May be interrupted mid-treatment during shift handover (rare edge case)
 */
public class Consultant implements Runnable {
    /** Consultant's name (e.g., "Dr. Smith") */
    private final String name;

    /** Medical specialty this consultant handles */
    private final String specialty;

    /** Queue from which this consultant retrieves patients */
    private final PatientQueue queue;

    /** Random number generator for treatment duration */
    private final Random random = new Random();

    /** Volatile flag for safe thread termination (visible across threads) */
    private volatile boolean running = true;

    /** Thread-safe counter for patients treated */
    private final AtomicInteger patientsTreated = new AtomicInteger(0);

    /**
     * Constructs a new Consultant consumer.
     *
     * @param name the consultant's name (e.g., "Dr. Smith")
     * @param specialty the medical specialty this consultant handles
     * @param queue the PatientQueue from which to retrieve patients
     */
    public Consultant(String name, String specialty, PatientQueue queue) {
        this.name = name;
        this.specialty = specialty;
        this.queue = queue;
    }

    /**
     * Main execution loop - treats patients continuously.
     * Runs until interrupted (at shift end) or running flag set to false.
     *
     * For each iteration:
     * 1. Retrieves next patient from queue (blocks if empty)
     * 2. Calculates how long patient has been waiting
     * 3. Simulates treatment with random duration (5-15 seconds)
     * 4. Increments treated counter and logs completion
     *
     * Logs shift start, each treatment event, and shift end with statistics.
     *
     * Note: If interrupted during treatment (via sleep()), the current patient
     * is not returned to the queue. This is an acceptable edge case in the simulation.
     */
    @Override
    public void run() {
        System.out.println("[CONSULTANT] " + name + " (" + specialty + ") started shift");

        while (running) {
            try {
                // Wait for and get next patient (blocks if queue empty)
                Patient patient = queue.getPatient();

                // Calculate waiting time
                Duration waitTime = Duration.between(patient.getArrivalTime(), LocalDateTime.now());
                long waitMinutes = waitTime.toMinutes();

                System.out.println("[TREATING] " + name + " is treating " + patient +
                                           " (waited " + waitMinutes + " minutes)");

                // Simulate treatment time (5-15 seconds)
                Thread.sleep(random.nextInt(10000) + 5000);

                patientsTreated.incrementAndGet();
                System.out.println("[DONE] " + name + " finished treating " + patient +
                                           ". Total treated: " + patientsTreated.get());

            } catch (InterruptedException e) {
                running = false; // Set flag for consistency
                System.out.println("[CONSULTANT] " + name + " shift ended. Patients treated: " +
                                           patientsTreated.get());
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Signals this consumer thread to stop treating patients.
     * Sets the running flag to false. The thread will exit after
     * completing the current patient (or immediately if waiting for a patient).
     *
     * Thread-Safe: Uses volatile field for visibility guarantee.
     */
    public void stop() {
        running = false;
    }

    /**
     * Gets the total number of patients treated by this consultant.
     *
     * @return the current treated count (thread-safe)
     */
    public int getPatientsTreated() {
        return patientsTreated.get();
    }

    /**
     * Gets the consultant's name.
     *
     * @return the consultant's name
     */
    public String getName() {
        return name;
    }
}