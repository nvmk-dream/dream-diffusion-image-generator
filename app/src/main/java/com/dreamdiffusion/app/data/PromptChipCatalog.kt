package com.dreamdiffusion.app.data

import androidx.annotation.DrawableRes
import com.dreamdiffusion.app.R

/**
 * A single selectable visual option in Prompt Studio.
 * Either [drawableRes] (photo thumbnail) or [swatchColors] (color swatch circle) is provided.
 */
data class PromptChipOption(
    val id: String,
    val label: String,
    val promptTag: String,
    @DrawableRes val drawableRes: Int? = null,
    val swatchColors: List<Long>? = null,
    val info: String? = null
)

/**
 * Single-select sub-category group (selecting one option replaces any other active option in this group).
 */
data class PromptChipGroup(
    val id: String,
    val title: String,
    val subtitle: String,
    val options: List<PromptChipOption>,
    val thumbnailAspectRatio: Float = 0.80f,
    val fitFullImage: Boolean = false,
    val centerImage: Boolean = false,
    val columns: Int = 3,
    val multiSelect: Boolean = false,
    val isPillMode: Boolean = false
)

/**
 * Top-level section tab in the Quick Visual Picker (e.g. A. Hair Style, B. Hair Colour).
 */
data class PromptChipSection(
    val id: String,
    val code: String,
    val title: String,
    val groups: List<PromptChipGroup>
)

object PromptChipCatalog {

    val hairLengthGroup = PromptChipGroup(
        id = "hair_length",
        title = "Length",
        subtitle = "முடி நீளம்",
        options = listOf(
            PromptChipOption(
                id = "len_very_short",
                label = "Very Short",
                promptTag = "very short pixie length hair",
                drawableRes = R.drawable.hair_len_very_short
            ),
            PromptChipOption(
                id = "len_chin",
                label = "Chin Length",
                promptTag = "chin-length short hair",
                drawableRes = R.drawable.hair_len_chin
            ),
            PromptChipOption(
                id = "len_shoulder",
                label = "Shoulder",
                promptTag = "shoulder-length medium hair",
                drawableRes = R.drawable.hair_len_shoulder
            ),
            PromptChipOption(
                id = "len_mid_back",
                label = "Mid-Back",
                promptTag = "mid-back long hair",
                drawableRes = R.drawable.hair_len_mid_back
            ),
            PromptChipOption(
                id = "len_waist",
                label = "Waist Long",
                promptTag = "very long waist-length hair",
                drawableRes = R.drawable.hair_len_waist
            )
        )
    )

