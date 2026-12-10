package com.dreamdiffusion.app.data

import androidx.annotation.DrawableRes
import com.dreamdiffusion.app.R

/**
 * A single selectable visual option in Prompt Studio.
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
 * Option group inside a section.
 * Default [multiSelect] = false (Single-select per group: selecting one replaces the previous one in that group).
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
 * Top-level section ordered strictly by Smart Prompt Priority (1 = highest SD 1.5 attention).
 */
data class PromptChipSection(
    val id: String,
    val code: String,
    val title: String,
    val groups: List<PromptChipGroup>,
    val priorityOrder: Int = 100
)

object PromptChipCatalog {

    val hairLengthGroup = PromptChipGroup(
        id = "hair_length",
        title = "Length",
        subtitle = "முடி நீளம்",
        options = listOf(
            PromptChipOption("len_very_short", "Very Short", "very short pixie length hair", drawableRes = R.drawable.hair_len_very_short),
            PromptChipOption("len_chin", "Chin Length", "chin-length short hair", drawableRes = R.drawable.hair_len_chin),
            PromptChipOption("len_shoulder", "Shoulder", "shoulder-length medium hair", drawableRes = R.drawable.hair_len_shoulder),
            PromptChipOption("len_mid_back", "Mid-Back", "mid-back long hair", drawableRes = R.drawable.hair_len_mid_back),
            PromptChipOption("len_waist", "Waist Long", "very long waist-length hair", drawableRes = R.drawable.hair_len_waist)
        )
    )

    val hairCutGroup = PromptChipGroup(
        id = "hair_cut",
        title = "Hair Cut",
        subtitle = "ஹேர் கட் (17 styles)",
        options = listOf(
            PromptChipOption("cut_shag", "Shag Cut", "shag haircut", drawableRes = R.drawable.hair_cut_shag),
            PromptChipOption("cut_shaggy", "Shaggy Cut", "shaggy layered haircut", drawableRes = R.drawable.hair_cut_shaggy),
            PromptChipOption("cut_wolf", "Wolf Cut", "wolf cut hairstyle", drawableRes = R.drawable.hair_cut_wolf),
            PromptChipOption("cut_straight", "Straight Cut", "straight cut sleek hair", drawableRes = R.drawable.hair_cut_straight),
            PromptChipOption("cut_blunt", "Blunt Cut", "blunt cut hair", drawableRes = R.drawable.hair_cut_blunt),
            PromptChipOption("cut_asymmetrical", "Asymmetrical", "asymmetrical haircut", drawableRes = R.drawable.hair_cut_asymmetrical),
            PromptChipOption("cut_butterfly", "Butterfly Cut", "butterfly cut voluminous layered hair", drawableRes = R.drawable.hair_cut_butterfly),
            PromptChipOption("cut_hime", "Hime Cut", "hime cut with straight bangs", drawableRes = R.drawable.hair_cut_hime),
            PromptChipOption("cut_layered", "Layered Cut", "layered haircut", drawableRes = R.drawable.hair_cut_layered),
            PromptChipOption("cut_face_framing", "Face Framing", "face framing layered hair", drawableRes = R.drawable.hair_cut_face_framing),
            PromptChipOption("cut_long_bob", "Long Bob (Lob)", "long bob lob haircut", drawableRes = R.drawable.hair_cut_long_bob),
            PromptChipOption("cut_wispy_bangs", "Wispy Bangs", "wispy bangs hairstyle", drawableRes = R.drawable.hair_cut_wispy_bangs),
            PromptChipOption("cut_curtain_bangs", "Curtain Bangs", "curtain bangs hairstyle", drawableRes = R.drawable.hair_cut_curtain_bangs),
            PromptChipOption("cut_short_bob", "Short Bob", "short bob haircut", drawableRes = R.drawable.hair_cut_short_bob),
            PromptChipOption("cut_pixie", "Pixie Cut", "pixie cut short hair", drawableRes = R.drawable.hair_cut_pixie),
            PromptChipOption("cut_u_cut", "U Cut", "U-cut long hair", drawableRes = R.drawable.hair_cut_u_cut),
            PromptChipOption("cut_v_cut", "V Cut", "V-cut layered long hair", drawableRes = R.drawable.hair_cut_v_cut)
        )
    )

