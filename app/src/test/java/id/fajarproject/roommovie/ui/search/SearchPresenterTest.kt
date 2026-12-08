package id.fajarproject.roommovie.ui.search

import android.app.Activity
import id.fajarproject.roommovie.R
import id.fajarproject.roommovie.RxImmediateSchedulerRule
import id.fajarproject.roommovie.api.ApiServiceInterface
import id.fajarproject.roommovie.models.Movie
import id.fajarproject.roommovie.models.MovieItem
import id.fajarproject.roommovie.models.people.People
import id.fajarproject.roommovie.models.people.PeopleItem
import id.fajarproject.roommovie.util.Constant
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.reactivex.Observable
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class SearchPresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: SearchContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: SearchPresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        activity = mockk()

        every { activity.getString(R.string.tv) } returns "TV"
        every { activity.getString(R.string.people) } returns "People"

        presenter = SearchPresenter(api)
        presenter.attach(view, activity)
    }

    @Test
    fun `checkData routes to TV search when status contains tv string`() {
        val tvItems = mutableListOf<MovieItem?>(MovieItem(id = 1, name = "The Boys"))
        every { api.getTvSearch(Constant.API_KEY, 1, "boys") } returns Observable.just(Movie(movieList = tvItems))

        presenter.checkData(1, "boys", "Search TV")

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataMovieSuccess(tvItems, false) }
    }

    @Test
    fun `checkData routes to People search when status contains people string`() {
        val people = mutableListOf<PeopleItem?>(PeopleItem(id = 2, name = "Tom Cruise"))
        every { api.getPeopleSearch(Constant.API_KEY, 1, "tom") } returns Observable.just(People(results = people))

        presenter.checkData(1, "tom", "Search People")

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataPeopleSuccess(people) }
    }

    @Test
    fun `checkData defaults to Movie search for other status`() {
        val movies = mutableListOf<MovieItem?>(MovieItem(id = 3, title = "Matrix"))
        every { api.getMovieSearch(Constant.API_KEY, 1, "matrix") } returns Observable.just(Movie(movieList = movies))

        presenter.checkData(1, "matrix", "Movie")

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataMovieSuccess(movies, true) }
    }

    @Test
    fun `loadDataMovie handles page 1 and page 2 errors appropriately`() {
        every { api.getMovieSearch(Constant.API_KEY, 1, "abc") } returns Observable.error(RuntimeException("Movie err"))
        every { api.getMovieSearch(Constant.API_KEY, 2, "abc") } returns Observable.error(RuntimeException("Page 2 err"))

        presenter.loadDataMovie(1, "abc")
        verify { view.showLoading() }
        verify { view.showDataMovieFailed("Movie err") }

        presenter.loadDataMovie(2, "abc")
        verify { view.showDataMovieSuccess(arrayListOf(), true) }
    }

    @Test
    fun `loadDataTv handles page 1 and page 2 errors appropriately`() {
        every { api.getTvSearch(Constant.API_KEY, 1, "xyz") } returns Observable.error(RuntimeException("TV err"))
        every { api.getTvSearch(Constant.API_KEY, 2, "xyz") } returns Observable.error(RuntimeException("TV page 2 err"))

        presenter.loadDataTv(1, "xyz")
        verify { view.showDataMovieFailed("TV err") }

        presenter.loadDataTv(2, "xyz")
        verify { view.showDataMovieSuccess(arrayListOf(), false) }
    }

    @Test
    fun `loadDataPeople handles page 1 and page 2 errors appropriately`() {
        every { api.getPeopleSearch(Constant.API_KEY, 1, "john") } returns Observable.error(RuntimeException("People err"))
        every { api.getPeopleSearch(Constant.API_KEY, 2, "john") } returns Observable.error(RuntimeException("People p2 err"))

        presenter.loadDataPeople(1, "john")
        verify { view.showDataPeopleFailed("People err") }

        presenter.loadDataPeople(2, "john")
        verify { view.showDataPeopleSuccess(arrayListOf()) }
    }

    @Test
    fun `unsubscribe clears subscriptions safely`() {
        presenter.subscribe()
        presenter.unsubscribe()
    }
}
