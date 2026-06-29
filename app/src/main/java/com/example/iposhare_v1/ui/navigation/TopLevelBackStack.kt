package com.example.iposhare_v1.ui.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.navigation3.runtime.NavKey

class TopLevelBackStack<T : NavKey>(startKey: T) {
    private val topLevelStacks = linkedMapOf<T, SnapshotStateList<T>>(
        startKey to mutableStateListOf(startKey)
    )

    var topLevelKey by mutableStateOf(startKey)
        private set

    val backStack = mutableStateListOf(startKey)

    fun addTopLevel(key: T) {
        val existingStack = topLevelStacks.remove(key)
        topLevelStacks[key] = existingStack ?: mutableStateListOf(key)
        topLevelKey = key
        updateBackStack()
    }

    fun add(key: T) {
        topLevelStacks[topLevelKey]?.add(key)
        updateBackStack()
    }

    fun replaceLast(key: T) {
        val currentStack = topLevelStacks[topLevelKey] ?: return
        if (currentStack.size <= 1) {
            currentStack.add(key)
        } else {
            currentStack[currentStack.lastIndex] = key
        }
        updateBackStack()
    }

    fun removeLast() {
        if (backStack.size <= 1) return

        val removedKey = topLevelStacks[topLevelKey]?.removeLastOrNull()
        topLevelStacks.remove(removedKey)
        topLevelKey = topLevelStacks.keys.last()
        updateBackStack()
    }

    private fun updateBackStack() {
        backStack.clear()
        backStack.addAll(topLevelStacks.flatMap { it.value })
    }
}
