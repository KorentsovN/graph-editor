package storage;

import model.Drawing;

import java.io.*;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class DrawingStorage {

    public enum Format {
        STANDARD_BINARY("Java Binary (*.ser)", ".ser"),
        COMPRESSED_GZIP("Compressed Drawing (*.gzd)", ".gzd");

        private final String description;
        private final String extension;

        Format(String description, String extension) {
            this.description = description;
            this.extension = extension;
        }

        public String getDescription() { return description; }
        public String getExtension() { return extension; }
    }

    public void save(Drawing drawing, File file, Format format) throws IOException {
        if (drawing == null) throw new IllegalArgumentException("Drawing не может быть null");
        if (file == null) throw new IllegalArgumentException("Файл не может быть null");
        if (format == null) throw new IllegalArgumentException("Формат не может быть null");

        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStream wrappedOut = (format == Format.COMPRESSED_GZIP) ? new GZIPOutputStream(fos) : fos;
             ObjectOutputStream oos = new ObjectOutputStream(wrappedOut)) {
            oos.writeObject(drawing);
            oos.flush();
        }
    }

    public void save(Drawing drawing, File file) throws IOException {
        Format detected = file.getName().endsWith(".gzd") ? Format.COMPRESSED_GZIP : Format.STANDARD_BINARY;
        save(drawing, file, detected);
    }

    public Drawing load(File file) throws IOException {
        if (file == null || !file.exists()) {
            throw new FileNotFoundException("Файл не найден: " + file);
        }
        boolean isGzip = file.getName().endsWith(".gzd");
        try (FileInputStream fis = new FileInputStream(file);
             InputStream wrappedIn = isGzip ? new GZIPInputStream(fis) : fis;
             ObjectInputStream ois = new ObjectInputStream(wrappedIn)) {

            Object obj = ois.readObject();
            if (!(obj instanceof Drawing drawing)) {
                throw new IOException("Некорректный формат содержимого файла");
            }
            return drawing;
        } catch (ClassNotFoundException | RuntimeException e) {
            throw new IOException("Ошибка чтения поврежденного или некорректного файла: " + e.getMessage(), e);
        }
    }
}