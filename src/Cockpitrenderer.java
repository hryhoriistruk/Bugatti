package bugatti;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

public class CockpitRenderer {

    // Bolide color palette
    private static final Color CARBON_DARK   = new Color(14, 14, 18);
    private static final Color CARBON_MID    = new Color(22, 22, 28);
    private static final Color CARBON_LIGHT  = new Color(38, 38, 48);
    private static final Color BUGATTI_BLUE  = new Color(0, 50, 160);
    private static final Color BUGATTI_BLUE2 = new Color(0, 80, 220);
    private static final Color CHROME        = new Color(170, 175, 185);
    private static final Color CHROME_LIGHT  = new Color(210, 215, 225);
    private static final Color RED_LED       = new Color(255, 30, 30);
    private static final Color GREEN_LED     = new Color(30, 255, 80);
    private static final Color AMBER_LED     = new Color(255, 160, 0);
    private static final Color DASH_GLOW     = new Color(0, 120, 255, 80);
    private static final Color ALCANTARA     = new Color(30, 25, 35);
    private static final Color SEAT_HARNESS  = new Color(180, 20, 20);

    // Cached carbon texture
    private BufferedImage carbonTexture;

    public CockpitRenderer() {
        buildCarbonTexture();
    }

    private void buildCarbonTexture() {
        carbonTexture = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = carbonTexture.createGraphics();
        g.setColor(CARBON_MID);
        g.fillRect(0, 0, 8, 8);
        g.setColor(CARBON_LIGHT);
        g.fillRect(0, 0, 4, 4);
        g.fillRect(4, 4, 4, 4);
        g.setColor(CARBON_DARK);
        g.fillRect(0, 4, 1, 4);
        g.fillRect(4, 0, 1, 4);
        g.dispose();
    }

    public void render(Graphics2D g, int W, int H, Car car, double vibX, double vibY) {
        // Cockpit shifts with G-force
        int cx = W / 2 + (int)(car.getLateralG() * 12) + (int)(vibX * 2);
        int cy = H + (int)(car.getLongG() * 6)          + (int)(vibY * 2);

        drawSkyWindow(g, W, H);
        drawCockpitStructure(g, W, H, cx, cy);
        drawSteeringWheel(g, W, H, car);
        drawDigitalDash(g, W, H, car);
        drawRearviewMirrors(g, W, H, car);
        drawSeatHarness(g, W, H);
        drawPedals(g, W, H, car);
        drawShiftLights(g, W, H, car);
        drawGearPaddle(g, W, H, car);

        if (car.isCrashed()) drawCrashEffect(g, W, H, car);
        drawHelmVisor(g, W, H);
    }

    /** Transparent window area - just a slight glare */
    private void drawSkyWindow(Graphics2D g, int W, int H) {
        // Windscreen glare
        g.setColor(new Color(150, 180, 255, 8));
        g.fillRect(0, 0, W, H / 2);
    }

    /** Main cockpit tub structure */
    private void drawCockpitStructure(Graphics2D g, int W, int H, int cx, int cy) {
        // ---- Dashboard panel (wide, low) ----
        int dashY = H * 57 / 100;
        int dashH = H - dashY;

        // Carbon dash
        paintCarbon(g, 0, dashY, W, dashH, CARBON_DARK);

        // Dash face gradient
        GradientPaint dashGrad = new GradientPaint(0, dashY, CARBON_LIGHT, 0, dashY + 60, CARBON_DARK);
        g.setPaint(dashGrad);
        g.fillRect(0, dashY, W, 60);

        // Blue accent line along top of dash
        g.setColor(BUGATTI_BLUE2);
        g.fillRect(0, dashY, W, 3);
        g.setColor(new Color(100, 160, 255, 60));
        g.fillRect(0, dashY + 3, W, 2);

        // ---- A-pillars ----
        drawAPillar(g, W, H, true);
        drawAPillar(g, W, H, false);

        // ---- Side pods (Bolide has exposed side air intakes) ----
        drawSidePod(g, W, H, true);
        drawSidePod(g, W, H, false);

        // ---- Center console ----
        int consW = W / 4;
        int consX = W / 2 - consW / 2;
        int consY = dashY + 10;
        paintCarbon(g, consX, consY, consW, H - consY, CARBON_MID);
        // Blue stripe
        g.setColor(BUGATTI_BLUE);
        g.fillRect(consX, consY, 4, H - consY);
        g.fillRect(consX + consW - 4, consY, 4, H - consY);

        // EB logo on center console
        drawEBLogo(g, W / 2, consY + 30);

        // ---- Headrest padding ----
        int hrW = W / 7;
        g.setColor(ALCANTARA);
        g.fillRoundRect(W / 2 - hrW / 2, 0, hrW, H / 3, 18, 18);
        // Harness pass-through slot
        g.setColor(CARBON_DARK);
        g.fillRoundRect(W / 2 - 4, H / 4, 8, H / 6, 4, 4);
    }

