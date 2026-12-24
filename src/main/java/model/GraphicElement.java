package model;

import javafx.scene.canvas.GraphicsContext;

import java.io.Serializable;

/**
 * Общий интерфейс для всех графических элементов рисунка (растровых и векторных).
 */
public interface GraphicElement extends Serializable {
    void draw(GraphicsContext gc);

    void drawSelection(GraphicsContext gc);

    boolean contains(double x, double y);

    void move(double dx, double dy);

    void addTo(Drawing drawing);

    boolean removeFrom(Drawing drawing);
}
