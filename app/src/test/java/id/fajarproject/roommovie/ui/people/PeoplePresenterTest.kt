package id.fajarproject.roommovie.ui.people

import id.fajarproject.roommovie.RxImmediateSchedulerRule
import id.fajarproject.roommovie.api.ApiServiceInterface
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

class PeoplePresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: PeopleContract.View
    private lateinit var presenter: PeoplePresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        presenter = PeoplePresenter(api)
        presenter.attach(view, Unit)
    }

    @Test
    fun `loadData page 1 shows loading and emits people list on success`() {
        val people = mutableListOf<PeopleItem?>(PeopleItem(id = 1, name = "Keanu Reeves"))
        every { api.getPeoplePopular(Constant.API_KEY, 1) } returns Observable.just(People(results = people))

        presenter.loadData(1)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(people) }
    }

    @Test
    fun `loadData page greater than 1 skips showLoading and emits empty list when results null`() {
        every { api.getPeoplePopular(Constant.API_KEY, 2) } returns Observable.just(People(results = null))

        presenter.loadData(2)

        verify(exactly = 0) { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataSuccess(arrayListOf()) }
    }

    @Test
    fun `loadData page 1 calls showDataFailed on error`() {
        every { api.getPeoplePopular(Constant.API_KEY, 1) } returns Observable.error(RuntimeException("Connection lost"))

        presenter.loadData(1)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataFailed("Connection lost") }
    }

    @Test
    fun `loadData page greater than 1 calls showDataSuccess with empty list on error`() {
        every { api.getPeoplePopular(Constant.API_KEY, 3) } returns Observable.error(RuntimeException("Page error"))

        presenter.loadData(3)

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
