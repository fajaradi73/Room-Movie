package id.fajarproject.roommovie.ui.widget.localeHelper

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.content.res.Resources
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Locale

class LocaleHelperTest {

    private lateinit var originalLocale: Locale

    @Before
    fun setUp() {
        originalLocale = Locale.getDefault()
        Locale.setDefault(Locale.US)
    }

    @After
    fun tearDown() {
        Locale.setDefault(originalLocale)
    }

    @Test
    fun `Locales exposes expected locale definitions and RTL language set`() {
        assertEquals("tr", Locales.Turkish.language)
        assertEquals("TR", Locales.Turkish.country)
        assertEquals("ro", Locales.Romanian.language)
        assertEquals("pl", Locales.Polish.language)
        assertEquals("hi", Locales.Hindi.language)
        assertEquals("ur", Locales.Urdu.language)
        assertTrue(Locales.RTL.contains("ar"))
        assertTrue(Locales.RTL.contains("fa"))
        assertTrue(Locales.RTL.contains("ur"))
        assertFalse(Locales.RTL.contains("en"))
    }

    @Test
    fun `isRTL identifies RTL and LTR locales accurately`() {
        assertTrue(LocaleHelper.isRTL(Locale("ar", "SA")))
        assertTrue(LocaleHelper.isRTL(Locale("fa", "IR")))
        assertTrue(LocaleHelper.isRTL(Locales.Urdu))
        assertFalse(LocaleHelper.isRTL(Locale.ENGLISH))
        assertFalse(LocaleHelper.isRTL(Locale("id", "ID")))
    }

    @Test
    fun `getLocale loads persisted language and country from SharedPreferences`() {
        val prefs = mockk<SharedPreferences>()
        val context = mockk<Context>()
        every { context.getSharedPreferences(LocaleHelper::class.java.name, Context.MODE_PRIVATE) } returns prefs
        every { prefs.getString("Locale.Helper.Selected.Language", any()) } returns "ja"
        every { prefs.getString("Locale.Helper.Selected.Country", any()) } returns "JP"

        val locale = LocaleHelper.getLocale(context)

        assertEquals("ja", locale.language)
        assertEquals("JP", locale.country)
    }

    @Test
    fun `setLocale persists locale updates configuration and returns new context`() {
        val editor = mockk<SharedPreferences.Editor>(relaxed = true)
        every { editor.putString(any(), any()) } returns editor

        val prefs = mockk<SharedPreferences>()
        every { prefs.edit() } returns editor

        val config = mockk<Configuration>(relaxed = true)
        val resources = mockk<Resources>()
        every { resources.configuration } returns config

        val updatedContext = mockk<Context>()
        val context = mockk<Context>()
        every { context.getSharedPreferences(LocaleHelper::class.java.name, Context.MODE_PRIVATE) } returns prefs
        every { context.resources } returns resources
        every { context.createConfigurationContext(config) } returns updatedContext

        val targetLocale = Locale("id", "ID")
        val result = LocaleHelper.setLocale(context, targetLocale)

        assertEquals(updatedContext, result)
        assertEquals(targetLocale, Locale.getDefault())
        verify { editor.putString("Locale.Helper.Selected.Language", targetLocale.language) }
        verify { editor.putString("Locale.Helper.Selected.Country", "ID") }
        verify { editor.apply() }
        verify { config.setLocale(targetLocale) }
        verify { config.setLayoutDirection(targetLocale) }
    }
}
