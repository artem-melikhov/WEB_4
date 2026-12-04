package lab4.model;

import java.math.BigDecimal;

public final class CheckResult {
    private final BigDecimal x;
    private final BigDecimal y;
    private final BigDecimal r;
    private final boolean hit;
    private final double durationMs;

    public CheckResult(BigDecimal x, BigDecimal y, BigDecimal r, boolean hit, double durationMs) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.durationMs = durationMs;
    }

    public BigDecimal getX() {
        return x;
    }

    public BigDecimal getY() {
        return y;
    }

    public BigDecimal getR() {
        return r;
    }

    public boolean isHit() {
        return hit;
    }

    public double getDurationMs() {
        return durationMs;
    }
}
