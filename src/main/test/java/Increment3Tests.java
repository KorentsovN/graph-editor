import command.*;
import decorator.*;
import factory.PixelFactory;
import factory.PixelFactory.ToolType;
import javafx.scene.paint.Color;
import model.*;
import model.vector.Polygon;
import model.vector.Shape;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import storage.DrawingStorage;
import storage.DrawingStorage.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class Increment3Tests {
    private Drawing drawing;
    private CommandHistory history;
    private DrawingStorage storage;
    private PixelFactory pixelFactory;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        drawing = new Drawing();
        history = new CommandHistory();
        storage = new DrawingStorage();
        pixelFactory = new PixelFactory();
    }

    @Test
    @DisplayName("FR-3.10.1: Генерация разных продуктов SvgFile и JsonFile без общей иерархии")
    void testBuilderPolymorphicProducts() {
        drawing.addObject(new Point(10, 20, Color.RED, 4.0));
        drawing.addObject(new FillDecorator(new Polygon(new double[]{0, 30, 15}, new double[]{0, 0, 30}), Color.BLUE));

        SvgExportBuilder svgBuilder = new SvgExportBuilder();
        JsonExportBuilder jsonBuilder = new JsonExportBuilder();

        storage.getExporter().export(drawing, svgBuilder);
        storage.getExporter().export(drawing, jsonBuilder);

        SvgFile svg = svgBuilder.getResult();
        JsonFile json = jsonBuilder.getResult();

        assertEquals(Object.class, svg.getClass().getSuperclass());
        assertEquals(Object.class, json.getClass().getSuperclass());
        assertTrue(svg.toSvgMarkup().contains(DrawingStorage.META_START));
        assertTrue(json.toJsonContent().contains(DrawingStorage.META_START));
    }

    @Test
    @DisplayName("FR-3.10.2: Пошаговая сборка файла экспортером")
    void testStepByStepExport() {
        drawing.addObject(new Point(5, 5, Color.BLACK));
        drawing.addObject(new Circle(15, 15, Color.RED, 6));
        drawing.addObject(new Polygon(new double[]{0, 20, 10}, new double[]{0, 0, 20}));

        List<String> steps = new ArrayList<>();
        ExportBuilder traceBuilder = new ExportBuilder() {
            @Override public void startDocument(int w, int h) { steps.add("START"); }
            @Override public void buildPoint(double x, double y, Color c, double s) { steps.add("POINT"); }
            @Override public void buildCircle(double x, double y, Color c, double r) { steps.add("CIRCLE"); }
            @Override public void buildSquare(double x, double y, Color c, double s) { steps.add("SQUARE"); }
            @Override public void buildPolygon(double[] xs, double[] ys, Color f, Color b, double bw,
                                               boolean sh, double sx, double sy, Color sc, Double op) { steps.add("POLYGON"); }
            @Override public void endDocument() { steps.add("END"); }
        };

        storage.getExporter().export(drawing, traceBuilder);
        assertEquals(List.of("START", "POINT", "CIRCLE", "POLYGON", "END"), steps);
    }

    @Test
    @DisplayName("Собственный мета-код: сохранение и полное восстановление для TXT, JSON, SVG, PNG, JPG, JAR")
    void testSaveAndLoadAllSixFormatsWithCustomMetaCode() throws IOException {
        Point savedPoint = new Point(15.5, 25.5, Color.CRIMSON, 4.0);
        double[] xs = {10.0, 60.0, 35.0};
        double[] ys = {10.0, 10.0, 70.0};
        Shape decoratedPoly = new ShadowDecorator(
                new BorderDecorator(
                        new FillDecorator(new Polygon(xs, ys), Color.CORNFLOWERBLUE),
                        Color.DARKGREEN, 3.5),
                7.0, 9.0, Color.GRAY);

        drawing.addObject(savedPoint);
        drawing.addObject(decoratedPoly);

        for (Format fmt : Format.values()) {
            File file = tempDir.resolve("test_drawing" + fmt.getExtension()).toFile();
            storage.save(drawing, file, fmt);
            assertTrue(file.exists() && file.length() > 0, "Файл должен быть создан: " + fmt);

            Drawing restored = storage.load(file);
            assertEquals(2, restored.getTotalObjectCount(), "Количество объектов должно совпадать для " + fmt);

            Pixel p = restored.getPixels().get(0);
            assertEquals(15.5, p.getX(), 1e-2);
            assertEquals(25.5, p.getY(), 1e-2);

            Shape s = restored.getShapes().get(0);
            assertArrayEquals(xs, s.getXPoints(), 1e-2);
            assertInstanceOf(ShadowDecorator.class, s);
        }
    }

    @Test
    @DisplayName("T3-21 – T3-25: Проверка Undo / Redo")
    void testUndoRedo() {
        Pixel p1 = new Point(10, 10, Color.RED);
        history.executeCommand(new CreateObjectCommand(drawing, p1));
        assertEquals(1, drawing.getTotalObjectCount());

        history.undo();
        assertEquals(0, drawing.getTotalObjectCount());

        history.redo();
        assertEquals(1, drawing.getTotalObjectCount());
    }

    @Test
    @DisplayName("T3-13 / AT3-09: Ошибка при открытии файла без мета-кода")
    void testCorruptedFileThrowsIOException() throws IOException {
        Path badFile = tempDir.resolve("corrupted.png");
        Files.writeString(badFile, "RANDOM_BYTES_WITHOUT_META_HEADER");

        assertThrows(IOException.class, () -> storage.load(badFile.toFile()));
    }
}