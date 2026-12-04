package lab4.model;

import java.time.Instant;
import java.util.List;

public final class StateSnapshot {
    private final List<CheckResult> results;
    private final int hits;
    private final Instant lastClearedAt;

    public StateSnapshot(List<CheckResult> results, int hits, Instant lastClearedAt) {
        this.results = List.copyOf(results);
        this.hits = hits;
        this.lastClearedAt = lastClearedAt;
    }

    public List<CheckResult> getResults() {
        return results;
    }

    public int getTotal() {
        return results.size();
    }

    public int getHits() {
        return hits;
    }

    public int getMisses() {
        return getTotal() - hits;
    }

    public Instant getLastClearedAt() {
        return lastClearedAt;
    }
}
