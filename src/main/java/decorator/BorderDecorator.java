package decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.vector.Shape;
import storage.ColorSerializer;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class BorderDecorator extends ShapeDecorator {
    private static final long serialVersionUID = 1L;
    private transient Color borderColor;
    private final double borderWidth;

    public BorderDecorator(Shape decoratedShape, Color borderColor, double borderWidth) {
        super(decoratedShape);
        this.borderColor = borderColor;
        this.borderWidth = borderWidth;
    }

    @Override
    public void draw(GraphicsContext gc) {
        super.draw(gc);
        if (gc != null) {
            gc.setStroke(borderColor);
            gc.setLineWidth(borderWidth);
            gc.strokePolygon(getXPoints(), getYPoints(), getVertexCount());
        }
    }

    public Color getBorderColor() { return borderColor; }
    public double getBorderWidth() { return borderWidth; }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        ColorSerializer.writeColor(out, borderColor);
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.borderColor = ColorSerializer.readColor(in);
    }
}