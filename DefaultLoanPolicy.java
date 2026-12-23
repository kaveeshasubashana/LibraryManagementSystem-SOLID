import java.util.HashMap;
import java.util.Map;

public class DefaultLoanPolicy implements LoanPolicy {
    private final Map<String, Integer> daysByType = new HashMap<>();

    public DefaultLoanPolicy() {
        daysByType.put("STUDENT", 14);
        daysByType.put("FACULTY", 30);
        daysByType.put("GUEST", 7);
    }

    public void registerPolicy(String memberType, int days) {
        daysByType.put(memberType.toUpperCase(), days);
    }

    @Override
    public int getDefaultLoanDays(Member member) {
        if (member == null || member.getMemberType() == null) return 7;
        return daysByType.getOrDefault(member.getMemberType().toUpperCase(), 7);
    }
}