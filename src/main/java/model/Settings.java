package model;

import javafx.scene.paint.Color;
import storage.ColorSerializer;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public class Settings implements Serializable {
    private static final long serialVersionUID = 1L;

    private transient Color backgroundColor = Color.WHITE;
    private transient Color borderColor = Color.BLACK;
    private double borderWidth = 2.0;
    private double defaultBrushSize = 10.0;

    public Color getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(Color backgroundColor) {
        if (backgroundColor == null) throw new IllegalArgumentException("Цвет фона не может быть null");
        this.backgroundColor = backgroundColor;
    }

    public Color getBorderColor() { return borderColor; }
    public void setBorderColor(Color borderColor) {
        if (borderColor == null) throw new IllegalArgumentException("Цвет контура не может быть null");
        this.borderColor = borderColor;
    }

    public double getBorderWidth() { return borderWidth; }
    public void setBorderWidth(double borderWidth) {
        if (borderWidth <= 0) throw new IllegalArgumentException("Толщина контура должна быть положительной");
        this.borderWidth = borderWidth;
    }

    public double getDefaultBrushSize() { return defaultBrushSize; }
    public void setDefaultBrushSize(double defaultBrushSize) {
        if (defaultBrushSize <= 0) throw new IllegalArgumentException("Размер кисти должен быть положительным");
        this.defaultBrushSize = defaultBrushSize;
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        ColorSerializer.writeColor(out, backgroundColor);
        ColorSerializer.writeColor(out, borderColor);
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.backgroundColor = ColorSerializer.readColor(in);
        this.borderColor = ColorSerializer.readColor(in);
    }
}