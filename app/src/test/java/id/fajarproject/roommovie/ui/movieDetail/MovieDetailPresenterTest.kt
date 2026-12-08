package id.fajarproject.roommovie.ui.movieDetail

import android.app.Activity
import id.fajarproject.roommovie.RxImmediateSchedulerRule
import id.fajarproject.roommovie.api.ApiServiceInterface
import id.fajarproject.roommovie.models.GenresItem
import id.fajarproject.roommovie.models.MovieItem
import id.fajarproject.roommovie.models.SpokenLanguagesItem
import id.fajarproject.roommovie.util.Constant
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.reactivex.Observable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MovieDetailPresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: MovieDetailContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: MovieDetailPresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        activity = mockk(relaxed = true)
        presenter = MovieDetailPresenter(api)
        presenter.attach(view, activity)
    }

    @Test
    fun `loadData shows loading then hides loading and emits movie detail on success`() {
        val movieDetail = MovieItem(id = 550, title = "Fight Club")
        every {
            api.getMovieDetail(
                550,
                Constant.API_KEY,
                "images,videos,keywords,credits,recommendations,external_ids"
            )
        } returns Observable.just(movieDetail)

        presenter.loadData(550)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(movieDetail) }
    }

    @Test
    fun `loadData hides loading and emits error message on failure`() {
        every {
            api.getMovieDetail(
                550,
                Constant.API_KEY,
                "images,videos,keywords,credits,recommendations,external_ids"
            )
        } returns Observable.error(RuntimeException("Not found"))

        presenter.loadData(550)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataFailed("Not found") }
    }

    @Test
    fun `getLanguage returns matching language name`() {
        val languages = mutableListOf<SpokenLanguagesItem?>(
            SpokenLanguagesItem(name = "English", iso6391 = "en"),
            SpokenLanguagesItem(name = "Bahasa Indonesia", iso6391 = "id")
        )

        assertEquals("Bahasa Indonesia", presenter.getLanguage("id", languages))
    }

    @Test
    fun `getLanguage returns empty string when not found or list is null`() {
        val languages = mutableListOf<SpokenLanguagesItem?>(
            SpokenLanguagesItem(name = "English", iso6391 = "en")
        )

        assertEquals("", presenter.getLanguage("ja", languages))
        assertEquals("", presenter.getLanguage("en", null))
    }

    @Test
    fun `getGenre joins multiple genres with comma and space`() {
        val genres = mutableListOf<GenresItem?>(
            GenresItem(id = 1, name = "Action"),
            GenresItem(id = 2, name = "Sci-Fi"),
            GenresItem(id = 3, name = "Thriller")
        )

        assertEquals("Action, Sci-Fi, Thriller", presenter.getGenre(genres))
    }

    @Test
    fun `getGenre handles single item empty list and null list`() {
        assertEquals("Drama", presenter.getGenre(mutableListOf(GenresItem(id = 1, name = "Drama"))))
        assertEquals("", presenter.getGenre(mutableListOf()))
        assertEquals("", presenter.getGenre(null))
    }

    @Test
    fun `getItem returns matching GenresItem by exact name`() {
        val sciFi = GenresItem(id = 878, name = "Science Fiction")
        val genres = mutableListOf<GenresItem?>(
            GenresItem(id = 28, name = "Action"),
            sciFi
        )

        assertEquals(sciFi, presenter.getItem(genres, "Science Fiction"))
        assertNull(presenter.getItem(genres, "Comedy"))
        assertNull(presenter.getItem(null, "Action"))
    }

    @Test
    fun `unsubscribe clears subscriptions safely`() {
        presenter.subscribe()
        presenter.unsubscribe()
    }
}
