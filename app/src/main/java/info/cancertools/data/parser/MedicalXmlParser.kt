package info.cancertools.data.parser

import info.cancertools.data.model.AdverseEvent
import info.cancertools.data.model.BodyZone
import info.cancertools.data.model.CancerInfo
import info.cancertools.data.model.CtcaeCategory
import info.cancertools.data.model.CtcaeGrade
import info.cancertools.data.model.StageRule
import info.cancertools.data.model.StagingResult
import info.cancertools.data.model.TnmParam
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.InputStream
import javax.xml.parsers.DocumentBuilderFactory

object MedicalXmlParser {

    fun parseCancerZones(inputStream: InputStream): List<BodyZone> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(inputStream)
        val root = doc.documentElement
        val zones = mutableListOf<BodyZone>()

        val zNodes = root.childElements("zname")
        for (zEl in zNodes) {
            val zoneId = zEl.getAttribute("id")
            val zoneName = zEl.getAttribute("name")
            val cancers = mutableListOf<CancerInfo>()

            val subCancerNodes = zEl.getElementsByTagName("sub_cancer")
            for (i in 0 until subCancerNodes.length) {
                val subEl = subCancerNodes.item(i) as? Element ?: continue
                val cancerName = subEl.getAttribute("cancer_name")
                val tnmOn = subEl.getAttribute("tnm_on").equals("true", ignoreCase = true)

                val tClinical = mutableListOf<TnmParam>()
                val tPathologic = mutableListOf<TnmParam>()
                val nClinical = mutableListOf<TnmParam>()
                val nPathologic = mutableListOf<TnmParam>()
                val mClinical = mutableListOf<TnmParam>()
                val mPathologic = mutableListOf<TnmParam>()
                val grades = mutableListOf<TnmParam>()
                val stages = mutableListOf<StageRule>()
                val notesT = mutableListOf<String>()
                val notesN = mutableListOf<String>()
                val notesM = mutableListOf<String>()
                val notesS = mutableListOf<String>()
                var guidelineUrl: String? = null

                val children = subEl.childNodes
                for (j in 0 until children.length) {
                    val child = children.item(j) as? Element ?: continue
                    when (child.tagName) {
                        "t_parameter" -> {
                            val param = TnmParam(
                                level = child.getAttribute("t_level"),
                                desc = child.getAttribute("t_desc")
                            )
                            if (child.getAttribute("t_type") == "Clinical") {
                                tClinical.add(param)
                            } else {
                                tPathologic.add(param)
                            }
                        }
                        "n_parameter" -> {
                            val param = TnmParam(
                                level = child.getAttribute("n_level"),
                                desc = child.getAttribute("n_desc")
                            )
                            if (child.getAttribute("n_type") == "Clinical") {
                                nClinical.add(param)
                            } else {
                                nPathologic.add(param)
                            }
                        }
                        "m_parameter" -> {
                            val param = TnmParam(
                                level = child.getAttribute("m_level"),
                                desc = child.getAttribute("m_desc")
                            )
                            if (child.getAttribute("m_type") == "Clinical") {
                                mClinical.add(param)
                            } else {
                                mPathologic.add(param)
                            }
                        }
                        "g_parameter" -> {
                            grades.add(
                                TnmParam(
                                    level = child.getAttribute("g_level"),
                                    desc = child.getAttribute("g_desc")
                                )
                            )
                        }
                        "stage" -> {
                            stages.add(
                                StageRule(
                                    level = child.getAttribute("stage_level"),
                                    tLevel = child.getAttribute("stage_t"),
                                    nLevel = child.getAttribute("stage_n"),
                                    mLevel = child.getAttribute("stage_m"),
                                    gLevel = child.getAttribute("stage_g"),
                                    type = child.getAttribute("s_type")
                                )
                            )
                        }
                        "notes" -> {
                            child.getAttribute("t_note").takeIf { it.isNotBlank() }?.let(notesT::add)
                            child.getAttribute("n_note").takeIf { it.isNotBlank() }?.let(notesN::add)
                            child.getAttribute("m_note").takeIf { it.isNotBlank() }?.let(notesM::add)
                            child.getAttribute("s_note").takeIf { it.isNotBlank() }?.let(notesS::add)
                        }
                        "guideline" -> {
                            guidelineUrl = child.getAttribute("url").takeIf { it.isNotBlank() }
                        }
                    }
                }

                cancers.add(
                    CancerInfo(
                        name = cancerName,
                        zoneId = zoneId,
                        zoneName = zoneName,
                        tnmOn = tnmOn,
                        tClinical = tClinical,
                        tPathologic = tPathologic,
                        nClinical = nClinical,
                        nPathologic = nPathologic,
                        mClinical = mClinical,
                        mPathologic = mPathologic,
                        grades = grades,
                        stages = stages,
                        notesT = notesT,
                        notesN = notesN,
                        notesM = notesM,
                        notesS = notesS,
                        guidelineUrl = guidelineUrl
                    )
                )
            }

            zones.add(BodyZone(id = zoneId, name = zoneName, cancers = cancers))
        }
        return zones
    }

    fun parseCtcaeCategories(inputStream: InputStream): List<CtcaeCategory> {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(inputStream)
        val root = doc.documentElement
        val categories = mutableListOf<CtcaeCategory>()

        for (socEl in root.childElements("soc")) {
            val socName = socEl.getAttribute("name")
            val events = mutableListOf<AdverseEvent>()

            for (advEl in socEl.childElements("adverse")) {
                val grades = advEl.childElements("grade").mapNotNull { gEl ->
                    val gradeNum = gEl.getAttribute("n_grade").toIntOrNull() ?: return@mapNotNull null
                    CtcaeGrade(
                        grade = gradeNum,
                        description = gEl.getAttribute("n_desc").ifBlank { "-" }
                    )
                }.sortedBy { it.grade }

                events.add(
                    AdverseEvent(
                        name = advEl.getAttribute("adverse_event"),
                        description = advEl.getAttribute("adverse_desc").ifBlank { "-" },
                        notes = advEl.getAttribute("adverse_notes"),
                        socName = socName,
                        meddraCode = advEl.getAttribute("meddra_code").takeIf { it.isNotBlank() },
                        changeNote = advEl.getAttribute("change_note").takeIf { it.isNotBlank() },
                        grades = grades
                    )
                )
            }
            categories.add(CtcaeCategory(name = socName, events = events))
        }
        return categories
    }

    fun calculateStage(
        cancer: CancerInfo,
        t: String,
        n: String,
        m: String,
        g: String
    ): StagingResult? {
        val cleanT = t.replace("*", "")
        val cleanN = n.replace("*", "")
        val cleanM = m.replace("*", "")
        val cleanG = g.replace("*", "")

        val matchedLevels = cancer.stages
            .filter { rule ->
                rule.cleanT == cleanT &&
                    rule.cleanN == cleanN &&
                    rule.cleanM == cleanM &&
                    rule.cleanG == cleanG
            }
            .map { it.level }
            .distinct()

        if (matchedLevels.isEmpty()) return null

        return buildStagingResult(
            cancer = cancer,
            stageLevel = matchedLevels.joinToString(" / "),
            t = cleanT,
            n = cleanN,
            m = cleanM,
            g = cleanG
        )
    }

    fun buildStagingResult(
        cancer: CancerInfo,
        stageLevel: String,
        t: String,
        n: String,
        m: String,
        g: String
    ): StagingResult {
        val cleanT = t.replace("*", "")
        val cleanN = n.replace("*", "")
        val cleanM = m.replace("*", "")
        val cleanG = g.replace("*", "")

        val tParam = resolveParam(cleanT, cancer.tClinical + cancer.tPathologic)
        val nParam = resolveParam(cleanN, cancer.nClinical + cancer.nPathologic)
        val mParam = resolveParam(cleanM, cancer.mClinical + cancer.mPathologic)
        val gParam = if (cleanG == "-" || cleanG.isBlank()) {
            TnmParam("-", "Not applicable")
        } else {
            resolveParam(cleanG, cancer.grades)
        }

        return StagingResult(
            stageLevel = stageLevel,
            tParam = tParam,
            nParam = nParam,
            mParam = mParam,
            gParam = gParam
        )
    }

    private fun resolveParam(level: String, candidates: List<TnmParam>): TnmParam {
        if (level.startsWith("Any", ignoreCase = true)) {
            return TnmParam(level, "Any $level category")
        }
        // 1. Exact match
        candidates.firstOrNull { it.level.equals(level, ignoreCase = true) }?.let { return it }

        // 2. Match ignoring c/p clinical-pathologic prefix (e.g. N0 vs cN0 / pN0)
        val stripped = level.removePrefix("c").removePrefix("p")
        candidates.firstOrNull {
            it.level.removePrefix("c").removePrefix("p").equals(stripped, ignoreCase = true)
        }?.let { return TnmParam(level, it.desc) }

        // 3. Parent category fallback (e.g. N1mi -> N1, T1a -> T1)
        for (trimLen in 1 until stripped.length) {
            val prefix = stripped.dropLast(trimLen)
            if (prefix.length < 2) break
            candidates.firstOrNull {
                it.level.removePrefix("c").removePrefix("p").equals(prefix, ignoreCase = true)
            }?.let { return TnmParam(level, "${it.desc} (see ${it.level})") }
        }

        // 4. Subcategory aggregation fallback (e.g. T4 -> T4a / T4b)
        val subMatches = candidates.filter {
            val cStripped = it.level.removePrefix("c").removePrefix("p")
            cStripped.startsWith(stripped, ignoreCase = true) && cStripped.length > stripped.length
        }
        if (subMatches.isNotEmpty()) {
            val combined = subMatches.joinToString("; ") { "${it.level}: ${it.desc}" }
            return TnmParam(level, combined)
        }

        return TnmParam(level, "Description not available")
    }

    private fun Element.childElements(tagName: String): List<Element> {
        val result = mutableListOf<Element>()
        val children = childNodes
        for (i in 0 until children.length) {
            val node = children.item(i)
            if (node.nodeType == Node.ELEMENT_NODE && (node as Element).tagName == tagName) {
                result.add(node)
            }
        }
        return result
    }
}
