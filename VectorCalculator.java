import java.util.Scanner;

public class VectorCalculator {

    static double[] readVector(Scanner sc, String label) {
        System.out.printf("Ingresa %s (x y z): ", label);
        double x = sc.nextDouble();
        double y = sc.nextDouble();
        double z = sc.nextDouble();
        return new double[]{x, y, z};
    }

    static double magnitude(double[] v) {
        return Math.sqrt(v[0]*v[0] + v[1]*v[1] + v[2]*v[2]);
    }

    static double[] normalize(double[] v) {
        double m = magnitude(v);
        if (m == 0) return new double[]{0, 0, 0};
        return new double[]{v[0]/m, v[1]/m, v[2]/m};
    }

    static double dot(double[] a, double[] b) {
        return a[0]*b[0] + a[1]*b[1] + a[2]*b[2];
    }

    static double[] cross(double[] a, double[] b) {
        return new double[]{
            a[1]*b[2] - a[2]*b[1],
            a[2]*b[0] - a[0]*b[2],
            a[0]*b[1] - a[1]*b[0]
        };
    }

    static double angleBetween(double[] a, double[] b) {
        double cosTheta = dot(a, b) / (magnitude(a) * magnitude(b));
        cosTheta = Math.max(-1.0, Math.min(1.0, cosTheta));
        return Math.toDegrees(Math.acos(cosTheta));
    }

    static double[] add(double[] a, double[] b) {
        return new double[]{a[0]+b[0], a[1]+b[1], a[2]+b[2]};
    }

    static double[] sub(double[] a, double[] b) {
        return new double[]{a[0]-b[0], a[1]-b[1], a[2]-b[2]};
    }

    static void printVector(String label, double[] v) {
        System.out.printf("  %-20s = (%.4f, %.4f, %.4f)%n", label, v[0], v[1], v[2]);
    }

    static void printScalar(String label, double val) {
        System.out.printf("  %-20s = %.4f%n", label, val);
    }

    // Draw 2D projection (XY plane) in ASCII
    static void drawVector2D(double[] v, String label) {
        int W = 41, H = 21;
        char[][] grid = new char[H][W];
        for (int r = 0; r < H; r++)
            for (int c = 0; c < W; c++)
                grid[r][c] = ' ';

        int cx = W / 2, cy = H / 2;

        // Draw axes
        for (int c = 0; c < W; c++) grid[cy][c] = '-';
        for (int r = 0; r < H; r++) grid[r][cx] = '|';
        grid[cy][cx] = '+';

        // Scale vector to fit grid
        double scale = Math.min((W/2 - 2.0) / (Math.abs(v[0]) + 1e-9),
                                (H/2 - 2.0) / (Math.abs(v[1]) + 1e-9));
        scale = Math.min(scale, 4.0);

        int ex = cx + (int)Math.round(v[0] * scale);
        int ey = cy - (int)Math.round(v[1] * scale); // invert Y for screen coords

        ex = Math.max(1, Math.min(W-2, ex));
        ey = Math.max(1, Math.min(H-2, ey));

        // Draw line from center to endpoint using Bresenham
        int x0 = cx, y0 = cy, x1 = ex, y1 = ey;
        int dx = Math.abs(x1-x0), dy = Math.abs(y1-y0);
        int sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        while (true) {
            if (x0 != cx || y0 != cy) grid[y0][x0] = '*';
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 > -dy) { err -= dy; x0 += sx; }
            if (e2 < dx)  { err += dx; y0 += sy; }
        }
        grid[ey][ex] = '>';   // arrowhead

        System.out.println("\n  Proyeccion XY - " + label);
        System.out.println("  " + "+".repeat(W+2));
        for (int r = 0; r < H; r++) {
            System.out.print("  |");
            for (int c = 0; c < W; c++) System.out.print(grid[r][c]);
            System.out.println("|");
        }
        System.out.println("  " + "+".repeat(W+2));
        System.out.printf("  X: %.4f  Y: %.4f  Z: %.4f%n", v[0], v[1], v[2]);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("========================================");
        System.out.println("   CALCULADORA DE PROPIEDADES VECTOR   ");
        System.out.println("========================================");

        double[] a = readVector(sc, "Vector A");
        double[] b = readVector(sc, "Vector B");

        System.out.println("\n-------------- PROPIEDADES --------------");

        System.out.println("\n  [Vector A]");
        printVector("A", a);
        printScalar("|A| magnitud", magnitude(a));
        printVector("A unitario", normalize(a));

        System.out.println("\n  [Vector B]");
        printVector("B", b);
        printScalar("|B| magnitud", magnitude(b));
        printVector("B unitario", normalize(b));

        System.out.println("\n  [Operaciones A y B]");
        printVector("A + B", add(a, b));
        printVector("A - B", sub(a, b));
        printScalar("A · B (producto punto)", dot(a, b));
        printVector("A × B (producto cruz)", cross(a, b));
        printScalar("Angulo entre A y B (°)", angleBetween(a, b));

        System.out.println("\n------------ VISUALIZACION ------------");
        drawVector2D(a, "Vector A");
        drawVector2D(b, "Vector B");

        double[] sum = add(a, b);
        drawVector2D(sum, "A + B");

        System.out.println("\n  Leyenda: * = trayectoria  > = punta del vector");
        System.out.println("  (Proyeccion en plano XY, eje Z omitido)\n");

        sc.close();
    }
}
