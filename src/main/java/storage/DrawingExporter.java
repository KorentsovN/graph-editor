package storage;

import decorator.*;
import javafx.scene.paint.Color;
import model.*;
import model.vector.Polygon;
import model.vector.Shape;

public class DrawingExporter {
    private static final int DEFAULT_WIDTH = 960;
    private static final int DEFAULT_HEIGHT = 520;

    public void export(Drawing drawing, ExportBuilder builder) {
        export(drawing, builder, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public void export(Drawing drawing, ExportBuilder builder, int width, int height) {
        if (drawing == null || builder == null) {
            throw new IllegalArgumentException("Drawing и ExportBuilder не могут быть null");
        }

        builder.startDocument(width, height);

        for (Pixel pixel : drawing.getPixels()) {
            if (pixel instanceof Point p) {
                builder.buildPoint(p.getX(), p.getY(), p.getColor(), p.getSize());
            } else if (pixel instanceof Circle c) {
                builder.buildCircle(c.getX(), c.getY(), c.getColor(), c.getRadius());
            } else if (pixel instanceof Square s) {
                builder.buildSquare(s.getX(), s.getY(), s.getColor(), s.getSize());
            }
        }

        for (Shape shape : drawing.getShapes()) {
            exportVectorShape(shape, builder);
        }

        builder.endDocument();
    }

    private void exportVectorShape(Shape shape, ExportBuilder builder) {
        Color fillColor = null;
        Color borderColor = null;
        double borderWidth = 1.0;
        boolean hasShadow = false;
        double shadowOffsetX = 0.0;
        double shadowOffsetY = 0.0;
        Color shadowColor = null;
        Double opacity = null;

        Shape current = shape;
        while (current instanceof ShapeDecorator decorator) {
            if (decorator instanceof FillDecorator fill) {
                fillColor = fill.getFillColor();
            } else if (decorator instanceof BorderDecorator border) {
                borderColor = border.getBorderColor();
                borderWidth = border.getBorderWidth();
            } else if (decorator instanceof ShadowDecorator shadow) {
                hasShadow = true;
                shadowOffsetX = shadow.getOffsetX();
                shadowOffsetY = shadow.getOffsetY();
                shadowColor = shadow.getShadowColor();
            } else if (decorator instanceof TransparencyDecorator trans) {
                opacity = trans.getOpacity();
            }
            current = decorator.getDecoratedShape();
        }

        if (current instanceof Polygon polygon) {
            builder.buildPolygon(
                    polygon.getXPoints(),
                    polygon.getYPoints(),
                    fillColor,
                    borderColor,
                    borderWidth,
                    hasShadow,
                    shadowOffsetX,
                    shadowOffsetY,
                    shadowColor,
                    opacity
            );
        }
    }
}