    private void drawAPillar(Graphics2D g, int W, int H, boolean left) {
        int dashY = H * 57 / 100;
        int[] xs, ys;
        if (left) {
            xs = new int[]{ 0,   W / 7, W / 10, 0 };
            ys = new int[]{ 0,   dashY, H,       H };
        } else {
            xs = new int[]{ W,   W - W/7, W - W/10, W };
            ys = new int[]{ 0,   dashY,   H,         H };
        }
        paintCarbon(g, xs, ys, CARBON_MID);

        // Carbon weave highlight
        g.setColor(new Color(60, 60, 80, 80));
        if (left) {
            g.drawLine(W / 12, 20, W / 8, dashY - 10);
            g.drawLine(W / 16, 40, W / 9, dashY - 5);
        } else {
            g.drawLine(W - W/12, 20, W - W/8, dashY - 10);
            g.drawLine(W - W/16, 40, W - W/9, dashY - 5);
        }

        // Chrome trim
        g.setColor(CHROME);
        g.setStroke(new BasicStroke(2f));
        if (left) g.drawLine(W / 7, dashY, W / 10, H);
        else      g.drawLine(W - W/7, dashY, W - W/10, H);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawSidePod(Graphics2D g, int W, int H, boolean left) {
        int dashY = H * 57 / 100;
        int pw = W / 5;
        int x = left ? 0 : W - pw;
        // Pod body
        g.setColor(CARBON_DARK);
        g.fillRoundRect(x, dashY + 40, pw, H - dashY - 40, 8, 8);
        // Intake slats
        g.setColor(new Color(8, 8, 12));
        for (int s = 0; s < 5; s++) {
            int sy = dashY + 60 + s * 18;
            int sx = left ? 10 : x + 8;
            g.fillRoundRect(sx, sy, pw - 18, 8, 3, 3);
        }
        // Chrome edge
        g.setColor(CHROME);
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x + (left?0:0), dashY + 40, pw - 1, H - dashY - 41, 8, 8);
        g.setStroke(new BasicStroke(1f));
    }

    private void paintCarbon(Graphics2D g, int x, int y, int w, int h, Color base) {
        g.setColor(base);
        g.fillRect(x, y, w, h);
        // Subtle weave
        g.setColor(new Color(255, 255, 255, 8));
        for (int i = x; i < x + w; i += 8)
            g.drawLine(i, y, i, y + h);
        for (int j = y; j < y + h; j += 8)
            g.drawLine(x, j, x + w, j);
    }

    private void paintCarbon(Graphics2D g, int[] xs, int[] ys, Color base) {
        g.setColor(base);
        g.fillPolygon(xs, ys, xs.length);
    }

    /** Bugatti EB logo */
    private void drawEBLogo(Graphics2D g, int cx, int cy) {
        g.setColor(CHROME_LIGHT);
        g.setFont(new Font("Serif", Font.BOLD | Font.ITALIC, 14));
        FontMetrics fm = g.getFontMetrics();
        String txt = "EB";
        g.drawString(txt, cx - fm.stringWidth(txt) / 2, cy);
        g.setFont(new Font("SansSerif", Font.PLAIN, 7));
        String b = "BUGATTI";
        fm = g.getFontMetrics();
        g.drawString(b, cx - fm.stringWidth(b) / 2, cy + 11);
        // Oval border
        g.setStroke(new BasicStroke(1f));
        g.drawOval(cx - 22, cy - 16, 44, 28);
        g.setStroke(new BasicStroke(1f));
    }

