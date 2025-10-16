package org.example.javafx;

import javafx.geometry.Point2D;

import java.util.List;

public class CubicSpline2D {
    private final double[] params;
    private final CubicSpline sx, sy;

    public CubicSpline2D(List<Point2D> points) {
        if (points.size() < 2) {
            throw new IllegalArgumentException("Нужно хотя бы две точки!");
        }

        // Получаем координаты точек по отдельности
        double[] x = points.stream().mapToDouble(Point2D::getX).toArray();
        double[] y = points.stream().mapToDouble(Point2D::getY).toArray();

        this.params = calculateParams(x, y);
        this.sx = new CubicSpline(params, x);
        this.sy = new CubicSpline(params, y);
    }

    private double[] calculateParams(double[] x, double[] y) {
        int n = x.length;
        double[] dx = new double[n - 1];
        double[] dy = new double[n - 1];
        for (int i = 0; i < n - 1; i++) {
            dx[i] = x[i + 1] - x[i];
            dy[i] = y[i + 1] - y[i];
        }

        double[] ds = new double[n - 1];
        for (int i = 0; i < n - 1; i++) {
            ds[i] = Math.sqrt(dx[i] * dx[i] + dy[i] * dy[i]);
        }

        double[] s = new double[n];
        s[0] = 0.0;
        for (int i = 1; i < n; i++) {
            s[i] = s[i - 1] + ds[i - 1];
        }
        return s;
    }

    public Point2D point(double param) {
        double x = sx.point(param);
        double y = sy.point(param);
        if (Double.isNaN(x) || Double.isNaN(y)) {
            return null;
        }
        return new Point2D(x, y);
    }

    public double getStartParam() {
        return params[0];
    }

    public double getEndParam() {
        return params[params.length - 1];
    }
}