package id.fajarproject.roommovie.ui.splashscreen

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import id.fajarproject.roommovie.R
import id.fajarproject.roommovie.ui.home.HomeActivity
import id.fajarproject.roommovie.util.AppPreference
import id.fajarproject.roommovie.util.Constant

/**
 * Create by Fajar Adi Prasetyo on 01/07/2020.
 */
class SplashScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppPreference.writePreference(this, Constant.tag, getString(R.string.movie))
        startActivity(Intent(this, HomeActivity::class.java))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            try {
                this.javaClass.getMethod(
                    "overrideActivityTransition",
                    Int::class.javaPrimitiveType,
                    Int::class.javaPrimitiveType,
                    Int::class.javaPrimitiveType
                ).invoke(this, 0, R.anim.fade_in, R.anim.fade_out) // 0 is OVERRIDE_TRANSITION_OPEN
            } catch (e: Exception) {
                // fallback
            }
        } else {
            try {
                this.javaClass.getMethod(
                    "overridePendingTransition",
                    Int::class.javaPrimitiveType,
                    Int::class.javaPrimitiveType
                ).invoke(this, R.anim.fade_in, R.anim.fade_out)
            } catch (e: Exception) {
                // fallback
            }
        }
        finish()
    }
}