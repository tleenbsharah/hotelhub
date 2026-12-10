package command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

import audit.AuditLog;
import exception.UndoNotAllowedException;

/** Invoker: runs commands and keeps multi-level undo / redo stacks. */
public class CommandHistory {

    private final AuditLog audit;
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();

    public CommandHistory(AuditLog audit) {
        this.audit = Objects.requireNonNull(audit);
    }

    public void execute(Command command) {
        command.execute();                    // if it throws, nothing is recorded
        undoStack.push(command);
        redoStack.clear();                    // a new action ends the redo chain
        audit.record("COMMAND executed: " + command.describe());
    }

    public String undo() {
        Command command = undoStack.peek();
        if (command == null) {
            throw new UndoNotAllowedException("Nothing to undo");
        }
        try {
            command.undo();
        } catch (RuntimeException e) {
            undoStack.pop();                  // it can never be undone, do not block older commands
            audit.record("UNDO refused: " + command.describe() + " -> " + e.getMessage());
            throw e;
        }
        undoStack.pop();
        redoStack.push(command);
        audit.record("UNDO: " + command.describe());
        return command.describe();
    }

    public String redo() {
        Command command = redoStack.peek();
        if (command == null) {
            throw new UndoNotAllowedException("Nothing to redo");
        }
        try {
            command.execute();
        } catch (RuntimeException e) {
            redoStack.pop();
            audit.record("REDO refused: " + command.describe() + " -> " + e.getMessage());
            throw e;
        }
        redoStack.pop();
        undoStack.push(command);
        audit.record("REDO: " + command.describe());
        return command.describe();
    }

    public boolean canUndo() { return !undoStack.isEmpty(); }
    public boolean canRedo() { return !redoStack.isEmpty(); }
}
