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
    val drawableRes: Int? = null,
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
data class PromptCategory(
    val id: String,
    val code: String,
    val title: String,
    val defaultPriorityOrder: Int
)

data class PromptChipSection(
    val id: String,
    val code: String,
    val title: String,
    val groups: List<PromptChipGroup>,
    val priorityOrder: Int = 100,
    val categoryId: String = "cat_c",
    val categoryOrder: Int = 100
)

object PromptChipCatalog {

    val hairLengthGroup = PromptChipGroup(
        id = "hair_length",
        title = "முடி நீளம்",
        subtitle = "முடியின் நீளம் (5 வகைகள் · Single Select)",
        options = listOf(
            PromptChipOption("len_very_short", "மிகக் குட்டை", "very short pixie length hair", drawableRes = R.drawable.hair_len_very_short),
            PromptChipOption("len_chin", "தாடை வரை", "chin-length short hair", drawableRes = R.drawable.hair_len_chin),
            PromptChipOption("len_shoulder", "தோள் வரை", "shoulder-length medium hair", drawableRes = R.drawable.hair_len_shoulder),
            PromptChipOption("len_mid_back", "முதுகு வரை", "mid-back long hair", drawableRes = R.drawable.hair_len_mid_back),
            PromptChipOption("len_waist", "இடுப்பு வரை நீளம்", "very long waist-length hair", drawableRes = R.drawable.hair_len_waist)
        )
    )

    val hairCutGroup = PromptChipGroup(
        id = "hair_cut",
        title = "ஹேர் கட்",
        subtitle = "முடி வெட்டு ஸ்டைல்கள் (17 வகைகள்)",
        options = listOf(
            PromptChipOption("cut_shag", "ஷாக் கட்", "shag haircut", drawableRes = R.drawable.hair_cut_shag),
            PromptChipOption("cut_shaggy", "அடுக்கு ஷாகி", "shaggy layered haircut", drawableRes = R.drawable.hair_cut_shaggy),
            PromptChipOption("cut_wolf", "வுல்ஃப் கட்", "wolf cut hairstyle", drawableRes = R.drawable.hair_cut_wolf),
            PromptChipOption("cut_straight", "நேர் வெட்டு", "straight cut sleek hair", drawableRes = R.drawable.hair_cut_straight),
            PromptChipOption("cut_blunt", "சம வெட்டு", "blunt cut hair", drawableRes = R.drawable.hair_cut_blunt),
            PromptChipOption("cut_asymmetrical", "சீரற்ற கட்", "asymmetrical haircut", drawableRes = R.drawable.hair_cut_asymmetrical),
            PromptChipOption("cut_butterfly", "பட்டர்ஃபிளை கட்", "butterfly cut voluminous layered hair", drawableRes = R.drawable.hair_cut_butterfly),
            PromptChipOption("cut_hime", "ஹிமே கட்", "hime cut with straight bangs", drawableRes = R.drawable.hair_cut_hime),
            PromptChipOption("cut_layered", "லேயர் கட்", "layered haircut", drawableRes = R.drawable.hair_cut_layered),
            PromptChipOption("cut_face_framing", "முக அடுக்கு கட்", "face framing layered hair", drawableRes = R.drawable.hair_cut_face_framing),
            PromptChipOption("cut_long_bob", "லாங் பாப் (Lob)", "long bob lob haircut", drawableRes = R.drawable.hair_cut_long_bob),
            PromptChipOption("cut_wispy_bangs", "மெல்லிய முன் முடி", "wispy bangs hairstyle", drawableRes = R.drawable.hair_cut_wispy_bangs),
            PromptChipOption("cut_curtain_bangs", "திரை முன் முடி", "curtain bangs hairstyle", drawableRes = R.drawable.hair_cut_curtain_bangs),
            PromptChipOption("cut_short_bob", "குட்டை பாப்", "short bob haircut", drawableRes = R.drawable.hair_cut_short_bob),
            PromptChipOption("cut_pixie", "பிக்சி கட்", "pixie cut short hair", drawableRes = R.drawable.hair_cut_pixie),
            PromptChipOption("cut_u_cut", "U வெட்டு", "U-cut long hair", drawableRes = R.drawable.hair_cut_u_cut),
            PromptChipOption("cut_v_cut", "V வெட்டு", "V-cut layered long hair", drawableRes = R.drawable.hair_cut_v_cut)
        )
    )