    val hairCutGroup = PromptChipGroup(
        id = "hair_cut",
        title = "Hair Cut",
        subtitle = "ஹேர் கட் (17 styles)",
        options = listOf(
            // Image 2 (HD)
            PromptChipOption(
                id = "cut_shag",
                label = "Shag Cut",
                promptTag = "shag haircut",
                drawableRes = R.drawable.hair_cut_shag
            ),
            PromptChipOption(
                id = "cut_shaggy",
                label = "Shaggy Cut",
                promptTag = "shaggy layered haircut",
                drawableRes = R.drawable.hair_cut_shaggy
            ),
            PromptChipOption(
                id = "cut_wolf",
                label = "Wolf Cut",
                promptTag = "wolf cut hairstyle",
                drawableRes = R.drawable.hair_cut_wolf
            ),
            PromptChipOption(
                id = "cut_straight",
                label = "Straight Cut",
                promptTag = "straight cut sleek hair",
                drawableRes = R.drawable.hair_cut_straight
            ),
            PromptChipOption(
                id = "cut_blunt",
                label = "Blunt Cut",
                promptTag = "blunt cut hair",
                drawableRes = R.drawable.hair_cut_blunt
            ),
            PromptChipOption(
                id = "cut_asymmetrical",
                label = "Asymmetrical",
                promptTag = "asymmetrical haircut",
                drawableRes = R.drawable.hair_cut_asymmetrical
            ),
            PromptChipOption(
                id = "cut_butterfly",
                label = "Butterfly Cut",
                promptTag = "butterfly cut voluminous layered hair",
                drawableRes = R.drawable.hair_cut_butterfly
            ),
            PromptChipOption(
                id = "cut_hime",
                label = "Hime Cut",
                promptTag = "hime cut with straight bangs",
                drawableRes = R.drawable.hair_cut_hime
            ),
            // Image 3 (unique cuts only; Straight/Shag/Wolf deduplicated above)
            PromptChipOption(
                id = "cut_layered",
                label = "Layered Cut",
                promptTag = "layered haircut",
                drawableRes = R.drawable.hair_cut_layered
            ),
            PromptChipOption(
                id = "cut_face_framing",
                label = "Face Framing",
                promptTag = "face framing layered hair",
                drawableRes = R.drawable.hair_cut_face_framing
            ),
            PromptChipOption(
                id = "cut_long_bob",
                label = "Long Bob (Lob)",
                promptTag = "long bob lob haircut",
                drawableRes = R.drawable.hair_cut_long_bob
            ),
            PromptChipOption(
                id = "cut_wispy_bangs",
                label = "Wispy Bangs",
                promptTag = "wispy bangs hairstyle",
                drawableRes = R.drawable.hair_cut_wispy_bangs
            ),
            PromptChipOption(
                id = "cut_curtain_bangs",
                label = "Curtain Bangs",
                promptTag = "curtain bangs hairstyle",
                drawableRes = R.drawable.hair_cut_curtain_bangs
            ),
            PromptChipOption(
                id = "cut_short_bob",
                label = "Short Bob",
                promptTag = "short bob haircut",
                drawableRes = R.drawable.hair_cut_short_bob
            ),
            PromptChipOption(
                id = "cut_pixie",
                label = "Pixie Cut",
                promptTag = "pixie cut short hair",
                drawableRes = R.drawable.hair_cut_pixie
            ),
            PromptChipOption(
                id = "cut_u_cut",
                label = "U Cut",
                promptTag = "U-cut long hair",
                drawableRes = R.drawable.hair_cut_u_cut
            ),
            PromptChipOption(
                id = "cut_v_cut",
                label = "V Cut",
                promptTag = "V-cut layered long hair",
                drawableRes = R.drawable.hair_cut_v_cut
            )
        )
    )

    val hairTiedGroup = PromptChipGroup(
        id = "hair_tied",
        title = "Tied & Bun",
        subtitle = "போனிடெயில், பன் & கட்டிய ஸ்டைல்",
        options = listOf(
            PromptChipOption(
                id = "tied_half_up",
                label = "Half-Up Hair",
                promptTag = "half-up half-down hairstyle",
                drawableRes = R.drawable.hair_tied_half_up
            ),
            PromptChipOption(
                id = "tied_one_side_up",
                label = "One Side Up",
                promptTag = "one side up hairstyle",
                drawableRes = R.drawable.hair_tied_one_side_up
            ),
            PromptChipOption(
                id = "tied_ponytail",
                label = "Ponytail",
                promptTag = "neat ponytail",
                drawableRes = R.drawable.hair_tied_ponytail
            ),
            PromptChipOption(
                id = "tied_high_ponytail",
                label = "High Ponytail",
                promptTag = "high ponytail",
                drawableRes = R.drawable.hair_tied_high_ponytail
            ),
            PromptChipOption(
                id = "tied_low_ponytail",
                label = "Low Ponytail",
                promptTag = "low ponytail",
                drawableRes = R.drawable.hair_tied_low_ponytail
            ),
            PromptChipOption(
                id = "tied_side_ponytail",
                label = "Side Ponytail",
                promptTag = "side ponytail",
                drawableRes = R.drawable.hair_tied_side_ponytail
            ),
            PromptChipOption(
                id = "tied_twintails",
                label = "Twintails",
                promptTag = "twintails pigtails hairstyle",
                drawableRes = R.drawable.hair_tied_twintails
            ),
            PromptChipOption(
                id = "tied_low_twintails",
                label = "Low Twintails",
                promptTag = "low twintails hairstyle",
                drawableRes = R.drawable.hair_tied_low_twintails
            ),
            PromptChipOption(
                id = "tied_bun",
                label = "Hair Bun",
                promptTag = "hair bun updo",
                drawableRes = R.drawable.hair_tied_bun
            ),
            PromptChipOption(
                id = "tied_double_bun",
                label = "Double Bun",
                promptTag = "double space buns hairstyle",
                drawableRes = R.drawable.hair_tied_double_bun
            )
        )
    )