    val hairTiedGroup = PromptChipGroup(
        id = "hair_tied",
        title = "Tied & Bun",
        subtitle = "போனிடெயில், பன் & கட்டிய ஸ்டைல்",
        options = listOf(
            PromptChipOption("tied_half_up", "Half-Up Hair", "half-up half-down hairstyle", drawableRes = R.drawable.hair_tied_half_up),
            PromptChipOption("tied_one_side_up", "One Side Up", "one side up hairstyle", drawableRes = R.drawable.hair_tied_one_side_up),
            PromptChipOption("tied_ponytail", "Ponytail", "neat ponytail", drawableRes = R.drawable.hair_tied_ponytail),
            PromptChipOption("tied_high_ponytail", "High Ponytail", "high ponytail", drawableRes = R.drawable.hair_tied_high_ponytail),
            PromptChipOption("tied_low_ponytail", "Low Ponytail", "low ponytail", drawableRes = R.drawable.hair_tied_low_ponytail),
            PromptChipOption("tied_side_ponytail", "Side Ponytail", "side ponytail", drawableRes = R.drawable.hair_tied_side_ponytail),
            PromptChipOption("tied_twintails", "Twintails", "twintails pigtails hairstyle", drawableRes = R.drawable.hair_tied_twintails),
            PromptChipOption("tied_low_twintails", "Low Twintails", "low twintails hairstyle", drawableRes = R.drawable.hair_tied_low_twintails),
            PromptChipOption("tied_bun", "Hair Bun", "hair bun updo", drawableRes = R.drawable.hair_tied_bun),
            PromptChipOption("tied_double_bun", "Double Bun", "double space buns hairstyle", drawableRes = R.drawable.hair_tied_double_bun)
        )
    )

