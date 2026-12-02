package info.cancertools.data.model

data class CtcaeGrade(
    val grade: Int,
    val description: String
)

data class AdverseEvent(
    val name: String,
    val description: String,
    val notes: String,
    val socName: String,
    val meddraCode: String? = null,
    val changeNote: String? = null,
    val grades: List<CtcaeGrade>
)

data class CtcaeCategory(
    val name: String,
    val events: List<AdverseEvent>
)

enum class CtcaeVersion(
    val rawName: String,
    val displayName: String,
    val subtitle: String
) {
    V6("en_ctcae_v6", "CTCAE v6.0", "July 2025 • MedDRA 28.0 (Latest)"),
    V5("en_ctcae_v5", "CTCAE v5.0", "Nov 2017 • MedDRA 20.1"),
    V4("en_ctcae_v4", "CTCAE v4.03", "June 2010 • Legacy");

    companion object {
        fun fromRawName(rawName: String?): CtcaeVersion =
            entries.firstOrNull { it.rawName == rawName } ?: V6
    }
}
