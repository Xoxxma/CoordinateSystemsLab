public record CartesianPoint3D(double x, double y, double z) {
    public static CartesianPoint3D fromSpherical(SphericalPoint p) {
        double projection = p.radius() * Math.sin(p.polarAngle());
        return new CartesianPoint3D(projection * Math.cos(p.azimuth()),
                                    projection * Math.sin(p.azimuth()),
                                    p.radius() * Math.cos(p.polarAngle()));
    }
}
