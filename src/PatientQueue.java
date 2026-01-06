import java.util.concurrent.LinkedBlockingQueue;

/**
 * Thread-safe patient queue for each specialty using LinkedBlockingQueue
 */
public class PatientQueue {
    private final LinkedBlockingQueue<Patient> queue;
    private final String specialty;

    public PatientQueue(String specialty) {
        this.queue = new LinkedBlockingQueue<>();
        this.specialty = specialty;
    }

    public void addPatient(Patient patient) {
        try {
            queue.put(patient);
            System.out.println("[QUEUE] " + patient + " added to " + specialty +
                                       " queue. Queue size: " + queue.size());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public Patient getPatient() throws InterruptedException {
        return queue.take();
    }

    public int getSize() {
        return queue.size();
    }

    public String getSpecialty() {
        return specialty;
    }
}