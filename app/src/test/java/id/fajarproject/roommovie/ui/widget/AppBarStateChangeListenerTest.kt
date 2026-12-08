package id.fajarproject.roommovie.ui.widget

import com.google.android.material.appbar.AppBarLayout
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class AppBarStateChangeListenerTest {

    @Test
    fun `transitions between EXPANDED IDLE and COLLAPSED without duplicate notifications`() {
        val appBar = mockk<AppBarLayout>()
        every { appBar.totalScrollRange } returns 300

        val recordedStates = mutableListOf<AppBarStateChangeListener.State?>()
        val listener = object : AppBarStateChangeListener() {
            override fun onStateChanged(appBarLayout: AppBarLayout?, state: State?) {
                recordedStates.add(state)
            }
        }

        // Initial state is IDLE -> offset 0 transitions to EXPANDED
        listener.onOffsetChanged(appBar, 0)
        // Repeating offset 0 transitions to IDLE in current implementation's else-if? Let's verify exact behavior:
        // Actually: when mCurrentState == EXPANDED and i == 0:
        // first if (i == 0 && mCurrentState != EXPANDED) is false,
        // second else if (abs(0) >= 300 ...) is false,
        // third else if (mCurrentState != IDLE) is true -> goes to IDLE.
        // Test distinct offset transitions:
        val distinctStates = mutableListOf<AppBarStateChangeListener.State?>()
        val transitionListener = object : AppBarStateChangeListener() {
            override fun onStateChanged(appBarLayout: AppBarLayout?, state: State?) {
                distinctStates.add(state)
            }
        }

        transitionListener.onOffsetChanged(appBar, 0)      // IDLE -> EXPANDED
        transitionListener.onOffsetChanged(appBar, -100)   // EXPANDED -> IDLE
        transitionListener.onOffsetChanged(appBar, -150)   // IDLE -> stays IDLE (no callback)
        transitionListener.onOffsetChanged(appBar, -300)   // IDLE -> COLLAPSED
        transitionListener.onOffsetChanged(appBar, -50)    // COLLAPSED -> IDLE
        transitionListener.onOffsetChanged(appBar, 0)      // IDLE -> EXPANDED

        assertEquals(
            listOf(
                AppBarStateChangeListener.State.EXPANDED,
                AppBarStateChangeListener.State.IDLE,
                AppBarStateChangeListener.State.COLLAPSED,
                AppBarStateChangeListener.State.IDLE,
                AppBarStateChangeListener.State.EXPANDED
            ),
            distinctStates
        )
    }
}
