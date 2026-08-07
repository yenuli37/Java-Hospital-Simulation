import java.util.ArrayList;
import java.util.List;

public class SimulationComparator {

    public static void main(String[] args) throws InterruptedException {

        // ---------- LEGACY SYSTEM ----------
        SlaMetrics legacyMetrics = new SlaMetrics();
        List<Patient> patients = new ArrayList<>();

        String[] types = {"Paediatric", "Surgery", "Cardiology"};
        for (int i = 1; i <= 15; i++) {
            patients.add(new Patient(i, types[i % 3]));
        }

        long legacyStart = System.currentTimeMillis();
        new LegacyHospital(legacyMetrics).simulate(patients);
        long legacyEnd = System.currentTimeMillis();

        double legacySla = legacyMetrics.getPercentageWithinTarget();

        // ---------- MODERN SYSTEM ----------
        SimulationResult modernResult = HospitalSimulation.runSimulation();

        // ---------- REPORT ----------
        printReport(
                legacyEnd - legacyStart,
                legacySla,
                modernResult.getTotalTimeMs(),
                modernResult.getSlaPercentage()
        );
    }

    private static void printReport(long lTime, double lSla,
                                    long mTime, double mSla) {

        System.out.println("\n============================================");
        System.out.println("         PERFORMANCE COMPARISON REPORT");
        System.out.println("============================================");
        System.out.printf("%-20s | %-10s | %-10s\n", "Metric", "Legacy", "Modern");
        System.out.println("--------------------------------------------");
        System.out.printf("%-20s | %-10s | %-10s\n", "Architecture", "Sequential", "Concurrent");
        System.out.printf("%-20s | %-10.2fs | %-10.2fs\n", "Total Time", lTime / 1000.0, mTime / 1000.0);
        System.out.printf("%-20s | %-10.1f%% | %-10.1f%%\n", "SLA (Within Target)", lSla, mSla);
        System.out.println("============================================\n");
    }
}
