package id.fajarproject.roommovie.ui.video

import android.app.Activity
import id.fajarproject.roommovie.RxImmediateSchedulerRule
import id.fajarproject.roommovie.api.ApiServiceInterface
import id.fajarproject.roommovie.models.Videos
import id.fajarproject.roommovie.models.VideosItem
import id.fajarproject.roommovie.util.Constant
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.reactivex.Observable
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class VideoListPresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: VideoListContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: VideoListPresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        activity = mockk(relaxed = true)
        presenter = VideoListPresenter(api)
        presenter.attach(view, activity)
    }

    @Test
    fun `loadData fetches movie videos and emits results on success`() {
        val videos = mutableListOf<VideosItem?>(VideosItem(id = "1", key = "abc123", name = "Official Trailer"))
        every { api.getMovieVideo(42, Constant.API_KEY) } returns Observable.just(Videos(results = videos))

        presenter.loadData(42, true)

        verify { view.showLoading() }
        verify { api.getMovieVideo(42, Constant.API_KEY) }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(videos) }
    }

    @Test
    fun `loadData fetches tv videos and emits results on success`() {
        val videos = mutableListOf<VideosItem?>(VideosItem(id = "2", key = "xyz789", name = "Season 1 Teaser"))
        every { api.getTvVideo(99, Constant.API_KEY) } returns Observable.just(Videos(results = videos))

        presenter.loadData(99, false)

        verify { view.showLoading() }
        verify { api.getTvVideo(99, Constant.API_KEY) }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(videos) }
    }

    @Test
    fun `loadData calls showDataFailed with No Data Videos when results is null`() {
        every { api.getMovieVideo(42, Constant.API_KEY) } returns Observable.just(Videos(results = null))

        presenter.loadData(42, true)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataFailed("No Data Videos") }
    }

    @Test
    fun `loadData calls showDataFailed on api error`() {
        every { api.getTvVideo(99, Constant.API_KEY) } returns Observable.error(RuntimeException("Video API error"))

        presenter.loadData(99, false)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataFailed("Video API error") }
    }

    @Test
    fun `unsubscribe clears subscriptions safely`() {
        presenter.subscribe()
        presenter.unsubscribe()
    }
}
