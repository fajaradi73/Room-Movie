package id.fajarproject.roommovie.ui.tv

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

class TvPresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: TvContract.View
    private lateinit var presenter: TvPresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        presenter = TvPresenter(api)
        presenter.attach(view, Unit)
    }

    @Test
    fun `loadDataAiringToday chains all TV sections and hides loading on success`() {
        val airingList = mutableListOf<MovieItem?>(MovieItem(id = 1, name = "Airing Today"))
        val onTheAirList = mutableListOf<MovieItem?>(MovieItem(id = 2, name = "On The Air"))
        val popularList = mutableListOf<MovieItem?>(MovieItem(id = 3, name = "Popular TV"))
        val topRatedList = mutableListOf<MovieItem?>(MovieItem(id = 4, name = "Top Rated TV"))

        every { api.getTvAiringToday(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = airingList))
        every { api.getTvOnTheAir(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = onTheAirList))
        every { api.getTvPopular(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = popularList))
        every { api.getTvTopRated(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = topRatedList))

        presenter.loadDataAiringToday()

        verify { view.showLoading() }
        verify { view.showDataAiringTodaySuccess(airingList) }
        verify { view.showDataOnTheAirSuccess(onTheAirList) }
        verify { view.showDataPopularSuccess(popularList) }
        verify { view.showDataTopRatedSuccess(topRatedList) }
        verify { view.hideLoading() }
    }

    @Test
    fun `loadDataAiringToday continues chain and emits errors when all endpoints fail`() {
        every { api.getTvAiringToday(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("airing err"))
        every { api.getTvOnTheAir(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("onAir err"))
        every { api.getTvPopular(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("popular err"))
        every { api.getTvTopRated(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("topRated err"))

        presenter.loadDataAiringToday()

        verify { view.showLoading() }
        verify { view.showDataAiringTodayFailed("airing err") }
        verify { view.showDataOnTheAirFailed("onAir err") }
        verify { view.showDataPopularFailed("popular err") }
        verify { view.showDataTopRatedFailed("topRated err") }
        verify { view.hideLoading() }
    }

    @Test
    fun `loadDataTopRated emits empty list when response movieList is null`() {
        every { api.getTvTopRated(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = null))

        presenter.loadDataTopRated()

        verify { view.hideLoading() }
        verify { view.showDataTopRatedSuccess(arrayListOf()) }
    }

    @Test
    fun `unsubscribe clears subscriptions safely`() {
        presenter.subscribe()
        presenter.unsubscribe()
    }
}
