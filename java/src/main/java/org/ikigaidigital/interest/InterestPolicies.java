package org.ikigaidigital.interest;

import java.util.Map;
import java.util.Objects;

/**
 * Registry of interest policies by plan type. Unknown plan types earn nothing.
 */
public final class InterestPolicies {

    private final Map<String, InterestPolicy> byPlanType;

    public InterestPolicies(Map<String, InterestPolicy> byPlanType) {
        this.byPlanType = Map.copyOf(byPlanType);
    }

    /** The plans of the original calculator. */
    public static InterestPolicies defaults() {
        return new InterestPolicies(Map.of(
                "basic", new AnnualRateInterestPolicy(0.01, age -> true),
                "student", new AnnualRateInterestPolicy(0.03, age -> age < 366),
                "premium", new AnnualRateInterestPolicy(0.05, age -> age > 45)));
    }

    public InterestPolicy forPlanType(String planType) {
        Objects.requireNonNull(planType, "planType");
        return byPlanType.getOrDefault(planType, InterestPolicy.NONE);
    }
}
