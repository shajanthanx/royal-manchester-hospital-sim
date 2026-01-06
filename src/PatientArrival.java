import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Patient arrival simulation - continuously produces patients with random specialties.
 * This class implements the PRODUCER role in the Producer-Consumer pattern.
 *
 * Behavior:
 * - Runs in its own thread
 * - Generates patients continuously at random intervals (2-10 seconds)
 * - Assigns each patient a random specialty
 * - Adds patients to the appropriate specialty queue
 * - Continues until totalPatients reached or stop() is called
 *
 * Thread-Safety:
 * - Uses volatile boolean for the running flag (ensures visibility across threads)
 * - Uses AtomicInteger for thread-safe patient counting
 * - Can be safely stopped via stop() method and thread interruption
 *
 * Concurrency Notes:
 * - Operates independently of consultant threads (consumers)
 * - Multiple patients can be in queues while previous patients are being treated
 * - Demonstrates continuous arrivals during concurrent processing
 */
public class PatientArrival implements Runnable {
    /** Array of specialty queues to add patients to */
    private final PatientQueue[] queues;

    /** Available medical specialties for random assignment */
    private final String[] specialties = {"Paediatrics", "Surgery", "Cardiology"};

    /** Random number generator for specialty selection and timing */
    private final Random random = new Random();

    /** Volatile flag for safe thread termination (visible across threads) */
    private volatile boolean running = true;

    /** Maximum number of patients to generate */
    private final int totalPatients;

    /** Thread-safe counter for patients generated */
    private final AtomicInteger patientsGenerated = new AtomicInteger(0);

    /**
     * Constructs a new PatientArrival producer.
     *
     * @param queues array of PatientQueue objects (one per specialty)
     * @param totalPatients maximum number of patients to generate before stopping
     */
    public PatientArrival(PatientQueue[] queues, int totalPatients) {
        this.queues = queues;
        this.totalPatients = totalPatients;
    }

    /**
     * Main execution loop - generates patients continuously.
     * Runs until totalPatients reached or thread is interrupted/stopped.
     *
     * For each iteration:
     * 1. Randomly selects a specialty
     * 2. Creates a new Patient object
     * 3. Adds patient to the appropriate specialty queue
     * 4. Waits a random interval (2-10 seconds) before next patient
     *
     * Logs each patient arrival and final statistics when stopped.
     */
    @Override
    public void run() {
        System.out.println("[ARRIVAL] Patient arrival simulation started");

        while (running && patientsGenerated.get() < totalPatients) {
            try {
                // Random specialty selection
                String specialty = specialties[random.nextInt(specialties.length)];
                Patient patient = new Patient(specialty);

                // Add to appropriate queue
                for (PatientQueue queue : queues) {
                    if (queue.getSpecialty().equals(specialty)) {
                        queue.addPatient(patient);
                        patientsGenerated.incrementAndGet();
                        System.out.println("[ARRIVAL] " + patient + " arrived at A&E");
                        break;
                    }
                }

                // Random delay between arrivals (2-10 seconds simulated)
                Thread.sleep(random.nextInt(8000) + 2000);

            } catch (InterruptedException e) {
                System.out.println("[ARRIVAL] Patient arrival interrupted");
                Thread.currentThread().interrupt();
                break;
            }
        }

        System.out.println("[ARRIVAL] Patient arrival simulation ended. Total patients: " +
                                   patientsGenerated.get());
    }

    /**
     * Signals this producer thread to stop generating patients.
     * Sets the running flag to false. The thread will exit after
     * completing the current iteration.
     *
     * Thread-Safe: Uses volatile field for visibility guarantee.
     */
    public void stop() {
        running = false;
    }

    /**
     * Gets the total number of patients generated so far.
     *
     * @return the current patient count (thread-safe)
     */
    public int getPatientsGenerated() {
        return patientsGenerated.get();
    }
}