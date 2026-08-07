public class Consultant implements Runnable {

    private final String name;
    private final String speciality;
    private final String shiftType;
    private final PatientQueue queue;
    private final SlaMetrics slaMetrics;

    // 🔑 cooperative shutdown flag
    private volatile boolean shiftActive = true;

    public Consultant(String name,
                      String speciality,
                      String shiftType,
                      PatientQueue queue,
                      SlaMetrics slaMetrics) {

        this.name = name;
        this.speciality = speciality;
        this.shiftType = shiftType;
        this.queue = queue;
        this.slaMetrics = slaMetrics;
    }

    @Override
    public void run() {

        System.out.println("[" + name + "] started (" + shiftType + " shift)");

        try {
            while (shiftActive) {

                Patient patient;

                try {
                    // block until patient arrives
                    patient = queue.getPatient();
                } catch (InterruptedException e) {
                    // woke up because shift may be ending
                    continue;
                }

                // treat patient fully before checking shutdown
                treatPatient(patient);
            }

        } finally {
            System.out.println("[" + name + "] ending shift cleanly.");
        }
    }

    private void treatPatient(Patient patient) {

        // 🔑 SLA measurement point (patient is now "seen")
        patient.markTreatmentStart();
        slaMetrics.recordPatient(patient);

        System.out.println("[" + name + "] treating " + patient);

        try {
            Thread.sleep(1000); // simulate treatment time
        } catch (InterruptedException e) {
            // finish patient anyway
        }

        System.out.println("[" + name + "] finished treating " + patient);
    }

    /** Called by ShiftManager to request a clean shutdown */
    public void endShift() {
        shiftActive = false;
    }
}
