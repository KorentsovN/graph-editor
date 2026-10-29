package model.vector;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.util.Arrays;

public class Polygon implements Shape {
    private static final long serialVersionUID = 1L;

    private final double[] xPoints;
    private final double[] yPoints;
    private final int vertexCount;

    public Polygon(double[] xPoints, double[] yPoints) {
        if (xPoints == null || yPoints == null || xPoints.length != yPoints.length || xPoints.length < 3) {
            throw new IllegalArgumentException("Полигон должен содержать не менее 3 вершин");
        }
        this.vertexCount = xPoints.length;
        this.xPoints = Arrays.copyOf(xPoints, vertexCount);
        this.yPoints = Arrays.copyOf(yPoints, vertexCount);
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (gc == null) return;
        gc.setStroke(Color.DARKGRAY);
        gc.setLineWidth(1.0);
        gc.strokePolygon(xPoints, yPoints, vertexCount);
    }

    @Override
    public double[] getXPoints() {
        return Arrays.copyOf(xPoints, vertexCount);
    }

    @Override
    public double[] getYPoints() {
        return Arrays.copyOf(yPoints, vertexCount);
    }

    @Override
    public int getVertexCount() {
        return vertexCount;
    }

    @Override
    public boolean contains(double x, double y) {
        boolean result = false;
        for (int i = 0, j = vertexCount - 1; i < vertexCount; j = i++) {
            if ((yPoints[i] > y) != (yPoints[j] > y) &&
                    (x < (xPoints[j] - xPoints[i]) * (y - yPoints[i]) / (yPoints[j] - yPoints[i]) + xPoints[i])) {
                result = !result;
            }
        }
        return result;
    }

    @Override
    public void move(double dx, double dy) {
        for (int i = 0; i < vertexCount; i++) {
            xPoints[i] += dx;
            yPoints[i] += dy;
        }
    }
}