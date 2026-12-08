package id.fajarproject.roommovie.ui.credits

import android.app.Activity
import id.fajarproject.roommovie.RxImmediateSchedulerRule
import id.fajarproject.roommovie.api.ApiServiceInterface
import id.fajarproject.roommovie.models.Credits
import id.fajarproject.roommovie.models.CreditsItem
import id.fajarproject.roommovie.util.Constant
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.reactivex.Observable
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CreditsPresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: CreditsContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: CreditsPresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        activity = mockk(relaxed = true)
        presenter = CreditsPresenter(api)
        presenter.attach(view, activity)
    }

    @Test
    fun `loadData fetches movie credits when isMovie is true`() {
        val credits = Credits(cast = mutableListOf(CreditsItem(id = 1, name = "Actor A")))
        every { api.getMovieCredits(100, Constant.API_KEY) } returns Observable.just(credits)

        presenter.loadData(true, 100)

        verify { view.showLoading() }
        verify { api.getMovieCredits(100, Constant.API_KEY) }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(credits) }
    }

    @Test
    fun `loadData fetches tv credits when isMovie is false`() {
        val credits = Credits(crew = mutableListOf(CreditsItem(id = 2, name = "Director B")))
        every { api.getTvCredits(200, Constant.API_KEY) } returns Observable.just(credits)

        presenter.loadData(false, 200)

        verify { view.showLoading() }
        verify { api.getTvCredits(200, Constant.API_KEY) }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(credits) }
    }

    @Test
    fun `loadData emits error message on failure`() {
        every { api.getMovieCredits(100, Constant.API_KEY) } returns Observable.error(RuntimeException("Credits error"))

        presenter.loadData(true, 100)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataFailed("Credits error") }
    }

    @Test
    fun `loadData falls back to default Error string when throwable message is null`() {
        every { api.getTvCredits(200, Constant.API_KEY) } returns Observable.error(RuntimeException())

        presenter.loadData(false, 200)

        verify { view.hideLoading() }
        verify { view.showDataFailed("Error") }
    }
}
