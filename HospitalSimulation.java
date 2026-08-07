/**
 * Main simulation class for the Hospital Patient Management System.
 *
 * --------------------------------------------------------
 * TIME SCALING MODEL (IMPORTANT)
 * --------------------------------------------------------
 * 1 simulated hour  = 1 real second (1000 ms)
 * 12-hour shift     = 12 seconds
 * 4-hour SLA target = 4 seconds
 *
 * SLA compliance is therefore evaluated every 4 seconds,
 * matching the SLA definition window.
 * --------------------------------------------------------
 */
public class HospitalSimulation {

    // ----------------------------------------------------
    // Time scale configuration (single source of truth)
    // ----------------------------------------------------
    private static final long SIMULATED_HOUR_MS = 1000;
    private static final long SHIFT_DURATION_MS = 12 * SIMULATED_HOUR_MS;

    /**
     * Runs the hospital simulation and returns measurable results.
     * This method is used by the comparison layer.
     */
    public static SimulationResult runSimulation() {

        long startTime = System.currentTimeMillis();

        // ----------------------------------------------------
        // Shared patient queues (persist across shifts)
        // ----------------------------------------------------
        PatientQueue paediatricQueue = new PatientQueue("Paediatric");
        PatientQueue surgeryQueue = new PatientQueue("Surgery");
        PatientQueue cardiologyQueue = new PatientQueue("Cardiology");

        // ----------------------------------------------------
        // SLA metrics (shared across entire system)
        // ----------------------------------------------------
        SlaMetrics slaMetrics = new SlaMetrics();

        int numberOfShifts = 2; // Day + Night

        // ----------------------------------------------------
        // Shift manager (handles rotation & handover)
        // ----------------------------------------------------
        ShiftManager shiftManager = new ShiftManager(
                paediatricQueue,
                surgeryQueue,
                cardiologyQueue,
                SHIFT_DURATION_MS,
                slaMetrics
        );

        // ----------------------------------------------------
        // Continuous patient arrival (Producer)
        // ----------------------------------------------------
        PatientArrival patientArrival = new PatientArrival(
                paediatricQueue,
                surgeryQueue,
                cardiologyQueue
        );

        Thread arrivalThread = new Thread(patientArrival);
        arrivalThread.start();

        // ----------------------------------------------------
        // Real-time SLA monitoring (aligned with SLA window)
        // ----------------------------------------------------
        final boolean[] monitorRunning = { true };

        Thread slaMonitorThread = new Thread(() -> {
            System.out.println("[SLA-MONITOR] SLA monitoring started (4-hour window).");

            while (monitorRunning[0]) {
                try {
                    // Evaluate SLA once per SLA window (4 simulated hours)
                    Thread.sleep(SlaMetrics.TARGET_WAIT_MS);
                } catch (InterruptedException e) {
                    break;
                }

                long treated = slaMetrics.getTotalTreated();
                double percentage = slaMetrics.getPercentageWithinTarget();

                if (treated > 0) {
                    System.out.printf(
                            "[SLA-MONITOR] Treated=%d | SLA=%.2f%% | Target Met=%s%n",
                            treated,
                            percentage,
                            percentage >= 95.0 ? "YES" : "NO"
                    );
                }
            }

            System.out.println("[SLA-MONITOR] Monitoring stopped.");
        });

        slaMonitorThread.start();

        // ----------------------------------------------------
        // Automatic shift rotation (internally managed)
        // ----------------------------------------------------
        shiftManager.runShifts(numberOfShifts);

        // ----------------------------------------------------
        // Shutdown arrival + monitoring threads cleanly
        // ----------------------------------------------------
        patientArrival.stop();
        arrivalThread.interrupt();

        monitorRunning[0] = false;
        slaMonitorThread.interrupt();

        try {
            arrivalThread.join();
            slaMonitorThread.join();
        } catch (InterruptedException e) {
            System.out.println("[MAIN] Error during shutdown.");
            Thread.currentThread().interrupt();
        }

        long endTime = System.currentTimeMillis();

        return new SimulationResult(
                endTime - startTime,
                slaMetrics.getPercentageWithinTarget()
        );
    }

    /**
     * Standard entry point.
     * Runs the simulation normally.
     */
    public static void main(String[] args) {

        System.out.println("================================================");
        System.out.println("   HOSPITAL PATIENT MANAGEMENT SIMULATION");
        System.out.println("   Using Java Concurrency (Producer-Consumer)");
        System.out.println("================================================");
        System.out.println("[CONFIG] Time scale: 1 simulated hour = 1 real second");
        System.out.println("[CONFIG] SLA window: 4 simulated hours (4 seconds)\n");

        SimulationResult result = runSimulation();

        System.out.println("\n===== SLA REPORT =====");
        System.out.println("Total time (ms)        : " + result.getTotalTimeMs());
        System.out.printf("Seen within 4 hours    : %.2f%%\n",
                result.getSlaPercentage());


        System.out.println("\n================================================");
        System.out.println("           SIMULATION COMPLETE");
        System.out.println("================================================\n");
    }
}