    /** Flat-bottom F1-style steering wheel */
    public void drawSteeringWheel(Graphics2D g, int W, int H, Car car) {
        int swX = W / 2;
        int swY = H * 72 / 100;
        int outer = W / 9;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(swX, swY);
        // Rotate with steering
        g2.rotate(car.getSteeringAngle() * Math.PI / 6);

        // Wheel rim (flat bottom Bolide style)
        g2.setColor(ALCANTARA);
        g2.setStroke(new BasicStroke(outer * 0.22f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Top arc
        Arc2D topArc = new Arc2D.Double(-outer, -outer, outer*2, outer*2, 20, 140, Arc2D.OPEN);
        g2.draw(topArc);
        // Left arc
        Arc2D leftArc = new Arc2D.Double(-outer, -outer, outer*2, outer*2, 160, 55, Arc2D.OPEN);
        g2.draw(leftArc);
        // Right arc
        Arc2D rightArc = new Arc2D.Double(-outer, -outer, outer*2, outer*2, -35, 55, Arc2D.OPEN);
        g2.draw(rightArc);
        // Flat bottom
        g2.setStroke(new BasicStroke(outer * 0.22f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(-(int)(outer * 0.78), (int)(outer * 0.62), (int)(outer * 0.78), (int)(outer * 0.62));

        // Spokes
        g2.setColor(CARBON_MID);
        g2.setStroke(new BasicStroke(outer * 0.14f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        g2.drawLine(0, -(int)(outer * 0.85), 0, -(int)(outer * 0.15));
        g2.drawLine(-(int)(outer * 0.7), (int)(outer * 0.4), -(int)(outer * 0.1), 0);
        g2.drawLine( (int)(outer * 0.7), (int)(outer * 0.4),  (int)(outer * 0.1), 0);
        // Flat spoke bottom
        g2.drawLine(-(int)(outer*0.5), (int)(outer*0.62), -(int)(outer*0.08), (int)(outer*0.08));
        g2.drawLine( (int)(outer*0.5), (int)(outer*0.62),  (int)(outer*0.08), (int)(outer*0.08));

        // Center hub
        g2.setColor(BUGATTI_BLUE);
        g2.fillOval(-outer/4, -outer/4, outer/2, outer/2);
        g2.setColor(CHROME);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawOval(-outer/4, -outer/4, outer/2, outer/2);

        // EB center
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Serif", Font.BOLD | Font.ITALIC, outer / 5));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("EB", -fm.stringWidth("EB") / 2, fm.getAscent() / 2 - 1);

        // Blue accent stripe on rim (top)
        g2.setColor(BUGATTI_BLUE2);
        g2.setStroke(new BasicStroke(outer * 0.06f));
        Arc2D accent = new Arc2D.Double(-outer + 2, -outer + 2, (outer - 2)*2, (outer-2)*2, 60, 60, Arc2D.OPEN);
        g2.draw(accent);

        // DRS / OT buttons on spokes
        int bw = outer / 6;
        g2.setColor(RED_LED);
        g2.fillRoundRect(-(int)(outer*0.65), (int)(outer*0.28), bw, bw/2, 2, 2);
        g2.setColor(BUGATTI_BLUE2);
        g2.fillRoundRect( (int)(outer*0.45), (int)(outer*0.28), bw, bw/2, 2, 2);

        g2.dispose();
    }

    /** Full digital instrument cluster */
    public void drawDigitalDash(Graphics2D g, int W, int H, Car car) {
        int dashY = H * 57 / 100;

        // ---- Tachometer (center, large arc) ----
        int tacX  = W / 2;
        int tacY  = dashY + 5;
        int tacR  = W / 6;

        // Background glow
        g.setColor(DASH_GLOW);
        g.fillOval(tacX - tacR - 10, tacY - 10, (tacR + 10) * 2, (tacR + 10) * 2);

        // Rev arc background
        g.setColor(CARBON_DARK);
        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        g.drawArc(tacX - tacR, tacY, tacR * 2, tacR * 2, 210, -240);

        // Rev fill
        float revFraction = (float)(car.getRpm() / Car.MAX_RPM);
        Color revColor = revFraction > 0.94 ? RED_LED : revFraction > 0.78 ? AMBER_LED : BUGATTI_BLUE2;
        g.setColor(revColor);
        g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawArc(tacX - tacR, tacY, tacR * 2, tacR * 2, 210, (int)(-240 * revFraction));
        g.setStroke(new BasicStroke(1f));

        // RPM text
        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 13));
        String rpmStr = String.format("%05d", (int)car.getRpm());
        FontMetrics fm = g.getFontMetrics();
        g.drawString(rpmStr, tacX - fm.stringWidth(rpmStr)/2, tacY + tacR + 4);

        // "RPM" label
        g.setColor(new Color(150, 180, 255));
        g.setFont(new Font("SansSerif", Font.PLAIN, 8));
        g.drawString("RPM", tacX - 10, tacY + tacR + 15);

        // ---- Speed (left panel) ----
        int leftX = W / 5;
        int leftY = dashY + 12;
        drawInfoBox(g, leftX, leftY, 90, 40, "SPEED",
                String.format("%3.0f", car.getSpeedKmh()), "km/h", BUGATTI_BLUE2);

        // ---- Turbo pressure (right panel) ----
        int rightX = W * 4 / 5 - 45;
        drawInfoBox(g, rightX, leftY, 90, 40, "TURBO",
                String.format("%4.2f", car.getTurboBoost() * 2.8 + 0.8), "bar", GREEN_LED);

        // ---- Gear (center big, above steering wheel) ----
        int gearY = dashY + 42;
        g.setFont(new Font("Monospaced", Font.BOLD, 28));
        g.setColor(car.getGear() == Car.MAX_GEAR ? AMBER_LED : Color.WHITE);
        String gearStr = String.valueOf(car.getGear());
        fm = g.getFontMetrics();
        g.drawString(gearStr, W/2 - fm.stringWidth(gearStr)/2, gearY);
        g.setFont(new Font("SansSerif", Font.PLAIN, 7));
        g.setColor(new Color(150,180,255));
        g.drawString("GEAR", W/2 - 9, gearY + 10);

        // ---- Lap time (upper left corner) ----
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(200, 220, 255));
        int sec = (int) car.getLapTimeS();
        String time = String.format("%d:%02d.%02d", sec/60, sec%60, (int)((car.getLapTimeS() - sec)*100));
        g.drawString(time, 12, 20);
        g.setFont(new Font("SansSerif", Font.PLAIN, 8));
        g.setColor(new Color(100, 140, 220));
        g.drawString("LAP TIME", 12, 31);

        // ---- Distance (upper right) ----
        g.setFont(new Font("Monospaced", Font.BOLD, 11));
        g.setColor(new Color(200, 220, 255));
        String dist = String.format("%.0f m", car.getDistanceM());
        fm = g.getFontMetrics();
        g.drawString(dist, W - fm.stringWidth(dist) - 12, 20);
        g.setFont(new Font("SansSerif", Font.PLAIN, 8));
        g.setColor(new Color(100, 140, 220));
        g.drawString("DIST", W - 30, 31);
    }

    private void drawInfoBox(Graphics2D g, int x, int y, int w, int h,
                             String label, String value, String unit, Color accent) {
        g.setColor(CARBON_MID);
        g.fillRoundRect(x, y, w, h, 4, 4);
        g.setColor(accent);
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(x, y, w, h, 4, 4);
        g.setColor(new Color(100, 140, 200));
        g.setFont(new Font("SansSerif", Font.PLAIN, 7));
        g.drawString(label, x + 4, y + 10);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        g.drawString(value, x + 4, y + 28);
        g.setColor(accent);
        g.setFont(new Font("SansSerif", Font.PLAIN, 7));
        g.drawString(unit, x + 4, y + h - 3);
    }

    /** Rearview mirrors */
    public void drawRearviewMirrors(Graphics2D g, int W, int H, Car car) {
        int mirW = W / 9;
        int mirH = mirW / 3;
        int mirY = H * 42 / 100;

        int[] xs = { W/2 - W/4 - mirW/2, W/2 + W/4 - mirW/2 };

        for (int mx : xs) {
            // Mirror housing
            g.setColor(CARBON_DARK);
            g.fillRoundRect(mx - 4, mirY - 4, mirW + 8, mirH + 8, 4, 4);
            // Mirror glass (dark with slight reflection)
            g.setColor(new Color(20, 25, 35));
            g.fillRoundRect(mx, mirY, mirW, mirH, 3, 3);
            // Reflection hint
            g.setColor(new Color(80, 100, 140, 80));
            g.fillRect(mx + 2, mirY + 2, mirW - 4, mirH / 3);
            // Chrome border
            g.setColor(CHROME);
            g.setStroke(new BasicStroke(1f));
            g.drawRoundRect(mx, mirY, mirW, mirH, 3, 3);
        }
    }

    /** Safety harness straps */
    public void drawSeatHarness(Graphics2D g, int W, int H) {
        int dashY = H * 57 / 100;
        g.setColor(SEAT_HARNESS);
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        // Left diagonal strap
        g.drawLine(W/2 - 8, H/5, W/6, dashY + 20);
        // Right diagonal strap
        g.drawLine(W/2 + 8, H/5, W*5/6, dashY + 20);
        // Crotch strap hint
        g.drawLine(W/2 - 8, H/5, W/2 - 16, H);
        g.drawLine(W/2 + 8, H/5, W/2 + 16, H);

        // Harness clasp
        g.setColor(CHROME_LIGHT);
        g.setStroke(new BasicStroke(1f));
        g.fillRoundRect(W/2 - 12, H/5 - 6, 24, 12, 3, 3);
        g.setColor(CARBON_DARK);
        g.drawRoundRect(W/2 - 12, H/5 - 6, 24, 12, 3, 3);
    }

    /** Pedal hints at bottom */
    public void drawPedals(Graphics2D g, int W, int H, Car car) {
        int py = H - 20;
        int bpW = W / 10;

        // Brake pedal
        Color brakeC = car.getBrake() > 0.1 ? RED_LED : new Color(80, 80, 100);
        g.setColor(brakeC);
        g.fillRoundRect(W/2 - bpW - 20, py - (int)(8 + car.getBrake()*12), bpW, 12, 2, 2);

        // Throttle pedal
        Color throttleC = car.getThrottle() > 0.1 ? GREEN_LED : new Color(80, 80, 100);
        g.setColor(throttleC);
        g.fillRoundRect(W/2 + 20, py - (int)(8 + car.getThrottle()*12), bpW, 12, 2, 2);

        // Labels
        g.setFont(new Font("SansSerif", Font.PLAIN, 7));
        g.setColor(new Color(150, 150, 180));
        g.drawString("BRAKE", W/2 - bpW - 18, py + 8);
        g.drawString("GAS",   W/2 + 24, py + 8);
    }

    /** RPM shift lights at top of windscreen */
    public void drawShiftLights(Graphics2D g, int W, int H, Car car) {
        int nLights = 12;
        int lW = 10, lH = 8, gap = 4;
        int totalW = nLights * (lW + gap) - gap;
        int startX = W/2 - totalW/2;
        int lY = 8;

        double fraction = car.getRpm() / Car.MAX_RPM;
        int lit = (int)(fraction * nLights);

        for (int i = 0; i < nLights; i++) {
            Color c;
            if (i >= nLights - 3)      c = RED_LED;
            else if (i >= nLights - 6) c = AMBER_LED;
            else                        c = GREEN_LED;

            g.setColor(i < lit ? c : new Color(c.getRed()/6, c.getGreen()/6, c.getBlue()/6));
            g.fillRoundRect(startX + i*(lW+gap), lY, lW, lH, 3, 3);

            // Glow if lit
            if (i < lit) {
                g.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 40));
                g.fillOval(startX + i*(lW+gap) - 2, lY - 2, lW + 4, lH + 4);
            }
        }
    }

    /** Gear paddle shifters behind wheel */
    public void drawGearPaddle(Graphics2D g, int W, int H, Car car) {
        int swX = W / 2;
        int swY = H * 72 / 100;
        int outer = W / 9;

        // Left paddle (downshift)
        int[] lxs = { swX - outer - 10, swX - outer - 28, swX - outer - 28, swX - outer - 10 };
        int[] lys = { swY - 12,         swY - 18,           swY + 18,           swY + 12 };
        g.setColor(CARBON_MID);
        g.fillPolygon(lxs, lys, 4);
        g.setColor(CHROME);
        g.setStroke(new BasicStroke(1f));
        g.drawPolygon(lxs, lys, 4);
        g.setColor(new Color(150, 180, 255, 120));
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.drawString("−", swX - outer - 24, swY + 4);

        // Right paddle (upshift)
        int[] rxs = { swX + outer + 10, swX + outer + 28, swX + outer + 28, swX + outer + 10 };
        int[] rys = { swY - 12,          swY - 18,            swY + 18,           swY + 12 };
        g.setColor(CARBON_MID);
        g.fillPolygon(rxs, rys, 4);
        g.setColor(CHROME);
        g.drawPolygon(rxs, rys, 4);
        g.setColor(new Color(150, 255, 150, 120));
        g.drawString("+", swX + outer + 16, swY + 4);
        g.setStroke(new BasicStroke(1f));
    }

    private void drawCrashEffect(Graphics2D g, int W, int H, Car car) {
        float alpha = Math.min(0.7f, (float)(car.getCrashTimer() / 2.5f) * 0.7f);
        g.setColor(new Color(1f, 0f, 0f, alpha));
        g.fillRect(0, 0, W, H);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        FontMetrics fm = g.getFontMetrics();
        String msg = "BARRIER IMPACT!";
        g.drawString(msg, W/2 - fm.stringWidth(msg)/2, H/2);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        msg = "Press R to restart";
        fm = g.getFontMetrics();
        g.drawString(msg, W/2 - fm.stringWidth(msg)/2, H/2 + 24);
    }

    /** Helmet visor edges at very bottom corners */
    private void drawHelmVisor(Graphics2D g, int W, int H) {
        // Just a slight darkening at the very edges — visor frame
        g.setColor(new Color(0, 0, 0, 60));
        g.fillRect(0, H-30, 60, 30);
        g.fillRect(W-60, H-30, 60, 30);
    }
}