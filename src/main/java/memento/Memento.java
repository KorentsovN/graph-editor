package memento;

import model.Drawing;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

/**
 * Хранитель (Memento): снимок состояния всего рисунка через сериализацию.
 */
public class Memento {
    private final byte[] serializedDrawing;

    public Memento(Drawing drawing) {
        if (drawing == null) {
            throw new IllegalArgumentException("Drawing не может быть null");
        }
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(drawing);
            this.serializedDrawing = bos.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось сохранить снимок рисунка", e);
        }
    }

    public Drawing restore() {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(serializedDrawing);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            return (Drawing) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Не удалось восстановить снимок рисунка", e);
        }
    }
}
