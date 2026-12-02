import java.util.Arrays;
import java.util.Random;
import java.util.function.DoubleSupplier;

public final class Benchmark {
    private static final int N = 100_000, RUNS = 9, WARMUP = 5;
    private static volatile double sink;
    private record Pair<T>(T a, T b) {}
    private record Method(String name, DoubleSupplier loop) {}

    public static void run() {
        Random random = new Random(42);
        @SuppressWarnings("unchecked") Pair<PolarPoint>[] polar = new Pair[N];
        @SuppressWarnings("unchecked") Pair<CartesianPoint2D>[] cart2 = new Pair[N];
        @SuppressWarnings("unchecked") Pair<SphericalPoint>[] sphere = new Pair[N];
        @SuppressWarnings("unchecked") Pair<CartesianPoint3D>[] cart3 = new Pair[N];
        for (int i=0; i<N; i++) {
            var a = new PolarPoint(1+999*random.nextDouble(), 2*Math.PI*random.nextDouble());
            var b = new PolarPoint(1+999*random.nextDouble(), 2*Math.PI*random.nextDouble());
            polar[i] = new Pair<>(a,b);
            cart2[i] = new Pair<>(CartesianPoint2D.fromPolar(a),CartesianPoint2D.fromPolar(b));
            double r = 1+999*random.nextDouble();
            var c = new SphericalPoint(r,2*Math.PI*random.nextDouble(),Math.PI*random.nextDouble());
            var d = new SphericalPoint(r,2*Math.PI*random.nextDouble(),Math.PI*random.nextDouble());
            sphere[i] = new Pair<>(c,d);
            cart3[i] = new Pair<>(CartesianPoint3D.fromSpherical(c),CartesianPoint3D.fromSpherical(d));
        }
        // Check that the same geometric points are used in each representation.
        double max2=0, max3=0;
        for (int i=0; i<N; i++) {
            max2=Math.max(max2, Math.abs(Distances.polar(polar[i].a(),polar[i].b())
                    - Distances.euclidean2D(cart2[i].a(),cart2[i].b())));
            max3=Math.max(max3, Math.abs(Distances.chord(sphere[i].a(),sphere[i].b())
                    - Distances.euclidean3D(cart3[i].a(),cart3[i].b())));
        }
        if (max2>1e-6 || max3>1e-6) throw new AssertionError("Distance mismatch");
        Method[] methods = {
            new Method("2D Polar", () -> { double sum=0; for(var p:polar) sum+=Distances.polar(p.a(),p.b()); return sum; }),
            new Method("2D Cartesian", () -> { double sum=0; for(var p:cart2) sum+=Distances.euclidean2D(p.a(),p.b()); return sum; }),
            new Method("3D Spherical chord", () -> { double sum=0; for(var p:sphere) sum+=Distances.chord(p.a(),p.b()); return sum; }),
            new Method("3D Spherical arc", () -> { double sum=0; for(var p:sphere) sum+=Distances.arc(p.a(),p.b()); return sum; }),
            new Method("3D Cartesian", () -> { double sum=0; for(var p:cart3) sum+=Distances.euclidean3D(p.a(),p.b()); return sum; })
        };
        for (int j=0;j<WARMUP;j++) for (var m:methods) sink=m.loop().getAsDouble();
        double[][] times=new double[methods.length][RUNS];
        double[] sums=new double[methods.length];
        for (int j=0;j<RUNS;j++) {
            for (int k=0;k<methods.length;k++) {
                int i=(j+k)%methods.length;
                long start=System.nanoTime();
                double sum=methods[i].loop().getAsDouble();
                long elapsed=System.nanoTime()-start;
                sink=sum; sums[i]=sum;
                times[i][j]=elapsed/1_000_000.0;
            }
        }
        System.out.printf("%nBENCHMARK: %,d pairs; %d warm-ups; %d measured runs%n",N,WARMUP,RUNS);
        System.out.printf("Max discrepancy: 2D=%.3e; 3D chord=%.3e%n",max2,max3);
        System.out.printf("%-22s %12s %16s%n","Method","Median (ms)","Checksum");
        for (int i=0;i<methods.length;i++) {
            double[] sorted=times[i].clone(); Arrays.sort(sorted);
            System.out.printf("%-22s %12.4f %16.4f%n",methods[i].name(),sorted[RUNS/2],sums[i]);
            System.out.print("  runs (ms):");
            for (double t:times[i]) System.out.printf(" %.4f",t);
            System.out.println();
        }
    }
}
