package id.fajarproject.roommovie.util

import android.content.Context
import android.content.res.Resources
import android.util.DisplayMetrics
import android.view.View
import id.fajarproject.roommovie.BuildConfig
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class UtilTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var originalLocale: Locale

    @Before
    fun setUp() {
        originalLocale = Locale.getDefault()
        Locale.setDefault(Locale.US)
    }

    @After
    fun tearDown() {
        Locale.setDefault(originalLocale)
        unmockkAll()
    }

    @Test
    fun `getOkHttp configures 60 second timeouts and logging interceptor`() {
        val client = Util.getOkHttp()

        assertEquals(60_000, client.connectTimeoutMillis)
        assertEquals(60_000, client.readTimeoutMillis)
        assertEquals(60_000, client.writeTimeoutMillis)
        assertEquals(1, client.interceptors.size)
    }

    @Test
    fun `convertDate converts valid date string to target format`() {
        val formatted = Util.convertDate("2024-07-15", "yyyy-MM-dd", "dd MMM yyyy")

        assertEquals("15 Jul 2024", formatted)
    }

    @Test
    fun `convertDate returns empty string on invalid date`() {
        val formatted = Util.convertDate("invalid-date", "yyyy-MM-dd", "dd MMM yyyy")

        assertEquals("", formatted)
    }

    @Test
    fun `readableFileSize formats bytes kilobytes megabytes and non-positive values`() {
        assertEquals("0 Bytes", Util.readableFileSize(0))
        assertEquals("0 Bytes", Util.readableFileSize(-100))
        assertEquals("512 Bytes", Util.readableFileSize(512))
        assertEquals("1 kB", Util.readableFileSize(1024))
        assertEquals("1.5 kB", Util.readableFileSize(1536))
        assertEquals("1 MB", Util.readableFileSize(1024L * 1024L))
        assertEquals("1 GB", Util.readableFileSize(1024L * 1024L * 1024L))
    }

    @Test
    fun `currencyFormatter formats numbers with comma grouping separator`() {
        assertEquals("0", Util.currencyFormatter("0"))
        assertEquals("1,000", Util.currencyFormatter("1000"))
        assertEquals("1,500,000", Util.currencyFormatter("1500000"))
    }

    @Test
    fun `getScriptAutoPlayYoutube embeds video key in iframe url`() {
        val html = Util.getScriptAutoPlayYoutube("dQw4w9WgXcQ")

        assertTrue(html.contains("https://www.youtube.com/embed/dQw4w9WgXcQ?enablejsapi=1&autoplay=1"))
        assertTrue(html.contains("onYouTubeIframeAPIReady"))
        assertTrue(html.contains("player.playVideo()"))
    }

    @Test
    fun `dateTimeToMillis converts date string to epoch seconds and returns 0 on error`() {
        val seconds1 = Util.dateTimeToMillis("2020-01-01", "yyyy-MM-dd")
        val seconds2 = Util.dateTimeToMillis("2021-01-01", "yyyy-MM-dd")

        assertTrue(seconds2 > seconds1)
        assertEquals(0L, Util.dateTimeToMillis("not-a-date", "yyyy-MM-dd"))
    }

    @Test
    fun `getAge formats years months weeks and days`() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH)

        val twentyYearsAgo = Calendar.getInstance().apply { add(Calendar.YEAR, -20) }
        assertTrue(Util.getAge(sdf.format(twentyYearsAgo.time), "yyyy-MM-dd")!!.endsWith("years old"))

        val threeMonthsAgo = Calendar.getInstance().apply { add(Calendar.MONTH, -3) }
        assertTrue(Util.getAge(sdf.format(threeMonthsAgo.time), "yyyy-MM-dd")!!.endsWith("months old"))

        val twoWeeksAgo = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -14) }
        assertTrue(Util.getAge(sdf.format(twoWeeksAgo.time), "yyyy-MM-dd")!!.endsWith("weeks old"))

        val sdfDateTime = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)
        val oneDayAgo = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        assertTrue(Util.getAge(sdfDateTime.format(oneDayAgo.time), "yyyy-MM-dd HH:mm:ss")!!.endsWith("days old"))
    }

    @Test
    fun `toProperCase capitalizes first character and lowercases remainder`() {
        assertEquals("Hello", Util.toProperCase("hELLO"))
        assertEquals("Movie", Util.toProperCase("movie"))
        assertEquals("A", Util.toProperCase("a"))
    }

    @Test
    fun `toProperCaseMoreThanOneWord formats every word in sentence`() {
        assertEquals("The Dark Knight", Util.toProperCaseMoreThanOneWord("the DARK knight"))
        assertEquals("Inception", Util.toProperCaseMoreThanOneWord("INCEPTION"))
    }

    @Test
    fun `deleteDir deletes files and nested directories and returns false for null`() {
        assertFalse(Util.deleteDir(null))

        val singleFile = tempFolder.newFile("sample.txt")
        singleFile.writeText("hello")
        assertTrue(Util.deleteDir(singleFile))
        assertFalse(singleFile.exists())

        val nestedDir = tempFolder.newFolder("cache", "sub")
        val nestedFile = File(nestedDir, "data.bin").apply { writeBytes(ByteArray(128)) }
        val rootDir = nestedDir.parentFile
        assertTrue(nestedFile.exists())
        assertTrue(Util.deleteDir(rootDir))
        assertFalse(rootDir!!.exists())
    }

    @Test
    fun `initializeCache sums sizes from internal and external cache directories`() {
        val internalCache = tempFolder.newFolder("internalCache")
        File(internalCache, "a.tmp").writeBytes(ByteArray(100))
        val subDir = File(internalCache, "sub").apply { mkdir() }
        File(subDir, "b.tmp").writeBytes(ByteArray(250))

        val externalCache = tempFolder.newFolder("externalCache")
        File(externalCache, "c.tmp").writeBytes(ByteArray(50))

        val context = mockk<Context>()
        every { context.cacheDir } returns internalCache
        every { context.externalCacheDir } returns externalCache

        assertEquals(400L, Util.initializeCache(context))
    }

    @Test
    fun `getAppVersion formats version name prefix and version code`() {
        val expectedPrefix = BuildConfig.VERSION_NAME.substring(0, 3)
        assertEquals("$expectedPrefix (${BuildConfig.VERSION_CODE})", Util.getAppVersion())
    }

    @Test
    fun `calculateNoOfColumns computes columns from screen width in dp`() {
        val metrics = DisplayMetrics().apply {
            widthPixels = 1080
            density = 2.0f // 540dp -> 540 / 180 = 3
        }
        val resources = mockk<Resources>()
        val context = mockk<Context>()
        every { resources.displayMetrics } returns metrics
        every { context.resources } returns resources

        assertEquals(3, Util.calculateNoOfColumns(context))
    }

    @Test
    fun `getGenre and getLanguage parse stored json from AppPreference`() {
        val context = mockk<Context>()
        mockkObject(AppPreference)

        every { AppPreference.getStringPreferenceByName(context, Constant.genreMovie) } returns
            """[{"id":28,"name":"Action"},{"id":18,"name":"Drama"}]"""
        every { AppPreference.getStringPreferenceByName(context, Constant.language) } returns
            """[{"iso_639_1":"en","english_name":"English","name":"English"},{"iso_639_1":"ja","english_name":"Japanese","name":"日本語"}]"""

        val genres = Util.getGenre(context, Constant.genreMovie)
        assertNotNull(genres)
        assertEquals(2, genres?.size)
        assertEquals("Action", genres?.get(0)?.name)

        assertEquals("Japanese", Util.getLanguage("ja", context))
        assertEquals("", Util.getLanguage("fr", context))
    }

    @Test
    fun `changeFocusable changeVisibility and changeEnabledStatus update all views`() {
        val view1 = mockk<View>(relaxed = true)
        val view2 = mockk<View>(relaxed = true)
        val views = arrayOf(view1, view2)

        Util.changeFocusable(views, false)
        Util.changeVisibility(views, View.GONE)
        Util.changeEnabledStatus(views, true)

        verify { view1.isFocusable = false }
        verify { view2.isFocusable = false }
        verify { view1.visibility = View.GONE }
        verify { view2.visibility = View.GONE }
        verify { view1.isEnabled = true }
        verify { view2.isEnabled = true }
    }
}