    val hairBraidGroup = PromptChipGroup(
        id = "hair_braids",
        title = "Braids",
        subtitle = "பின்னல் வகைகள்",
        options = listOf(
            PromptChipOption("braid_braided", "Braided", "braided hair", drawableRes = R.drawable.hair_braid_braided),
            PromptChipOption("braid_single", "Single Braid", "single long braid", drawableRes = R.drawable.hair_braid_single),
            PromptChipOption("braid_side", "Side Braid", "side braid over shoulder", drawableRes = R.drawable.hair_braid_side),
            PromptChipOption("braid_twin", "Twin Braids", "twin double braids", drawableRes = R.drawable.hair_braid_twin),
            PromptChipOption("braid_crown", "Crown Braid", "crown halo braid", drawableRes = R.drawable.hair_braid_crown),
            PromptChipOption("braid_cornrows", "Cornrows", "cornrows braided hair", drawableRes = R.drawable.hair_braid_cornrows),
            PromptChipOption("braid_dreadlocks", "Dreadlocks", "dreadlocks hairstyle", drawableRes = R.drawable.hair_braid_dreadlocks)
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

    // Upgraded strong anatomical cues so SD 1.5 renders curvy/plus-size builds accurately instead of defaulting to slim
    val bodyTypeGroup = PromptChipGroup(
        id = "body_type",
        title = "Body Type",
        subtitle = "உடல் அமைப்பு (13 body types · SD 1.5 strong cues)",
        thumbnailAspectRatio = 0.44f,
        fitFullImage = true,
        options = listOf(
            PromptChipOption("body_slim", "Slim", "slim slender narrow-waisted woman", drawableRes = R.drawable.body_slim),
            PromptChipOption("body_lean", "Lean", "lean athletic toned slim woman", drawableRes = R.drawable.body_lean),
            PromptChipOption("body_average", "Average", "average natural proportionate body woman", drawableRes = R.drawable.body_average),
            PromptChipOption("body_medium", "Medium", "medium build woman with soft balanced curves", drawableRes = R.drawable.body_medium),
            PromptChipOption("body_medium_build", "Medium Build", "medium sturdy balanced athletic body woman", drawableRes = R.drawable.body_medium_build),
            PromptChipOption("body_medium_curvy", "Medium Curvy", "medium curvy hourglass woman with defined hips and waist", drawableRes = R.drawable.body_medium_curvy),
            PromptChipOption("body_full_curvy", "Full Curvy", "full curvy voluptuous thick woman with wide curvy hips, thick thighs, soft curves", drawableRes = R.drawable.body_full_curvy),
            PromptChipOption("body_chubby", "Chubby", "chubby soft plump woman with thick curvy body, fuller tummy and arms", drawableRes = R.drawable.body_chubby),
            PromptChipOption("body_full_figured", "Full-Figured", "full-figured voluptuous curvy thick woman with wide hips and full chest", drawableRes = R.drawable.body_full_figured),
            PromptChipOption("body_plus_size", "Plus Size", "plus size full-bodied plump woman with wide hips, thick thighs, fuller waist", drawableRes = R.drawable.body_plus_size),
            PromptChipOption("body_heavyset", "Heavyset", "heavyset thick broad plus-size woman with heavy plump build", drawableRes = R.drawable.body_heavyset),
            PromptChipOption("body_very_plus_size", "Very Plus Size", "very plus size heavy plush curvy woman, wide hips, very thick thighs", drawableRes = R.drawable.body_very_plus_size),
            PromptChipOption("body_bbw", "BBW", "BBW big beautiful woman, very heavy plush full-figured curvy body", drawableRes = R.drawable.body_bbw)
        )
    )

    val heightGroup = PromptChipGroup(
        id = "body_height",
        title = "Height",
        subtitle = "உயரம் (Short · Medium · Tall)",
        thumbnailAspectRatio = 0.48f,
        fitFullImage = true,
        options = listOf(
            PromptChipOption("height_short", "Short\n4'10\"–5'2\"", "petite short-stature woman", drawableRes = R.drawable.height_short),
            PromptChipOption("height_medium", "Medium\n5'3\"–5'6\"", "average medium height woman", drawableRes = R.drawable.height_medium),
            PromptChipOption("height_tall", "Tall\n5'7\"+", "tall stature long-legged woman", drawableRes = R.drawable.height_tall)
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

    /**
     * Master ordered list of all built-in sections following Smart Prompt Priority Ordering:
     * 1. Distance -> 2. Cam Angle -> 3. Region -> 4. Age -> 5. Body Type -> 6. Height -> 7. Skin Tone ->
     * 8. Bust -> 9. Hips & Glutes -> 10. Lower Styling -> 11. Arms & Thighs -> 12. Shoulders ->
     * 13. Dress -> 14. Body Pose -> 15. Arm Pose -> 16. Hair Style -> 17. Hair Colour ->
     * 18. Face -> 19. Expression -> 20. Eyes -> 21. Nose -> 22. Lips -> 23. Mouth -> 24. Tongue ->
     * 25. Makeup -> 26. Jewelry -> 27. Location -> 28. Lighting -> 29. Film Look
     */
    val sections: List<PromptChipSection> by lazy {
        listOf(
            PromptChipSection("sec_image_quality", "1", "Image Quality", listOf(PromptChipCatalogQuality.imageQualityGroup), priorityOrder = 10),
            PromptChipSection("sec_photorealism", "2", "Photorealism", listOf(PromptChipCatalogQuality.photorealismGroup), priorityOrder = 20),
            PromptChipSection("sec_photography_style", "3", "Photo Style", listOf(PromptChipCatalogQuality.photographyStyleGroup), priorityOrder = 30),
            PromptChipSection("sec_camera_lens_quality", "4", "Camera & Lens", listOf(PromptChipCatalogQuality.cameraLensQualityGroup), priorityOrder = 40),
            PromptChipSection("sec_distance", "5", "Distance", listOf(PromptChipCatalogStudio.viewingDistanceGroup), priorityOrder = 50),
            PromptChipSection("sec_angle", "6", "Cam Angle", listOf(PromptChipCatalogStudio.cameraAngleGroup), priorityOrder = 60),
            PromptChipSection("sec_region", "7", "Region", listOf(PromptChipCatalogExtra.regionGroup), priorityOrder = 70),
            PromptChipSection("sec_age", "8", "Age", listOf(PromptChipCatalogStudio.ageGroup), priorityOrder = 80),
            PromptChipSection("sec_height", "9", "Height", listOf(heightGroup), priorityOrder = 90),
            PromptChipSection("sec_body_type", "10", "Body Type", listOf(bodyTypeGroup), priorityOrder = 100),
            PromptChipSection("sec_skin_tone", "11", "Skin Tone", listOf(skinToneGroup), priorityOrder = 110),
            PromptChipSection(
                "sec_face", "12", "Face",
                listOf(
                    PromptChipCatalogExtra.faceShapeGroup,
                    PromptChipCatalogExtra.faceCheekFullnessGroup,
                    PromptChipCatalogExtra.faceCheekSideGroup,
                    PromptChipCatalogExtra.faceCheekGroup,
                    PromptChipCatalogExtra.faceJawGroup,
                    PromptChipCatalogExtra.faceOverallGroup
                ),
                priorityOrder = 120
            ),
            PromptChipSection("sec_expression", "13", "Expression", listOf(PromptChipCatalogStudio.expressionGroup), priorityOrder = 130),
            PromptChipSection(
                "sec_eyes", "14", "Eyes",
                listOf(
                    PromptChipCatalogExtra.eyesGroup,
                    PromptChipCatalogExtra.eyeSizeGroup,
                    PromptChipCatalogStudio.eyeColourGroup
                ),
                priorityOrder = 140
            ),
            PromptChipSection(
                "sec_nose", "15", "Nose",
                listOf(
                    PromptChipCatalogExtra.noseGroup,
                    PromptChipCatalogExtra.noseSizeGroup
                ),
                priorityOrder = 150
            ),
            PromptChipSection("sec_lips", "16", "Lips", listOf(PromptChipCatalogExtra.lipsGroup), priorityOrder = 160),
            PromptChipSection(
                "sec_mouth", "17", "Mouth",
                listOf(
                    PromptChipCatalogExtra.mouthTeethGroup,
                    PromptChipCatalogExtra.mouthPoseGroup
                ),
                priorityOrder = 170
            ),
            PromptChipSection(
                "sec_tongue", "18", "Tongue",
                listOf(
                    PromptChipCatalogExtra.tongueShapeGroup,
                    PromptChipCatalogExtra.tongueThicknessGroup,
                    PromptChipCatalogExtra.tongueLengthGroup,
                    PromptChipCatalogExtra.tongueTipGroup,
                    PromptChipCatalogExtra.tongueVarGroup
                ),
                priorityOrder = 180
            ),
            PromptChipSection(
                "sec_bust", "19", "Bust",
                listOf(
                    PromptChipCatalogExtra.bustSizeGroup,
                    PromptChipCatalogExtra.bustShapeGroup,
                    PromptChipCatalogExtra.bustStructureGroup,
                    PromptChipCatalogExtra.bustFullnessGroup,
                    PromptChipCatalogExtra.bustVarGroup
                ),
                priorityOrder = 190
            ),
            PromptChipSection(
                "sec_hips_glutes", "20", "Hips & Glutes",
                listOf(
                    PromptChipCatalogExtra.hipsGlutesGroup,
                    PromptChipCatalogExtra.glutesShapeGroup
                ),
                priorityOrder = 200
            ),
            PromptChipSection(
                "sec_lower_styling", "21", "Lower Groom",
                listOf(
                    PromptChipCatalogExtra.lowerContourGroup,
                    PromptChipCatalogExtra.lowerGroomingGroup
                ),
                priorityOrder = 210
            ),
            PromptChipSection(
                "sec_limbs_size", "22", "Arms & Thighs",
                listOf(
                    PromptChipCatalogExtra.armsSizeGroup,
                    PromptChipCatalogExtra.thighsSizeGroup
                ),
                priorityOrder = 220
            ),
            PromptChipSection(
                "sec_shoulders", "23", "Shoulders",
                listOf(
                    PromptChipCatalogExtra.shoulderStructureGroup,
                    PromptChipCatalogExtra.shoulderSizeGroup,
                    PromptChipCatalogExtra.shoulderShapeGroup,
                    PromptChipCatalogExtra.shoulderSideGroup,
                    PromptChipCatalogExtra.shoulderWidthGroup,
                    PromptChipCatalogExtra.shoulderFeatGroup
                ),
                priorityOrder = 230
            ),
            PromptChipSection("sec_pussy", "24", "pussy", listOf(PromptChipCatalogExtra.pussyGroup), priorityOrder = 240),
            PromptChipSection(
                "sec_hair_style", "25", "Hair Style",
                listOf(hairLengthGroup, hairCutGroup, hairTiedGroup, hairBraidGroup),
                priorityOrder = 250
            ),
            PromptChipSection("sec_hair_colour", "26", "Hair Colour", listOf(hairColourGroup), priorityOrder = 260),
            PromptChipSection(
                "sec_dress", "27", "Dress",
                listOf(
                    PromptChipCatalogStudio.dressTraditionalGroup,
                    PromptChipCatalogStudio.dressModernGroup
                ),
                priorityOrder = 270
            ),
            PromptChipSection("sec_accessories", "28", "Jewelry", listOf(PromptChipCatalogStudio.accessoriesGroup), priorityOrder = 280),
            PromptChipSection("sec_makeup", "29", "Makeup", listOf(PromptChipCatalogStudio.makeupGroup), priorityOrder = 290),
            PromptChipSection("sec_body_pose", "30", "Body Pose", listOf(PromptChipCatalogStudio.bodyPoseGroup), priorityOrder = 300),
            PromptChipSection("sec_arm_pose", "31", "Arm Pose", listOf(PromptChipCatalogStudio.armPoseGroup), priorityOrder = 310),
            PromptChipSection(
                "sec_location", "32", "Location",
                listOf(
                    PromptChipCatalogStudio.locationOutdoorGroup,
                    PromptChipCatalogStudio.locationIndoorGroup
                ),
                priorityOrder = 320
            ),
            PromptChipSection("sec_lighting_quality", "33", "Light Quality", listOf(PromptChipCatalogQuality.lightingQualityGroup), priorityOrder = 330),
            PromptChipSection("sec_lighting", "34", "Lighting", listOf(PromptChipCatalogStudio.lightingGroup), priorityOrder = 340),
            PromptChipSection("sec_cam_look", "35", "Film Look", listOf(PromptChipCatalogStudio.cameraLookGroup), priorityOrder = 350),
            PromptChipSection("sec_image_finishing", "36", "Finishing", listOf(PromptChipCatalogQuality.imageFinishingGroup), priorityOrder = 360)
        )
    }

    val allGroups: List<PromptChipGroup>
        get() = sections.flatMap { it.groups }

    private fun splitTokens(prompt: String): List<String> {
        return prompt
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }

    fun findSelected(prompt: String, group: PromptChipGroup): PromptChipOption? {
        if (prompt.isBlank()) return null
        val tokensLower = splitTokens(prompt).map { it.lowercase() }.toSet()
        return group.options.firstOrNull { it.promptTag.lowercase() in tokensLower }
    }

    fun findAllSelected(
        prompt: String,
        group: PromptChipGroup,
        extraOptions: List<PromptChipOption> = emptyList()
    ): List<PromptChipOption> {
        if (prompt.isBlank()) return emptyList()
        val tokensLower = splitTokens(prompt).map { it.lowercase() }.toSet()
        return (group.options + extraOptions).filter { it.promptTag.lowercase() in tokensLower }
    }

    fun countSelectedInSection(
        prompt: String,
        section: PromptChipSection,
        extraByGroup: Map<String, List<PromptChipOption>> = emptyMap()
    ): Int {
        return section.groups.sumOf { g -> findAllSelected(prompt, g, extraByGroup[g.id].orEmpty()).size }
    }

    fun allSelected(
        prompt: String,
        extraByGroup: Map<String, List<PromptChipOption>> = emptyMap()
    ): List<Pair<PromptChipGroup, PromptChipOption>> {
        if (prompt.isBlank()) return emptyList()
        return allGroups.flatMap { group ->
            findAllSelected(prompt, group, extraByGroup[group.id].orEmpty()).map { group to it }
        }
    }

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

    fun toggleInGroup(
        currentPrompt: String,
        group: PromptChipGroup,
        option: PromptChipOption,
        extraOptions: List<PromptChipOption> = emptyList(),
        orderedSections: List<PromptChipSection> = sections,
        extraByGroup: Map<String, List<PromptChipOption>> = emptyMap()
    ): String {
        val updated = if (group.multiSelect) {
            toggleMultiSelect(currentPrompt, option)
        } else {
            val tokens = splitTokens(currentPrompt)
            val groupTagsLower = (group.options + extraOptions).map { it.promptTag.lowercase() }.toSet()
            val targetLower = option.promptTag.lowercase()
            val wasSelected = tokens.any { it.lowercase() == targetLower }
            val cleaned = tokens.filterNot { it.lowercase() in groupTagsLower }
            (if (wasSelected) cleaned else cleaned + option.promptTag).joinToString(", ")
        }
        return reorderPromptByPriority(updated, orderedSections, extraByGroup)
    }

    /**
     * Reorders known visual-picker tags by Smart Prompt Priority Order while keeping any custom
     * free-text tokens right after Framing/Subject (or at the front if no framing tags exist).
     */
    fun reorderPromptByPriority(
        prompt: String,
        orderedSections: List<PromptChipSection> = sections,
        extraByGroup: Map<String, List<PromptChipOption>> = emptyMap()
    ): String {
        if (prompt.isBlank()) return ""
        val tokens = splitTokens(prompt)
        if (tokens.size <= 1) return tokens.joinToString(", ")

        val priorityMap = mutableMapOf<String, Pair<Int, Int>>()
        var ord = 0
        orderedSections.forEach { sec ->
            sec.groups.forEach { grp ->
                (grp.options + extraByGroup[grp.id].orEmpty()).forEach { opt ->
                    val k = opt.promptTag.lowercase()
                    if (k !in priorityMap) {
                        priorityMap[k] = sec.priorityOrder to ord++
                    }
                }
            }
        }

        val knownTokens = mutableListOf<Triple<Int, Int, String>>()
        val freeTextTokens = mutableListOf<String>()

        tokens.forEach { tok ->
            val key = tok.lowercase()
            val prio = priorityMap[key]
            if (prio != null) {
                knownTokens.add(Triple(prio.first, prio.second, tok))
            } else {
                freeTextTokens.add(tok)
            }
        }

        val sortedKnown = knownTokens.sortedWith(compareBy({ it.first }, { it.second }))
        val beforeFree = sortedKnown.filter { it.first <= 115 }.map { it.third }
        val afterFree = sortedKnown.filter { it.first > 115 }.map { it.third }
        return (beforeFree + freeTextTokens + afterFree).joinToString(", ")
    }

    fun clearAllChipTags(currentPrompt: String): String {
        val allTagsLower = allGroups
            .flatMap { it.options }
            .map { it.promptTag.lowercase() }
            .toSet()
        return splitTokens(currentPrompt)
            .filterNot { it.lowercase() in allTagsLower }
            .joinToString(", ")
    }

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

    /** Approximate SD 1.5 CLIP BPE token count (2..77 budget excluding BOS/EOS). */
    fun estimateClipTokens(prompt: String): Int {
        val clean = prompt.trim()
        if (clean.isEmpty()) return 0
        val chunks = clean.split(Regex("\\s+")).filter { it.isNotEmpty() }
        var total = 0
        for (chunk in chunks) {
            val parts = Regex("[A-Za-z0-9]+|[^A-Za-z0-9\\s]").findAll(chunk).toList()
            for (p in parts) {
                val len = p.value.length
                total += if (len <= 6) 1 else ((len + 4) / 5)
            }
        }
        return total
    }

    /**
     * Returns counter-negative keywords when user picks strong curvy/plus-size OR ultra-slim body types,
     * preventing SD 1.5 from drifting back toward its average-weight training bias.
     */
    fun autoCounterNegatives(positivePrompt: String): String {
        val lower = positivePrompt.lowercase()
        val curvyCues = listOf(
            "full curvy", "full-figured", "chubby", "plus size", "heavyset", "very plus size",
            "bbw", "thick thighs", "wide curvy", "plush curvy", "full plump", "plush heavy", "thick plump"
        )
        val slimCues = listOf("slim slender", "lean athletic toned slim", "slim narrow")
        return when {
            curvyCues.any { it in lower } ->
                "skinny, thin, slim waist, slender, petite, narrow hips, bony, flat chest"
            slimCues.any { it in lower } ->
                "fat, chubby, overweight, obese, wide hips, heavy body"
            else -> ""
        }
    }
}
