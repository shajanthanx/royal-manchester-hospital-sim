import java.util.concurrent.LinkedBlockingQueue;

/**
 * Thread-safe patient queue for each medical specialty using LinkedBlockingQueue.
 * This class represents the shared resource between producer (PatientArrival) and
 * consumer (Consultant) threads in the Producer-Consumer pattern.
 *
 * Thread-Safety: All operations are thread-safe as they delegate to LinkedBlockingQueue,
 * which uses internal locks for synchronization. Multiple threads can safely add and
 * remove patients concurrently without data corruption.
 *
 * Blocking Behavior:
 * - Producers (adding patients) never block as the queue is unbounded
 * - Consumers (getting patients) block when the queue is empty until a patient arrives
 */
public class PatientQueue {
    /** Thread-safe blocking queue that stores waiting patients */
    private final LinkedBlockingQueue<Patient> queue;

    /** The medical specialty this queue serves (e.g., "Paediatrics", "Surgery", "Cardiology") */
    private final String specialty;

    /**
     * Constructs a new PatientQueue for the specified medical specialty.
     * Creates an unbounded LinkedBlockingQueue to store patients.
     *
     * @param specialty the medical specialty this queue serves
     */
    public PatientQueue(String specialty) {
        this.queue = new LinkedBlockingQueue<>();
        this.specialty = specialty;
    }

    /**
     * Adds a patient to this queue (Producer operation).
     * This method is thread-safe and will not block as the queue is unbounded.
     * Logs the addition with current queue size.
     *
     * @param patient the patient to add to the queue
     */
    public void addPatient(Patient patient) {
        try {
            queue.put(patient);
            System.out.println("[QUEUE] " + patient + " added to " + specialty +
                                       " queue. Queue size: " + queue.size());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Retrieves and removes the next patient from this queue (Consumer operation).
     * This method blocks if the queue is empty, waiting until a patient is added.
     * Thread-safe - multiple consumers can call this concurrently.
     *
     * @return the next patient in the queue
     * @throws InterruptedException if the thread is interrupted while waiting for a patient
     */
    public Patient getPatient() throws InterruptedException {
        return queue.take();
    }

    /**
     * Returns the current number of patients waiting in this queue.
     * This is a snapshot value - the size may change immediately after this call
     * in a concurrent environment.
     *
     * @return the current queue size
     */
    public int getSize() {
        return queue.size();
    }

    /**
     * Gets the medical specialty served by this queue.
     *
     * @return the specialty string
     */
    public String getSpecialty() {
        return specialty;
    }
}