import java.util.Locale;

public class Main {
    private static final double EPS = 1e-9;
    private static int checks = 0;

    private static void close(double expected, double actual) {
        if (!Double.isFinite(actual) || Math.abs(expected - actual) > EPS)
            throw new AssertionError("Expected " + expected + ", got " + actual);
        checks++;
    }

    private static void test2D(CartesianPoint2D p) {
        PolarPoint polar = PolarPoint.fromCartesian(p);
        CartesianPoint2D back = CartesianPoint2D.fromPolar(polar);
        close(p.x(), back.x()); close(p.y(), back.y());
        System.out.printf("(%5.1f,%5.1f) -> (r=%7.4f, a=%7.4f) -> (%7.4f,%7.4f) OK%n",
                p.x(), p.y(), polar.radius(), polar.angle(), back.x(), back.y());
    }

    private static void test3D(CartesianPoint3D p) {
        SphericalPoint s = SphericalPoint.fromCartesian(p);
        CartesianPoint3D back = CartesianPoint3D.fromSpherical(s);
        close(p.x(), back.x()); close(p.y(), back.y()); close(p.z(), back.z());
        System.out.printf("(%4.1f,%4.1f,%4.1f) -> (r=%6.3f, a=%6.3f, p=%6.3f)%n",
                p.x(), p.y(), p.z(), s.radius(), s.azimuth(), s.polarAngle());
        System.out.printf("                         -> (%8.4f,%8.4f,%8.4f) OK%n",
                back.x(), back.y(), back.z());
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        if (args.length == 1 && args[0].equals("--benchmark")) {
            Benchmark.run(); return;
        }
        System.out.println("COORDINATE SYSTEMS | correctness tests (radians)");
        System.out.println("2D: Cartesian -> Polar -> Cartesian");
        test2D(new CartesianPoint2D(3,4));
        test2D(new CartesianPoint2D(-3,4));
        test2D(new CartesianPoint2D(-3,-4));
        test2D(new CartesianPoint2D(0,0));
        System.out.println("3D: Cartesian -> Spherical -> Cartesian");
        test3D(new CartesianPoint3D(1,2,3));
        test3D(new CartesianPoint3D(-2,-3,-4));
        test3D(new CartesianPoint3D(0,0,5));
        test3D(new CartesianPoint3D(0,0,0));

        PolarPoint p = new PolarPoint(5, -1.2);
        PolarPoint pp = PolarPoint.fromCartesian(CartesianPoint2D.fromPolar(p));
        close(p.radius(), pp.radius()); close(p.angle(), pp.angle());
        SphericalPoint s = new SphericalPoint(7, -0.8, 1.4);
        SphericalPoint ss = SphericalPoint.fromCartesian(CartesianPoint3D.fromSpherical(s));
        close(s.radius(), ss.radius()); close(s.azimuth(), ss.azimuth());
        close(s.polarAngle(), ss.polarAngle());
        System.out.println("Reverse round-trip (polar and spherical): OK");

        var a = new CartesianPoint2D(0,0); var b = new CartesianPoint2D(3,4);
        double d2 = Distances.euclidean2D(a,b);
        double dp = Distances.polar(PolarPoint.fromCartesian(a), PolarPoint.fromCartesian(b));
        close(5,d2); close(d2,dp);
        var c = new SphericalPoint(10,0,Math.PI/2);
        var d = new SphericalPoint(10,Math.PI/2,Math.PI/2);
        double chord = Distances.chord(c,d), arc = Distances.arc(c,d);
        double d3 = Distances.euclidean3D(CartesianPoint3D.fromSpherical(c),CartesianPoint3D.fromSpherical(d));
        close(Math.sqrt(200),chord); close(chord,d3); close(5*Math.PI,arc);
        close(0,Distances.chord(c,c)); close(0,Distances.arc(c,c));
        close(20,Distances.chord(c,new SphericalPoint(10,Math.PI,Math.PI/2)));
        close(10*Math.PI,Distances.arc(c,new SphericalPoint(10,Math.PI,Math.PI/2)));
        close(3,Distances.chord(c,new SphericalPoint(7,0,Math.PI/2)));
        try {
            Distances.arc(c,new SphericalPoint(7,0,Math.PI/2));
            throw new AssertionError("Unequal radii accepted");
        } catch (IllegalArgumentException expected) { checks++; }
        System.out.printf("2D distances: Cartesian=%.6f Polar=%.6f OK%n",d2,dp);
        System.out.printf("3D distances: Cartesian=%.6f Chord=%.6f Arc=%.6f OK%n",d3,chord,arc);
        System.out.println("Edge cases (origin, poles, same/opposite points, unequal radii): OK");
        System.out.printf("PASS: %d numeric and validation checks; epsilon = %.0e%n", checks, EPS);
        if (args.length == 0) Benchmark.run();
    }
}