    val hairTiedGroup = PromptChipGroup(
        id = "hair_tied",
        title = "கட்டிய முடி & பன்",
        subtitle = "போனிடெயில் & கொண்டை வகைகள்",
        options = listOf(
            PromptChipOption("tied_half_up", "பாதி கட்டியது", "half-up half-down hairstyle", drawableRes = R.drawable.hair_tied_half_up),
            PromptChipOption("tied_one_side_up", "ஒரு பக்கம் கட்டியது", "one side up hairstyle", drawableRes = R.drawable.hair_tied_one_side_up),
            PromptChipOption("tied_ponytail", "போனிடெயில்", "neat ponytail", drawableRes = R.drawable.hair_tied_ponytail),
            PromptChipOption("tied_high_ponytail", "உயர் போனிடெயில்", "high ponytail", drawableRes = R.drawable.hair_tied_high_ponytail),
            PromptChipOption("tied_low_ponytail", "தாழ் போனிடெயில்", "low ponytail", drawableRes = R.drawable.hair_tied_low_ponytail),
            PromptChipOption("tied_side_ponytail", "பக்க போனிடெயில்", "side ponytail", drawableRes = R.drawable.hair_tied_side_ponytail),
            PromptChipOption("tied_twintails", "இரட்டை போனி", "twintails pigtails hairstyle", drawableRes = R.drawable.hair_tied_twintails),
            PromptChipOption("tied_low_twintails", "தாழ் இரட்டை போனி", "low twintails hairstyle", drawableRes = R.drawable.hair_tied_low_twintails),
            PromptChipOption("tied_bun", "கொண்டை (Bun)", "hair bun updo", drawableRes = R.drawable.hair_tied_bun),
            PromptChipOption("tied_double_bun", "இரட்டை கொண்டை", "double space buns hairstyle", drawableRes = R.drawable.hair_tied_double_bun)
        )
    )

    val hairBraidGroup = PromptChipGroup(
        id = "hair_braids",
        title = "பின்னல்",
        subtitle = "பின்னல் வகைகள் (7 வகைகள்)",
        options = listOf(
            PromptChipOption("braid_braided", "பின்னல் முடி", "braided hair", drawableRes = R.drawable.hair_braid_braided),
            PromptChipOption("braid_single", "ஒற்றைப் பின்னல்", "single long braid", drawableRes = R.drawable.hair_braid_single),
            PromptChipOption("braid_side", "பக்கப் பின்னல்", "side braid over shoulder", drawableRes = R.drawable.hair_braid_side),
            PromptChipOption("braid_twin", "இரட்டைப் பின்னல்", "twin double braids", drawableRes = R.drawable.hair_braid_twin),
            PromptChipOption("braid_crown", "கிரீடப் பின்னல்", "crown halo braid", drawableRes = R.drawable.hair_braid_crown),
            PromptChipOption("braid_cornrows", "கார்ன்ரோஸ்", "cornrows braided hair", drawableRes = R.drawable.hair_braid_cornrows),
            PromptChipOption("braid_dreadlocks", "சடை முடி", "dreadlocks hairstyle", drawableRes = R.drawable.hair_braid_dreadlocks)
        )
    )

    val hairColourGroup = PromptChipGroup(
        id = "hair_colour",
        title = "முடி நிறம்",
        subtitle = "முடி நிறங்கள் (16 வண்ணங்கள்)",
        options = listOf(
            PromptChipOption("col_jet_black", "கருங்கருப்பு", "jet black hair", swatchColors = listOf(0xFF0A0A0D, 0xFF1F2229)),
            PromptChipOption("col_nat_black", "இயற்கை கருப்பு", "natural dark black hair", swatchColors = listOf(0xFF1C1817, 0xFF2E2724)),
            PromptChipOption("col_dark_brown", "அடர் பழுப்பு", "dark brown hair", swatchColors = listOf(0xFF332117, 0xFF4A3123)),
            PromptChipOption("col_chestnut", "செஸ்ட்நட் பழுப்பு", "chestnut brown hair", swatchColors = listOf(0xFF5C3320, 0xFF7A472D)),
            PromptChipOption("col_caramel", "கேரமல் பழுப்பு", "warm caramel brown hair", swatchColors = listOf(0xFF8C582B, 0xFFB87B42)),
            PromptChipOption("col_auburn", "ஆபர்ன் சிவப்பு", "auburn reddish brown hair", swatchColors = listOf(0xFF6B281B, 0xFF943C29)),
            PromptChipOption("col_burgundy", "பர்கண்டி சிவப்பு", "deep burgundy wine red hair", swatchColors = listOf(0xFF4D1221, 0xFF7D2239)),
            PromptChipOption("col_copper", "செப்பு சிவப்பு", "copper ginger red hair", swatchColors = listOf(0xFFA84420, 0xFFD46233)),
            PromptChipOption("col_honey_blonde", "தேன் பொன்னிறம்", "honey blonde hair", swatchColors = listOf(0xFFB88B44, 0xFFD9B266)),
            PromptChipOption("col_platinum", "பிளாட்டினம்", "platinum blonde hair", swatchColors = listOf(0xFFD9D5C7, 0xFFF2EFE6)),
            PromptChipOption("col_ash_grey", "சாம்பல் நிறம்", "ash grey hair", swatchColors = listOf(0xFF6E7175, 0xFF9B9FA6)),
            PromptChipOption("col_silver", "வெள்ளி வெள்ளை", "silver white hair", swatchColors = listOf(0xFFC4C9D1, 0xFFEDF0F5)),
            PromptChipOption("col_rose_pink", "ரோஸ் பிங்க்", "soft rose pink hair", swatchColors = listOf(0xFFC46B84, 0xFFE699AE)),
            PromptChipOption("col_midnight_blue", "நள்ளிரவு நீலம்", "midnight dark blue hair", swatchColors = listOf(0xFF102042, 0xFF24427A)),
            PromptChipOption("col_highlights", "ஹைலைட்ஸ்", "dark hair with caramel balayage highlights", swatchColors = listOf(0xFF2B1C14, 0xFFB88346, 0xFF3B261B)),
            PromptChipOption("col_ombre", "ஓம்ப்ரே நிறம்", "dark roots to warm brown ombre hair", swatchColors = listOf(0xFF1A1412, 0xFF6E4326, 0xFFC79458))
        )
    )

