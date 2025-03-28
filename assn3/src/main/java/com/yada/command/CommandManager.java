package com.yada.command;

import java.util.Stack;

public class CommandManager {
    private Stack<Command> commandHistory = new Stack<>();
    private Stack<Command> redoStack = new Stack<>();
    
    public void executeCommand(Command command) {
        command.execute();
        commandHistory.push(command);
        redoStack.clear();
    }
    
    public void undo() {
        if (!commandHistory.isEmpty()) {
            Command command = commandHistory.pop();
            command.undo();
            redoStack.push(command);
        }
    }
    
    // Convenience method as expected by tests
    public void undoLastCommand() {
        undo();
    }
    
    public void redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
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