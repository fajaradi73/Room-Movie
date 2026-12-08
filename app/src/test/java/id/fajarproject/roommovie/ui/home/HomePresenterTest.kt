package id.fajarproject.roommovie.ui.home

import android.app.Activity
import android.widget.Toast
import id.fajarproject.roommovie.RxImmediateSchedulerRule
import id.fajarproject.roommovie.api.ApiServiceInterface
import id.fajarproject.roommovie.models.Genre
import id.fajarproject.roommovie.models.GenresItem
import id.fajarproject.roommovie.models.LanguagesItem
import id.fajarproject.roommovie.util.AppPreference
import id.fajarproject.roommovie.util.Constant
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.unmockkAll
import io.mockk.verify
import io.reactivex.Observable
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class HomePresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: HomeContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: HomePresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        activity = mockk(relaxed = true)
        mockkObject(AppPreference)
        mockkStatic(Toast::class)

        every { AppPreference.writePreference(any(), any(), any<String>()) } just runs
        val mockToast = mockk<Toast>(relaxed = true)
        every { Toast.makeText(any(), any<CharSequence>(), any()) } returns mockToast

        presenter = HomePresenter(api)
        presenter.attach(view, activity)
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `loadDataLanguage saves languages and calls setUI when genre preference exists`() {
        val languages = mutableListOf<LanguagesItem?>(
            LanguagesItem(name = "English", iso6391 = "en", englishName = "English")
        )
        every { api.getLanguages(Constant.API_KEY) } returns Observable.just(languages)
        every { AppPreference.getStringPreferenceByName(activity, Constant.genreMovie) } returns "[{\"id\":28,\"name\":\"Action\"}]"

        presenter.loadDataLanguage()

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { AppPreference.writePreference(activity, Constant.language, match<String> { it.contains("English") }) }
        verify { view.setUI() }
        verify(exactly = 0) { api.getMovieGenres(any()) }
    }

    @Test
    fun `loadDataLanguage triggers loadData when movie genre preference is empty`() {
        val languages = mutableListOf<LanguagesItem?>(
            LanguagesItem(name = "Bahasa Indonesia", iso6391 = "id", englishName = "Indonesian")
        )
        val movieGenre = Genre(mutableListOf(GenresItem(id = 28, name = "Action")))

        every { api.getLanguages(Constant.API_KEY) } returns Observable.just(languages)
        every { AppPreference.getStringPreferenceByName(activity, Constant.genreMovie) } returns ""
        every { api.getMovieGenres(Constant.API_KEY) } returns Observable.just(movieGenre)

        presenter.loadDataLanguage()

        verify { api.getLanguages(Constant.API_KEY) }
        verify { api.getMovieGenres(Constant.API_KEY) }
        verify { AppPreference.writePreference(activity, Constant.genreMovie, match<String> { it.contains("Action") }) }
        verify { view.setUI() }
    }

    @Test
    fun `loadDataLanguage hides loading on api error`() {
        every { api.getLanguages(Constant.API_KEY) } returns Observable.error(RuntimeException("Network error"))
        every { AppPreference.getStringPreferenceByName(activity, Constant.genreMovie) } returns "cached"

        presenter.loadDataLanguage()

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.setUI() }
    }

    @Test
    fun `loadData saves movie genres and updates UI on success`() {
        val genre = Genre(mutableListOf(GenresItem(id = 12, name = "Adventure")))
        every { api.getMovieGenres(Constant.API_KEY) } returns Observable.just(genre)

        presenter.loadData()

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { AppPreference.writePreference(activity, Constant.genreMovie, match<String> { it.contains("Adventure") }) }
        verify { view.setUI() }
    }

    @Test
    fun `loadData hides loading and shows toast on error`() {
        every { api.getMovieGenres(Constant.API_KEY) } returns Observable.error(RuntimeException("Server failure"))

        presenter.loadData()

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { Toast.makeText(activity, "Error Genre Server failure", Toast.LENGTH_LONG) }
    }

    @Test
    fun `loadDataTv saves tv genres and updates UI on success`() {
        val genre = Genre(mutableListOf(GenresItem(id = 18, name = "Drama")))
        every { api.getTvGenres(Constant.API_KEY) } returns Observable.just(genre)

        presenter.loadDataTv()

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { AppPreference.writePreference(activity, Constant.genreTv, match<String> { it.contains("Drama") }) }
        verify { view.setUI() }
    }

    @Test
    fun `loadDataTv hides loading and shows toast on error`() {
        every { api.getTvGenres(Constant.API_KEY) } returns Observable.error(RuntimeException("Timeout"))

        presenter.loadDataTv()

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { Toast.makeText(activity, "Error Genre Timeout", Toast.LENGTH_LONG) }
    }

    @Test
    fun `checkDataPreferences returns false when stored value is empty`() {
        every { AppPreference.getStringPreferenceByName(activity, Constant.genreMovie) } returns ""

        assertFalse(presenter.checkDataPreferences(Constant.genreMovie))
    }

    @Test
    fun `checkDataPreferences returns true when stored value is not empty`() {
        every { AppPreference.getStringPreferenceByName(activity, Constant.genreMovie) } returns "[{\"id\":1}]"

        assertTrue(presenter.checkDataPreferences(Constant.genreMovie))
    }

    @Test
    fun `unsubscribe clears subscriptions without error`() {
        presenter.subscribe()
        presenter.unsubscribe()
    }
}
