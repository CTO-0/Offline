package com.offlinecodefixer.ui.main

class UndoRedoManager(private val maxHistory: Int = 50) {
    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()

    fun recordBeforeChange(current: String) {
        if (undoStack.lastOrNull() == current) return
        if (undoStack.size >= maxHistory) undoStack.removeFirst()
        undoStack.addLast(current)
        redoStack.clear()
    }

    fun canUndo(): Boolean = undoStack.isNotEmpty()
    fun canRedo(): Boolean = redoStack.isNotEmpty()

    fun undo(current: String): String? {
        if (undoStack.isEmpty()) return null
        redoStack.addLast(current)
        return undoStack.removeLast()
    }

    fun redo(current: String): String? {
        if (redoStack.isEmpty()) return null
        undoStack.addLast(current)
        return redoStack.removeLast()
    }

    fun clear() { undoStack.clear(); redoStack.clear() }
}
