/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bankcurvesolver;

/**
 *
 * @author Admin
 */
public class BankedCurveSolver {

    private double speedMps;       // v (m/s)
    private double radiusMeters;   // r (m)
    private double bankAngleDeg;   // theta (degrees)
    private double frictionCoeff;  // mu_s (dimensionless)
    private double gravity;        // g (m/s^2)

    public BankedCurveSolver() {
        this(20.0, 80.0, 15.0, 0.35, 9.81);
    }

    public BankedCurveSolver(double speedMps, double radiusMeters, double bankAngleDeg,
            double frictionCoeff, double gravity) {
        setSpeedMps(speedMps);
        setRadiusMeters(radiusMeters);
        setBankAngleDeg(bankAngleDeg);
        setFrictionCoeff(frictionCoeff);
        setGravity(gravity);
    }

    public double getSpeedMps() {
        return speedMps;
    }

    public double getRadiusMeters() {
        return radiusMeters;
    }

    public double getBankAngleDeg() {
        return bankAngleDeg;
    }

    public double getFrictionCoeff() {
        return frictionCoeff;
    }

    public double getGravity() {
        return gravity;
    }

    public void setSpeedMps(double speedMps) {
        if (!isFiniteNonNegative(speedMps)) {
            System.out.println("Error: Speed must be finite and >= 0 m/s. Defaulting to 20.0 m/s.");
            this.speedMps = 20.0;
        } else {
            this.speedMps = speedMps;
        }
    }

    public void setRadiusMeters(double radiusMeters) {
        if (!isFinitePositive(radiusMeters)) {
            System.out.println("Error: Curve radius must be positive (> 0 m). Defaulting to 80.0 m.");
            this.radiusMeters = 80.0;
        } else {
            this.radiusMeters = radiusMeters;
        }
    }

    public void setBankAngleDeg(double bankAngleDeg) {
        if (Double.isNaN(bankAngleDeg) || Double.isInfinite(bankAngleDeg)
                || bankAngleDeg < 0.0 || bankAngleDeg >= 90.0) {
            System.out.println("Error: Bank angle must be in [0, 90) degrees. Defaulting to 15.0 deg.");
            this.bankAngleDeg = 15.0;
        } else {
            this.bankAngleDeg = bankAngleDeg;
        }
    }

    public void setFrictionCoeff(double frictionCoeff) {
        if (Double.isNaN(frictionCoeff) || Double.isInfinite(frictionCoeff)
                || frictionCoeff < 0.0 || frictionCoeff > 2.5) {
            System.out.println("Error: Friction coefficient must be in [0, 2.5]. Defaulting to 0.35.");
            this.frictionCoeff = 0.35;
        } else {
            this.frictionCoeff = frictionCoeff;
        }
    }

    public void setGravity(double gravity) {
        if (!isFinitePositive(gravity)) {
            System.out.println("Error: Gravity must be positive (> 0 m/s^2). Defaulting to 9.81 m/s^2.");
            this.gravity = 9.81;
        } else {
            this.gravity = gravity;
        }
    }

    // 1. angular velocity: omega = v / r (rad/s)
    public double getAngularVelocity() {
        return speedMps / radiusMeters;
    }

    // 2. centripetal acceleration: ac = v^2 / r (m/s^2)
    public double getCentripetalAcceleration() {
        return (speedMps * speedMps) / radiusMeters;
    }

    // 3. centripetal force for a given vehicle mass: Fc = m * ac (N)
    public double getCentripetalForce(double massKg) {
        if (!isFinitePositive(massKg)) {
            return 0.0;
        }
        return massKg * getCentripetalAcceleration();
    }

    // 4. ideal (frictionless) banking speed: v_ideal = sqrt(g * r * tan(theta))
    public double getIdealBankingSpeed() {
        double tanTheta = Math.tan(Math.toRadians(bankAngleDeg));
        return Math.sqrt(gravity * radiusMeters * tanTheta);
    }

    // 5. maximum safe turn velocity with banking + static friction
    public double getMaxSafeVelocity() {
        double tanTheta = Math.tan(Math.toRadians(bankAngleDeg));
        double denominator = 1.0 - (frictionCoeff * tanTheta);
        if (denominator <= 1e-6) {
            return Double.POSITIVE_INFINITY;
        }
        double numerator = tanTheta + frictionCoeff;
        double vSquared = gravity * radiusMeters * (numerator / denominator);
        return Math.max(0.0, Math.sqrt(vSquared));
    }

    // 6. safety margin relative to v_max (%)
    public double getSafetyMarginPercent() {
        double vMax = getMaxSafeVelocity();
        if (Double.isInfinite(vMax) || vMax == 0.0) {
            return 100.0;
        }
        return ((vMax - speedMps) / vMax) * 100.0;
    }

    public boolean isSpeedSafe() {
        return speedMps <= getMaxSafeVelocity();
    }

    // parametric sweep across an array of speeds (m/s)
    // columns: [v (m/s), v (km/h), omega (rad/s), ac (m/s^2), margin (%)]
    public double[][] sweepSpeeds(double[] speedsMps) {
        double originalSpeed = this.speedMps;
        double[][] results = new double[speedsMps.length][5];

        for (int i = 0; i < speedsMps.length; i++) {
            double v = Math.max(0.0, speedsMps[i]);
            this.speedMps = v;
            results[i][0] = v;
            results[i][1] = v * 3.6;
            results[i][2] = getAngularVelocity();
            results[i][3] = getCentripetalAcceleration();
            results[i][4] = getSafetyMarginPercent();
        }

        this.speedMps = originalSpeed;
        return results;
    }

    private boolean isFinitePositive(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value) && value > 0.0;
    }

    private boolean isFiniteNonNegative(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value) && value >= 0.0;
    }
}