    // Upgraded strong anatomical cues so SD 1.5 renders curvy/plus-size builds accurately instead of defaulting to slim
    val bodyTypeGroup = PromptChipGroup(
        id = "body_type",
        title = "உடல் அமைப்பு",
        subtitle = "உடல் அமைப்பு (13 வகைகள் · துல்லியமான SD 1.5)",
        thumbnailAspectRatio = 0.44f,
        fitFullImage = true,
        options = listOf(
            PromptChipOption("body_slim", "மெலிந்த உடல்", "slim slender narrow-waisted woman", drawableRes = R.drawable.body_slim),
            PromptChipOption("body_lean", "திடமான மெல்லிய", "lean athletic toned slim woman", drawableRes = R.drawable.body_lean),
            PromptChipOption("body_average", "சாதாரண அளவு", "average natural proportionate body woman", drawableRes = R.drawable.body_average),
            PromptChipOption("body_medium", "நடுத்தர உடல்", "medium build woman with soft balanced curves", drawableRes = R.drawable.body_medium),
            PromptChipOption("body_medium_build", "உறுதியான நடுத்தரம்", "medium sturdy balanced athletic body woman", drawableRes = R.drawable.body_medium_build),
            PromptChipOption("body_medium_curvy", "நடுத்தர வளைவு", "medium curvy hourglass woman with defined hips and waist", drawableRes = R.drawable.body_medium_curvy),
            PromptChipOption("body_full_curvy", "நிறைவான வளைவு", "full curvy voluptuous thick woman with wide curvy hips, thick thighs, soft curves", drawableRes = R.drawable.body_full_curvy),
            PromptChipOption("body_chubby", "சதைப்பற்று (Chubby)", "chubby soft plump woman with thick curvy body, fuller tummy and arms", drawableRes = R.drawable.body_chubby),
            PromptChipOption("body_full_figured", "பூரண உடல் (Full)", "full-figured voluptuous curvy thick woman with wide hips and full chest", drawableRes = R.drawable.body_full_figured),
            PromptChipOption("body_plus_size", "பெரிய அளவு (Plus)", "plus size full-bodied plump woman with wide hips, thick thighs, fuller waist", drawableRes = R.drawable.body_plus_size),
            PromptChipOption("body_heavyset", "அகன்ற பருமன்", "heavyset thick broad plus-size woman with heavy plump build", drawableRes = R.drawable.body_heavyset),
            PromptChipOption("body_very_plus_size", "மிகப் பெரிய (Very Plus)", "very plus size heavy plush curvy woman, wide hips, very thick thighs", drawableRes = R.drawable.body_very_plus_size),
            PromptChipOption("body_bbw", "BBW (பருமனான)", "BBW big beautiful woman, very heavy plush full-figured curvy body", drawableRes = R.drawable.body_bbw)
        )
    )

