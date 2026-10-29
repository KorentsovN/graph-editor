package model;

import javafx.scene.canvas.GraphicsContext;
import model.vector.Shape;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Drawing implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Pixel> pixels = new ArrayList<>();
    private final List<Shape> shapes = new ArrayList<>();
    private transient Object selectedObject = null;

    public void addObject(Object obj) {
        if (obj instanceof Pixel pixel) {
            pixels.add(pixel);
        } else if (obj instanceof Shape shape) {
            shapes.add(shape);
        } else {
            throw new IllegalArgumentException("Неподдерживаемый тип объекта рисунка: " + obj);
        }
    }

    public boolean removeObject(Object obj) {
        if (obj == selectedObject) {
            selectedObject = null;
        }
        if (obj instanceof Pixel pixel) {
            return pixels.remove(pixel);
        } else if (obj instanceof Shape shape) {
            return shapes.remove(shape);
        }
        return false;
    }

    public void replaceShape(Shape oldShape, Shape newShape) {
        int idx = shapes.indexOf(oldShape);
        if (idx != -1) {
            shapes.set(idx, newShape);
            if (selectedObject == oldShape) {
                selectedObject = newShape;
            }
        }
    }

    public Object selectObjectAt(double x, double y) {
        // Сначала проверяем векторные фигуры сверху вниз
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(x, y)) {
                selectedObject = shapes.get(i);
                return selectedObject;
            }
        }
        // Затем растровые элементы сверху вниз
        for (int i = pixels.size() - 1; i >= 0; i--) {
            if (pixels.get(i).contains(x, y)) {
                selectedObject = pixels.get(i);
                return selectedObject;
            }
        }
        selectedObject = null;
        return null;
    }

    public void clear() {
        pixels.clear();
        shapes.clear();
        selectedObject = null;
    }

    public void draw(GraphicsContext gc) {
        if (gc == null) return;
        for (Pixel p : pixels) {
            p.draw(gc);
        }
        for (Shape s : shapes) {
            s.draw(gc);
        }
    }

    public int getTotalObjectCount() {
        return pixels.size() + shapes.size();
    }

    public List<Object> getAllObjects() {
        List<Object> all = new ArrayList<>(pixels.size() + shapes.size());
        all.addAll(pixels);
        all.addAll(shapes);
        return Collections.unmodifiableList(all);
    }

    public List<Pixel> getPixels() { return pixels; }
    public List<Shape> getShapes() { return shapes; }

    public Object getSelectedObject() { return selectedObject; }
    public void setSelectedObject(Object selectedObject) { this.selectedObject = selectedObject; }
}