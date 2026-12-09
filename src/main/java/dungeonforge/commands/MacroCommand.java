package dungeonforge.commands;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;

public class MacroCommand implements Command {

    private final String description;
    private final List<Command> children;

    public MacroCommand(String description, List<Command> children) {
        this.description = description == null ? "macro" : description;
        this.children = children == null
                ? new ArrayList<>()
                : new ArrayList<>(children);
    }

    public List<Command> getChildren() {
        return Collections.unmodifiableList(children);
    }

    @Override
    public void execute() {
        for (Command cmd : children) {
            cmd.execute();
        }
    }

    @Override
    public void undo() {
        ListIterator<Command> it = children.listIterator(children.size());
        while (it.hasPrevious()) {
            it.previous().undo();
        }
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public boolean isUndoable() {
        for (Command cmd : children) {
            if (cmd.isUndoable()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean endsTurn() {
        for (Command cmd : children) {
            if (cmd.endsTurn()) {
                return true;
            }
        }
        return false;
    }
}