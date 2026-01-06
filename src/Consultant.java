import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Consultant thread - consumes and treats patients from specialty queue
 */
public class Consultant implements Runnable {
    private final String name;
    private final String specialty;
    private final PatientQueue queue;
    private final Random random = new Random();
    private volatile boolean running = true;
    private final AtomicInteger patientsTreated = new AtomicInteger(0);

    public Consultant(String name, String specialty, PatientQueue queue) {
        this.name = name;
        this.specialty = specialty;
        this.queue = queue;
    }

    @Override
    public void run() {
        System.out.println("[CONSULTANT] " + name + " (" + specialty + ") started shift");

        while (running) {
            try {
                // Wait for and get next patient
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
                System.out.println("[CONSULTANT] " + name + " shift ended. Patients treated: " +
                                           patientsTreated.get());
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stop() {
        running = false;
    }

    public int getPatientsTreated() {
        return patientsTreated.get();
    }

    public String getName() {
        return name;
    }
}