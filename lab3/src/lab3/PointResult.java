package lab3;

import java.io.Serializable;

/** Результат проверки одной точки. Значения хранятся строками, чтобы не терять точность. */
public class PointResult implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String x;
    private final String y;
    private final String r;
    private final boolean hit;
    private final long timestamp;

    public PointResult(String x, String y, String r, boolean hit, long timestamp) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.timestamp = timestamp;
    }

    public String getX() { return x; }

    public String getY() { return y; }

    public String getR() { return r; }

    public boolean isHit() { return hit; }

    public long getTimestamp() { return timestamp; }
}
