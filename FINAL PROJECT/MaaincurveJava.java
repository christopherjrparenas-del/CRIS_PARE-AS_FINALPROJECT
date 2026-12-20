/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package maincurve.java;

import java.util.Scanner;

/**
 *
 * @author Admin
 */
public class MaincurveJava {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BankedCurveSolver solver = new BankedCurveSolver();

        boolean running = true;
        while (running) {
            System.out.println("Uniform Circular Motion & Banked Curve Analyzer");
            System.out.println("1. Configure curve & vehicle parameters");
            System.out.println("2. Display motion summary & speed limits");
            System.out.println("3. Run speed parametric sweep table");
            System.out.println("4. Exit");
            System.out.print("Select option: ");

            int choice = readInt(scanner);
            switch (choice) {
                case 1 -> {
                    System.out.print("Speed v (m/s): ");
                    double v = readDouble(scanner);
                    System.out.print("Radius r (m): ");
                    double r = readDouble(scanner);
                    System.out.print("Bank angle theta (deg): ");
                    double theta = readDouble(scanner);
                    System.out.print("Static friction coeff mu_s: ");
                    double mu = readDouble(scanner);
                    System.out.print("Gravity g (m/s^2, e.g., 9.81): ");
                    double g = readDouble(scanner);
                    solver = new BankedCurveSolver(v, r, theta, mu, g);
                }
                case 2 -> {
                    System.out.print("Vehicle mass for Fc (kg): ");
                    double mass = readDouble(scanner);
                    double vMax = solver.getMaxSafeVelocity();
                    System.out.printf("Angular velocity (omega):      %.4f rad/s%n", solver.getAngularVelocity());
                    System.out.printf("Centripetal accel (ac):        %.4f m/s^2%n", solver.getCentripetalAcceleration());
                    System.out.printf("Centripetal force (Fc):        %.2f N%n", solver.getCentripetalForce(mass));
                    System.out.printf("Ideal banking speed:           %.2f m/s (%.2f km/h)%n",
                            solver.getIdealBankingSpeed(), solver.getIdealBankingSpeed() * 3.6);
                    if (Double.isInfinite(vMax)) {
                        System.out.println("Max safe velocity (v_max):     Undefined / Very High (denominator near 0)");
                    } else {
                        System.out.printf("Max safe velocity (v_max):     %.2f m/s (%.2f km/h)%n", vMax, vMax * 3.6);
                    }
                    System.out.printf("Safety margin:                 %.2f%% | Safe: %s%n",
                            solver.getSafetyMarginPercent(), solver.isSpeedSafe() ? "YES" : "NO");
                }
                case 3 -> {
                    double[] speeds = {5, 10, 15, 20, 25, 30, 35, 40};
                    double[][] table = solver.sweepSpeeds(speeds);
                    System.out.printf("%-10s %-12s %-14s %-15s %-12s %-8s%n",
                            "v (m/s)", "v (km/h)", "omega (rad/s)", "ac (m/s^2)", "Margin (%)", "Status");
                    System.out.println("---------------------------------------------------------------------------");
                    double vMax = solver.getMaxSafeVelocity();
                    for (double[] row : table) {
                        String status = row[0] <= vMax ? "SAFE" : "SKID";
                        System.out.printf("%-10.2f %-12.2f %-14.4f %-15.4f %-12.2f %-8s%n",
                                row[0], row[1], row[2], row[3], row[4], status);
                    }
                }
                case 4 ->
                    running = false;
                default ->
                    System.out.println("Invalid selection.");
            }
        }
        scanner.close();
    }

    private static int readInt(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Enter a valid integer: ");
            scanner.next();
        }
        return scanner.nextInt();
    }

    private static double readDouble(Scanner scanner) {
        while (!scanner.hasNextDouble()) {
            System.out.print("Enter a valid number: ");
            scanner.next();
        }
        return scanner.nextDouble();
    }
}
