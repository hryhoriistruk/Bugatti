package bugatti;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;

public class GamePanel extends JPanel implements ActionListener {

    // ---- Dimensions ----
    public static final int W = 900;
    public static final int H = 560;

    // ---- Game objects ----
    private final Car            car;
    private final Track          track;
    private final RoadRenderer   roadRenderer;
    private final CockpitRenderer cockpitRenderer;

    // ---- Input ----
    private final Set<Integer> keysDown = new HashSet<>();
    private boolean gearUpPressed, gearDownPressed;

    // ---- Timing ----
    private final Timer timer;
    private long lastNano;

    // ---- Back buffer ----
    private final BufferedImage buffer;
    private final Graphics2D    bufG;

    // ---- Engine vibration ----
    private double vibX, vibY;
    private double vibPhase = 0;

    // ---- Help overlay ----
    private boolean showHelp = true;
    private double  helpTimer = 5.0;

    public GamePanel() {
        setPreferredSize(new Dimension(W, H));
        setBackground(Color.BLACK);

        car             = new Car();
        track           = new Track();
        roadRenderer    = new RoadRenderer();
        cockpitRenderer = new CockpitRenderer();

        buffer = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        bufG   = buffer.createGraphics();
        bufG.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        bufG.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        timer = new Timer(16, this); // ~60 fps
        timer.start();
        lastNano = System.nanoTime();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        long now = System.nanoTime();
        double dt = Math.min((now - lastNano) / 1_000_000_000.0, 0.05);
        lastNano = now;

        update(dt);
        repaint();
    }

    private void update(double dt) {
        boolean throttle   = keysDown.contains(KeyEvent.VK_UP)    || keysDown.contains(KeyEvent.VK_W);
        boolean brake      = keysDown.contains(KeyEvent.VK_DOWN)   || keysDown.contains(KeyEvent.VK_S);
        boolean left       = keysDown.contains(KeyEvent.VK_LEFT)   || keysDown.contains(KeyEvent.VK_A);
        boolean right      = keysDown.contains(KeyEvent.VK_RIGHT)  || keysDown.contains(KeyEvent.VK_D);

        car.update(dt, throttle, brake, left, right, gearUpPressed, gearDownPressed);
        gearUpPressed = false;
        gearDownPressed = false;

        track.update(dt, car.getSpeedKmh(), car.getSteeringAngle());

        // Crash detection
        if (track.isOffRoad() && car.getSpeedKmh() > 60) {
            car.triggerCrash();
        }

        // Engine vibration
        vibPhase += car.getEngineVib() * 60 * dt;
        vibX = Math.sin(vibPhase * 1.7) * car.getEngineVib() * 1.8;
        vibY = Math.cos(vibPhase * 2.3) * car.getEngineVib() * 1.2;

        // Help overlay timer
        if (helpTimer > 0) helpTimer -= dt;
        if (helpTimer <= 0) showHelp = false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Render to back buffer
        bufG.setColor(Color.BLACK);
        bufG.fillRect(0, 0, W, H);

        roadRenderer.render(bufG, W, H, track, car, vibX, vibY);
        cockpitRenderer.render(bufG, W, H, car, vibX, vibY);

        if (showHelp) drawHelp(bufG);

        g.drawImage(buffer, 0, 0, null);
    }

    private void drawHelp(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 160));
        g.fillRoundRect(W/2 - 160, H/2 - 90, 320, 180, 12, 12);
        g.setColor(new Color(0, 80, 200));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(W/2 - 160, H/2 - 90, 320, 180, 12, 12);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        String title = "BUGATTI BOLIDE — CONTROLS";
        g.drawString(title, W/2 - fm.stringWidth(title)/2, H/2 - 68);

        g.setFont(new Font("Monospaced", Font.PLAIN, 11));
        String[] lines = {
                "↑ / W       — Throttle",
                "↓ / S       — Brake",
                "← / A       — Steer left",
                "→ / D       — Steer right",
                "Q           — Downshift",
                "E           — Upshift",
                "R           — Reset car",
                "H           — Toggle help"
        };
        g.setColor(new Color(180, 210, 255));
        for (int i = 0; i < lines.length; i++) {
            fm = g.getFontMetrics();
            g.drawString(lines[i], W/2 - 110, H/2 - 46 + i * 17);
        }
    }

    // ---- Input handling ----
    public void keyPressed(int code) {
        keysDown.add(code);
        if (code == KeyEvent.VK_E)   gearUpPressed   = true;
        if (code == KeyEvent.VK_Q)   gearDownPressed = true;
        if (code == KeyEvent.VK_H)   { showHelp = !showHelp; helpTimer = showHelp ? 99 : 0; }
        if (code == KeyEvent.VK_R)   resetCar();
    }

    public void keyReleased(int code) {
        keysDown.remove(code);
    }

    private void resetCar() {
        car.reset();
        keysDown.clear();
    }
}