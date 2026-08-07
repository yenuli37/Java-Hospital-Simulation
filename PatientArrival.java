import java.util.Random;

/**
 * Producer thread that generates patients continuously.
 * Patients arrive randomly throughout the simulation
 * until the system explicitly stops the producer.
 */
public class PatientArrival implements Runnable {

    private final PatientQueue paediatricQueue;
    private final PatientQueue surgeryQueue;
    private final PatientQueue cardiologyQueue;

    private volatile boolean running;
    private final Random random;

    private int patientIdCounter = 1;

    private final String[] specialities = {
            "Paediatric",
            "Surgery",
            "Cardiology"
    };

    public PatientArrival(PatientQueue paediatricQueue,
                          PatientQueue surgeryQueue,
                          PatientQueue cardiologyQueue) {

        this.paediatricQueue = paediatricQueue;
        this.surgeryQueue = surgeryQueue;
        this.cardiologyQueue = cardiologyQueue;
        this.running = true;
        this.random = new Random();
    }

    @Override
    public void run() {

        System.out.println("[ARRIVAL] Continuous patient arrival started.");

        while (running) {
            try {
                // Random speciality assignment
                String speciality = specialities[random.nextInt(specialities.length)];
                Patient patient = new Patient(patientIdCounter++, speciality);

                // Route patient to correct queue
                switch (speciality) {
                    case "Paediatric":
                        paediatricQueue.addPatient(patient);
                        break;
                    case "Surgery":
                        surgeryQueue.addPatient(patient);
                        break;
                    case "Cardiology":
                        cardiologyQueue.addPatient(patient);
                        break;
                }

                // Random arrival interval (500ms – 1500ms)
                int delay = 500 + random.nextInt(1000);
                Thread.sleep(delay);

            } catch (InterruptedException e) {
                // Wake-up signal for shutdown
                break;
            }
        }

        System.out.println("[ARRIVAL] Patient arrival stopped.");
    }

    /** Called by main simulation to stop arrivals cleanly */
    public void stop() {
        running = false;
    }
}