    val hairBraidGroup = PromptChipGroup(
        id = "hair_braids",
        title = "Braids",
        subtitle = "பின்னல் வகைகள்",
        options = listOf(
            PromptChipOption(
                id = "braid_braided",
                label = "Braided",
                promptTag = "braided hair",
                drawableRes = R.drawable.hair_braid_braided
            ),
            PromptChipOption(
                id = "braid_single",
                label = "Single Braid",
                promptTag = "single long braid",
                drawableRes = R.drawable.hair_braid_single
            ),
            PromptChipOption(
                id = "braid_side",
                label = "Side Braid",
                promptTag = "side braid over shoulder",
                drawableRes = R.drawable.hair_braid_side
            ),
            PromptChipOption(
                id = "braid_twin",
                label = "Twin Braids",
                promptTag = "twin double braids",
                drawableRes = R.drawable.hair_braid_twin
            ),
            PromptChipOption(
                id = "braid_crown",
                label = "Crown Braid",
                promptTag = "crown halo braid",
                drawableRes = R.drawable.hair_braid_crown
            ),
            PromptChipOption(
                id = "braid_cornrows",
                label = "Cornrows",
                promptTag = "cornrows braided hair",
                drawableRes = R.drawable.hair_braid_cornrows
            ),
            PromptChipOption(
                id = "braid_dreadlocks",
                label = "Dreadlocks",
                promptTag = "dreadlocks hairstyle",
                drawableRes = R.drawable.hair_braid_dreadlocks
            )
        )
    )

    val hairColourGroup = PromptChipGroup(
        id = "hair_colour",
        title = "Hair Colour",
        subtitle = "முடி நிறம் (Color Swatches)",
        options = listOf(
            PromptChipOption("col_jet_black", "Jet Black", "jet black hair", swatchColors = listOf(0xFF0A0A0D, 0xFF1F2229)),
            PromptChipOption("col_nat_black", "Natural Black", "natural dark black hair", swatchColors = listOf(0xFF1C1817, 0xFF2E2724)),
            PromptChipOption("col_dark_brown", "Dark Brown", "dark brown hair", swatchColors = listOf(0xFF332117, 0xFF4A3123)),
            PromptChipOption("col_chestnut", "Chestnut", "chestnut brown hair", swatchColors = listOf(0xFF5C3320, 0xFF7A472D)),
            PromptChipOption("col_caramel", "Caramel", "warm caramel brown hair", swatchColors = listOf(0xFF8C582B, 0xFFB87B42)),
            PromptChipOption("col_auburn", "Auburn", "auburn reddish brown hair", swatchColors = listOf(0xFF6B281B, 0xFF943C29)),
            PromptChipOption("col_burgundy", "Burgundy", "deep burgundy wine red hair", swatchColors = listOf(0xFF4D1221, 0xFF7D2239)),
            PromptChipOption("col_copper", "Copper Red", "copper ginger red hair", swatchColors = listOf(0xFFA84420, 0xFFD46233)),
            PromptChipOption("col_honey_blonde", "Honey Blonde", "honey blonde hair", swatchColors = listOf(0xFFB88B44, 0xFFD9B266)),
            PromptChipOption("col_platinum", "Platinum", "platinum blonde hair", swatchColors = listOf(0xFFD9D5C7, 0xFFF2EFE6)),
            PromptChipOption("col_ash_grey", "Ash Grey", "ash grey hair", swatchColors = listOf(0xFF6E7175, 0xFF9B9FA6)),
            PromptChipOption("col_silver", "Silver White", "silver white hair", swatchColors = listOf(0xFFC4C9D1, 0xFFEDF0F5)),
            PromptChipOption("col_rose_pink", "Rose Pink", "soft rose pink hair", swatchColors = listOf(0xFFC46B84, 0xFFE699AE)),
            PromptChipOption("col_midnight_blue", "Midnight Blue", "midnight dark blue hair", swatchColors = listOf(0xFF102042, 0xFF24427A)),
            PromptChipOption("col_highlights", "Highlights", "dark hair with caramel balayage highlights", swatchColors = listOf(0xFF2B1C14, 0xFFB88346, 0xFF3B261B)),
            PromptChipOption("col_ombre", "Ombre", "dark roots to warm brown ombre hair", swatchColors = listOf(0xFF1A1412, 0xFF6E4326, 0xFFC79458))
        )
    )

