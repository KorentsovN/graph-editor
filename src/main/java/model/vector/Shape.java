package model.vector;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Drawing;
import model.GraphicElement;

public interface Shape extends GraphicElement {
    @Override
    void draw(GraphicsContext gc);

    double[] getXPoints();

    double[] getYPoints();

    int getVertexCount();

    @Override
    boolean contains(double x, double y);

    @Override
    void move(double dx, double dy);

    default void setBorderWidth(double borderWidth) {}

    default void setShadowOffset(double offsetX, double offsetY) {}

    default void setOpacity(double opacity) {}

    @Override
    default void addTo(Drawing drawing) {
        drawing.addShape(this);
    }

    @Override
    default boolean removeFrom(Drawing drawing) {
        return drawing.removeShape(this);
    }

    @Override
    default void drawSelection(GraphicsContext gc) {
        if (gc == null) return;
        double[] xs = getXPoints();
        double[] ys = getYPoints();
        gc.setFill(Color.DODGERBLUE);
        for (int i = 0; i < getVertexCount(); i++) {
            gc.fillRect(xs[i] - 4, ys[i] - 4, 8, 8);
        }
    }
}
