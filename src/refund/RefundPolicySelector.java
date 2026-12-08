package refund;

import java.util.Map;
import java.util.Objects;
import model.MembershipLevel;

public class RefundPolicySelector {

    private final RefundPolicy defaultPolicy;
    private final Map<MembershipLevel, RefundPolicy> byMembership;

    public RefundPolicySelector(RefundPolicy defaultPolicy,
                                Map<MembershipLevel, RefundPolicy> byMembership) {
        this.defaultPolicy = Objects.requireNonNull(defaultPolicy);
        this.byMembership = Map.copyOf(byMembership);
    }

    public RefundPolicy policyFor(MembershipLevel level) {
        return byMembership.getOrDefault(level, defaultPolicy);
    }
}