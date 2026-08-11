package id.fajarproject.roommovie.di.component

import dagger.BindsInstance
import dagger.Component
import id.fajarproject.roommovie.BaseApp
import id.fajarproject.roommovie.di.module.ApplicationModule

/**
 * Create by Fajar Adi Prasetyo on 01/07/2020.
 */

@Component(modules = [ApplicationModule::class])
interface ApplicationComponent {

    fun inject(application: BaseApp)

    @Component.Builder
    interface Builder {
        @BindsInstance
        fun baseApp(baseApp: BaseApp): Builder
        fun build(): ApplicationComponent
    }
}