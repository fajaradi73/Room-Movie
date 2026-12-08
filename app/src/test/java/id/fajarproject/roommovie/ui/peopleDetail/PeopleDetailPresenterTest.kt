package id.fajarproject.roommovie.ui.peopleDetail

import android.app.Activity
import id.fajarproject.roommovie.R
import id.fajarproject.roommovie.RxImmediateSchedulerRule
import id.fajarproject.roommovie.api.ApiServiceInterface
import id.fajarproject.roommovie.models.CreditsItem
import id.fajarproject.roommovie.models.people.PeopleItem
import id.fajarproject.roommovie.util.Constant
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import io.reactivex.Observable
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class PeopleDetailPresenterTest {

    @get:Rule
    val rxRule = RxImmediateSchedulerRule()

    private lateinit var api: ApiServiceInterface
    private lateinit var view: PeopleDetailContract.View
    private lateinit var activity: Activity
    private lateinit var presenter: PeopleDetailPresenter

    @Before
    fun setUp() {
        api = mockk()
        view = mockk(relaxed = true)
        activity = mockk()

        every { activity.getString(R.string.female) } returns "Female"
        every { activity.getString(R.string.male) } returns "Male"

        presenter = PeopleDetailPresenter(api)
        presenter.attach(view, activity)
    }

    @Test
    fun `loadData shows loading and emits person details on success`() {
        val person = PeopleItem(id = 6384, name = "Keanu Reeves")
        every {
            api.getPeopleDetail(6384, Constant.API_KEY, "combined_credits,external_ids")
        } returns Observable.just(person)

        presenter.loadData(6384)

        verify { view.showLoading() }
        verify { view.showDataSuccess(person) }
    }

    @Test
    fun `loadData hides loading and emits error on failure`() {
        every {
            api.getPeopleDetail(6384, Constant.API_KEY, "combined_credits,external_ids")
        } returns Observable.error(RuntimeException("Not found"))

        presenter.loadData(6384)

        verify { view.showLoading() }
        verify { view.hideLoading() }
        verify { view.showDataFailed("Not found") }
    }

    @Test
    fun `getGender maps gender ids correctly`() {
        assertEquals("Female", presenter.getGender(1))
        assertEquals("Male", presenter.getGender(2))
        assertEquals("Unspecified (not set)", presenter.getGender(0))
        assertEquals("Unspecified (not set)", presenter.getGender(null))
    }

    @Test
    fun `getKnowAs formats aliases with newline separator`() {
        assertEquals("Neo \nJohn Wick", presenter.getKnowAs(mutableListOf("Neo", "John Wick")))
        assertEquals("Solo", presenter.getKnowAs(mutableListOf("Solo")))
        assertEquals("", presenter.getKnowAs(mutableListOf()))
        assertEquals("", presenter.getKnowAs(null))
    }

    @Test
    fun `getKnownCredits counts only items with positive voteCount`() {
        val credits = mutableListOf<CreditsItem?>(
            CreditsItem(id = 1, voteCount = 100),
            CreditsItem(id = 2, voteCount = 0),
            CreditsItem(id = 3, voteCount = -5),
            CreditsItem(id = 4, voteCount = null),
            CreditsItem(id = 5, voteCount = 42),
            null
        )

        assertEquals(2, presenter.getKnownCredits(credits))
        assertEquals(0, presenter.getKnownCredits(null))
    }

    @Test
    fun `getKnownFor filters credits by department`() {
        val acting1 = CreditsItem(id = 1, department = "Acting")
        val directing = CreditsItem(id = 2, department = "Directing")
        val acting2 = CreditsItem(id = 3, department = "Acting")

        val result = presenter.getKnownFor("Acting", mutableListOf(acting1, directing, acting2))

        assertEquals(2, result.size)
        assertEquals(listOf(acting1, acting2), result)
    }

    @Test
    fun `getListCredits sorts by voteCount descending when isCredits is false`() {
        val low = CreditsItem(id = 1, voteCount = 10)
        val high = CreditsItem(id = 2, voteCount = 500)
        val mid = CreditsItem(id = 3, voteCount = 120)

        val sorted = presenter.getListCredits(false, mutableListOf(low, high, mid))

        assertEquals(listOf(high, mid, low), sorted)
    }

    @Test
    fun `getListCredits sorts by releaseDate or firstAirDate descending when isCredits is true`() {
        val oldest = CreditsItem(id = 1, releaseDate = "1999-03-31")
        val newest = CreditsItem(id = 2, releaseDate = "2023-03-24")
        val middleTv = CreditsItem(id = 3, releaseDate = null, firstAirDate = "2014-10-24")

        val sorted = presenter.getListCredits(true, mutableListOf(oldest, newest, middleTv))

        assertEquals(listOf(newest, middleTv, oldest), sorted)
    }

    @Test
    fun `unsubscribe clears subscriptions safely`() {
        presenter.subscribe()
        presenter.unsubscribe()
    }
}
