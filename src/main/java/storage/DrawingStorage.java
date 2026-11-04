package storage;

import decorator.*;
import javafx.scene.paint.Color;
import model.*;
import model.vector.Polygon;
import model.vector.Shape;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

public class DrawingStorage {

    // Маркеры собственного добавочного мета-кода
    public static final String META_START = "@GRAPH_META_START v1.0";
    public static final String META_END = "@GRAPH_META_END";

    public enum Format {
        TXT("Мета-код текст (*.txt)", ".txt"),
        JSON("Структурированный JSON (*.json)", ".json"),
        SVG("Векторный SVG (*.svg)", ".svg"),
        PNG("Изображение PNG с мета-кодом (*.png)", ".png"),
        JPEG("Изображение JPEG с мета-кодом (*.jpg)", ".jpg"),
        JAR("Архив JAR с мета-кодом (*.jar)", ".jar");

        private final String description;
        private final String extension;

        Format(String description, String extension) {
            this.description = description;
            this.extension = extension;
        }

        public String getDescription() { return description; }
        public String getExtension() { return extension; }
    }

    // Паттерн BUILDER (Требования FR-3.9.1, FR-3.10.1, FR-3.10.2)
    public interface ExportBuilder {
        void startDocument(int width, int height);
        void buildPoint(double x, double y, Color color, double size);
        void buildCircle(double x, double y, Color color, double radius);
        void buildSquare(double x, double y, Color color, double size);
        void buildPolygon(double[] xs, double[] ys, Color fill, Color border, double borderWidth,
                          boolean hasShadow, double shX, double shY, Color shColor, Double opacity);
        void endDocument();
    }

    // SVG - файл
    public static class SvgFile {
        private final int width;
        private final int height;
        private final List<String> xmlNodes = new ArrayList<>();
        private String embeddedMetaCode = "";

