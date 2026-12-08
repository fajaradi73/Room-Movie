package id.fajarproject.roommovie.ui.movie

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

class MoviePresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: MovieContract.View
    private lateinit var presenter: MoviePresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        presenter = MoviePresenter(api)
        presenter.attach(view, Unit)
    }

    @Test
    fun `loadDataPopular chains all movie sections and hides loading at the end on success`() {
        val popularList = mutableListOf<MovieItem?>(MovieItem(id = 1, title = "Popular"))
        val nowPlayingList = mutableListOf<MovieItem?>(MovieItem(id = 2, title = "Now Playing"))
        val topRatedList = mutableListOf<MovieItem?>(MovieItem(id = 3, title = "Top Rated"))
        val upcomingList = mutableListOf<MovieItem?>(MovieItem(id = 4, title = "Upcoming"))
        val trendingList = mutableListOf<MovieItem?>(MovieItem(id = 5, title = "Trending"))

        every { api.getMoviePopular(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = popularList))
        every { api.getMovieTheater(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = nowPlayingList))
        every { api.getMovieTopRated(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = topRatedList))
        every { api.getMovieUpcoming(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = upcomingList))
        every { api.getMovieTrending(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = trendingList))

        presenter.loadDataPopular()

        verify { view.showLoading() }
        verify { view.showDataPopularSuccess(popularList) }
        verify { view.showDataNowPlayingSuccess(nowPlayingList) }
        verify { view.showDataTopRatedSuccess(topRatedList) }
        verify { view.showDataUpcomingSuccess(upcomingList) }
        verify { view.showDataTrendingSuccess(trendingList) }
        verify { view.hideLoading() }
    }

    @Test
    fun `loadDataPopular continues chain and reports failures when all endpoints fail`() {
        every { api.getMoviePopular(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("popular err"))
        every { api.getMovieTheater(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("theater err"))
        every { api.getMovieTopRated(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("top err"))
        every { api.getMovieUpcoming(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("upcoming err"))
        every { api.getMovieTrending(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("trending err"))

        presenter.loadDataPopular()

        verify { view.showLoading() }
        verify { view.showDataPopularFailed("popular err") }
        verify { view.showDataNowPlayingFailed("theater err") }
        verify { view.showDataTopRatedFailed("top err") }
        verify { view.showDataUpcomingFailed("upcoming err") }
        verify { view.showDataTrendingFailed("trending err") }
        verify { view.hideLoading() }
    }

    @Test
    fun `loadDataTrending emits empty list when response movieList is null`() {
        every { api.getMovieTrending(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = null))

        presenter.loadDataTrending()

        verify { view.hideLoading() }
        verify { view.showDataTrendingSuccess(arrayListOf()) }
    }

    @Test
    fun `loadDataTrending passes empty string when throwable message is null`() {
        every { api.getMovieTrending(Constant.API_KEY, 1) } returns Observable.error(RuntimeException())

        presenter.loadDataTrending()

        verify { view.hideLoading() }
        verify { view.showDataTrendingFailed("") }
    }

    @Test
    fun `unsubscribe clears subscriptions safely`() {
        presenter.subscribe()
        presenter.unsubscribe()
    }
}
