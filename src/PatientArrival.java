import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Patient arrival simulation - continuously produces patients with random specialties
 */
public class PatientArrival implements Runnable {
    private final PatientQueue[] queues;
    private final String[] specialties = {"Paediatrics", "Surgery", "Cardiology"};
    private final Random random = new Random();
    private volatile boolean running = true;
    private final int totalPatients;
    private final AtomicInteger patientsGenerated = new AtomicInteger(0);

    public PatientArrival(PatientQueue[] queues, int totalPatients) {
        this.queues = queues;
        this.totalPatients = totalPatients;
    }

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

    public void stop() {
        running = false;
    }

    public int getPatientsGenerated() {
        return patientsGenerated.get();
    }
}