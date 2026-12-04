package lab4.state;

import lab4.model.CheckResult;
import lab4.model.StateSnapshot;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public final class ResultsBean {
    private final List<CheckResult> results = new ArrayList<>();
    private final Clock clock;
    private Instant lastClearedAt;

    public ResultsBean(Clock clock) {
        this.clock = clock;
    }

    public synchronized void add(CheckResult result) {
        results.add(0, result);
    }

    public synchronized StateSnapshot snapshot() {
        int hits = 0;
        for (CheckResult result : results) {
            if (result.isHit()) {
                hits++;
            }
        }
        return new StateSnapshot(results, hits, lastClearedAt);
    }

    public synchronized void clear() {
        results.clear();
        lastClearedAt = clock.instant();
    }
}
