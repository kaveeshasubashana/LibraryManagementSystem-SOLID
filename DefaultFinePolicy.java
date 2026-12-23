import java.util.HashMap;
import java.util.Map;

public class DefaultFinePolicy implements FinePolicy {
    private final Map<String, Double> ratesByType = new HashMap<>();

    public DefaultFinePolicy() {
        ratesByType.put("STUDENT", 50.0);
        ratesByType.put("FACULTY", 20.0);
        ratesByType.put("GUEST", 100.0);
    }

    public void registerRate(String memberType, double ratePerDay) {
        ratesByType.put(memberType.toUpperCase(), ratePerDay);
    }

    @Override
    public double calculateFine(Member member, long overdueDays) {
        if (overdueDays <= 0 || member == null || member.getMemberType() == null) {
            return 0.0;
        }
        double rate = ratesByType.getOrDefault(member.getMemberType().toUpperCase(), 100.0);
        return overdueDays * rate;
    }
}