    val bodyTypeGroup = PromptChipGroup(
        id = "body_type",
        title = "Body Type",
        subtitle = "உடல் அமைப்பு (13 body types)",
        thumbnailAspectRatio = 0.44f,
        fitFullImage = true,
        options = listOf(
            PromptChipOption("body_slim", "Slim", "slim slender body", drawableRes = R.drawable.body_slim),
            PromptChipOption("body_lean", "Lean", "lean toned slim body", drawableRes = R.drawable.body_lean),
            PromptChipOption("body_average", "Average", "average balanced body type", drawableRes = R.drawable.body_average),
            PromptChipOption("body_medium", "Medium", "medium body build with soft curves", drawableRes = R.drawable.body_medium),
            PromptChipOption("body_medium_build", "Medium Build", "medium fit balanced body build", drawableRes = R.drawable.body_medium_build),
            PromptChipOption("body_medium_curvy", "Medium Curvy", "medium curvy hourglass body", drawableRes = R.drawable.body_medium_curvy),
            PromptChipOption("body_full_curvy", "Full Curvy", "full curvy voluptuous body with wide hips", drawableRes = R.drawable.body_full_curvy),
            PromptChipOption("body_chubby", "Chubby", "soft chubby curvy body", drawableRes = R.drawable.body_chubby),
            PromptChipOption("body_full_figured", "Full-Figured", "full-figured voluptuous curvy body", drawableRes = R.drawable.body_full_figured),
            PromptChipOption("body_plus_size", "Plus Size", "plus size fuller body", drawableRes = R.drawable.body_plus_size),
            PromptChipOption("body_heavyset", "Heavyset", "heavyset thick fuller body", drawableRes = R.drawable.body_heavyset),
            PromptChipOption("body_very_plus_size", "Very Plus Size", "very plus size heavy curvy body", drawableRes = R.drawable.body_very_plus_size),
            PromptChipOption("body_bbw", "BBW", "BBW very full-figured plus size body", drawableRes = R.drawable.body_bbw)
        )
    )

    val heightGroup = PromptChipGroup(
        id = "body_height",
        title = "Height",
        subtitle = "உயரம் (Short · Medium · Tall)",
        thumbnailAspectRatio = 0.48f,
        fitFullImage = true,
        options = listOf(
            PromptChipOption("height_short", "Short\n4'10\"–5'2\"", "petite short height woman", drawableRes = R.drawable.height_short),
            PromptChipOption("height_medium", "Medium\n5'3\"–5'6\"", "medium average height woman", drawableRes = R.drawable.height_medium),
            PromptChipOption("height_tall", "Tall\n5'7\"+", "tall height long-legged woman", drawableRes = R.drawable.height_tall)
        )
    )

