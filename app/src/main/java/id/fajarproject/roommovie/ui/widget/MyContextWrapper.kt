package id.fajarproject.roommovie.ui.widget

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import androidx.core.os.ConfigurationCompat
import java.util.*


/**
 * Create by Fajar Adi Prasetyo on 22/07/2020.
 */

class MyContextWrapper(base: Context?) : ContextWrapper(base) {
    companion object {
        fun wrap(baseContext: Context, language: String): ContextWrapper {
            var context = baseContext
            val config: Configuration =
                context.resources.configuration
            if (language != "") {
                val locale = Locale(language)
                Locale.setDefault(locale)
                config.setLocale(locale)
                config.setLayoutDirection(locale)
                context = context.createConfigurationContext(config)
            }
            return MyContextWrapper(context)
        }

        fun getSystemLocale(config: Configuration): Locale {
            return ConfigurationCompat.getLocales(config)[0] ?: Locale.getDefault()
        }
    }
}