package decorator;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.vector.Shape;
import storage.ColorSerializer;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class ShadowDecorator extends ShapeDecorator {
    private static final long serialVersionUID = 1L;
    private final double offsetX;
    private final double offsetY;
    private transient Color shadowColor;

    public ShadowDecorator(Shape decoratedShape, double offsetX, double offsetY, Color shadowColor) {
        super(decoratedShape);
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.shadowColor = shadowColor;
    }

    public ShadowDecorator(Shape decoratedShape) {
        this(decoratedShape, 8.0, 8.0, Color.rgb(0, 0, 0, 0.35));
    }

    @Override
    public void draw(GraphicsContext gc) {
        if (gc != null) {
            double[] xs = getXPoints();
            double[] ys = getYPoints();
            double[] shadowXs = new double[xs.length];
            double[] shadowYs = new double[ys.length];
            for (int i = 0; i < xs.length; i++) {
                shadowXs[i] = xs[i] + offsetX;
                shadowYs[i] = ys[i] + offsetY;
            }
            gc.setFill(shadowColor);
            gc.fillPolygon(shadowXs, shadowYs, getVertexCount());
        }
        super.draw(gc);
    }

    public double getOffsetX() { return offsetX; }
    public double getOffsetY() { return offsetY; }
    public Color getShadowColor() { return shadowColor; }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        ColorSerializer.writeColor(out, shadowColor);
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.shadowColor = ColorSerializer.readColor(in);
    }
}