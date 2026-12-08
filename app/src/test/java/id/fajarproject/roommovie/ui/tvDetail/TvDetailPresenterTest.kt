package id.fajarproject.roommovie.ui.tvDetail

import android.app.Activity
import id.fajarproject.roommovie.RxImmediateSchedulerRule
import id.fajarproject.roommovie.api.ApiServiceInterface
import id.fajarproject.roommovie.models.GenresItem
import id.fajarproject.roommovie.models.MovieItem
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

class TvDetailPresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: TvDetailContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: TvDetailPresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        activity = mockk(relaxed = true)
        presenter = TvDetailPresenter(api)
        presenter.attach(view, activity)
    }

    @Test
    fun `loadData fetches TV detail and notifies view on success`() {
        val tvDetail = MovieItem(id = 1396, name = "Breaking Bad")
        every {
            api.getTvDetail(
                1396,
                Constant.API_KEY,
                "credits,videos,images,keywords,recommendations,external_ids,content_ratings"
            )
        } returns Observable.just(tvDetail)

        presenter.loadData(1396)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(tvDetail) }
    }

    @Test
    fun `loadData hides loading and notifies view on error`() {
        every {
            api.getTvDetail(
                1396,
                Constant.API_KEY,
                "credits,videos,images,keywords,recommendations,external_ids,content_ratings"
            )
        } returns Observable.error(RuntimeException("TV not found"))

        presenter.loadData(1396)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataFailed("TV not found") }
    }

    @Test
    fun `getGenre joins genre names separated by comma`() {
        val genres = mutableListOf<GenresItem?>(
            GenresItem(id = 18, name = "Drama"),
            GenresItem(id = 80, name = "Crime")
        )

        assertEquals("Drama, Crime", presenter.getGenre(genres))
        assertEquals("", presenter.getGenre(mutableListOf()))
        assertEquals("", presenter.getGenre(null))
    }

    @Test
    fun `getItem matches exact name or substring contains`() {
        val sciFiFantasy = GenresItem(id = 10765, name = "Sci-Fi & Fantasy")
        val drama = GenresItem(id = 18, name = "Drama")
        val genres = mutableListOf<GenresItem?>(sciFiFantasy, drama)

        assertEquals(drama, presenter.getItem(genres, "Drama"))
        assertEquals(sciFiFantasy, presenter.getItem(genres, "Fantasy"))
        assertNull(presenter.getItem(genres, "Documentary"))
        assertNull(presenter.getItem(null, "Drama"))
    }

    @Test
    fun `unsubscribe clears subscriptions safely`() {
        presenter.subscribe()
        presenter.unsubscribe()
    }
}
