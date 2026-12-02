package info.cancertools

import info.cancertools.data.parser.MedicalXmlParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class MedicalXmlParserTest {

    private fun openRaw(name: String) =
        File("src/main/res/raw/$name").also {
            assertTrue("Missing raw file: ${it.absolutePath}", it.exists())
        }.inputStream()

    @Test
    fun parseCancerZones_loadsAllZonesAndCalculatesBreastStage() {
        val zones = openRaw("en_data_v7.xml").use { MedicalXmlParser.parseCancerZones(it) }
        assertEquals(9, zones.size)

        val breast = zones.flatMap { it.cancers }.firstOrNull { it.name == "Breast" }
        assertNotNull(breast)
        requireNotNull(breast)
        assertTrue(breast.tnmOn)

        val stage0 = MedicalXmlParser.calculateStage(breast, "Tis", "N0", "M0", "-")
        assertNotNull(stage0)
        assertEquals("Stage 0", stage0!!.stageLevel)
        assertEquals("Carcinoma in situ", stage0.tParam.desc)

        val stage2b = MedicalXmlParser.calculateStage(breast, "T2", "N1", "M0", "-")
        assertNotNull(stage2b)
        assertEquals("Stage IIB", stage2b!!.stageLevel)
    }

    @Test
    fun calculateStage_handlesMultipleStagesAndPrefixFallbacks() {
        val zones = openRaw("en_data_v7.xml").use { MedicalXmlParser.parseCancerZones(it) }
        val allCancers = zones.flatMap { it.cancers }

        val gist = allCancers.first { it.name == "Gastric GIST" }
        val gistResult = MedicalXmlParser.calculateStage(gist, "T1", "N0", "M0", "-")
        assertNotNull(gistResult)
        assertEquals("Stage IA / Stage II", gistResult!!.stageLevel)

        val penis = allCancers.first { it.name == "Penis" }
        val penisResult = MedicalXmlParser.calculateStage(penis, "T1a", "N0", "M0", "-")
        assertNotNull(penisResult)
        assertNotEquals("Description not available", penisResult!!.nParam.desc)

        // Verify every stage rule across all cancers resolves cleanly
        for (cancer in allCancers.filter { it.tnmOn }) {
            for (rule in cancer.stages) {
                val res = MedicalXmlParser.calculateStage(
                    cancer,
                    rule.cleanT,
                    rule.cleanN,
                    rule.cleanM,
                    rule.cleanG
                )
                assertNotNull("Failed for ${cancer.name} ${rule}", res)
            }
        }
    }

    @Test
    fun parseCtcaeV6_loads26SocsAnd850Events() {
        val categories = openRaw("en_ctcae_v6.xml").use { MedicalXmlParser.parseCtcaeCategories(it) }
        assertEquals(26, categories.size)
        val totalEvents = categories.sumOf { it.events.size }
        assertEquals(850, totalEvents)

        val anemia = categories.first().events.first { it.name == "Anemia" }
        assertEquals("10002272", anemia.meddraCode)
        assertEquals(5, anemia.grades.size)
    }

    @Test
    fun parseCtcaeV5AndV4_loadSuccessfully() {
        val v5 = openRaw("en_ctcae_v5.xml").use { MedicalXmlParser.parseCtcaeCategories(it) }
        val v4 = openRaw("en_ctcae_v4.xml").use { MedicalXmlParser.parseCtcaeCategories(it) }
        assertTrue(v5.isNotEmpty())
        assertTrue(v4.isNotEmpty())
    }
}
