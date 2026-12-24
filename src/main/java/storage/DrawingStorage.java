package storage;

import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import model.Drawing;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;

/**
 * Простая подсистема сохранения и загрузки рисунка (Java-сериализация .ser и экспорт в PNG).
 */
public class DrawingStorage {

    public void save(Drawing drawing, File file) throws IOException {
        if (drawing == null || file == null) {
            throw new IllegalArgumentException("Параметры сохранения не могут быть null");
        }
        try (FileOutputStream fos = new FileOutputStream(file);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {
            oos.writeObject(drawing);
        }
    }

    public Drawing load(File file) throws IOException {
        if (file == null || !file.exists()) {
            throw new FileNotFoundException("Файл не найден: " + file);
        }
        try (FileInputStream fis = new FileInputStream(file);
             ObjectInputStream ois = new ObjectInputStream(fis)) {
            return (Drawing) ois.readObject();
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new IOException("Файл поврежден или имеет неверный формат: " + e.getMessage(), e);
        }
    }

    public void exportPng(Canvas canvas, File file) throws IOException {
        if (canvas == null || file == null) {
            throw new IllegalArgumentException("Canvas и файл не могут быть null");
        }
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        WritableImage snapshot = canvas.snapshot(params, null);

        int width = (int) snapshot.getWidth();
        int height = (int) snapshot.getHeight();
        BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        PixelReader reader = snapshot.getPixelReader();
        int[] pixels = new int[width * height];
        reader.getPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), pixels, 0, width);
        bufferedImage.setRGB(0, 0, width, height, pixels, 0, width);

        if (!ImageIO.write(bufferedImage, "png", file)) {
            throw new IOException("Формат PNG не поддерживается ImageIO");
        }
    }
}
