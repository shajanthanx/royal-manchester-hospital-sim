/**
 * Main hospital simulation for Royal Manchester Hospital A&E Department
 * Demonstrates concurrent patient management with multiple consultants and shift rotation
 */
public class HospitalSimulation {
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