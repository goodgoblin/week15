package planner.domain;

public record TimesPerDay(int times, SpacingHint spacing) implements Recurrence {
    public TimesPerDay {
        if (times < 1) throw new IllegalArgumentException("times must be >= 1");
        if (spacing == null) spacing = SpacingHint.none();
    }
}

