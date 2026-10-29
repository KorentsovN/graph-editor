package decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.vector.Shape;
import storage.ColorSerializer;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class FillDecorator extends ShapeDecorator {
    private static final long serialVersionUID = 1L;
    private transient Color fillColor;

    public FillDecorator(Shape decoratedShape, Color fillColor) {
        super(decoratedShape);
        this.fillColor = fillColor;
    }

    @Override
    public void draw(GraphicsContext gc) {
        super.draw(gc);
        if (gc != null) {
            gc.setFill(fillColor);
            gc.fillPolygon(getXPoints(), getYPoints(), getVertexCount());
        }
    }

    public Color getFillColor() { return fillColor; }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        ColorSerializer.writeColor(out, fillColor);
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.fillColor = ColorSerializer.readColor(in);
    }
}