package com.yada.command;

import java.util.Stack;

public class CommandManager {
    private Stack<UndoableCommand> commandHistory = new Stack<>();
    private Stack<UndoableCommand> redoStack = new Stack<>();

    public void executeCommand(UndoableCommand command) {
        command.execute();
        commandHistory.push(command);
        redoStack.clear(); // Clear redo stack when a new command is executed
    }

    public void undo() {
        if (!commandHistory.isEmpty()) {
            UndoableCommand command = commandHistory.pop();
            command.undo();
            redoStack.push(command);
        }
    }

    public void redo() {
        if (!redoStack.isEmpty()) {
            UndoableCommand command = redoStack.pop();
            command.execute();
            commandHistory.push(command);
        }
    }

    public void clearHistory() {
        commandHistory.clear();
        redoStack.clear();
    }

    public boolean canUndo() {
        return !commandHistory.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }
}