        public SvgFile(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public void addXmlNode(String node) { xmlNodes.add(node); }
        public void setEmbeddedMetaCode(String meta) { this.embeddedMetaCode = meta; }
        public List<String> getXmlNodes() { return Collections.unmodifiableList(xmlNodes); }

        public String toSvgMarkup() {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%d\" height=\"%d\">\n", width, height));
            for (String node : xmlNodes) {
                sb.append("  ").append(node).append("\n");
            }
            if (!embeddedMetaCode.isEmpty()) {
                sb.append("  <metadata>\n<!--\n").append(embeddedMetaCode).append("-->\n  </metadata>\n");
            }
            sb.append("</svg>");
            return sb.toString();
        }
    }

    // Json - файл
    public static class JsonFile {
        private final List<String> entries = new ArrayList<>();
        private String embeddedMetaCode = "";

        public void addObjectEntry(String entry) { entries.add(entry); }
        public void setEmbeddedMetaCode(String meta) { this.embeddedMetaCode = meta; }
        public List<String> getJsonObjects() { return Collections.unmodifiableList(entries); }

        public String toJsonContent() {
            StringBuilder sb = new StringBuilder();
            sb.append("{\n  \"elements\": [\n");
            for (int i = 0; i < entries.size(); i++) {
                sb.append("    ").append(entries.get(i));
                if (i < entries.size() - 1) sb.append(",");
                sb.append("\n");
            }
            sb.append("  ],\n");
            String escapedMeta = embeddedMetaCode.replace("\r", "").replace("\n", "\\n");
            sb.append("  \"metaCode\": \"").append(escapedMeta).append("\"\n}");
            return sb.toString();
        }
    }

    // Свой мета-код
    public static class MetaCodeBuilder implements ExportBuilder {
        private final StringBuilder sb = new StringBuilder();

        @Override
        public void startDocument(int width, int height) {
            sb.setLength(0);
            sb.append(META_START).append("\n");
            sb.append(String.format(Locale.US, "CANVAS|w=%d|h=%d\n", width, height));
        }

        @Override
        public void buildPoint(double x, double y, Color color, double size) {
            sb.append(String.format(Locale.US, "PIXEL|POINT|x=%.2f|y=%.2f|size=%.2f|color=%s\n",
                    x, y, size, encodeColor(color)));
        }

        @Override
        public void buildCircle(double x, double y, Color color, double radius) {
            sb.append(String.format(Locale.US, "PIXEL|CIRCLE|x=%.2f|y=%.2f|radius=%.2f|color=%s\n",
                    x, y, radius, encodeColor(color)));
        }

        @Override
        public void buildSquare(double x, double y, Color color, double size) {
            sb.append(String.format(Locale.US, "PIXEL|SQUARE|x=%.2f|y=%.2f|size=%.2f|color=%s\n",
                    x, y, size, encodeColor(color)));
        }

        @Override
        public void buildPolygon(double[] xs, double[] ys, Color fill, Color border, double borderWidth,
                                 boolean hasShadow, double shX, double shY, Color shColor, Double opacity) {
            StringBuilder pts = new StringBuilder();
            for (int i = 0; i < xs.length; i++) {
                if (i > 0) pts.append(",");
                pts.append(String.format(Locale.US, "%.2f:%.2f", xs[i], ys[i]));
            }
            double alpha = (opacity != null) ? opacity : 1.0;
            sb.append(String.format(Locale.US,
                    "SHAPE|POLYGON|pts=%s|fill=%s|border=%s|bw=%.2f|shadow=%b|shX=%.2f|shY=%.2f|shColor=%s|opacity=%.2f\n",
                    pts, encodeColor(fill), encodeColor(border), borderWidth,
                    hasShadow, shX, shY, encodeColor(shColor), alpha));
        }

        @Override
        public void endDocument() {
            sb.append(META_END).append("\n");
        }

        public String getMetaCode() { return sb.toString(); }
    }

    public static class SvgExportBuilder implements ExportBuilder {
        private SvgFile result;
        private final MetaCodeBuilder metaBuilder = new MetaCodeBuilder();

        @Override
        public void startDocument(int width, int height) {
            result = new SvgFile(width, height);
            metaBuilder.startDocument(width, height);
        }

        @Override
        public void buildPoint(double x, double y, Color color, double size) {
            metaBuilder.buildPoint(x, y, color, size);
            result.addXmlNode(String.format(Locale.US,
                    "<rect x=\"%.2f\" y=\"%.2f\" width=\"%.2f\" height=\"%.2f\" fill=\"%s\"/>",
                    x - size / 2, y - size / 2, size, size, toSvgRgb(color)));
        }

        @Override
        public void buildCircle(double x, double y, Color color, double radius) {
            metaBuilder.buildCircle(x, y, color, radius);
            result.addXmlNode(String.format(Locale.US,
                    "<circle cx=\"%.2f\" cy=\"%.2f\" r=\"%.2f\" fill=\"%s\"/>",
                    x, y, radius, toSvgRgb(color)));
        }

        @Override
        public void buildSquare(double x, double y, Color color, double size) {
            metaBuilder.buildSquare(x, y, color, size);
            result.addXmlNode(String.format(Locale.US,
                    "<rect x=\"%.2f\" y=\"%.2f\" width=\"%.2f\" height=\"%.2f\" fill=\"%s\"/>",
                    x - size / 2, y - size / 2, size, size, toSvgRgb(color)));
        }

        @Override
        public void buildPolygon(double[] xs, double[] ys, Color fill, Color border, double borderWidth,
                                 boolean hasShadow, double shX, double shY, Color shColor, Double opacity) {
            metaBuilder.buildPolygon(xs, ys, fill, border, borderWidth, hasShadow, shX, shY, shColor, opacity);
            StringBuilder pts = new StringBuilder();
            for (int i = 0; i < xs.length; i++) {
                if (i > 0) pts.append(" ");
                pts.append(String.format(Locale.US, "%.2f,%.2f", xs[i], ys[i]));
            }
            result.addXmlNode(String.format(Locale.US,
                    "<polygon points=\"%s\" fill=\"%s\" stroke=\"%s\" stroke-width=\"%.2f\"/>",
                    pts, toSvgRgb(fill), toSvgRgb(border), border != null ? borderWidth : 0.0));
        }

        @Override
        public void endDocument() {
            metaBuilder.endDocument();
            result.setEmbeddedMetaCode(metaBuilder.getMetaCode());
        }

        public SvgFile getResult() { return result; }
    }

    public static class JsonExportBuilder implements ExportBuilder {
        private JsonFile result;
        private final MetaCodeBuilder metaBuilder = new MetaCodeBuilder();

        @Override
        public void startDocument(int width, int height) {
            result = new JsonFile();
            metaBuilder.startDocument(width, height);
        }

        @Override
        public void buildPoint(double x, double y, Color color, double size) {
            metaBuilder.buildPoint(x, y, color, size);
            result.addObjectEntry(String.format(Locale.US,
                    "{\"type\":\"POINT\",\"x\":%.2f,\"y\":%.2f,\"size\":%.2f}", x, y, size));
        }

        @Override
        public void buildCircle(double x, double y, Color color, double radius) {
            metaBuilder.buildCircle(x, y, color, radius);
            result.addObjectEntry(String.format(Locale.US,
                    "{\"type\":\"CIRCLE\",\"x\":%.2f,\"y\":%.2f,\"radius\":%.2f}", x, y, radius));
        }

        @Override
        public void buildSquare(double x, double y, Color color, double size) {
            metaBuilder.buildSquare(x, y, color, size);
            result.addObjectEntry(String.format(Locale.US,
                    "{\"type\":\"SQUARE\",\"x\":%.2f,\"y\":%.2f,\"size\":%.2f}", x, y, size));
        }

        @Override
        public void buildPolygon(double[] xs, double[] ys, Color fill, Color border, double borderWidth,
                                 boolean hasShadow, double shX, double shY, Color shColor, Double opacity) {
            metaBuilder.buildPolygon(xs, ys, fill, border, borderWidth, hasShadow, shX, shY, shColor, opacity);
            result.addObjectEntry(String.format(Locale.US,
                    "{\"type\":\"POLYGON\",\"vertices\":%d,\"shadow\":%b}", xs.length, hasShadow));
        }

        @Override
        public void endDocument() {
            metaBuilder.endDocument();
            result.setEmbeddedMetaCode(metaBuilder.getMetaCode());
        }

        public JsonFile getResult() { return result; }
    }

    // Директор — пошагово обходит слои Drawing независимо от формата
    public static class DrawingExporter {
        public void export(Drawing drawing, ExportBuilder builder) {
            export(drawing, builder, 960, 520);
        }

        public void export(Drawing drawing, ExportBuilder builder, int width, int height) {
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
                Color fill = null;
                Color border = null;
                double bw = 1.0;
                boolean hasShadow = false;
                double shX = 0.0, shY = 0.0;
                Color shColor = null;
                Double opacity = null;

                Shape current = shape;
                while (current instanceof ShapeDecorator dec) {
                    if (dec instanceof FillDecorator f) fill = f.getFillColor();
                    else if (dec instanceof BorderDecorator b) {
                        border = b.getBorderColor();
                        bw = b.getBorderWidth();
                    } else if (dec instanceof ShadowDecorator sh) {
                        hasShadow = true;
                        shX = sh.getOffsetX();
                        shY = sh.getOffsetY();
                        shColor = sh.getShadowColor();
                    } else if (dec instanceof TransparencyDecorator tr) {
                        opacity = tr.getOpacity();
                    }
                    current = dec.getDecoratedShape();
                }

                if (current instanceof Polygon poly) {
                    builder.buildPolygon(poly.getXPoints(), poly.getYPoints(),
                            fill, border, bw, hasShadow, shX, shY, shColor, opacity);
                }
            }

            builder.endDocument();
        }
    }

    // Сохранение и загрузка всех форматов с мета-кодом
    private final DrawingExporter exporter = new DrawingExporter();

    public DrawingExporter getExporter() { return exporter; }

    public void save(Drawing drawing, File file, Format format) throws IOException {
        if (drawing == null || file == null || format == null) {
            throw new IllegalArgumentException("Параметры сохранения не могут быть null");
        }

        MetaCodeBuilder metaBuilder = new MetaCodeBuilder();
        exporter.export(drawing, metaBuilder);
        String metaCode = metaBuilder.getMetaCode();

        switch (format) {
            case TXT -> Files.writeString(file.toPath(), metaCode, StandardCharsets.UTF_8);

            case SVG -> {
                SvgExportBuilder svgBuilder = new SvgExportBuilder();
                exporter.export(drawing, svgBuilder);
                Files.writeString(file.toPath(), svgBuilder.getResult().toSvgMarkup(), StandardCharsets.UTF_8);
            }

            case JSON -> {
                JsonExportBuilder jsonBuilder = new JsonExportBuilder();
                exporter.export(drawing, jsonBuilder);
                Files.writeString(file.toPath(), jsonBuilder.getResult().toJsonContent(), StandardCharsets.UTF_8);
            }

            case PNG, JPEG -> saveRasterWithAppendedMetaCode(drawing, file, format == Format.PNG ? "png" : "jpg", metaCode);

            case JAR -> saveJarWithMetaCode(file, metaCode);
        }
    }

    public void save(Drawing drawing, File file) throws IOException {
        String name = file.getName().toLowerCase();
        Format detected = Format.TXT;
        if (name.endsWith(".svg")) detected = Format.SVG;
        else if (name.endsWith(".json")) detected = Format.JSON;
        else if (name.endsWith(".png")) detected = Format.PNG;
        else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) detected = Format.JPEG;
        else if (name.endsWith(".jar")) detected = Format.JAR;
        save(drawing, file, detected);
    }

    // Записывает настоящее изображение PNG/JPEG, а в конец файла дописывает мета-код
    private void saveRasterWithAppendedMetaCode(Drawing drawing, File file, String imgType, String metaCode) throws IOException {
        BufferedImage image = renderToBufferedImage(drawing, 960, 520);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            ImageIO.write(image, imgType, fos);
            fos.write(("\n" + metaCode).getBytes(StandardCharsets.UTF_8));
            fos.flush();
        }
    }

    // Записывает JAR-архив с файлом метаданных внутри и добавочным мета-кодом
    private void saveJarWithMetaCode(File file, String metaCode) throws IOException {
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().putValue("Manifest-Version", "1.0");
        manifest.getMainAttributes().putValue("Created-By", "GraphEditor-CustomMeta");
        try (FileOutputStream fos = new FileOutputStream(file);
             JarOutputStream jos = new JarOutputStream(fos, manifest)) {
            JarEntry entry = new JarEntry("META-INF/drawing.meta");
            jos.putNextEntry(entry);
            jos.write(metaCode.getBytes(StandardCharsets.UTF_8));
            jos.closeEntry();
            jos.finish();
            fos.write(("\n" + metaCode).getBytes(StandardCharsets.UTF_8));
        }
    }

    // Универсальное чтение: извлекает мета-код из любого формата
    public Drawing load(File file) throws IOException {
        if (file == null || !file.exists()) {
            throw new FileNotFoundException("Файл не найден: " + file);
        }

        byte[] rawBytes = Files.readAllBytes(file.toPath());
        String content = new String(rawBytes, StandardCharsets.UTF_8);
        content = content.replace("\\n", "\n");

        int startIdx = content.indexOf(META_START);
        int endIdx = content.indexOf(META_END);

        if (startIdx == -1 || endIdx == -1 || endIdx <= startIdx) {
            throw new IOException("Файл поврежден или не содержит мета-кода GraphEditor (" + META_START + ")");
        }

        String metaBlock = content.substring(startIdx + META_START.length(), endIdx).trim();
        return parseCustomMetaCode(metaBlock);
    }

    // Парсер мета-кода
    private Drawing parseCustomMetaCode(String metaBlock) throws IOException {
        Drawing drawing = new Drawing();
        String[] lines = metaBlock.split("\n");

        try {
            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("CANVAS|")) continue;

                String[] tokens = line.split("\\|");
                String category = tokens[0];
                String kind = tokens[1];

                if ("PIXEL".equals(category)) {
                    double x = Double.parseDouble(getVal(tokens, "x"));
                    double y = Double.parseDouble(getVal(tokens, "y"));
                    Color color = decodeColor(getVal(tokens, "color"));

                    switch (kind) {
                        case "POINT" -> drawing.addObject(new Point(x, y, color, Double.parseDouble(getVal(tokens, "size"))));
                        case "CIRCLE" -> drawing.addObject(new Circle(x, y, color, Double.parseDouble(getVal(tokens, "radius"))));
                        case "SQUARE" -> drawing.addObject(new Square(x, y, color, Double.parseDouble(getVal(tokens, "size"))));
                        default -> throw new IOException("Неизвестный тип пикселя: " + kind);
                    }
                } else if ("SHAPE".equals(category) && "POLYGON".equals(kind)) {
                    String[] ptPairs = getVal(tokens, "pts").split(",");
                    double[] xs = new double[ptPairs.length];
                    double[] ys = new double[ptPairs.length];
                    for (int i = 0; i < ptPairs.length; i++) {
                        String[] xy = ptPairs[i].split(":");
                        xs[i] = Double.parseDouble(xy[0]);
                        ys[i] = Double.parseDouble(xy[1]);
                    }

                    Shape shape = new Polygon(xs, ys);

                    Color fill = decodeColor(getVal(tokens, "fill"));
                    if (fill != null) {
                        shape = new FillDecorator(shape, fill);
                    }

                    Color border = decodeColor(getVal(tokens, "border"));
                    double bw = Double.parseDouble(getVal(tokens, "bw"));
                    if (border != null) {
                        shape = new BorderDecorator(shape, border, bw);
                    }

                    boolean hasShadow = Boolean.parseBoolean(getVal(tokens, "shadow"));
                    if (hasShadow) {
                        double shX = Double.parseDouble(getVal(tokens, "shX"));
                        double shY = Double.parseDouble(getVal(tokens, "shY"));
                        Color shColor = decodeColor(getVal(tokens, "shColor"));
                        shape = new ShadowDecorator(shape, shX, shY, shColor != null ? shColor : Color.GRAY);
                    }

                    double opacity = Double.parseDouble(getVal(tokens, "opacity"));
                    if (opacity < 0.999) {
                        shape = new TransparencyDecorator(shape, opacity);
                    }

                    drawing.addObject(shape);
                } else {
                    throw new IOException("Неизвестная инструкция мета-кода: " + line);
                }
            }
            return drawing;
        } catch (Exception e) {
            throw new IOException("Ошибка чтения мета-кода: " + e.getMessage(), e);
        }
    }

    private static String getVal(String[] tokens, String key) throws IOException {
        String prefix = key + "=";
        for (int i = 2; i < tokens.length; i++) {
            if (tokens[i].startsWith(prefix)) {
                return tokens[i].substring(prefix.length());
            }
        }
        throw new IOException("Отсутствует параметр мета-кода: " + key);
    }

    private static String encodeColor(Color c) {
        if (c == null) return "NONE";
        return String.format(Locale.US, "%.4f,%.4f,%.4f,%.4f",
                c.getRed(), c.getGreen(), c.getBlue(), c.getOpacity());
    }

    private static Color decodeColor(String str) {
        if (str == null || "NONE".equals(str)) return null;
        String[] rgba = str.split(",");
        return new Color(
                Double.parseDouble(rgba[0]),
                Double.parseDouble(rgba[1]),
                Double.parseDouble(rgba[2]),
                Double.parseDouble(rgba[3])
        );
    }

    private static String toSvgRgb(Color c) {
        if (c == null) return "none";
        return String.format("rgb(%d,%d,%d)",
                (int) (c.getRed() * 255), (int) (c.getGreen() * 255), (int) (c.getBlue() * 255));
    }

    private BufferedImage renderToBufferedImage(Drawing drawing, int width, int height) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = img.createGraphics();
        g2d.setColor(java.awt.Color.WHITE);
        g2d.fillRect(0, 0, width, height);

        for (Pixel p : drawing.getPixels()) {
            g2d.setColor(toAwtColor(p.getColor()));
            if (p instanceof Point pt) {
                int s = (int) Math.max(1, pt.getSize());
                g2d.fillRect((int) (pt.getX() - s / 2.0), (int) (pt.getY() - s / 2.0), s, s);
            } else if (p instanceof Circle c) {
                int r = (int) c.getRadius();
                g2d.fillOval((int) (c.getX() - r), (int) (c.getY() - r), r * 2, r * 2);
            } else if (p instanceof Square sq) {
                int s = (int) sq.getSize();
                g2d.fillRect((int) (sq.getX() - s / 2.0), (int) (sq.getY() - s / 2.0), s, s);
            }
        }

        for (Shape s : drawing.getShapes()) {
            double[] xs = s.getXPoints();
            double[] ys = s.getYPoints();
            int n = s.getVertexCount();
            int[] ix = new int[n];
            int[] iy = new int[n];
            for (int i = 0; i < n; i++) {
                ix[i] = (int) xs[i];
                iy[i] = (int) ys[i];
            }

            Shape cur = s;
            Color fill = null, border = null;
            float bw = 1.0f;
            while (cur instanceof ShapeDecorator dec) {
                if (dec instanceof FillDecorator f) fill = f.getFillColor();
                else if (dec instanceof BorderDecorator b) {
                    border = b.getBorderColor();
                    bw = (float) b.getBorderWidth();
                }
                cur = dec.getDecoratedShape();
            }

            if (fill != null) {
                g2d.setColor(toAwtColor(fill));
                g2d.fillPolygon(ix, iy, n);
            }
            if (border != null) {
                g2d.setColor(toAwtColor(border));
                g2d.setStroke(new BasicStroke(bw));
                g2d.drawPolygon(ix, iy, n);
            }
        }

        g2d.dispose();
        return img;
    }

    private static java.awt.Color toAwtColor(Color c) {
        if (c == null) return java.awt.Color.BLACK;
        return new java.awt.Color((float) c.getRed(), (float) c.getGreen(), (float) c.getBlue(), (float) c.getOpacity());
    }
}