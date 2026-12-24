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
    private GraphicElement selectedObject = null;
    private Shape selectedShape = null;

    public void addPixel(Pixel pixel) {
        if (pixel == null) {
            throw new IllegalArgumentException("Растровый элемент не может быть null");
        }
        pixels.add(pixel);
    }

    public void addShape(Shape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("Векторная фигура не может быть null");
        }
        shapes.add(shape);
    }

    public boolean removePixel(Pixel pixel) {
        return pixels.remove(pixel);
    }

    public boolean removeShape(Shape shape) {
        return shapes.remove(shape);
    }

    public void addObject(GraphicElement obj) {
        if (obj == null) {
            throw new IllegalArgumentException("Элемент рисунка не может быть null");
        }
        obj.addTo(this);
    }

    public boolean removeObject(GraphicElement obj) {
        if (obj == null) {
            return false;
        }
        if (obj == selectedObject) {
            selectedObject = null;
        }
        if (obj == selectedShape) {
            selectedShape = null;
        }
        return obj.removeFrom(this);
    }

    public void replaceShape(Shape oldShape, Shape newShape) {
        int idx = shapes.indexOf(oldShape);
        if (idx == -1) return;
        shapes.set(idx, newShape);
        if (selectedShape == oldShape) {
            selectedShape = newShape;
        }
        if (selectedObject == oldShape) {
            selectedObject = newShape;
        }
    }

    public GraphicElement selectObjectAt(double x, double y) {
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(x, y)) {
                selectedShape = shapes.get(i);
                selectedObject = selectedShape;
                return selectedObject;
            }
        }
        for (int i = pixels.size() - 1; i >= 0; i--) {
            if (pixels.get(i).contains(x, y)) {
                selectedShape = null;
                selectedObject = pixels.get(i);
                return selectedObject;
            }
        }
        selectedShape = null;
        selectedObject = null;
        return null;
    }

    public void clear() {
        pixels.clear();
        shapes.clear();
        selectedObject = null;
        selectedShape = null;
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

    public List<GraphicElement> getAllObjects() {
        List<GraphicElement> all = new ArrayList<>(pixels.size() + shapes.size());
        all.addAll(pixels);
        all.addAll(shapes);
        return Collections.unmodifiableList(all);
    }

    public List<Pixel> getPixels() { return pixels; }
    public List<Shape> getShapes() { return shapes; }

    public GraphicElement getSelectedObject() { return selectedObject; }
    public void setSelectedObject(GraphicElement selectedObject) {
        this.selectedObject = selectedObject;
        if (selectedObject == null) {
            this.selectedShape = null;
        }
    }

    public Shape getSelectedShape() { return selectedShape; }
    public void setSelectedShape(Shape selectedShape) {
        this.selectedShape = selectedShape;
        this.selectedObject = selectedShape;
    }
}
