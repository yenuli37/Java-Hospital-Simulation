import java.util.List;

class LegacyHospital {
    private final SlaMetrics metrics;

    public LegacyHospital(SlaMetrics metrics) {
        this.metrics = metrics;
    }

    public void simulate(List<Patient> patients) {
        for (Patient p : patients) {
            try {
                Thread.sleep(1000);
                p.markTreatmentStart();
                metrics.recordPatient(p);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}