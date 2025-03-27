package com.yada.command;

public interface UndoableCommand {
    void execute();
    void undo();
}