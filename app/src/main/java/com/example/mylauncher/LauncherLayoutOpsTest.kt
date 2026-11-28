package com.example.mylauncher

import com.example.mylauncher.data.HomeItem
import com.example.mylauncher.data.LauncherLayoutOps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LauncherLayoutOpsTest {

    @Test
    fun `moving app to empty cell updates position`() {
        val items = listOf(
            HomeItem(
                id = "app-1",
                type = "APP",
                packageName = "com.test.app",
                page = 0,
                row = 0,
                col = 0
            )
        )

        val updated = LauncherLayoutOps.moveItem(
            items = items,
            itemId = "app-1",
            page = 0,
            row = 1,
            col = 1
        )

        assertEquals(1, updated.first().row)
        assertEquals(1, updated.first().col)
    }

    @Test
    fun `dropping app onto app creates folder`() {
        val items = listOf(
            HomeItem(
                id = "app-1",
                type = "APP",
                packageName = "com.test.one",
                page = 0,
                row = 0,
                col = 0
            ),
            HomeItem(
                id = "app-2",
                type = "APP",
                packageName = "com.test.two",
                page = 0,
                row = 0,
                col = 1
            )
        )

        val updated = LauncherLayoutOps.mergeIntoFolder(
            items = items,
            sourceId = "app-1",
            targetId = "app-2"
        )

        val folder = updated.first { it.type == "FOLDER" }

        assertEquals(
            listOf("com.test.two", "com.test.one"),
            folder.children
        )

        assertNull(updated.find { it.id == "app-1" })
        assertNull(updated.find { it.id == "app-2" })
    }

    @Test
    fun `adding app to existing folder removes standalone app`() {
        val items = listOf(
            HomeItem(
                id = "folder-1",
                type = "FOLDER",
                page = 0,
                row = 0,
                col = 0,
                children = listOf("com.test.one")
            ),
            HomeItem(
                id = "app-2",
                type = "APP",
                packageName = "com.test.two",
                page = 0,
                row = 0,
                col = 1
            )
        )

        val updated = LauncherLayoutOps.addToFolder(
            items = items,
            folderId = "folder-1",
            packageName = "com.test.two"
        )

        val folder = updated.find { it.id == "folder-1" }

        assertNotNull(folder)
        assertEquals(
            listOf("com.test.one", "com.test.two"),
            folder?.children
        )
        assertNull(updated.find { it.id == "app-2" })
    }
}
