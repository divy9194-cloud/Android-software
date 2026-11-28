package com.example.mylauncher.data

import java.util.UUID

object LauncherLayoutOps {

    fun itemAt(
        items: List<HomeItem>,
        page: Int,
        row: Int,
        col: Int
    ): HomeItem? {
        return items.find {
            it.page == page && it.row == row && it.col == col
        }
    }

    fun moveItem(
        items: List<HomeItem>,
        itemId: String,
        page: Int,
        row: Int,
        col: Int
    ): List<HomeItem> {
        val source = items.find { it.id == itemId } ?: return items
        val target = itemAt(items, page, row, col)

        if (target == null) {
            return items.map {
                if (it.id == itemId) {
                    it.copy(page = page, row = row, col = col)
                } else {
                    it
                }
            }
        }

        if (target.id == itemId) return items

        return items.map {
            when {
                it.id == itemId -> it.copy(
                    page = target.page,
                    row = target.row,
                    col = target.col
                )

                it.id == target.id -> it.copy(
                    page = source.page,
                    row = source.row,
                    col = source.col
                )

                else -> it
            }
        }
    }

    fun mergeIntoFolder(
        items: List<HomeItem>,
        sourceId: String,
        targetId: String
    ): List<HomeItem> {
        val source = items.find { it.id == sourceId } ?: return items
        val target = items.find { it.id == targetId } ?: return items

        val sourcePackage = source.packageName ?: return items

        return when (target.type) {
            "FOLDER" -> items.mapNotNull { item ->
                when {
                    item.id == sourceId -> null
                    item.id == targetId -> item.copy(
                        children = item.children + sourcePackage
                    )

                    else -> item
                }
            }

            else -> {
                val targetPackage = target.packageName ?: return items

                val folder = HomeItem(
                    id = "folder-${UUID.randomUUID()}",
                    type = "FOLDER",
                    page = target.page,
                    row = target.row,
                    col = target.col,
                    label = "Folder",
                    children = listOf(targetPackage, sourcePackage)
                )

                items.filter { it.id != sourceId && it.id != targetId } + folder
            }
        }
    }

    fun addToFolder(
        items: List<HomeItem>,
        folderId: String,
        packageName: String
    ): List<HomeItem> {
        val folder = items.find { it.id == folderId } ?: return items

        return items.mapNotNull { item ->
            when {
                item.id == folderId -> item.copy(
                    children = item.children + packageName
                )

                item.packageName == packageName -> null
                else -> item
            }
        }
    }

    fun removeFromFolder(
        items: List<HomeItem>,
        folderId: String,
        packageName: String
    ): List<HomeItem> {
        return items
            .map {
                if (it.id == folderId) {
                    it.copy(children = it.children - packageName)
                } else {
                    it
                }
            }
            .filter {
                it.type != "FOLDER" || it.children.isNotEmpty()
            }
    }

    fun renameFolder(
        items: List<HomeItem>,
        folderId: String,
        newName: String
    ): List<HomeItem> {
        return items.map {
            if (it.id == folderId) {
                it.copy(label = newName)
            } else {
                it
            }
        }
    }

    fun moveInFolder(
        items: List<HomeItem>,
        folderId: String,
        packageName: String,
        direction: Int
    ): List<HomeItem> {
        return items.map { item ->
            if (item.id != folderId) return@map item

            val index = item.children.indexOf(packageName)
            val newIndex = index + direction

            if (index == -1 || newIndex < 0 || newIndex >= item.children.size) {
                return@map item
            }

            val children = item.children.toMutableList()
            val moved = children.removeAt(index)
            children.add(newIndex, moved)

            item.copy(children = children)
        }
    }

    fun firstFreeCell(
        items: List<HomeItem>,
        gridSize: Int,
        startPage: Int = 0
    ): Pair<Int, Pair<Int, Int>> {
        var page = startPage

        while (true) {
            for (row in 0 until gridSize) {
                for (col in 0 until gridSize) {
                    if (itemAt(items, page, row, col) == null) {
                        return page to (row to col)
                    }
                }
            }
            page++
        }
    }
}