    val skinToneGroup = PromptChipGroup(
        id = "skin_tone",
        title = "Skin Tone",
        subtitle = "சரும நிறம் (Natural Skin Swatches)",
        options = listOf(
            PromptChipOption("skin_porcelain", "Porcelain Fair", "porcelain fair skin tone", swatchColors = listOf(0xFFFCE9DF, 0xFFF5D8C9)),
            PromptChipOption("skin_fair_ivory", "Fair Ivory", "fair ivory skin tone", swatchColors = listOf(0xFFF6DDC9, 0xFFEBCBB2)),
            PromptChipOption("skin_light_fair", "Light Fair", "light fair warm skin tone", swatchColors = listOf(0xFFF1CFB3, 0xFFE3BC9C)),
            PromptChipOption("skin_fair_rosy", "Fair Rosy", "fair rosy undertone skin tone", swatchColors = listOf(0xFFF3CFC6, 0xFFE4B8AD)),
            PromptChipOption("skin_light_wheat", "Light Wheatish", "light wheatish Indian skin tone", swatchColors = listOf(0xFFE5BA96, 0xFFD4A37D)),
            PromptChipOption("skin_wheatish", "Wheatish", "natural wheatish Indian skin tone", swatchColors = listOf(0xFFD6A47B, 0xFFC28E65)),
            PromptChipOption("skin_golden_wheat", "Golden Wheat", "warm golden wheatish skin tone", swatchColors = listOf(0xFFC99364, 0xFFB37D4F)),
            PromptChipOption("skin_medium_olive", "Medium Olive", "medium olive skin tone", swatchColors = listOf(0xFFB88D68, 0xFFA17753)),
            PromptChipOption("skin_warm_tan", "Warm Tan", "warm tan caramel brown skin tone", swatchColors = listOf(0xFFA66F48, 0xFF8E5B37)),
            PromptChipOption("skin_dusky", "Dusky Brown", "natural dusky brown South Indian skin tone", swatchColors = listOf(0xFF8A5636, 0xFF734428)),
            PromptChipOption("skin_rich_dark", "Rich Dark", "rich dark brown skin tone", swatchColors = listOf(0xFF6B3E24, 0xFF542E18)),
            PromptChipOption("skin_deep_ebony", "Deep Ebony", "deep ebony dark skin tone", swatchColors = listOf(0xFF472718, 0xFF331B10))
        )
    )

    val sections: List<PromptChipSection> = listOf(
        PromptChipSection(
            id = "sec_hair_style",
            code = "A",
            title = "Hair Style",
            groups = listOf(
                hairLengthGroup,
                hairCutGroup,
                hairTiedGroup,
                hairBraidGroup
            )
        ),
        PromptChipSection(
            id = "sec_hair_colour",
            code = "B",
            title = "Hair Colour",
            groups = listOf(hairColourGroup)
        ),
        PromptChipSection(
            id = "sec_body_type",
            code = "C",
            title = "Body Type",
            groups = listOf(bodyTypeGroup)
        ),
        PromptChipSection(
            id = "sec_height",
            code = "D",
            title = "Height",
            groups = listOf(heightGroup)
        ),
        PromptChipSection(
            id = "sec_skin_tone",
            code = "E",
            title = "Skin Tone",
            groups = listOf(skinToneGroup)
        )
    ) + PromptChipCatalogExtra.extraSections + PromptChipCatalogStudio.studioSections

    val allGroups: List<PromptChipGroup>
        get() = sections.flatMap { it.groups }

