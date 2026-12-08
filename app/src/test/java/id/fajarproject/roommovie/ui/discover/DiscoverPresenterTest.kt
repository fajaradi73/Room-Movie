package id.fajarproject.roommovie.ui.discover

import android.app.Activity
import id.fajarproject.roommovie.RxImmediateSchedulerRule
import id.fajarproject.roommovie.api.ApiServiceInterface
import id.fajarproject.roommovie.models.Movie
import id.fajarproject.roommovie.models.MovieItem
import id.fajarproject.roommovie.util.Constant
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.reactivex.Observable
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DiscoverPresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: DiscoverContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: DiscoverPresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        activity = mockk(relaxed = true)
        presenter = DiscoverPresenter(api)
        presenter.attach(view, activity)
    }

    @Test
    fun `checkData calls getMovieDiscover when isMovie is true`() {
        every {
            api.getMovieDiscover(Constant.API_KEY, "popularity.desc", "28", "kw", 1)
        } returns Observable.just(Movie(movieList = arrayListOf()))

        presenter.checkData(true, "popularity.desc", "28", "kw", "net", 1)

        verify { api.getMovieDiscover(Constant.API_KEY, "popularity.desc", "28", "kw", 1) }
        verify(exactly = 0) { api.getTvDiscover(any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `checkData calls getTvDiscover when isMovie is false`() {
        every {
            api.getTvDiscover(Constant.API_KEY, "vote_average.desc", "18", "kw", "213", 2)
        } returns Observable.just(Movie(movieList = arrayListOf()))

        presenter.checkData(false, "vote_average.desc", "18", "kw", "213", 2)

        verify { api.getTvDiscover(Constant.API_KEY, "vote_average.desc", "18", "kw", "213", 2) }
        verify(exactly = 0) { api.getMovieDiscover(any(), any(), any(), any(), any()) }
    }

    @Test
    fun `loadData page 1 shows loading and returns results on success`() {
        val items = mutableListOf<MovieItem?>(MovieItem(id = 1, title = "Dune"))
        every {
            api.getMovieDiscover(Constant.API_KEY, "popularity.desc", "878", "", 1)
        } returns Observable.just(Movie(movieList = items))

        presenter.loadData(true, "popularity.desc", "878", "", "", 1)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(items) }
    }

    @Test
    fun `loadData page 1 calls showDataFailed on error`() {
        every {
            api.getMovieDiscover(Constant.API_KEY, "popularity.desc", "", "", 1)
        } returns Observable.error(RuntimeException("Discover failed"))

        presenter.loadData(true, "popularity.desc", "", "", "", 1)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataFailed("Discover failed") }
    }

    @Test
    fun `loadData page greater than 1 skips showLoading and returns empty list on error`() {
        every {
            api.getTvDiscover(Constant.API_KEY, "popularity.desc", "", "", "", 2)
        } returns Observable.error(RuntimeException("Next page failed"))

        presenter.loadData(false, "popularity.desc", "", "", "", 2)

        verify(exactly = 0) { view.showLoading() }
        verify { view.hideLoading() }
        verify(exactly = 0) { view.showDataFailed(any()) }
        verify { view.showDataSuccess(arrayListOf()) }
    }
}
