package bugatti;

import java.awt.*;
import java.awt.geom.*;

public class RoadRenderer {

    private static final int    DRAW_DISTANCE    = 150;   // segments ahead
    private static final double CAMERA_HEIGHT    = 1.5;   // meters
    private static final double CAMERA_DEPTH     = 0.84;
    private static final Color  SKY_TOP          = new Color(2, 4, 18);
    private static final Color  SKY_BOT          = new Color(8, 14, 40);
    private static final Color  ROAD_A           = new Color(28, 28, 32);
    private static final Color  ROAD_B           = new Color(36, 36, 40);
    private static final Color  GRASS_A          = new Color(10, 32, 10);
    private static final Color  GRASS_B          = new Color(12, 40, 12);
    private static final Color  RUMBLE_RED       = new Color(180, 20, 20);
    private static final Color  RUMBLE_WHITE     = new Color(230, 230, 230);
    private static final Color  LINE_COLOR       = new Color(255, 230, 0, 200);
    private static final Color  WHITE_LINE       = new Color(240, 240, 240, 180);
    private static final Color  BARRIER_SILVER   = new Color(160, 160, 170);
    private static final Color  BARRIER_RED      = new Color(200, 30, 30);

    // Horizon divider Y
    private int horizonY;

    public void render(Graphics2D g, int W, int H, Track track, Car car, double vibX, double vibY) {
        horizonY = H / 2;

        // ---- Sky ----
        GradientPaint skyGrad = new GradientPaint(0, 0, SKY_TOP, 0, horizonY, SKY_BOT);
        g.setPaint(skyGrad);
        g.fillRect(0, 0, W, horizonY);

        drawStars(g, W, horizonY, car.getDistanceM());
        drawMoon(g, W);

        // ---- Perspective road segments ----
        double x      = 0;       // accumulated x curve offset (screen pixels)
        double dx     = 0;       // per-segment x offset
        double prevX1 = W * 0.5, prevX2 = W * 0.5;
        int    prevY  = horizonY;

        double cameraZ = track.getSegmentLength(); // depth into segment

        for (int n = DRAW_DISTANCE; n > 0; n--) {
            Track.Segment seg = track.getSegmentAt(n);

            // Perspective projection
            double depth       = (double) n / DRAW_DISTANCE;
            double scale       = CAMERA_DEPTH / depth;
            int    screenY     = (int)(horizonY + scale * CAMERA_HEIGHT * H / 2);
            double roadWidth   = scale * W * 0.38;
            double roadCenterX = W / 2.0 + x - track.getLateralPos() * roadWidth * 0.85;

            if (screenY <= prevY) continue;
            if (screenY > H) screenY = H;

            double x1 = roadCenterX - roadWidth;
            double x2 = roadCenterX + roadWidth;

            // Grass strips (full width)
            g.setColor(seg.colorVariant == 0 ? GRASS_A : GRASS_B);
            g.fillRect(0, prevY, W, screenY - prevY);

            // Rumble strips (outer)
            double rumbleW = roadWidth * 0.06;
            g.setColor(seg.colorVariant == 0 ? RUMBLE_RED : RUMBLE_WHITE);
            fillTrap(g, x1 - rumbleW, prevX1 - rumbleW * (1 + depth),
                    x1,           prevX1,
                    prevY, screenY);
            fillTrap(g, x2,           prevX2,
                    x2 + rumbleW, prevX2 + rumbleW * (1 + depth),
                    prevY, screenY);

            // Road surface
            g.setColor(seg.colorVariant == 0 ? ROAD_A : ROAD_B);
            fillTrap(g, x1, prevX1, x2, prevX2, prevY, screenY);

            // Center dashed line
            if (seg.colorVariant == 0) {
                g.setColor(LINE_COLOR);
                double lw = Math.max(1, scale * 4);
                double cx = roadCenterX;
                double pcx = (prevX1 + prevX2) / 2.0;
                fillTrap(g, cx - lw, pcx - lw, cx + lw, pcx + lw, prevY, screenY);
            }

            // Edge white lines
            g.setColor(WHITE_LINE);
            double ew = Math.max(1, scale * 3);
            fillTrap(g, x1, prevX1, x1 + ew, prevX1 + ew, prevY, screenY);
            fillTrap(g, x2 - ew, prevX2 - ew, x2, prevX2, prevY, screenY);

            // Armco barrier
            if (seg.hasBarrier && n > 2) {
                double bh = scale * 18;
                g.setColor(BARRIER_SILVER);
                g.fillRect((int)(x1 - 14), (int)(screenY - bh), 6, (int)bh);
                g.fillRect((int)(x2 + 8),  (int)(screenY - bh), 6, (int)bh);
                g.setColor(BARRIER_RED);
                g.fillRect((int)(x1 - 14), (int)(screenY - bh * 0.4), 6, (int)(bh * 0.15));
                g.fillRect((int)(x2 + 8),  (int)(screenY - bh * 0.4), 6, (int)(bh * 0.15));
            }

            // Accumulate curve
            dx += seg.curvature * scale * 1.4;
            x  += dx;

            prevX1 = x1; prevX2 = x2;
            prevY  = screenY;
        }
    }

    private void fillTrap(Graphics2D g, double lx1, double lx2, double rx1, double rx2, int y1, int y2) {
        int[] xs = { (int)lx1, (int)rx1, (int)rx2, (int)lx2 };
        int[] ys = { y2,       y2,       y1,        y1       };
        g.fillPolygon(xs, ys, 4);
    }

    private void drawStars(Graphics2D g, int W, int H, double dist) {
        g.setColor(new Color(255, 255, 255, 160));
        long seed = 42;
        for (int i = 0; i < 80; i++) {
            seed = seed * 1664525L + 1013904223L;
            int sx = (int)(Math.abs(seed % W));
            seed = seed * 1664525L + 1013904223L;
            int sy = (int)(Math.abs(seed % (H - 10)) + 2);
            int size = (i % 5 == 0) ? 2 : 1;
            g.fillOval(sx, sy, size, size);
        }
    }

    private void drawMoon(Graphics2D g, int W) {
        g.setColor(new Color(240, 235, 200, 200));
        g.fillOval(W - 110, 22, 38, 38);
        g.setColor(new Color(8, 14, 40));
        g.fillOval(W - 103, 18, 34, 34);
    }
}