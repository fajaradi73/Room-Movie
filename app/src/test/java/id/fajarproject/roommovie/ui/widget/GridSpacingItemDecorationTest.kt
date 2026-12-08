package id.fajarproject.roommovie.ui.widget

import android.content.Context
import android.content.res.Resources
import android.graphics.Rect
import android.util.DisplayMetrics
import android.util.TypedValue
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GridSpacingItemDecorationTest {

    private lateinit var context: Context
    private lateinit var parent: RecyclerView
    private lateinit var state: RecyclerView.State
    private lateinit var view: View

    @Before
    fun setUp() {
        mockkStatic(TypedValue::class)
        every {
            TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, any(), any())
        } answers { secondArg<Float>() }

        val resources = mockk<Resources>()
        every { resources.displayMetrics } returns DisplayMetrics()
        context = mockk()
        every { context.resources } returns resources

        parent = mockk()
        state = mockk()
        view = mockk()
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `getItemOffsets calculates edge-included spacing for first and second rows`() {
        val decoration = GridSpacingItemDecoration(context, spanCount = 2, spacing = 10, includeEdge = true)

        // Position 0 (row 0, col 0)
        every { parent.getChildAdapterPosition(view) } returns 0
        val rect0 = Rect()
        decoration.getItemOffsets(rect0, view, parent, state)
        assertEquals(10, rect0.left)
        assertEquals(5, rect0.right)
        assertEquals(10, rect0.top)
        assertEquals(10, rect0.bottom)

        // Position 1 (row 0, col 1)
        every { parent.getChildAdapterPosition(view) } returns 1
        val rect1 = Rect()
        decoration.getItemOffsets(rect1, view, parent, state)
        assertEquals(5, rect1.left)
        assertEquals(10, rect1.right)
        assertEquals(10, rect1.top)
        assertEquals(10, rect1.bottom)

        // Position 2 (row 1, col 0)
        every { parent.getChildAdapterPosition(view) } returns 2
        val rect2 = Rect()
        decoration.getItemOffsets(rect2, view, parent, state)
        assertEquals(10, rect2.left)
        assertEquals(5, rect2.right)
        assertEquals(0, rect2.top)
        assertEquals(10, rect2.bottom)
    }

    @Test
    fun `getItemOffsets calculates non-edge spacing for first and second rows`() {
        val decoration = GridSpacingItemDecoration(context, spanCount = 2, spacing = 10, includeEdge = false)

        // Position 0 (row 0, col 0)
        every { parent.getChildAdapterPosition(view) } returns 0
        val rect0 = Rect()
        decoration.getItemOffsets(rect0, view, parent, state)
        assertEquals(0, rect0.left)
        assertEquals(5, rect0.right)
        assertEquals(0, rect0.top)
        assertEquals(0, rect0.bottom)

        // Position 3 (row 1, col 1)
        every { parent.getChildAdapterPosition(view) } returns 3
        val rect3 = Rect()
        decoration.getItemOffsets(rect3, view, parent, state)
        assertEquals(5, rect3.left)
        assertEquals(0, rect3.right)
        assertEquals(10, rect3.top)
        assertEquals(0, rect3.bottom)
    }
}
