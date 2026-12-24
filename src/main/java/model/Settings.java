package model;

import javafx.scene.paint.Color;

public class Settings {
    private Color backgroundColor = Color.WHITE;
    private Color primaryColor = Color.RED;
    private Color borderColor = Color.BLACK;
    private double borderWidth = 2.0;
    private double defaultBrushSize = 10.0;
    private double circleLineWidth = 2.0;
    private double squareArcSize = 3.0;
    private double squareRotationAngle = 0.0;
    private double shadowOffsetX = 8.0;
    private double shadowOffsetY = 8.0;
    private Color shadowColor = Color.rgb(0, 0, 0, 0.35);
    private double opacity = 0.7;

    public Color getBackgroundColor() { return backgroundColor; }
    public void setBackgroundColor(Color backgroundColor) {
        if (backgroundColor == null) throw new IllegalArgumentException("Цвет фона не может быть null");
        this.backgroundColor = backgroundColor;
    }

    public Color getPrimaryColor() { return primaryColor; }
    public void setPrimaryColor(Color primaryColor) {
        if (primaryColor == null) throw new IllegalArgumentException("Основной цвет не может быть null");
        this.primaryColor = primaryColor;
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

    public double getCircleLineWidth() { return circleLineWidth; }
    public void setCircleLineWidth(double circleLineWidth) {
        if (circleLineWidth < 0) throw new IllegalArgumentException("Толщина контура круга не может быть отрицательной");
        this.circleLineWidth = circleLineWidth;
    }

    public double getSquareArcSize() { return squareArcSize; }
    public void setSquareArcSize(double squareArcSize) {
        if (squareArcSize < 0) throw new IllegalArgumentException("Скругление углов квадрата не может быть отрицательным");
        this.squareArcSize = squareArcSize;
    }

    public double getSquareRotationAngle() { return squareRotationAngle; }
    public void setSquareRotationAngle(double squareRotationAngle) {
        this.squareRotationAngle = squareRotationAngle;
    }

    public double getShadowOffsetX() { return shadowOffsetX; }
    public void setShadowOffsetX(double shadowOffsetX) { this.shadowOffsetX = shadowOffsetX; }

    public double getShadowOffsetY() { return shadowOffsetY; }
    public void setShadowOffsetY(double shadowOffsetY) { this.shadowOffsetY = shadowOffsetY; }

    public Color getShadowColor() { return shadowColor; }
    public void setShadowColor(Color shadowColor) {
        if (shadowColor == null) throw new IllegalArgumentException("Цвет тени не может быть null");
        this.shadowColor = shadowColor;
    }

    public double getOpacity() { return opacity; }
    public void setOpacity(double opacity) {
        if (opacity < 0.0 || opacity > 1.0) {
            throw new IllegalArgumentException("Прозрачность должна быть в диапазоне [0.0, 1.0]");
        }
        this.opacity = opacity;
    }
}
