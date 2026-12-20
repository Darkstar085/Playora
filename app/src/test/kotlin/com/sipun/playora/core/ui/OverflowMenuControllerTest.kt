package com.sipun.playora.core.ui.components

import androidx.compose.ui.geometry.Rect
import com.sipun.playora.core.ui.designsystem.AppIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OverflowMenuControllerTest {

    @Test
    fun showAndDismissManageActiveMenuAndCallback() {
        val controller = OverflowMenuController()
        var dismissed = false
        val actions = listOf(
            OverflowMenuAction(label = "Hide", icon = AppIcons.HideSource, onClick = {}),
            OverflowMenuAction(
                label = "Delete",
                icon = AppIcons.Delete,
                isDestructive = true,
                onClick = {},
            ),
        )
        val bounds = Rect(left = 100f, top = 200f, right = 148f, bottom = 248f)

        controller.show(
            anchorBoundsInRoot = bounds,
            actions = actions,
            onDismiss = { dismissed = true },
        )

        val active = controller.activeMenu
        assertNotNull(active)
        assertEquals(bounds, active?.anchorBoundsInRoot)
        assertEquals(2, active?.actions?.size)
        assertEquals(1, active?.actions?.count { it.isDestructive })

        controller.dismiss()

        assertNull(controller.activeMenu)
        assertTrue(dismissed)
    }

    @Test
    fun dismissWhenInactiveIsNoOp() {
        val controller = OverflowMenuController()
        controller.dismiss()
        assertNull(controller.activeMenu)
    }
}
