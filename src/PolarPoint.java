public record PolarPoint(double radius, double angle) {
    public PolarPoint {
        if (!Double.isFinite(radius) || radius < 0 || !Double.isFinite(angle))
            throw new IllegalArgumentException("Invalid polar coordinates");
    }

    public static PolarPoint fromCartesian(CartesianPoint2D p) {
        double r = Math.hypot(p.x(), p.y());
        return new PolarPoint(r, r == 0 ? 0 : Math.atan2(p.y(), p.x()));
    }
}
