import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Thread-safe queue for patients of a specific speciality.
 * Uses BlockingQueue for safe concurrent access.
 */
public class PatientQueue {
    private String speciality;
    private BlockingQueue<Patient> queue;

    public PatientQueue(String speciality) {
        this.speciality = speciality;
        this.queue = new LinkedBlockingQueue<Patient>();
    }

    public void addPatient(Patient patient) throws InterruptedException {
        queue.put(patient);
        System.out.println("[QUEUE] " + patient + " added to " + speciality + " queue. Queue size: " + queue.size());
    }

    public Patient getPatient() throws InterruptedException {
        return queue.take();
    }

    public String getSpeciality() {
        return speciality;
    }

    public int getSize() {
        return queue.size();
    }
}

