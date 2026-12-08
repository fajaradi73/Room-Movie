package id.fajarproject.roommovie.ui.movieList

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

class MovieListPresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: MovieListContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: MovieListPresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        activity = mockk()

        every { activity.getString(R.string.now_playing) } returns "Now Playing"
        every { activity.getString(R.string.top_rated) } returns "Top Rated"
        every { activity.getString(R.string.upcoming) } returns "Upcoming"
        every { activity.getString(R.string.trending) } returns "Trending"

        presenter = MovieListPresenter(api)
        presenter.attach(view, activity)
    }

    @Test
    fun `checkData routes to correct api endpoint for each status`() {
        val emptyMovie = Movie(movieList = arrayListOf())
        every { api.getMovieTheater(Constant.API_KEY, 1) } returns Observable.just(emptyMovie)
        every { api.getMovieTopRated(Constant.API_KEY, 2) } returns Observable.just(emptyMovie)
        every { api.getMovieUpcoming(Constant.API_KEY, 3) } returns Observable.just(emptyMovie)
        every { api.getMovieTrending(Constant.API_KEY, 4) } returns Observable.just(emptyMovie)
        every { api.getMoviePopular(Constant.API_KEY, 5) } returns Observable.just(emptyMovie)

        presenter.checkData(1, "Now Playing")
        presenter.checkData(2, "Top Rated")
        presenter.checkData(3, "Upcoming")
        presenter.checkData(4, "Trending")
        presenter.checkData(5, "Popular")

        verify { api.getMovieTheater(Constant.API_KEY, 1) }
        verify { api.getMovieTopRated(Constant.API_KEY, 2) }
        verify { api.getMovieUpcoming(Constant.API_KEY, 3) }
        verify { api.getMovieTrending(Constant.API_KEY, 4) }
        verify { api.getMoviePopular(Constant.API_KEY, 5) }
    }

    @Test
    fun `loadData page 1 shows loading and emits movie list on success`() {
        val movies = mutableListOf<MovieItem?>(MovieItem(id = 10, title = "Inception"))
        every { api.getMoviePopular(Constant.API_KEY, 1) } returns Observable.just(Movie(movieList = movies))

        presenter.loadData(1, "Popular")

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(movies) }
    }

    @Test
    fun `loadData page greater than 1 skips showLoading on success`() {
        val movies = mutableListOf<MovieItem?>(MovieItem(id = 11, title = "Interstellar"))
        every { api.getMovieTopRated(Constant.API_KEY, 2) } returns Observable.just(Movie(movieList = movies))

        presenter.loadData(2, "Top Rated")

        verify(exactly = 0) { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(movies) }
    }

    @Test
    fun `loadData page 1 calls showDataFailed on error`() {
        every { api.getMovieUpcoming(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("API error"))

        presenter.loadData(1, "Upcoming")

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataFailed("API error") }
    }

    @Test
    fun `loadData page greater than 1 calls showDataSuccess with empty list on error`() {
        every { api.getMovieTrending(Constant.API_KEY, 3) } returns Observable.error(RuntimeException("Pagination error"))

        presenter.loadData(3, "Trending")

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
