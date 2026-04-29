package planner.domain;

public sealed interface Recurrence
        permits TimesPerDay, TimesPerWeek, DependentOnEvent {
    SpacingHint spacing();
}

