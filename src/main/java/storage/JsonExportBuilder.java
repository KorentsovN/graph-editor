package storage;

import javafx.scene.paint.Color;
import java.util.Locale;

public class JsonExportBuilder implements ExportBuilder {
    private JsonFile result;
    private int stepsExecuted = 0;

    @Override
    public void startDocument(int width, int height) {
        result = new JsonFile();
        stepsExecuted = 0;
    }

    @Override
    public void buildPoint(double x, double y, Color color, double size) {
        stepsExecuted++;
        result.addObjectEntry(String.format(Locale.US,
                "{\"type\":\"POINT\",\"x\":%.2f,\"y\":%.2f,\"size\":%.2f,\"color\":\"%s\"}",
                x, y, size, SvgExportBuilder.toRgba(color)));
    }

    @Override
    public void buildCircle(double x, double y, Color color, double radius) {
        stepsExecuted++;
        result.addObjectEntry(String.format(Locale.US,
                "{\"type\":\"CIRCLE\",\"x\":%.2f,\"y\":%.2f,\"radius\":%.2f,\"color\":\"%s\"}",
                x, y, radius, SvgExportBuilder.toRgba(color)));
    }

    @Override
    public void buildSquare(double x, double y, Color color, double size) {
        stepsExecuted++;
        result.addObjectEntry(String.format(Locale.US,
                "{\"type\":\"SQUARE\",\"x\":%.2f,\"y\":%.2f,\"size\":%.2f,\"color\":\"%s\"}",
                x, y, size, SvgExportBuilder.toRgba(color)));
    }

    @Override
    public void buildPolygon(double[] xPoints, double[] yPoints, Color fillColor,
                             Color borderColor, double borderWidth, boolean hasShadow,
                             double shadowOffsetX, double shadowOffsetY, Color shadowColor,
                             Double opacity) {
        stepsExecuted++;
        StringBuilder pts = new StringBuilder();
        for (int i = 0; i < xPoints.length; i++) {
            if (i > 0) pts.append(";");
            pts.append(String.format(Locale.US, "%.2f,%.2f", xPoints[i], yPoints[i]));
        }

        String fillStr = (fillColor != null) ? SvgExportBuilder.toRgba(fillColor) : "none";
        String borderStr = (borderColor != null) ? SvgExportBuilder.toRgba(borderColor) : "none";
        String shadowStr = (hasShadow && shadowColor != null) ? SvgExportBuilder.toRgba(shadowColor) : "none";
        double alpha = (opacity != null) ? opacity : 1.0;

        result.addObjectEntry(String.format(Locale.US,
                "{\"type\":\"POLYGON\",\"points\":\"%s\",\"fill\":\"%s\",\"border\":\"%s\",\"borderWidth\":%.2f,\"shadow\":%b,\"shX\":%.2f,\"shY\":%.2f,\"shColor\":\"%s\",\"opacity\":%.2f}",
                pts, fillStr, borderStr, borderWidth, hasShadow, shadowOffsetX, shadowOffsetY, shadowStr, alpha));
    }

    @Override
    public void endDocument() {
        // Завершение сборки JSON
    }

    public JsonFile getResult() {
        return result;
    }

    public int getStepsExecuted() {
        return stepsExecuted;
    }
}