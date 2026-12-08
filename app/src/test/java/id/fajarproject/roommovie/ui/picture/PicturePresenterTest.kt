package id.fajarproject.roommovie.ui.picture

import android.app.Activity
import android.os.Bundle
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import id.fajarproject.roommovie.R
import id.fajarproject.roommovie.util.Constant
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PicturePresenterTest {

    private lateinit var view: PictureContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: PicturePresenter

    @Before
    fun setUp() {
        view = mockk(relaxed = true)
        activity = mockk()
        presenter = PicturePresenter()
        presenter.attach(view, activity)
    }

    @Test
    fun `exitElementCallback does nothing when reenterState is null`() {
        val rootView = mockk<View>()
        val names = mutableListOf("initial")
        val existingElement = mockk<View>()
        val sharedElements = mutableMapOf("initial" to existingElement)

        val callback = presenter.exitElementCallback(null, rootView)
        callback.onMapSharedElements(names, sharedElements)

        assertEquals(listOf("initial"), names)
        assertEquals(mapOf("initial" to existingElement), sharedElements)
    }

    @Test
    fun `exitElementCallback keeps existing mapping when starting and current positions match`() {
        val bundle = mockk<Bundle>()
        every { bundle.getInt(Constant.EXTRA_STARTING_ALBUM_POSITION) } returns 2
        every { bundle.getInt(Constant.EXTRA_CURRENT_ALBUM_POSITION) } returns 2

        val rootView = mockk<View>()
        val names = mutableListOf("transition_2")
        val existingElement = mockk<View>()
        val sharedElements = mutableMapOf("transition_2" to existingElement)

        val callback = presenter.exitElementCallback(bundle, rootView)
        callback.onMapSharedElements(names, sharedElements)

        assertEquals(listOf("transition_2"), names)
        assertEquals(existingElement, sharedElements["transition_2"])
    }

    @Test
    fun `exitElementCallback replaces shared elements when position changes and new view exists`() {
        val bundle = mockk<Bundle>()
        every { bundle.getInt(Constant.EXTRA_STARTING_ALBUM_POSITION) } returns 0
        every { bundle.getInt(Constant.EXTRA_CURRENT_ALBUM_POSITION) } returns 3
        every { activity.getString(R.string.transition_title, 3) } returns "transition_3"

        val newElement = mockk<ConstraintLayout>()
        val rootView = mockk<View>()
        every { rootView.findViewWithTag<ConstraintLayout>("transition_3") } returns newElement

        val names = mutableListOf("transition_0")
        val oldElement = mockk<View>()
        val sharedElements = mutableMapOf<String, View>("transition_0" to oldElement)

        val callback = presenter.exitElementCallback(bundle, rootView)
        callback.onMapSharedElements(names, sharedElements)

        assertEquals(listOf("transition_3"), names)
        assertEquals(1, sharedElements.size)
        assertEquals(newElement, sharedElements["transition_3"])
    }

    @Test
    fun `exitElementCallback preserves old mapping when new shared element view is not found`() {
        val bundle = mockk<Bundle>()
        every { bundle.getInt(Constant.EXTRA_STARTING_ALBUM_POSITION) } returns 0
        every { bundle.getInt(Constant.EXTRA_CURRENT_ALBUM_POSITION) } returns 5
        every { activity.getString(R.string.transition_title, 5) } returns "transition_5"

        val rootView = mockk<View>()
        every { rootView.findViewWithTag<ConstraintLayout>("transition_5") } returns null

        val names = mutableListOf("transition_0")
        val oldElement = mockk<View>()
        val sharedElements = mutableMapOf<String, View>("transition_0" to oldElement)

        val callback = presenter.exitElementCallback(bundle, rootView)
        callback.onMapSharedElements(names, sharedElements)

        assertEquals(listOf("transition_0"), names)
        assertEquals(oldElement, sharedElements["transition_0"])
    }

    @Test
    fun `unsubscribe clears subscriptions safely`() {
        presenter.subscribe()
        presenter.unsubscribe()
    }
}
