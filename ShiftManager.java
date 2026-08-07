/**
 * Manages shift rotation for consultants.
 * Handles smooth handover between Day and Night shifts.
 *
 * This class is responsible for:
 *  - Starting and stopping consultant threads per shift
 *  - Automatically rotating between Day and Night shifts
 *  - Ensuring patient queues persist across shifts
 *  - Explicitly demonstrating smooth handover with no patient loss
 */
public class ShiftManager {

    private final PatientQueue paediatricQueue;
    private final PatientQueue surgeryQueue;
    private final PatientQueue cardiologyQueue;

    private final long shiftDurationMs;
    private int shiftNumber;

    // 🔑 SLA metrics shared across all consultants
    private final SlaMetrics slaMetrics;

    // Shift state (owned by ShiftManager)
    private Consultant[] consultants;
    private Thread[] consultantThreads;

    public ShiftManager(PatientQueue paediatricQueue,
                        PatientQueue surgeryQueue,
                        PatientQueue cardiologyQueue,
                        long shiftDurationMs,
                        SlaMetrics slaMetrics) {

        this.paediatricQueue = paediatricQueue;
        this.surgeryQueue = surgeryQueue;
        this.cardiologyQueue = cardiologyQueue;
        this.shiftDurationMs = shiftDurationMs;
        this.slaMetrics = slaMetrics;
        this.shiftNumber = 0;
    }

    /**
     * Automatically runs shifts back-to-back.
     * Owns timing, rotation, and handover logic.
     */
    public void runShifts(int numberOfShifts) {

        String[] shiftTypes = { "Day", "Night" };

        for (int i = 0; i < numberOfShifts; i++) {

            String shiftType = shiftTypes[i % shiftTypes.length];

            startShift(shiftType);

            try {
                Thread.sleep(shiftDurationMs);
            } catch (InterruptedException e) {
                System.out.println("[SHIFT] Shift timing interrupted.");
                Thread.currentThread().interrupt();
            }

            // 🔑 Explicit handover evidence for coursework
            System.out.println("\n[HANDOVER] Preparing shift handover...");
            logQueueState("Queue state BEFORE ending shift");

            endShift();

            logQueueState("Queue state AFTER shift ended");
            System.out.println("[HANDOVER] Shift handover complete.\n");
        }
    }

    /**
     * Starts a shift with three consultants
     * (one per speciality).
     */
    private void startShift(String shiftType) {

        shiftNumber++;

        System.out.println("\n========================================");
        System.out.println("STARTING " + shiftType.toUpperCase() + " SHIFT #" + shiftNumber);
        System.out.println("========================================\n");

        consultants = new Consultant[3];
        consultantThreads = new Thread[3];

        consultants[0] = new Consultant(
                "Dr.Paed-" + shiftNumber,
                "Paediatric",
                shiftType,
                paediatricQueue,
                slaMetrics
        );

        consultants[1] = new Consultant(
                "Dr.Surg-" + shiftNumber,
                "Surgery",
                shiftType,
                surgeryQueue,
                slaMetrics
        );

        consultants[2] = new Consultant(
                "Dr.Card-" + shiftNumber,
                "Cardiology",
                shiftType,
                cardiologyQueue,
                slaMetrics
        );

        for (int i = 0; i < consultants.length; i++) {
            consultantThreads[i] = new Thread(consultants[i]);
            consultantThreads[i].start();
        }
    }

    /**
     * Ends the current shift safely.
     * Ensures no patient loss and clean thread termination.
     */
    private void endShift() {

        System.out.println("\n[SHIFT] Ending current shift...");

        // Signal consultants to finish gracefully
        for (Consultant c : consultants) {
            c.endShift();
        }

        // Wake up any blocked consultants
        for (Thread t : consultantThreads) {
            t.interrupt();
        }

        // Wait for all consultants to finish
        for (Thread t : consultantThreads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                System.out.println("[SHIFT] Error waiting for consultant to finish.");
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("[SHIFT] All consultants ended shift cleanly.");
    }

    /**
     * Logs queue sizes to explicitly demonstrate
     * smooth handover and absence of patient loss.
     */
    private void logQueueState(String phase) {
        System.out.println("[HANDOVER] " + phase);
        System.out.println("  Paediatric Queue : " + paediatricQueue.getSize());
        System.out.println("  Surgery Queue    : " + surgeryQueue.getSize());
        System.out.println("  Cardiology Queue : " + cardiologyQueue.getSize());
    }
}
