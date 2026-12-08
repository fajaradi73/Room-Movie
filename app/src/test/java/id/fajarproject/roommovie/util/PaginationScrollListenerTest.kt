package id.fajarproject.roommovie.util

import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaginationScrollListenerTest {

    private class TestPaginationListener : PaginationScrollListener {
        var loading = false
        var lastPage = false
        var pageCount = 10
        var loadMoreCalledCount = 0
        var lastBackToTopState: Boolean? = null

        constructor(lm: LinearLayoutManager) : super(lm)
        constructor(lm: GridLayoutManager) : super(lm)
        constructor(lm: StaggeredGridLayoutManager) : super(lm)

        override fun loadMoreItems() {
            loadMoreCalledCount++
        }

        override fun getTotalPageCount(): Int = pageCount
        override fun isLastPage(): Boolean = lastPage
        override fun isLoading(): Boolean = loading
        override fun backToTop(isShow: Boolean) {
            lastBackToTopState = isShow
        }
    }

    @Test
    fun `LinearLayoutManager triggers loadMoreItems when reaching end of list`() {
        val lm = mockk<LinearLayoutManager>()
        val recyclerView = mockk<RecyclerView>(relaxed = true)

        every { lm.itemCount } returns 20
        every { lm.childCount } returns 5
        every { lm.findFirstCompletelyVisibleItemPosition() } returns 15
        every { lm.findLastVisibleItemPosition() } returns 19

        val listener = TestPaginationListener(lm)
        listener.onScrolled(recyclerView, 0, 100)

        assertEquals(1, listener.loadMoreCalledCount)
        assertTrue(listener.lastBackToTopState == true)
    }

    @Test
    fun `LinearLayoutManager does not trigger loadMoreItems when loading or lastPage`() {
        val lm = mockk<LinearLayoutManager>()
        val recyclerView = mockk<RecyclerView>(relaxed = true)

        every { lm.itemCount } returns 20
        every { lm.childCount } returns 5
        every { lm.findFirstCompletelyVisibleItemPosition() } returns 16
        every { lm.findLastVisibleItemPosition() } returns 20

        val listener = TestPaginationListener(lm).apply { loading = true }
        listener.onScrolled(recyclerView, 0, 50)
        assertEquals(0, listener.loadMoreCalledCount)

        listener.loading = false
        listener.lastPage = true
        listener.onScrolled(recyclerView, 0, 50)
        assertEquals(0, listener.loadMoreCalledCount)
        assertFalse(listener.lastBackToTopState == true)
    }

    @Test
    fun `backToTop hides button when firstVisibleItem is zero`() {
        val lm = mockk<GridLayoutManager>()
        val recyclerView = mockk<RecyclerView>(relaxed = true)

        every { lm.itemCount } returns 20
        every { lm.childCount } returns 4
        every { lm.findFirstCompletelyVisibleItemPosition() } returns 0
        every { lm.findLastVisibleItemPosition() } returns 4

        val listener = TestPaginationListener(lm)
        listener.onScrolled(recyclerView, 0, -50)

        assertEquals(0, listener.loadMoreCalledCount)
        assertEquals(false, listener.lastBackToTopState)
    }

    @Test
    fun `StaggeredGridLayoutManager finds max position across spans and triggers loadMoreItems`() {
        val lm = mockk<StaggeredGridLayoutManager>()
        val recyclerView = mockk<RecyclerView>(relaxed = true)

        every { lm.itemCount } returns 12
        every { lm.spanCount } returns 2
        every { lm.findLastCompletelyVisibleItemPositions(null) } returns intArrayOf(9, 10)
        every { lm.findLastVisibleItemPositions(null) } returns intArrayOf(10, 11)

        val listener = TestPaginationListener(lm).apply { pageCount = 10 }
        listener.onScrolled(recyclerView, 0, 100)

        assertEquals(1, listener.loadMoreCalledCount)
        assertEquals(true, listener.lastBackToTopState)
    }
}
