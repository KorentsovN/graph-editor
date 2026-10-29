package storage;

import javafx.scene.paint.Color;
import java.util.Locale;

public class SvgExportBuilder implements ExportBuilder {
    private SvgFile result;
    private int stepsExecuted = 0;

    @Override
    public void startDocument(int width, int height) {
        result = new SvgFile(width, height);
        stepsExecuted = 0;
    }

    @Override
    public void buildPoint(double x, double y, Color color, double size) {
        stepsExecuted++;
        result.addXmlNode(String.format(Locale.US,
                "<rect data-type=\"POINT\" x=\"%.2f\" y=\"%.2f\" width=\"%.2f\" height=\"%.2f\" fill=\"%s\" data-cx=\"%.2f\" data-cy=\"%.2f\"/>",
                x - size / 2, y - size / 2, size, size, toRgba(color), x, y));
    }

    @Override
    public void buildCircle(double x, double y, Color color, double radius) {
        stepsExecuted++;
        result.addXmlNode(String.format(Locale.US,
                "<circle data-type=\"CIRCLE\" cx=\"%.2f\" cy=\"%.2f\" r=\"%.2f\" fill=\"%s\"/>",
                x, y, radius, toRgba(color)));
    }

    @Override
    public void buildSquare(double x, double y, Color color, double size) {
        stepsExecuted++;
        result.addXmlNode(String.format(Locale.US,
                "<rect data-type=\"SQUARE\" x=\"%.2f\" y=\"%.2f\" width=\"%.2f\" height=\"%.2f\" fill=\"%s\" data-cx=\"%.2f\" data-cy=\"%.2f\"/>",
                x - size / 2, y - size / 2, size, size, toRgba(color), x, y));
    }

    @Override
    public void buildPolygon(double[] xPoints, double[] yPoints, Color fillColor,
                             Color borderColor, double borderWidth, boolean hasShadow,
                             double shadowOffsetX, double shadowOffsetY, Color shadowColor,
                             Double opacity) {
        stepsExecuted++;
        StringBuilder pts = new StringBuilder();
        for (int i = 0; i < xPoints.length; i++) {
            if (i > 0) pts.append(" ");
            pts.append(String.format(Locale.US, "%.2f,%.2f", xPoints[i], yPoints[i]));
        }

        String fillAttr = (fillColor != null) ? toRgba(fillColor) : "none";
        String strokeAttr = (borderColor != null) ? toRgba(borderColor) : "none";
        double strokeW = (borderColor != null) ? borderWidth : 0.0;
        double alpha = (opacity != null) ? opacity : 1.0;
        String shadowColorStr = (hasShadow && shadowColor != null) ? toRgba(shadowColor) : "none";

        result.addXmlNode(String.format(Locale.US,
                "<polygon data-type=\"POLYGON\" points=\"%s\" fill=\"%s\" stroke=\"%s\" stroke-width=\"%.2f\" opacity=\"%.2f\" data-shadow=\"%b\" data-shx=\"%.2f\" data-shy=\"%.2f\" data-shcolor=\"%s\"/>",
                pts, fillAttr, strokeAttr, strokeW, alpha, hasShadow, shadowOffsetX, shadowOffsetY, shadowColorStr));
    }

    @Override
    public void endDocument() {
        // Завершение сборки SVG
    }

    public SvgFile getResult() {
        return result;
    }

    public int getStepsExecuted() {
        return stepsExecuted;
    }

    public static String toRgba(Color c) {
        if (c == null) return "none";
        return String.format(Locale.US, "rgba(%.4f,%.4f,%.4f,%.4f)",
                c.getRed(), c.getGreen(), c.getBlue(), c.getOpacity());
    }
}