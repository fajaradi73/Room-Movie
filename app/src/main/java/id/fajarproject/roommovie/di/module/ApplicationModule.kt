package id.fajarproject.roommovie.di.module

import android.app.Application
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.fajarproject.roommovie.BaseApp
import id.fajarproject.roommovie.di.component.ApplicationComponent
import id.fajarproject.roommovie.di.scope.PerApplication
import javax.inject.Singleton


/**
 * Create by Fajar Adi Prasetyo on 01/07/2020.
 */
@Module
@InstallIn(SingletonComponent::class)
class ApplicationModule {

    @Provides
    @Singleton
    @PerApplication
    fun provideApplication(baseApp: BaseApp): Application {
        return baseApp
    }
}