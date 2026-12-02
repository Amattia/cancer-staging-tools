package info.cancertools.data.repository

import android.content.Context
import info.cancertools.R
import info.cancertools.data.model.AdverseEvent
import info.cancertools.data.model.BodyZone
import info.cancertools.data.model.CancerInfo
import info.cancertools.data.model.CtcaeCategory
import info.cancertools.data.model.CtcaeVersion
import info.cancertools.data.parser.MedicalXmlParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class MedicalDataRepository(private val context: Context) {
    private val cancerMutex = Mutex()
    private val ctcaeMutex = Mutex()

    private var cachedZones: List<BodyZone>? = null
    private val cachedCtcae = mutableMapOf<CtcaeVersion, List<CtcaeCategory>>()

    suspend fun getCancerZones(): List<BodyZone> = cancerMutex.withLock {
        cachedZones?.let { return it }
        withContext(Dispatchers.IO) {
            context.resources.openRawResource(R.raw.en_data_v7).use { stream ->
                MedicalXmlParser.parseCancerZones(stream)
            }
        }.also { cachedZones = it }
    }

    suspend fun findCancer(cancerName: String): CancerInfo? =
        getCancerZones().flatMap { it.cancers }.firstOrNull { it.name == cancerName }

    suspend fun getCtcaeCategories(version: CtcaeVersion): List<CtcaeCategory> = ctcaeMutex.withLock {
        cachedCtcae[version]?.let { return it }
        val resId = when (version) {
            CtcaeVersion.V6 -> R.raw.en_ctcae_v6
            CtcaeVersion.V5 -> R.raw.en_ctcae_v5
            CtcaeVersion.V4 -> R.raw.en_ctcae_v4
        }
        withContext(Dispatchers.IO) {
            context.resources.openRawResource(resId).use { stream ->
                MedicalXmlParser.parseCtcaeCategories(stream)
            }
        }.also { cachedCtcae[version] = it }
    }

    suspend fun findAdverseEvent(
        version: CtcaeVersion,
        socName: String,
        eventName: String
    ): AdverseEvent? =
        getCtcaeCategories(version)
            .firstOrNull { it.name == socName }
            ?.events
            ?.firstOrNull { it.name == eventName }
}
