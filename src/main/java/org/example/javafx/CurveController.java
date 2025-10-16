package org.example.javafx;

import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;

import java.util.ArrayList;

public class CurveController {

    @FXML
    AnchorPane anchorPane;
    @FXML
    private Canvas canvas;

    ArrayList<Point2D> points = new ArrayList<>();

    @FXML
    private void initialize() {
        anchorPane.prefWidthProperty().addListener((ov, oldValue, newValue) -> {
            canvas.setWidth(newValue.doubleValue());
            redraw();
        });
        anchorPane.prefHeightProperty().addListener((ov, oldValue, newValue) -> {
            canvas.setHeight(newValue.doubleValue());
            redraw();
        });

        canvas.setOnMouseClicked(event -> {
            switch (event.getButton()) {
                case PRIMARY -> handlePrimaryClick(event);
                case SECONDARY -> handleSecondaryClick(event);
            }
        });
    }

    private void handlePrimaryClick(MouseEvent event) {
        // Добавляем точку
        final Point2D clickPoint = new Point2D(event.getX(), event.getY());
        points.add(clickPoint);

        // Перерисовываем
        redraw();
    }

    private void handleSecondaryClick(MouseEvent event) {
        // Получаем точку клика
        final Point2D clickPoint = new Point2D(event.getX(), event.getY());

        final int DELETE_RADIUS = 10;

        for (Point2D point : points) {
            double dx = point.getX() - clickPoint.getX();
            double dy = point.getY() - clickPoint.getY();
            double distance = dx * dx + dy * dy;
            if (distance < DELETE_RADIUS * DELETE_RADIUS) {
                points.remove(point);
                break;
            }
        }

        // Перерисовываем
        redraw();
    }

    private void redraw() {
        // Очищаем холст
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Перерисовка точек
        final int POINT_RADIUS = 3;
        for (Point2D p : points) {
            gc.fillOval(p.getX() - POINT_RADIUS, p.getY() - POINT_RADIUS,
                    2 * POINT_RADIUS, 2 * POINT_RADIUS);
        }

        // Рисование сплайна, если точек >= 2
        if (points.size() < 2) return;

        try {
            CubicSpline2D spline = new CubicSpline2D(points);
            double start = spline.getStartParam();
            double end = spline.getEndParam();
            int num = 25 * points.size();
            double step = (end - start) / num; // Кол-во звеньев для отрисовки сплайна

            // Цвет и ширина линии
            gc.setStroke(Color.BLUE);
            gc.setLineWidth(2);

            // Разбиваем точки сплайна на короткие отрезки и рисуем их
            Point2D prev = null;
            for (int i = 0; i <= num; i++) {
                double t = start + i * step;
                Point2D pt = spline.point(t);
                if (pt == null) continue;

                if (prev != null) {
                    gc.strokeLine(prev.getX(), prev.getY(), pt.getX(), pt.getY());
                }
                prev = pt;
            }
        } catch (Exception e) {
            // Игнорируем ошибки (например, вырожденные точки)
        }
    }
}