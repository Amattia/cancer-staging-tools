package info.cancertools.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import info.cancertools.CancerStagingApp
import info.cancertools.data.local.BookmarkedCancerEntity
import info.cancertools.data.local.BookmarkedCtcaeEntity
import info.cancertools.data.local.BookmarkedStageEntity
import info.cancertools.data.model.AdverseEvent
import info.cancertools.data.model.BodyZone
import info.cancertools.data.model.CancerInfo
import info.cancertools.data.model.CtcaeCategory
import info.cancertools.data.model.CtcaeVersion
import info.cancertools.data.model.StagingResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as CancerStagingApp
    private val repository = app.medicalDataRepository
    private val dao = app.bookmarksDatabase.bookmarksDao()
    private val prefs = app.userPreferencesRepository

    val ctcaeVersion: StateFlow<CtcaeVersion> = prefs.ctcaeVersion.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        CtcaeVersion.V6
    )

    private val _zones = MutableStateFlow<List<BodyZone>>(emptyList())
    val zones: StateFlow<List<BodyZone>> = _zones.asStateFlow()

    private val _ctcaeCategories = MutableStateFlow<List<CtcaeCategory>>(emptyList())
    val ctcaeCategories: StateFlow<List<CtcaeCategory>> = _ctcaeCategories.asStateFlow()

    private val _isLoadingCancers = MutableStateFlow(true)
    val isLoadingCancers: StateFlow<Boolean> = _isLoadingCancers.asStateFlow()

    private val _isLoadingCtcae = MutableStateFlow(true)
    val isLoadingCtcae: StateFlow<Boolean> = _isLoadingCtcae.asStateFlow()

    val bookmarkedCancers: StateFlow<List<BookmarkedCancerEntity>> = dao.observeBookmarkedCancers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val bookmarkedCtcae: StateFlow<List<BookmarkedCtcaeEntity>> = dao.observeBookmarkedCtcae()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val bookmarkedStages: StateFlow<List<BookmarkedStageEntity>> = dao.observeBookmarkedStages()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            _isLoadingCancers.value = true
            _zones.value = repository.getCancerZones()
            _isLoadingCancers.value = false
        }

        viewModelScope.launch {
            ctcaeVersion.collectLatest { version ->
                _isLoadingCtcae.value = true
                _ctcaeCategories.value = repository.getCtcaeCategories(version)
                _isLoadingCtcae.value = false
            }
        }
    }

    fun setCtcaeVersion(version: CtcaeVersion) {
        viewModelScope.launch {
            prefs.setCtcaeVersion(version)
        }
    }

    fun toggleCancerBookmark(cancer: CancerInfo, isCurrentlyBookmarked: Boolean) {
        viewModelScope.launch {
            if (isCurrentlyBookmarked) {
                dao.deleteCancer(cancer.name)
            } else {
                dao.insertCancer(
                    BookmarkedCancerEntity(
                        cancerName = cancer.name,
                        zoneId = cancer.zoneId,
                        zoneName = cancer.zoneName
                    )
                )
            }
        }
    }

    fun removeCancerBookmark(cancerName: String) {
        viewModelScope.launch { dao.deleteCancer(cancerName) }
    }

    fun toggleCtcaeBookmark(
        event: AdverseEvent,
        version: CtcaeVersion,
        isCurrentlyBookmarked: Boolean
    ) {
        viewModelScope.launch {
            if (isCurrentlyBookmarked) {
                dao.deleteCtcae(event.name, version.rawName)
            } else {
                val gradeMap = event.grades.associateBy { it.grade }
                dao.insertCtcae(
                    BookmarkedCtcaeEntity(
                        eventName = event.name,
                        socName = event.socName,
                        version = version.rawName,
                        description = event.description,
                        notes = event.notes,
                        grade1 = gradeMap[1]?.description ?: "-",
                        grade2 = gradeMap[2]?.description ?: "-",
                        grade3 = gradeMap[3]?.description ?: "-",
                        grade4 = gradeMap[4]?.description ?: "-",
                        grade5 = gradeMap[5]?.description ?: "-"
                    )
                )
            }
        }
    }

    fun removeCtcaeBookmark(eventName: String, version: String) {
        viewModelScope.launch { dao.deleteCtcae(eventName, version) }
    }

    fun toggleStageBookmark(
        cancerName: String,
        result: StagingResult,
        isCurrentlyBookmarked: Boolean
    ) {
        viewModelScope.launch {
            if (isCurrentlyBookmarked) {
                dao.deleteStage(
                    cancerName = cancerName,
                    tLevel = result.tParam.level,
                    nLevel = result.nParam.level,
                    mLevel = result.mParam.level,
                    gLevel = result.gParam.level
                )
            } else {
                dao.insertStage(
                    BookmarkedStageEntity(
                        cancerName = cancerName,
                        stageLevel = result.stageLevel,
                        tLevel = result.tParam.level,
                        nLevel = result.nParam.level,
                        mLevel = result.mParam.level,
                        gLevel = result.gParam.level
                    )
                )
            }
        }
    }

    fun removeStageBookmark(item: BookmarkedStageEntity) {
        viewModelScope.launch {
            dao.deleteStage(item.cancerName, item.tLevel, item.nLevel, item.mLevel, item.gLevel)
        }
    }
}
