package dungeonforge.commands;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class CommandHistory {

    public static final int DEFAULT_MAX_UNDO = 20;

    private final int maxUndoSize;
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final List<Command> replayLog = new ArrayList<>();

    public CommandHistory() {
        this(DEFAULT_MAX_UNDO);
    }

    public CommandHistory(int maxUndoSize) {
        this.maxUndoSize = Math.max(1, maxUndoSize);
    }

    public void push(Command command) {
        if (command == null) return;
        replayLog.add(command);
        if (!command.isUndoable()) return;

        if (undoStack.size() >= maxUndoSize) {
            undoStack.removeFirst();
        }
        undoStack.addLast(command);
    }

    public boolean undoLast() {
        if (undoStack.isEmpty()) {
            return false;
        }
        Command last = undoStack.removeLast();
        last.undo();
        return true;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public int undoSize() {
        return undoStack.size();
    }

    public List<Command> getReplayLog() {
        return Collections.unmodifiableList(replayLog);
    }

    public void clearUndo() {
        undoStack.clear();
    }
}