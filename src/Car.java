package bugatti;

public class Car {

    // ---- Bugatti Bolide real specs ----
    public static final double MAX_SPEED_KMH   = 500.0;
    public static final double MAX_POWER_HP    = 1825.0;
    public static final int    CYLINDERS       = 16;
    public static final double ENGINE_CC       = 8000.0;
    public static final int    MAX_GEAR        = 7;
    public static final double MAX_RPM         = 9000.0;
    public static final double REDLINE_RPM     = 8500.0;

    // gear -> max speed km/h at redline
    private static final double[] GEAR_MAX_SPEED = {
            0, 80, 150, 230, 310, 380, 445, 500
    };

    // ---- State ----
    private double speedKmh      = 0;
    private double rpm           = 900;
    private int    gear          = 1;
    private double steeringAngle = 0;   // -1..+1
    private double throttle      = 0;   // 0..1
    private double brake         = 0;   // 0..1
    private double lateralG      = 0;
    private double longG         = 0;
    private double distanceM     = 0;
    private double lapTimeS      = 0;
    private int    lapCount      = 0;
    private boolean crashed      = false;
    private double crashTimer    = 0;

    // Turbo spool
    private double turboBoost    = 0;   // 0..1

    // Engine sound simulation
    private double engineVibration = 0;

    public void update(double dt, boolean throttleHeld, boolean brakeHeld,
                       boolean leftHeld, boolean rightHeld, boolean gearUp, boolean gearDown) {

        if (crashed) {
            crashTimer -= dt;
            if (crashTimer <= 0) crashed = false;
            speedKmh = Math.max(0, speedKmh - 200 * dt);
            return;
        }

        // ---- Throttle / Brake inputs ----
        throttle = throttleHeld ? 1.0 : Math.max(0, throttle - dt * 4);
        brake    = brakeHeld    ? 1.0 : Math.max(0, brake - dt * 6);

        // ---- Turbo spool (quads turbos on Bolide) ----
        double turboTarget = throttle * 1.0;
        turboBoost += (turboTarget - turboBoost) * dt * (throttle > 0.1 ? 2.5 : 1.2);
        turboBoost = clamp(turboBoost, 0, 1);

        // ---- Acceleration physics ----
        double gearMax   = GEAR_MAX_SPEED[gear];
        double powerCurve = computePowerCurve();
        double force     = throttle * powerCurve * (1 + turboBoost * 0.45) * 120.0;
        double drag      = speedKmh * speedKmh * 0.0009 + speedKmh * 0.12;
        double brakeForce = brake * 380.0;

        double accel = (force - drag - brakeForce) / 18.0;
        speedKmh += accel * dt;
        speedKmh = clamp(speedKmh, 0, MAX_SPEED_KMH);

        // Limit by current gear
        if (speedKmh > gearMax + 5) speedKmh -= (speedKmh - gearMax) * dt * 1.5;

        // ---- RPM ----
        double rpmTarget;
        if (speedKmh < 5) {
            rpmTarget = 900 + throttle * 3000;
        } else {
            rpmTarget = (speedKmh / gearMax) * REDLINE_RPM;
            rpmTarget = clamp(rpmTarget, 900, MAX_RPM);
        }
        rpm += (rpmTarget - rpm) * dt * 8;

        // ---- Engine vibration ----
        engineVibration = (rpm / MAX_RPM) * 0.6 + throttle * 0.4;

        // ---- Gear auto-suggest (player presses manually) ----
        if (gearUp   && gear < MAX_GEAR) { gear++; rpm *= 0.72; }
        if (gearDown && gear > 1)        { gear--; rpm = Math.min(rpm * 1.3, REDLINE_RPM); }

        // ---- Steering ----
        double steerInput = (rightHeld ? 1 : 0) - (leftHeld ? 1 : 0);
        double maxSteerRate = 2.5 - speedKmh / 300.0;
        steeringAngle += (steerInput - steeringAngle) * dt * maxSteerRate * 3;
        steeringAngle = clamp(steeringAngle, -1, 1);

        // Self-centering
        if (steerInput == 0) steeringAngle *= Math.pow(0.85, dt * 60);

        // ---- G-forces ----
        lateralG = steeringAngle * (speedKmh / 100.0) * 1.8;
        longG    = (accel / 30.0);

        // ---- Crash detection (off road) ----
        // handled by Track externally via checkCrash()

        // ---- Distance / Lap ----
        distanceM += speedKmh / 3.6 * dt;
        lapTimeS  += dt;
    }

    /** Torque curve — W16 peak between 5000-7500 RPM */
    private double computePowerCurve() {
        double r = rpm / MAX_RPM;
        if (r < 0.1)  return 0.4;
        if (r < 0.55) return 0.4 + (r - 0.1) / 0.45 * 0.55;
        if (r < 0.85) return 0.95 + (r - 0.55) / 0.3 * 0.05;
        // After redline drop
        return 1.0 - (r - 0.85) / 0.15 * 0.5;
    }

    public void reset() {
        speedKmh = 0; rpm = 900; gear = 1; steeringAngle = 0;
        throttle = 0; brake = 0; lateralG = 0; longG = 0;
        distanceM = 0; lapTimeS = 0; lapCount = 0;
        crashed = false; crashTimer = 0; turboBoost = 0; engineVibration = 0;
    }

    public void triggerCrash() {
        if (!crashed) {
            crashed   = true;
            crashTimer = 2.5;
            speedKmh  = speedKmh * 0.2;
        }
    }

    public void completeLap() {
        lapCount++;
        lapTimeS = 0;
    }

    // ---- Getters ----
    public double getSpeedKmh()      { return speedKmh; }
    public double getRpm()           { return rpm; }
    public int    getGear()          { return gear; }
    public double getSteeringAngle() { return steeringAngle; }
    public double getThrottle()      { return throttle; }
    public double getBrake()         { return brake; }
    public double getTurboBoost()    { return turboBoost; }
    public double getLateralG()      { return lateralG; }
    public double getLongG()         { return longG; }
    public double getDistanceM()     { return distanceM; }
    public double getLapTimeS()      { return lapTimeS; }
    public int    getLapCount()      { return lapCount; }
    public boolean isCrashed()       { return crashed; }
    public double getCrashTimer()    { return crashTimer; }
    public double getEngineVib()     { return engineVibration; }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}