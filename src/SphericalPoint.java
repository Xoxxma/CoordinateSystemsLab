public record SphericalPoint(double radius, double azimuth, double polarAngle) {
    public SphericalPoint {
        if (!Double.isFinite(radius) || radius < 0 || !Double.isFinite(azimuth)
                || !Double.isFinite(polarAngle) || polarAngle < 0 || polarAngle > Math.PI)
            throw new IllegalArgumentException("Invalid spherical coordinates");
    }

    public static SphericalPoint fromCartesian(CartesianPoint3D p) {
        double projection = Math.hypot(p.x(), p.y());
        double radius = Math.hypot(projection, p.z());
        double azimuth = projection == 0 ? 0 : Math.atan2(p.y(), p.x());
        double polarAngle = radius == 0 ? 0 : Math.atan2(projection, p.z());
        return new SphericalPoint(radius, azimuth, polarAngle);
    }
}
