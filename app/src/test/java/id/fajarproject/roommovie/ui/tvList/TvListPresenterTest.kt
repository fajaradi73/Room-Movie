package id.fajarproject.roommovie.ui.tvList

import android.app.Activity
import id.fajarproject.roommovie.R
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

class TvListPresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: TvListContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: TvListPresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        activity = mockk()

        every { activity.getString(R.string.tv_airing_today) } returns "TV Airing Today"
        every { activity.getString(R.string.tv_on_the_air) } returns "TV On The Air"
        every { activity.getString(R.string.top_rated) } returns "Top Rated"

        presenter = TvListPresenter(api)
        presenter.attach(view, activity)
    }

    @Test
    fun `checkData routes to correct TV api endpoint`() {
        val empty = Movie(movieList = arrayListOf())
        every { api.getTvAiringToday(Constant.API_KEY, 1) } returns Observable.just(empty)
        every { api.getTvOnTheAir(Constant.API_KEY, 2) } returns Observable.just(empty)
        every { api.getTvTopRated(Constant.API_KEY, 3) } returns Observable.just(empty)
        every { api.getTvPopular(Constant.API_KEY, 4) } returns Observable.just(empty)

        presenter.checkData(1, "TV Airing Today")
        presenter.checkData(2, "TV On The Air")
        presenter.checkData(3, "Top Rated")
        presenter.checkData(4, "Popular")

        verify { api.getTvAiringToday(Constant.API_KEY, 1) }
        verify { api.getTvOnTheAir(Constant.API_KEY, 2) }
        verify { api.getTvTopRated(Constant.API_KEY, 3) }
        verify { api.getTvPopular(Constant.API_KEY, 4) }
    }

    @Test
    fun `loadData page 1 shows loading and returns TV list on success`() {
        val list = mutableListOf<MovieItem?>(MovieItem(id = 1, name = "Dark"))
        every { api.getTvPopular(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = list))

        presenter.loadData(1, "Popular")

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(list) }
    }

    @Test
    fun `loadData page 1 notifies failure on error`() {
        every { api.getTvAiringToday(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("Failed"))

        presenter.loadData(1, "TV Airing Today")

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataFailed("Failed") }
    }

    @Test
    fun `loadData page greater than 1 returns empty list on error without showLoading`() {
        every { api.getTvOnTheAir(Constant.API_KEY, 2) } returns Observable.error(RuntimeException("Page error"))

        presenter.loadData(2, "TV On The Air")

        verify(exactly = 0) { view.showLoading() }
        verify { view.hideLoading() }
        verify(exactly = 0) { view.showDataFailed(any()) }
        verify { view.showDataSuccess(arrayListOf()) }
    }

    @Test
    fun `unsubscribe clears subscriptions safely`() {
        presenter.subscribe()
        presenter.unsubscribe()
    }
}
