package model.vector;

import javafx.scene.canvas.GraphicsContext;
import java.io.Serializable;

public interface Shape extends Serializable {
    void draw(GraphicsContext gc);
    double[] getXPoints();
    double[] getYPoints();
    int getVertexCount();
    boolean contains(double x, double y);
    void move(double dx, double dy);
}