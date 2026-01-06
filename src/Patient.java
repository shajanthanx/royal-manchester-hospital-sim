import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Patient class representing a hospital patient with specialty and arrival time
 */
public class Patient {
    private static final AtomicInteger idCounter = new AtomicInteger(0);
    private final int id;
    private final String specialty;
    private final LocalDateTime arrivalTime;

    public Patient(String specialty) {
        this.id = idCounter.incrementAndGet();
        this.specialty = specialty;
        this.arrivalTime = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public String getSpecialty() {
        return specialty;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    @Override
    public String toString() {
        return String.format("Patient#%d (%s)", id, specialty);
    }
}