public class Track package bugatti;

import java.util.ArrayList;
import java.util.List;

public class Track {

    public static class Segment {
        public final double curvature;   // -1..+1, positive = right
        public final double length;
        public final int    colorVariant; // 0 or 1 for alternating road color
        public final boolean hasBarrier;

        public Segment(double curvature, double length, int colorVariant, boolean hasBarrier) {
            this.curvature   = curvature;
            this.length      = length;
            this.colorVariant = colorVariant;
            this.hasBarrier  = hasBarrier;
        }
    }

    private final List<Segment> segments = new ArrayList<>();
    private final int   totalSegments;
    private final double segmentLength = 40.0; // meters

    // Track position state
    private double trackPosition = 0; // 0..totalLength
    private double roadOffset    = 0; // lateral offset of road center (camera-relative)
    private double lateralPos    = 0; // player's lateral position on road (-1..1)

    public Track() {
        // Generate a varied circuit — mix of straights, chicanes, long bends
        double[] curvatures = {
                0, 0, 0, 0, 0, 0,           // main straight
                0.35, 0.35, 0.3,            // right bend
                0, 0, 0,
                -0.5, -0.45, -0.4,          // hard left
                0, 0,
                0.6, 0.55,                  // sharp right (chicane)
                -0.6, -0.55,                // sharp left
                0, 0, 0, 0,
                0.25, 0.25, 0.2, 0.15,      // sweeping right
                0, 0, 0,
                -0.3, -0.35, -0.3,          // left
                0, 0,
                0.7,                        // very tight right
                0, 0, 0, 0, 0,
                -0.2, -0.2,                 // gentle left
                0, 0, 0, 0,
        };

        for (int i = 0; i < curvatures.length * 4; i++) {
            double c = curvatures[i % curvatures.length];
            segments.add(new Segment(c, segmentLength, i % 2, i % 15 == 0));
        }
        totalSegments = segments.size();
    }

    public void update(double dt, double speedKmh, double steeringAngle) {
        double advance = (speedKmh / 3.6) / segmentLength * dt;
        trackPosition = (trackPosition + advance) % totalSegments;

        // Compute road offset from curvature
        Segment seg = getSegmentAt(trackPosition);
        double targetOffset = roadOffset - seg.curvature * advance * 12;
        roadOffset = targetOffset;

        // Player lateral position (steering moves within road)
        lateralPos += steeringAngle * dt * 0.8 * (speedKmh / 200.0 + 0.1);
        lateralPos *= Math.pow(0.97, dt * 60); // self-center
        lateralPos = Math.max(-1.0, Math.min(1.0, lateralPos));
    }

    public boolean isOffRoad() {
        return Math.abs(lateralPos) > 0.92;
    }

    public Segment getSegmentAt(double pos) {
        int idx = ((int) pos % totalSegments + totalSegments) % totalSegments;
        return segments.get(idx);
    }

    public Segment getSegmentAt(int offset) {
        int idx = ((int)(trackPosition + offset) % totalSegments + totalSegments) % totalSegments;
        return segments.get(idx);
    }

    public boolean checkLapComplete() {
        // Very simple lap: every full loop through segments
        return false; // handled externally via distanceM
    }

    public double getTrackPosition() { return trackPosition; }
    public double getRoadOffset()    { return roadOffset; }
    public double getLateralPos()    { return lateralPos; }
    public int    getTotalSegments() { return totalSegments; }
    public double getSegmentLength() { return segmentLength; }
}{
}
