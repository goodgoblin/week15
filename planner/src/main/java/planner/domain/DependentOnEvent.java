package planner.domain;

import java.time.Duration;

public record DependentOnEvent(
        String matcher,
        AnchorPolicy anchor,
        Duration window,
        int maxPerTrigger,
        SpacingHint spacing) implements Recurrence {

    public DependentOnEvent {
        if (matcher == null || matcher.isBlank())
            throw new IllegalArgumentException("matcher");
        if (anchor == null) throw new IllegalArgumentException("anchor");
        if (window == null || window.isNegative() || window.isZero())
            throw new IllegalArgumentException("window must be > 0");
        if (maxPerTrigger < 1)
            throw new IllegalArgumentException("maxPerTrigger must be >= 1");
        if (spacing == null) spacing = SpacingHint.none();
    }
}

