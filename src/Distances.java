public final class Distances {
    private Distances() {}

    public static double euclidean2D(CartesianPoint2D a, CartesianPoint2D b) {
        double dx = a.x() - b.x(), dy = a.y() - b.y();
        return Math.sqrt(dx * dx + dy * dy);
    }

    public static double polar(PolarPoint a, PolarPoint b) {
        double r1 = a.radius(), r2 = b.radius();
        return Math.sqrt(Math.max(0, r1*r1 + r2*r2
                - 2*r1*r2*Math.cos(a.angle() - b.angle())));
    }

    public static double euclidean3D(CartesianPoint3D a, CartesianPoint3D b) {
        double dx = a.x() - b.x(), dy = a.y() - b.y(), dz = a.z() - b.z();
        return Math.sqrt(dx*dx + dy*dy + dz*dz);
    }

    private static double centralCosine(SphericalPoint a, SphericalPoint b) {
        double cosine = Math.cos(a.polarAngle()) * Math.cos(b.polarAngle())
                + Math.sin(a.polarAngle()) * Math.sin(b.polarAngle())
                * Math.cos(a.azimuth() - b.azimuth());
        return Math.max(-1, Math.min(1, cosine));
    }

    public static double chord(SphericalPoint a, SphericalPoint b) {
        double r1 = a.radius(), r2 = b.radius();
        if (a.azimuth() == b.azimuth() && a.polarAngle() == b.polarAngle())
            return Math.abs(r1 - r2);
        return Math.sqrt(Math.max(0, r1*r1 + r2*r2 - 2*r1*r2*centralCosine(a,b)));
    }

    public static double arc(SphericalPoint a, SphericalPoint b) {
        if (a.radius() != b.radius())
            throw new IllegalArgumentException("Arc requires equal radii");
        if (a.azimuth() == b.azimuth() && a.polarAngle() == b.polarAngle()) return 0;
        return a.radius() * Math.acos(centralCosine(a,b));
    }
}
