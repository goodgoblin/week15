package planner.domain;

import java.time.Instant;

public record TimeBlock(Instant start, Instant end, String label, BlockSource source) {
    public TimeBlock {
        if (start == null || end == null) throw new IllegalArgumentException("start/end");
        if (start.isAfter(end)) throw new IllegalArgumentException("start > end");
        if (source == null) throw new IllegalArgumentException("source");
    }
}

