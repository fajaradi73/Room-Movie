package id.fajarproject.roommovie.ui.widget.localeHelper


import android.content.res.Configuration
import androidx.core.os.ConfigurationCompat
import java.util.*

/**
 * Create by Fajar Adi Prasetyo on 22/07/2020.
 */
val Configuration.currentLocale: Locale
    get() = ConfigurationCompat.getLocales(this)[0] ?: Locale.getDefault()

fun Configuration.setCurrentLocale(locale: Locale) {
    this.setLocale(locale)
}