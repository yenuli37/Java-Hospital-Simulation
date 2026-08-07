/**
 * Patient class representing a patient in the hospital system.
 * Each patient has a unique ID and requires one specific speciality.
 */
public class Patient {

    private int id;
    private String speciality;
    private long arrivalTime;

    // 🔑 SLA tracking
    private long treatmentStartTime;

    public Patient(int id, String speciality) {
        this.id = id;
        this.speciality = speciality;
        this.arrivalTime = System.currentTimeMillis();
    }

    /** Called when a consultant starts treating this patient */
    public void markTreatmentStart() {
        this.treatmentStartTime = System.currentTimeMillis();
    }

    /** Waiting time from arrival until treatment starts */
    public long getWaitingTimeMs() {
        return treatmentStartTime - arrivalTime;
    }

    public int getId() {
        return id;
    }

    public String getSpeciality() {
        return speciality;
    }

    public long getArrivalTime() {
        return arrivalTime;
    }

    @Override
    public String toString() {
        return "Patient-" + id + " (" + speciality + ")";
    }
}
