package planner.domain;

import java.time.Duration;

public record SpacingHint(Duration minGap, Duration preferredGap) {
    public SpacingHint {
        if (minGap == null || minGap.isNegative())
            throw new IllegalArgumentException("minGap must be >= 0");
        if (preferredGap == null || preferredGap.compareTo(minGap) < 0)
            throw new IllegalArgumentException("preferredGap must be >= minGap");
    }

    public static SpacingHint none() {
        return new SpacingHint(Duration.ZERO, Duration.ZERO);
    }

    public static SpacingHint atLeast(Duration min) {
        return new SpacingHint(min, min);
    }
}

