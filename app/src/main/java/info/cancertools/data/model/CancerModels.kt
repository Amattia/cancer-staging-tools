package info.cancertools.data.model

data class TnmParam(
    val level: String,
    val desc: String
)

data class StageRule(
    val level: String,
    val tLevel: String,
    val nLevel: String,
    val mLevel: String,
    val gLevel: String,
    val type: String = ""
) {
    val cleanT: String get() = tLevel.replace("*", "")
    val cleanN: String get() = nLevel.replace("*", "")
    val cleanM: String get() = mLevel.replace("*", "")
    val cleanG: String get() = gLevel.replace("*", "")
}

data class CancerInfo(
    val name: String,
    val zoneId: String,
    val zoneName: String,
    val tnmOn: Boolean,
    val tClinical: List<TnmParam> = emptyList(),
    val tPathologic: List<TnmParam> = emptyList(),
    val nClinical: List<TnmParam> = emptyList(),
    val nPathologic: List<TnmParam> = emptyList(),
    val mClinical: List<TnmParam> = emptyList(),
    val mPathologic: List<TnmParam> = emptyList(),
    val grades: List<TnmParam> = emptyList(),
    val stages: List<StageRule> = emptyList(),
    val notesT: List<String> = emptyList(),
    val notesN: List<String> = emptyList(),
    val notesM: List<String> = emptyList(),
    val notesS: List<String> = emptyList(),
    val guidelineUrl: String? = null
)

data class BodyZone(
    val id: String,
    val name: String,
    val cancers: List<CancerInfo>
)

data class StagingResult(
    val stageLevel: String,
    val tParam: TnmParam,
    val nParam: TnmParam,
    val mParam: TnmParam,
    val gParam: TnmParam
)
