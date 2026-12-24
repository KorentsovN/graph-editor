package memento;

import model.Drawing;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Опекун (Caretaker) истории снимков для Undo / Redo.
 */
public class MementoHistory {
    private final Deque<Memento> undoStack = new ArrayDeque<>();
    private final Deque<Memento> redoStack = new ArrayDeque<>();

    public void saveState(Drawing current) {
        undoStack.push(new Memento(current));
        redoStack.clear();
    }

    public Drawing undo(Drawing current) {
        if (undoStack.isEmpty()) return null;
        redoStack.push(new Memento(current));
        return undoStack.pop().restore();
    }

    public Drawing redo(Drawing current) {
        if (redoStack.isEmpty()) return null;
        undoStack.push(new Memento(current));
        return redoStack.pop().restore();
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }
    public int getUndoSize() { return undoStack.size(); }
    public int getRedoSize() { return redoStack.size(); }
}
