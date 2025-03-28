package com.yada.command;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.List;

public class CommandManagerTest {

    private CommandManager commandManager;
    private Command mockCommand1;
    private Command mockCommand2;
    
    @BeforeEach
    public void setUp() {
        commandManager = new CommandManager();
        
        // Create mock commands
        mockCommand1 = mock(Command.class);
        mockCommand2 = mock(Command.class);
    }
    
    @Test
    public void testExecuteCommand() {
        // Execute a command
        commandManager.executeCommand(mockCommand1);
        
        // Verify that execute was called on the command
        verify(mockCommand1).execute();
        
        // Verify that the command was added to the history
        assertTrue(commandManager.canUndo(), "Should be able to undo after executing a command");
    }
    
    @Test
    public void testUndoCommand() {
        // Execute commands
        commandManager.executeCommand(mockCommand1);
        commandManager.executeCommand(mockCommand2);
        
        // Undo the last command
        commandManager.undoLastCommand();
        
        // Verify that undo was called on the second command only
        verify(mockCommand1, never()).undo();
        verify(mockCommand2).undo();
        
        // Should still be able to undo the first command
        assertTrue(commandManager.canUndo(), "Should still be able to undo first command");
        
        // Undo the first command
        commandManager.undoLastCommand();
        verify(mockCommand1).undo();
        
        // Should not be able to undo anymore
        assertFalse(commandManager.canUndo(), "Should not be able to undo after undoing all commands");
    }
    
    @Test
    public void testUndoEmptyHistory() {
        // Try to undo when no commands have been executed
        assertFalse(commandManager.canUndo(), "Should not be able to undo with empty history");
        
        // This should not throw an exception
        commandManager.undoLastCommand();
        
        // No command's undo should be called
        verify(mockCommand1, never()).undo();
        verify(mockCommand2, never()).undo();
    }
    
    @Test
    public void testCommandExecutionOrder() {
        // Use real Command implementations for this test
        List<String> executionLog = new ArrayList<>();
        
        Command command1 = new TestCommand(executionLog, "Command1");
        Command command2 = new TestCommand(executionLog, "Command2");
        
        commandManager.executeCommand(command1);
        commandManager.executeCommand(command2);
        
        assertEquals(2, executionLog.size(), "Both commands should be executed");
        assertEquals("Execute: Command1", executionLog.get(0), "First command should execute first");
        assertEquals("Execute: Command2", executionLog.get(1), "Second command should execute second");
        
        // Clear the log for undo testing
        executionLog.clear();
        
        commandManager.undoLastCommand();
        commandManager.undoLastCommand();
        
        assertEquals(2, executionLog.size(), "Both commands should be undone");
        assertEquals("Undo: Command2", executionLog.get(0), "Second command should be undone first");
        assertEquals("Undo: Command1", executionLog.get(1), "First command should be undone second");
    }
    
    @Test
    public void testClearHistory() {
        // Execute commands
        commandManager.executeCommand(mockCommand1);
        commandManager.executeCommand(mockCommand2);
        
        // Clear the history
        commandManager.clearHistory();
        
        // Should not be able to undo anymore
        assertFalse(commandManager.canUndo(), "Should not be able to undo after clearing history");
        
        // Trying to undo should not call undo on any command
        commandManager.undoLastCommand();
        verify(mockCommand1, never()).undo();
        verify(mockCommand2, never()).undo();
    }
    
    // Helper test command class for testing execution order
    private static class TestCommand implements Command {
        private final List<String> log;
        private final String name;
        
        public TestCommand(List<String> log, String name) {
            this.log = log;
            this.name = name;
        }
        
        @Override
        public void execute() {
            log.add("Execute: " + name);
        }
        
        @Override
        public void undo() {
            log.add("Undo: " + name);
        }
    }
}