    private fun splitTokens(prompt: String): List<String> {
        return prompt
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    /** Returns the currently selected option in [group], or null if none is active in [prompt]. */
    fun findSelected(prompt: String, group: PromptChipGroup): PromptChipOption? {
        if (prompt.isBlank()) return null
        val tokensLower = splitTokens(prompt).map { it.lowercase() }.toSet()
        return group.options.firstOrNull { it.promptTag.lowercase() in tokensLower }
    }

    /** Returns all currently selected options in [group] (supports both single and multi select). */
    fun findAllSelected(
        prompt: String,
        group: PromptChipGroup,
        extraOptions: List<PromptChipOption> = emptyList()
    ): List<PromptChipOption> {
        if (prompt.isBlank()) return emptyList()
        val tokensLower = splitTokens(prompt).map { it.lowercase() }.toSet()
        return (group.options + extraOptions).filter { it.promptTag.lowercase() in tokensLower }
    }

    /** Counts active selected options inside [section] in [prompt]. */
    fun countSelectedInSection(
        prompt: String,
        section: PromptChipSection,
        extraByGroup: Map<String, List<PromptChipOption>> = emptyMap()
    ): Int {
        return section.groups.sumOf { g -> findAllSelected(prompt, g, extraByGroup[g.id].orEmpty()).size }
    }

    /** Returns all active (group, option) pairs across all sections in [prompt]. */
    fun allSelected(
        prompt: String,
        extraByGroup: Map<String, List<PromptChipOption>> = emptyMap()
    ): List<Pair<PromptChipGroup, PromptChipOption>> {
        if (prompt.isBlank()) return emptyList()
        return allGroups.flatMap { group ->
            findAllSelected(prompt, group, extraByGroup[group.id].orEmpty()).map { group to it }
        }
    }

    /** Smart toggle respecting group.multiSelect (and extra user-added options inside the group). */
    fun toggleInGroup(
        currentPrompt: String,
        group: PromptChipGroup,
        option: PromptChipOption,
        extraOptions: List<PromptChipOption> = emptyList()
    ): String {
        return if (group.multiSelect) {
            toggleMultiSelect(currentPrompt, option)
        } else {
            val tokens = splitTokens(currentPrompt)
            val groupTagsLower = (group.options + extraOptions).map { it.promptTag.lowercase() }.toSet()
            val targetLower = option.promptTag.lowercase()
            val wasSelected = tokens.any { it.lowercase() == targetLower }
            val cleaned = tokens.filterNot { it.lowercase() in groupTagsLower }
            (if (wasSelected) cleaned else cleaned + option.promptTag).joinToString(", ")
        }
    }

    /**
     * Single-select toggle inside [group]:
     * - If [option] is already present, removes it.
     * - Otherwise removes any other option from [group] and appends [option.promptTag].
     */
    fun toggleSingleSelect(
        currentPrompt: String,
        group: PromptChipGroup,
        option: PromptChipOption
    ): String {
        val tokens = splitTokens(currentPrompt)
        val groupTagsLower = group.options.map { it.promptTag.lowercase() }.toSet()
        val targetLower = option.promptTag.lowercase()
        val wasSelected = tokens.any { it.lowercase() == targetLower }

        val cleaned = tokens.filterNot { it.lowercase() in groupTagsLower }
        val updated = if (wasSelected) cleaned else cleaned + option.promptTag
        return updated.joinToString(", ")
    }

    /** Removes all active quick-chip tags across every catalog section while keeping custom text. */
    fun clearAllChipTags(currentPrompt: String): String {
        val allTagsLower = allGroups
            .flatMap { it.options }
            .map { it.promptTag.lowercase() }
            .toSet()
        return splitTokens(currentPrompt)
            .filterNot { it.lowercase() in allTagsLower }
            .joinToString(", ")
    }

    /** Toggle a single custom tag without clearing other custom tags. */
    fun toggleMultiSelect(currentPrompt: String, option: PromptChipOption): String {
        val tokens = splitTokens(currentPrompt)
        val targetLower = option.promptTag.lowercase()
        val exists = tokens.any { it.lowercase() == targetLower }
        val updated = if (exists) {
            tokens.filterNot { it.lowercase() == targetLower }
        } else {
            tokens + option.promptTag
        }
        return updated.joinToString(", ")
    }

    fun isTagSelected(prompt: String, option: PromptChipOption): Boolean {
        if (prompt.isBlank()) return false
        val targetLower = option.promptTag.lowercase()
        return splitTokens(prompt).any { it.lowercase() == targetLower }
    }
}
