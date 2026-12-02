package info.cancertools

import android.app.Application
import info.cancertools.data.local.BookmarksDatabase
import info.cancertools.data.preferences.UserPreferencesRepository
import info.cancertools.data.repository.MedicalDataRepository

class CancerStagingApp : Application() {
    lateinit var medicalDataRepository: MedicalDataRepository
        private set
    lateinit var bookmarksDatabase: BookmarksDatabase
        private set
    lateinit var userPreferencesRepository: UserPreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        medicalDataRepository = MedicalDataRepository(this)
        bookmarksDatabase = BookmarksDatabase.getInstance(this)
        userPreferencesRepository = UserPreferencesRepository(this)
    }
}
