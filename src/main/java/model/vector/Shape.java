package model.vector;

import javafx.scene.canvas.GraphicsContext;

public interface Shape {
    void draw(GraphicsContext gc);
    double[] getXPoints();
    double[] getYPoints();
    int getVertexCount();
    boolean contains(double x, double y);
    void move(double dx, double dy);
}