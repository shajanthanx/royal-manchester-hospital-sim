/**
 * Shift manager - handles automated day/night shift rotation with smooth handover
 */
public class ShiftManager {
    private final PatientQueue[] queues;
    private Thread[] consultantThreads;
    private Consultant[] consultants;

    public ShiftManager(PatientQueue[] queues) {
        this.queues = queues;
    }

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