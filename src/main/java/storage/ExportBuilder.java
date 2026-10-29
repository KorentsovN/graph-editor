package storage;

import javafx.scene.paint.Color;

public interface ExportBuilder {
    void startDocument(int width, int height);
    void buildPoint(double x, double y, Color color, double size);
    void buildCircle(double x, double y, Color color, double radius);
    void buildSquare(double x, double y, Color color, double size);
    void buildPolygon(
            double[] xPoints,
            double[] yPoints,
            Color fillColor,
            Color borderColor,
            double borderWidth,
            boolean hasShadow,
            double shadowOffsetX,
            double shadowOffsetY,
            Color shadowColor,
            Double opacity
    );
    void endDocument();
}