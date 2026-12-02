package info.cancertools.ui.common

import androidx.annotation.DrawableRes
import info.cancertools.R

object ZoneImageMapper {
    @DrawableRes
    fun imageForZone(zoneId: String): Int = when (zoneId.lowercase()) {
        "breast" -> R.drawable.zone_breast
        "central_nervous_system" -> R.drawable.zone_central_nervous_system
        "digestive_system" -> R.drawable.zone_digestive_system
        "genitourinary_sites" -> R.drawable.zone_genitourinary_sites
        "gynecologic_sites" -> R.drawable.zone_gynecologic_sites
        "head_and_neck" -> R.drawable.zone_head_and_neck
        "lymphoid_neoplasm" -> R.drawable.zone_lymphoid_neoplasm
        "musculoskeletal_sites" -> R.drawable.zone_musculoskeletal_sites
        "ophthalmic_sites" -> R.drawable.zone_ophthalmic_sites
        "skin" -> R.drawable.zone_skin
        "thorax" -> R.drawable.zone_thorax
        else -> R.drawable.zone_thorax
    }
}
