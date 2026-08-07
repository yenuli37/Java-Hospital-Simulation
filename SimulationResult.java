public class SimulationResult {

    private final long totalTimeMs;
    private final double slaPercentage;

    public SimulationResult(long totalTimeMs, double slaPercentage) {
        this.totalTimeMs = totalTimeMs;
        this.slaPercentage = slaPercentage;
    }

    public long getTotalTimeMs() {
        return totalTimeMs;
    }

    public double getSlaPercentage() {
        return slaPercentage;
    }
}
