import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe SLA metrics tracker.
 *
 * Tracks:
 *  - Total patients treated
 *  - Patients seen within SLA target
 *
 * Uses AtomicLong to ensure safe concurrent updates
 * from multiple consultant threads.
 */
public class SlaMetrics {

    private final AtomicLong totalTreated = new AtomicLong(0);
    private final AtomicLong withinTarget = new AtomicLong(0);

    // 4 simulated hours = 4 seconds (based on time-scaling model)
    public static final long TARGET_WAIT_MS = 4000;

    /**
     * Records a treated patient and evaluates SLA compliance.
     */
    public void recordPatient(Patient patient) {
        totalTreated.incrementAndGet();

        if (patient.getWaitingTimeMs() <= TARGET_WAIT_MS) {
            withinTarget.incrementAndGet();
        }
    }

    /**
     * Returns the current percentage of patients
     * treated within the SLA target.
     */
    public double getPercentageWithinTarget() {
        long total = totalTreated.get();
        if (total == 0) {
            return 0.0;
        }
        return (withinTarget.get() * 100.0) / total;
    }

    /**
     * Returns total number of patients treated so far.
     * Used by real-time SLA monitoring.
     */
    public long getTotalTreated() {
        return totalTreated.get();
    }

    /**
     * Returns number of patients treated within SLA target.
     * Useful for detailed reporting or debugging.
     */
    public long getWithinTargetCount() {
        return withinTarget.get();
    }
}