    val heightGroup = PromptChipGroup(
        id = "body_height",
        title = "உயரம்",
        subtitle = "உயரம் (குள்ளம் · நடுத்தரம் · உயரம்)",
        thumbnailAspectRatio = 0.48f,
        fitFullImage = true,
        options = listOf(
            PromptChipOption("height_short", "குள்ளம்\n4'10\"–5'2\"", "petite short-stature woman", drawableRes = R.drawable.height_short),
            PromptChipOption("height_medium", "நடுத்தரம்\n5'3\"–5'6\"", "average medium height woman", drawableRes = R.drawable.height_medium),
            PromptChipOption("height_tall", "உயரம்\n5'7\"+", "tall stature long-legged woman", drawableRes = R.drawable.height_tall)
        )
    )

    val skinToneGroup = PromptChipGroup(
        id = "skin_tone",
        title = "தோல் நிறம்",
        subtitle = "இயற்கையான தோல் நிறங்கள் (12 வண்ணங்கள்)",
        options = listOf(
            PromptChipOption("skin_porcelain", "பளிங்கு வெள்ளை", "porcelain fair skin tone", swatchColors = listOf(0xFFFCE9DF, 0xFFF5D8C9)),
            PromptChipOption("skin_fair_ivory", "தந்த நிறம் (Ivory)", "fair ivory skin tone", swatchColors = listOf(0xFFF6DDC9, 0xFFEBCBB2)),
            PromptChipOption("skin_light_fair", "வெளிர் சிவப்பு", "light fair warm skin tone", swatchColors = listOf(0xFFF1CFB3, 0xFFE3BC9C)),
            PromptChipOption("skin_fair_rosy", "ரோஜா நிறம்", "fair rosy undertone skin tone", swatchColors = listOf(0xFFF3CFC6, 0xFFE4B8AD)),
            PromptChipOption("skin_light_wheat", "வெளிர் கோதுமை", "light wheatish Indian skin tone", swatchColors = listOf(0xFFE5BA96, 0xFFD4A37D)),
            PromptChipOption("skin_wheatish", "கோதுமை நிறம்", "natural wheatish Indian skin tone", swatchColors = listOf(0xFFD6A47B, 0xFFC28E65)),
            PromptChipOption("skin_golden_wheat", "பொன் கோதுமை", "warm golden wheatish skin tone", swatchColors = listOf(0xFFC99364, 0xFFB37D4F)),
            PromptChipOption("skin_medium_olive", "ஆலிவ் நிறம்", "medium olive skin tone", swatchColors = listOf(0xFFB88D68, 0xFFA17753)),
            PromptChipOption("skin_warm_tan", "பழுப்பு நிறம் (Tan)", "warm tan caramel brown skin tone", swatchColors = listOf(0xFFA66F48, 0xFF8E5B37)),
            PromptChipOption("skin_dusky", "மாநிறம் (Dusky)", "natural dusky brown South Indian skin tone", swatchColors = listOf(0xFF8A5636, 0xFF734428)),
            PromptChipOption("skin_rich_dark", "அடர் பழுப்பு", "rich dark brown skin tone", swatchColors = listOf(0xFF6B3E24, 0xFF542E18)),
            PromptChipOption("skin_deep_ebony", "கருமை நிறம்", "deep ebony dark skin tone", swatchColors = listOf(0xFF472718, 0xFF331B10))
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
    val categories: List<PromptCategory> = listOf(
        PromptCategory("cat_a", "A", "Photography & Quality", 25),
        PromptCategory("cat_b", "B", "இடம் / பின்னணி", 320),
        PromptCategory("cat_c", "C", "நபர் & தோற்றம்", 95),
        PromptCategory("cat_d", "D", "முகம் & முடி", 155),
        PromptCategory("cat_e", "E", "உடல் அமைப்பு", 215),
        PromptCategory("cat_f", "F", "ஆடை & Pose", 295)
    )

    val sections: List<PromptChipSection> by lazy {
        listOf(
            // A. Photography & Quality Detail (1..10 UI order; Smart CLIP priorityOrder kept!)
            PromptChipSection("sec_image_quality", "1", "Image Quality", listOf(PromptChipCatalogQuality.imageQualityGroup), priorityOrder = 10, categoryId = "cat_a", categoryOrder = 1),
            PromptChipSection("sec_photorealism", "2", "Photorealism", listOf(PromptChipCatalogQuality.photorealismGroup), priorityOrder = 20, categoryId = "cat_a", categoryOrder = 2),
            PromptChipSection("sec_photography_style", "3", "Photo Style", listOf(PromptChipCatalogQuality.photographyStyleGroup), priorityOrder = 30, categoryId = "cat_a", categoryOrder = 3),
            PromptChipSection("sec_camera_lens_quality", "4", "Camera & Lens", listOf(PromptChipCatalogQuality.cameraLensQualityGroup), priorityOrder = 40, categoryId = "cat_a", categoryOrder = 4),
            PromptChipSection("sec_distance", "5", "Distance", listOf(PromptChipCatalogStudio.viewingDistanceGroup), priorityOrder = 50, categoryId = "cat_a", categoryOrder = 5),
            PromptChipSection("sec_angle", "6", "Cam Angle", listOf(PromptChipCatalogStudio.cameraAngleGroup), priorityOrder = 60, categoryId = "cat_a", categoryOrder = 6),
            PromptChipSection("sec_lighting_quality", "7", "Light Quality", listOf(PromptChipCatalogQuality.lightingQualityGroup), priorityOrder = 330, categoryId = "cat_a", categoryOrder = 7),
            PromptChipSection("sec_lighting", "8", "Lighting", listOf(PromptChipCatalogStudio.lightingGroup), priorityOrder = 340, categoryId = "cat_a", categoryOrder = 8),
            PromptChipSection("sec_cam_look", "9", "Film Look", listOf(PromptChipCatalogStudio.cameraLookGroup), priorityOrder = 350, categoryId = "cat_a", categoryOrder = 9),
            PromptChipSection("sec_image_finishing", "10", "Finishing", listOf(PromptChipCatalogQuality.imageFinishingGroup), priorityOrder = 360, categoryId = "cat_a", categoryOrder = 10),

            // B. Location / Background
            PromptChipSection(
                "sec_location", "1", "இடம் / பின்னணி",
                listOf(
                    PromptChipCatalogStudio.locationOutdoorGroup,
                    PromptChipCatalogStudio.locationIndoorGroup
                ),
                priorityOrder = 320, categoryId = "cat_b", categoryOrder = 1
            ),

            // C. Subject & Character (1..5)
            PromptChipSection("sec_region", "1", "நாடு / இனம்", listOf(PromptChipCatalogExtra.regionGroup), priorityOrder = 70, categoryId = "cat_c", categoryOrder = 1),
            PromptChipSection("sec_age", "2", "வயது", listOf(PromptChipCatalogStudio.ageGroup), priorityOrder = 80, categoryId = "cat_c", categoryOrder = 2),
            PromptChipSection("sec_height", "3", "உயரம்", listOf(heightGroup), priorityOrder = 90, categoryId = "cat_c", categoryOrder = 3),
            PromptChipSection("sec_body_type", "4", "உடல் அமைப்பு", listOf(bodyTypeGroup), priorityOrder = 100, categoryId = "cat_c", categoryOrder = 4),
            PromptChipSection("sec_skin_tone", "5", "தோல் நிறம்", listOf(skinToneGroup), priorityOrder = 110, categoryId = "cat_c", categoryOrder = 5),

            // D. Body Identity (1..9)
            PromptChipSection(
                "sec_face", "1", "முகம்",
                listOf(
                    PromptChipCatalogExtra.faceShapeGroup,
                    PromptChipCatalogExtra.faceCheekFullnessGroup,
                    PromptChipCatalogExtra.faceCheekSideGroup,
                    PromptChipCatalogExtra.faceCheekGroup,
                    PromptChipCatalogExtra.faceJawGroup,
                    PromptChipCatalogExtra.faceOverallGroup
                ),
                priorityOrder = 120, categoryId = "cat_d", categoryOrder = 1
            ),
            PromptChipSection(
                "sec_eyes", "2", "கண்கள்",
                listOf(
                    PromptChipCatalogExtra.eyesGroup,
                    PromptChipCatalogExtra.eyeSizeGroup,
                    PromptChipCatalogStudio.eyeColourGroup
                ),
                priorityOrder = 140, categoryId = "cat_d", categoryOrder = 2
            ),
            PromptChipSection(
                "sec_nose", "3", "மூக்கு",
                listOf(
                    PromptChipCatalogExtra.noseGroup,
                    PromptChipCatalogExtra.noseSizeGroup
                ),
                priorityOrder = 150, categoryId = "cat_d", categoryOrder = 3
            ),
            PromptChipSection("sec_lips", "4", "உதடு", listOf(PromptChipCatalogExtra.lipsGroup), priorityOrder = 160, categoryId = "cat_d", categoryOrder = 4),
            PromptChipSection(
                "sec_mouth", "5", "வாய்",
                listOf(
                    PromptChipCatalogExtra.mouthTeethGroup,
                    PromptChipCatalogExtra.mouthPoseGroup
                ),
                priorityOrder = 170, categoryId = "cat_d", categoryOrder = 5
            ),
            PromptChipSection(
                "sec_tongue", "6", "நாக்கு",
                listOf(
                    PromptChipCatalogExtra.tongueShapeGroup,
                    PromptChipCatalogExtra.tongueThicknessGroup,
                    PromptChipCatalogExtra.tongueLengthGroup,
                    PromptChipCatalogExtra.tongueTipGroup,
                    PromptChipCatalogExtra.tongueVarGroup
                ),
                priorityOrder = 180, categoryId = "cat_d", categoryOrder = 6
            ),
            PromptChipSection(
                "sec_hair_style", "7", "முடி ஸ்டைல்",
                listOf(hairLengthGroup, hairCutGroup, hairTiedGroup, hairBraidGroup),
                priorityOrder = 250, categoryId = "cat_d", categoryOrder = 7
            ),
            PromptChipSection("sec_hair_colour", "8", "முடி நிறம்", listOf(hairColourGroup), priorityOrder = 260, categoryId = "cat_d", categoryOrder = 8),
            PromptChipSection("sec_expression", "9", "முகபாவனை", listOf(PromptChipCatalogStudio.expressionGroup), priorityOrder = 130, categoryId = "cat_d", categoryOrder = 9),

            // E. Body Anatomy & Proportions (1..6)
            PromptChipSection(
                "sec_bust", "1", "மார்பகம்",
                listOf(
                    PromptChipCatalogExtra.bustSizeGroup,
                    PromptChipCatalogExtra.bustShapeGroup,
                    PromptChipCatalogExtra.bustStructureGroup,
                    PromptChipCatalogExtra.bustFullnessGroup,
                    PromptChipCatalogExtra.bustVarGroup
                ),
                priorityOrder = 190, categoryId = "cat_e", categoryOrder = 1
            ),
            PromptChipSection(
                "sec_hips_glutes", "2", "இடுப்பு & பின்புறம்",
                listOf(
                    PromptChipCatalogExtra.hipsGlutesGroup,
                    PromptChipCatalogExtra.glutesShapeGroup
                ),
                priorityOrder = 200, categoryId = "cat_e", categoryOrder = 2
            ),
            PromptChipSection(
                "sec_lower_styling", "3", "கீழ் சுத்தம்",
                listOf(
                    PromptChipCatalogExtra.lowerContourGroup,
                    PromptChipCatalogExtra.lowerGroomingGroup
                ),
                priorityOrder = 210, categoryId = "cat_e", categoryOrder = 3
            ),
            PromptChipSection(
                "sec_limbs_size", "4", "கை & தொடை",
                listOf(
                    PromptChipCatalogExtra.armsSizeGroup,
                    PromptChipCatalogExtra.thighsSizeGroup
                ),
                priorityOrder = 220, categoryId = "cat_e", categoryOrder = 4
            ),
            PromptChipSection(
                "sec_shoulders", "5", "தோள்பட்டை",
                listOf(
                    PromptChipCatalogExtra.shoulderStructureGroup,
                    PromptChipCatalogExtra.shoulderSizeGroup,
                    PromptChipCatalogExtra.shoulderShapeGroup,
                    PromptChipCatalogExtra.shoulderSideGroup,
                    PromptChipCatalogExtra.shoulderWidthGroup,
                    PromptChipCatalogExtra.shoulderFeatGroup
                ),
                priorityOrder = 230, categoryId = "cat_e", categoryOrder = 5
            ),
            PromptChipSection("sec_pussy", "6", "Pussy (அந்தரங்கம்)", PromptChipCatalogExtra.pussyGroups, priorityOrder = 240, categoryId = "cat_e", categoryOrder = 6),

            // F. Fashion (1..5)
            PromptChipSection(
                "sec_dress", "1", "உடை",
                listOf(
                    PromptChipCatalogStudio.dressTraditionalGroup,
                    PromptChipCatalogStudio.dressModernGroup
                ),
                priorityOrder = 270, categoryId = "cat_f", categoryOrder = 1
            ),
            PromptChipSection("sec_accessories", "2", "நகை & அணிகலன்", listOf(PromptChipCatalogStudio.accessoriesGroup), priorityOrder = 280, categoryId = "cat_f", categoryOrder = 2),
            PromptChipSection("sec_makeup", "3", "மேக்கப்", listOf(PromptChipCatalogStudio.makeupGroup), priorityOrder = 290, categoryId = "cat_f", categoryOrder = 3),
            PromptChipSection("sec_body_pose", "4", "உடல் Pose", listOf(PromptChipCatalogStudio.bodyPoseGroup), priorityOrder = 300, categoryId = "cat_f", categoryOrder = 4),
            PromptChipSection("sec_sitting_pose", "5", "அமரும் Pose", listOf(PromptChipCatalogStudio.sittingPoseGroup), priorityOrder = 304, categoryId = "cat_f", categoryOrder = 5),
            PromptChipSection("sec_sleeping_pose", "6", "தூங்கும் Pose", listOf(PromptChipCatalogStudio.sleepingPoseGroup), priorityOrder = 307, categoryId = "cat_f", categoryOrder = 6),
            PromptChipSection("sec_arm_pose", "7", "கை Pose", listOf(PromptChipCatalogStudio.armPoseGroup), priorityOrder = 310, categoryId = "cat_f", categoryOrder = 7)
        )
    }

    val allGroups: List<PromptChipGroup>
        get() = sections.flatMap { it.groups }

    fun splitTokens(prompt: String): List<String> {
        if (prompt.isBlank()) return emptyList()
        val out = mutableListOf<String>()
        val sb = StringBuilder()
        var parenDepth = 0
        var bracketDepth = 0
        for (ch in prompt) {
            when (ch) {
                '(' -> {
                    parenDepth++
                    sb.append(ch)
                }
                ')' -> {
                    if (parenDepth > 0) parenDepth--
                    sb.append(ch)
                }
                '[' -> {
                    bracketDepth++
                    sb.append(ch)
                }
                ']' -> {
                    if (bracketDepth > 0) bracketDepth--
                    sb.append(ch)
                }
                ',' -> {
                    if (parenDepth == 0 && bracketDepth == 0) {
                        val trimmed = sb.toString().trim()
                        if (trimmed.isNotEmpty()) out.add(trimmed)
                        sb.clear()
                    } else {
                        sb.append(ch)
                    }
                }
                else -> sb.append(ch)
            }
        }
        val tail = sb.toString().trim()
        if (tail.isNotEmpty()) out.add(tail)
        return out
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
            val exclusivePoseIds = setOf("body_pose", "sitting_pose", "sleeping_pose")
            val crossGroupOptions = if (group.id in exclusivePoseIds) {
                sections.flatMap { it.groups }
                    .filter { it.id in exclusivePoseIds }
                    .flatMap { it.options + extraByGroup[it.id].orEmpty() }
            } else {
                emptyList()
            }
            val groupTagsLower = (group.options + extraOptions + crossGroupOptions).map { it.promptTag.lowercase() }.toSet()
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

    data class AutoNegativeSyncPlan(
        val tagsToEnsure: List<String>,
        val conflictTagsToStrip: List<String>
    )

    /**
     * Real-time positive -> counter-negative rules for Prompt Studio's Negative Prompt box.
     * Kept concise (~3-8 tags per rule) and reversible when user unselects chips.
     */
    fun computeAutoNegativeSync(positivePrompt: String): AutoNegativeSyncPlan {
        if (positivePrompt.isBlank()) {
            return AutoNegativeSyncPlan(emptyList(), emptyList())
        }
        val lower = positivePrompt.lowercase()
        val add = linkedSetOf<String>()
        val strip = linkedSetOf<String>()

        // 1. Body shape counter-weights
        val curvyCues = listOf(
            "full curvy", "full-figured", "chubby", "plus size", "heavyset", "very plus size",
            "bbw", "thick thighs", "wide curvy", "plush curvy", "full plump", "plush heavy",
            "thick plump", "voluptuous", "hourglass"
        )
        val slimCues = listOf("slim slender", "lean athletic toned slim", "slim narrow", "petite slim", "skinny")
        if (curvyCues.any { it in lower }) {
            add.addAll(listOf("skinny", "thin", "slim waist", "narrow hips", "flat chest"))
            strip.addAll(listOf("curvy", "thick", "chubby", "plus size", "fat"))
        } else if (slimCues.any { it in lower }) {
            add.addAll(listOf("fat", "chubby", "overweight", "obese", "wide hips"))
            strip.addAll(listOf("skinny", "thin", "slim", "slender", "petite"))
        }

        // 2. Bust size counter-weights
        val largeBustCues = listOf("large heavy bust", "very large full", "huge heavy bust", "deep cleavage", "busty")
        val smallBustCues = listOf("small delicate bust", "petite bust", "flat chest")
        if (largeBustCues.any { it in lower }) {
            add.addAll(listOf("flat chest", "small breasts"))
            strip.addAll(listOf("large breasts", "big breasts"))
        } else if (smallBustCues.any { it in lower }) {
            add.addAll(listOf("huge breasts", "gigantic breasts"))
        }

        // 3. Adult safety guard
        val adultCues = listOf("woman", "adult", "lady", "auntie", "mature", "milf", "25", "30", "35", "40", "wife", "bride")
        if (adultCues.any { Regex("\\b${Regex.escape(it)}\\b").containsMatchIn(lower) }) {
            add.addAll(listOf("child", "kid", "teen", "underage"))
        }

        // 4. Hair texture & length
        if ("straight hair" in lower || "sleek hair" in lower) {
            add.addAll(listOf("curly hair", "frizzy hair"))
            strip.add("straight hair")
        } else if ("curly hair" in lower || "wavy hair" in lower || "coily" in lower) {
            add.add("pin-straight hair")
            strip.addAll(listOf("curly hair", "wavy hair"))
        }
        if ("pixie" in lower || "chin-length short hair" in lower) {
            add.add("waist-length hair")
        } else if ("waist-length hair" in lower || "very long" in lower && "hair" in lower) {
            add.add("short pixie hair")
        }

        // 5. Framing guards
        if ("close-up" in lower || "headshot" in lower || "portrait" in lower) {
            add.addAll(listOf("cropped head", "out of frame"))
            strip.add("portrait")
        }
        if ("full body" in lower || "full-body" in lower || "wide shot" in lower) {
            add.addAll(listOf("cropped legs", "cut off feet"))
        }

        // 6. Photorealism style guards
        if ("photorealistic" in lower || "hyper-realistic" in lower || "dslr" in lower || "raw photo" in lower) {
            add.addAll(listOf("painting", "illustration", "3d render", "anime", "cartoon", "plastic skin"))
        }

        // 7. Full-body sitting / squatting / sleeping limb & anatomy guards
        if (listOf("sleeping", "squatting", "sitting", "kneeling", "lying").any { it in lower }) {
            add.addAll(listOf("extra limbs", "extra legs", "distorted feet"))
        }

        // 7. Complexion protection (prevent whitewashing dark/dusky skin prompts)
        if ("dusky" in lower || "dark skin" in lower || "deep brown" in lower || "chocolate skin" in lower) {
            add.addAll(listOf("pale whitewashed skin", "bleached skin"))
            strip.addAll(listOf("dark skin", "tanned"))
        }

        // 8. Traditional Indian dress consistency
        if ("saree" in lower || "sari" in lower || "lehenga" in lower || "salwar" in lower) {
            add.addAll(listOf("western skirt", "jeans"))
            strip.addAll(listOf("saree", "traditional"))
        }

        // 9. Attire vs swimwear / boudoir conflict guard
        val nsfwOrSwimCues = listOf(
            "bikini", "swimsuit", "lingerie", "bra", "panties", "topless",
            "nude", "naked", "nsfw", "boudoir", "nipples", "pussy", "bare"
        )
        if (nsfwOrSwimCues.any { Regex("\\b${Regex.escape(it)}\\b").containsMatchIn(lower) }) {
            strip.addAll(listOf("nude", "naked", "topless", "nsfw", "bikini", "swimwear", "lingerie", "censored", "mosaic"))
        } else if ("modest" in lower || "temple" in lower || "office" in lower || "covered" in lower) {
            add.addAll(listOf("nude", "topless", "nsfw"))
        }

        return AutoNegativeSyncPlan(
            tagsToEnsure = add.toList(),
            conflictTagsToStrip = strip.toList()
        )
    }

    /**
     * Applies [plan] onto [currentNegative]: removes tags from [previousAutoTags] no longer
     * needed (when user deselected a positive chip) + strips conflicts, then appends new tags.
     * User's manual negative tags remain untouched.
     */
    fun applyAutoNegativeSync(
        currentNegative: String,
        previousAutoTags: Set<String>,
        plan: AutoNegativeSyncPlan
    ): Pair<String, Set<String>> {
        val nextAutoLower = plan.tagsToEnsure.map { it.lowercase() }.toSet()
        val staleLower = previousAutoTags - nextAutoLower
        val conflictLower = plan.conflictTagsToStrip.map { it.lowercase() }.toSet()

        val kept = splitTokens(currentNegative).filterNot { tok ->
            val low = tok.lowercase()
            low in staleLower || low in conflictLower
        }.toMutableList()

        val existingLower = kept.map { it.lowercase() }.toMutableSet()
        for (tag in plan.tagsToEnsure) {
            if (existingLower.add(tag.lowercase())) {
                kept.add(tag)
            }
        }
        return kept.joinToString(", ") to nextAutoLower
    }

    fun autoCounterNegatives(positivePrompt: String): String {
        return computeAutoNegativeSync(positivePrompt).tagsToEnsure.joinToString(", ")
    }
}
