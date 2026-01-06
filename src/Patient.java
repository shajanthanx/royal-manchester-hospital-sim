import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Patient class representing a hospital patient with specialty and arrival time.
 * This is a simple data object passed between producer (PatientArrival) and
 * consumer (Consultant) threads via thread-safe queues.
 *
 * Thread-Safety: Immutable object - all fields are final and set at construction.
 * The static idCounter uses AtomicInteger for thread-safe ID generation.
 */
public class Patient {
    /** Thread-safe counter for generating unique patient IDs */
    private static final AtomicInteger idCounter = new AtomicInteger(0);

    /** Unique patient identifier */
    private final int id;

    /** Medical specialty required by this patient (Paediatrics, Surgery, or Cardiology) */
    private final String specialty;

    /** Timestamp when patient arrived at A&E */
    private final LocalDateTime arrivalTime;

    /**
     * Constructs a new Patient with the specified specialty.
     * Automatically assigns a unique ID and records arrival time.
     *
     * @param specialty the medical specialty required (e.g., "Paediatrics", "Surgery", "Cardiology")
     */
    public Patient(String specialty) {
        this.id = idCounter.incrementAndGet();
        this.specialty = specialty;
        this.arrivalTime = LocalDateTime.now();
    }

    /**
     * Gets the unique patient ID.
     *
     * @return the patient's unique identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the medical specialty required by this patient.
     *
     * @return the specialty string (e.g., "Paediatrics", "Surgery", "Cardiology")
     */
    public String getSpecialty() {
        return specialty;
    }

    /**
     * Gets the time when this patient arrived at A&E.
     * Used to calculate waiting time when treatment begins.
     *
     * @return the arrival timestamp
     */
    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    /**
     * Returns a string representation of this patient.
     *
     * @return formatted string in the format "Patient#ID (Specialty)"
     */
    @Override
    public String toString() {
        return String.format("Patient#%d (%s)", id, specialty);
    }
}