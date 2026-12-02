public record CartesianPoint2D(double x, double y) {
    public static CartesianPoint2D fromPolar(PolarPoint p) {
        return new CartesianPoint2D(p.radius() * Math.cos(p.angle()),
                                    p.radius() * Math.sin(p.angle()));
    }
}
