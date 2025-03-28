package com.yada.command;

public interface Command {
    void execute();
    void undo();
}