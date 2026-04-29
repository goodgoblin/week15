package planner.domain;

public record TimesPerWeek(int min, int max, SpacingHint spacing) implements Recurrence {
    public TimesPerWeek {
        if (min < 0) throw new IllegalArgumentException("min must be >= 0");
        if (max < min) throw new IllegalArgumentException("max must be >= min");
        if (spacing == null) spacing = SpacingHint.none();
    }

    public static TimesPerWeek exactly(int n, SpacingHint spacing) {
        return new TimesPerWeek(n, n, spacing);
    }
}

