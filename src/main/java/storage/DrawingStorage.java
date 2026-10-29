package storage;

import decorator.*;
import javafx.scene.paint.Color;
import model.*;
import model.vector.Polygon;
import model.vector.Shape;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DrawingStorage {

    public enum Format {
        JSON("Structured JSON (*.json)", ".json"),
        SVG("Vector SVG (*.svg)", ".svg");

        private final String description;
        private final String extension;

        Format(String description, String extension) {
            this.description = description;
            this.extension = extension;
        }

        public String getDescription() { return description; }
        public String getExtension() { return extension; }
    }

    private final DrawingExporter exporter = new DrawingExporter();

    public void save(Drawing drawing, File file, Format format) throws IOException {
        if (drawing == null) throw new IllegalArgumentException("Drawing не может быть null");
        if (file == null) throw new IllegalArgumentException("Файл не может быть null");
        if (format == null) throw new IllegalArgumentException("Формат не может быть null");

        if (format == Format.SVG) {
            SvgExportBuilder svgBuilder = new SvgExportBuilder();
            exporter.export(drawing, svgBuilder);
            SvgFile svgProduct = svgBuilder.getResult();
            svgProduct.writeToDisk(file);
        } else {
            JsonExportBuilder jsonBuilder = new JsonExportBuilder();
            exporter.export(drawing, jsonBuilder);
            JsonFile jsonProduct = jsonBuilder.getResult();
            jsonProduct.saveAsJson(file);
        }
    }

    public void save(Drawing drawing, File file) throws IOException {
        Format detected = file.getName().toLowerCase().endsWith(".svg") ? Format.SVG : Format.JSON;
        save(drawing, file, detected);
    }

    public Drawing load(File file) throws IOException {
        if (file == null || !file.exists()) {
            throw new FileNotFoundException("Файл не найден: " + file);
        }
        String content = Files.readString(file.toPath(), StandardCharsets.UTF_8).trim();
        if (content.isEmpty()) {
            throw new IOException("Файл пуст или поврежден");
        }

        List<String> lines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
        if (content.startsWith("<svg") && content.endsWith("</svg>")) {
            return parseSvgLines(lines);
        } else if (content.startsWith("{") && content.contains("\"elements\"") && content.endsWith("}")) {
            return parseJsonLines(lines);
        } else {
            throw new IOException("Некорректный или поврежденный формат файла");
        }
    }

    private Drawing parseJsonLines(List<String> lines) throws IOException {
        Drawing drawing = new Drawing();
        try {
            for (String raw : lines) {
                String line = raw.trim();
                if (!line.startsWith("{\"type\":")) continue;
                String type = extractPattern(line, "\"type\":\"([^\"]+)\"");
                switch (type) {
                    case "POINT" -> {
                        double x = Double.parseDouble(extractPattern(line, "\"x\":([0-9.-]+)"));
                        double y = Double.parseDouble(extractPattern(line, "\"y\":([0-9.-]+)"));
                        double size = Double.parseDouble(extractPattern(line, "\"size\":([0-9.-]+)"));
                        Color color = parseRgba(extractPattern(line, "\"color\":\"([^\"]+)\""));
                        drawing.addObject(new Point(x, y, color, size));
                    }
                    case "CIRCLE" -> {
                        double x = Double.parseDouble(extractPattern(line, "\"x\":([0-9.-]+)"));
                        double y = Double.parseDouble(extractPattern(line, "\"y\":([0-9.-]+)"));
                        double radius = Double.parseDouble(extractPattern(line, "\"radius\":([0-9.-]+)"));
                        Color color = parseRgba(extractPattern(line, "\"color\":\"([^\"]+)\""));
                        drawing.addObject(new Circle(x, y, color, radius));
                    }
                    case "SQUARE" -> {
                        double x = Double.parseDouble(extractPattern(line, "\"x\":([0-9.-]+)"));
                        double y = Double.parseDouble(extractPattern(line, "\"y\":([0-9.-]+)"));
                        double size = Double.parseDouble(extractPattern(line, "\"size\":([0-9.-]+)"));
                        Color color = parseRgba(extractPattern(line, "\"color\":\"([^\"]+)\""));
                        drawing.addObject(new Square(x, y, color, size));
                    }
                    case "POLYGON" -> {
                        String pts = extractPattern(line, "\"points\":\"([^\"]+)\"");
                        String fillStr = extractPattern(line, "\"fill\":\"([^\"]+)\"");
                        String borderStr = extractPattern(line, "\"border\":\"([^\"]+)\"");
                        double borderW = Double.parseDouble(extractPattern(line, "\"borderWidth\":([0-9.-]+)"));
                        boolean hasShadow = Boolean.parseBoolean(extractPattern(line, "\"shadow\":(true|false)"));
                        double shX = Double.parseDouble(extractPattern(line, "\"shX\":([0-9.-]+)"));
                        double shY = Double.parseDouble(extractPattern(line, "\"shY\":([0-9.-]+)"));
                        String shColorStr = extractPattern(line, "\"shColor\":\"([^\"]+)\"");
                        double opacity = Double.parseDouble(extractPattern(line, "\"opacity\":([0-9.-]+)"));

                        drawing.addObject(reconstructPolygon(pts, ";", fillStr, borderStr, borderW, hasShadow, shX, shY, shColorStr, opacity));
                    }
                    default -> throw new IOException("Неизвестный тип элемента в JSON: " + type);
                }
            }
            return drawing;
        } catch (Exception e) {
            throw new IOException("Ошибка разбора JSON-файла: " + e.getMessage(), e);
        }
    }

    private Drawing parseSvgLines(List<String> lines) throws IOException {
        Drawing drawing = new Drawing();
        try {
            for (String raw : lines) {
                String line = raw.trim();
                if (!line.contains("data-type=")) continue;
                String type = extractPattern(line, "data-type=\"([^\"]+)\"");
                switch (type) {
                    case "POINT" -> {
                        double x = Double.parseDouble(extractPattern(line, "data-cx=\"([0-9.-]+)\""));
                        double y = Double.parseDouble(extractPattern(line, "data-cy=\"([0-9.-]+)\""));
                        double size = Double.parseDouble(extractPattern(line, "width=\"([0-9.-]+)\""));
                        Color color = parseRgba(extractPattern(line, "fill=\"([^\"]+)\""));
                        drawing.addObject(new Point(x, y, color, size));
                    }
                    case "CIRCLE" -> {
                        double x = Double.parseDouble(extractPattern(line, "cx=\"([0-9.-]+)\""));
                        double y = Double.parseDouble(extractPattern(line, "cy=\"([0-9.-]+)\""));
                        double r = Double.parseDouble(extractPattern(line, "r=\"([0-9.-]+)\""));
                        Color color = parseRgba(extractPattern(line, "fill=\"([^\"]+)\""));
                        drawing.addObject(new Circle(x, y, color, r));
                    }
                    case "SQUARE" -> {
                        double x = Double.parseDouble(extractPattern(line, "data-cx=\"([0-9.-]+)\""));
                        double y = Double.parseDouble(extractPattern(line, "data-cy=\"([0-9.-]+)\""));
                        double size = Double.parseDouble(extractPattern(line, "width=\"([0-9.-]+)\""));
                        Color color = parseRgba(extractPattern(line, "fill=\"([^\"]+)\""));
                        drawing.addObject(new Square(x, y, color, size));
                    }
                    case "POLYGON" -> {
                        String pts = extractPattern(line, "points=\"([^\"]+)\"");
                        String fillStr = extractPattern(line, "fill=\"([^\"]+)\"");
                        String strokeStr = extractPattern(line, "stroke=\"([^\"]+)\"");
                        double strokeW = Double.parseDouble(extractPattern(line, "stroke-width=\"([0-9.-]+)\""));
                        double opacity = Double.parseDouble(extractPattern(line, "opacity=\"([0-9.-]+)\""));
                        boolean hasShadow = Boolean.parseBoolean(extractPattern(line, "data-shadow=\"(true|false)\""));
                        double shX = Double.parseDouble(extractPattern(line, "data-shx=\"([0-9.-]+)\""));
                        double shY = Double.parseDouble(extractPattern(line, "data-shy=\"([0-9.-]+)\""));
                        String shColorStr = extractPattern(line, "data-shcolor=\"([^\"]+)\"");

                        drawing.addObject(reconstructPolygon(pts, " ", fillStr, strokeStr, strokeW, hasShadow, shX, shY, shColorStr, opacity));
                    }
                    default -> throw new IOException("Неизвестный тип элемента в SVG: " + type);
                }
            }
            return drawing;
        } catch (Exception e) {
            throw new IOException("Ошибка разбора SVG-файла: " + e.getMessage(), e);
        }
    }

    private Shape reconstructPolygon(String ptsStr, String delimiter, String fillStr, String borderStr,
                                     double borderW, boolean hasShadow, double shX, double shY,
                                     String shColorStr, double opacity) {
        String[] pairs = ptsStr.split(delimiter);
        double[] xs = new double[pairs.length];
        double[] ys = new double[pairs.length];
        for (int i = 0; i < pairs.length; i++) {
            String[] xy = pairs[i].split(",");
            xs[i] = Double.parseDouble(xy[0]);
            ys[i] = Double.parseDouble(xy[1]);
        }

        Shape shape = new Polygon(xs, ys);
        if (!"none".equals(fillStr)) {
            shape = new FillDecorator(shape, parseRgba(fillStr));
        }
        if (!"none".equals(borderStr)) {
            shape = new BorderDecorator(shape, parseRgba(borderStr), borderW);
        }
        if (hasShadow) {
            Color shColor = !"none".equals(shColorStr) ? parseRgba(shColorStr) : Color.rgb(0, 0, 0, 0.35);
            shape = new ShadowDecorator(shape, shX, shY, shColor);
        }
        if (opacity < 0.999) {
            shape = new TransparencyDecorator(shape, opacity);
        }
        return shape;
    }

    private static String extractPattern(String source, String regex) throws IOException {
        Matcher m = Pattern.compile(regex).matcher(source);
        if (m.find()) {
            return m.group(1);
        }
        throw new IOException("Отсутствует обязательный атрибут: " + regex);
    }

    private static Color parseRgba(String rgba) {
        String clean = rgba.replace("rgba(", "").replace(")", "");
        String[] parts = clean.split(",");
        return new Color(
                Double.parseDouble(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2]),
                Double.parseDouble(parts[3])
        );
    }
}