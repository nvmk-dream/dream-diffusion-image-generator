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
    val info: String? = null,
    val subLabel: String? = null,
    val subLabelColor: Long? = null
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
    val categoryOrder: Int = 100,
    val note: String? = null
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
                priorityOrder = 320, categoryId = "cat_b", categoryOrder = 1,
                note = "வெளிப்புறம் அல்லது உள்புறம் — இரண்டில் ஏதேனும் ஒன்றை மட்டும் தேர்வு செய்யவும்."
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
                priorityOrder = 120, categoryId = "cat_d", categoryOrder = 1,
                note = "முக வடிவம் = மொத்த shape · கன்னம் = ஒட்டியதா/சதைப்பற்றா · தாடை = கீழ் வரிசை · முக தோற்றம் = மொத்த அளவு."
            ),
            PromptChipSection(
                "sec_eyes", "2", "கண்கள்",
                listOf(
                    PromptChipCatalogExtra.eyesGroup,
                    PromptChipCatalogExtra.eyeSizeGroup,
                    PromptChipCatalogStudio.eyeColourGroup
                ),
                priorityOrder = 140, categoryId = "cat_d", categoryOrder = 2,
                note = "கண் வடிவம் = shape · கண் அளவு = சிறிதா/பெரிதா · கண் நிறம் = கருவிழி நிறம் (மூன்றிலும் 1-1 எடுக்கலாம்)."
            ),
            PromptChipSection(
                "sec_nose", "3", "மூக்கு",
                listOf(
                    PromptChipCatalogExtra.noseGroup,
                    PromptChipCatalogExtra.noseSizeGroup
                ),
                priorityOrder = 150, categoryId = "cat_d", categoryOrder = 3,
                note = "மூக்கு வடிவம் = மூக்கின் shape · மூக்கு அளவு = மெல்லியதா/அகன்றதா (இரண்டிலும் 1-1 எடுக்கலாம்)."
            ),
            PromptChipSection("sec_lips", "4", "உதடு", listOf(PromptChipCatalogExtra.lipsGroup), priorityOrder = 160, categoryId = "cat_d", categoryOrder = 4),
            PromptChipSection(
                "sec_mouth", "5", "வாய்",
                listOf(
                    PromptChipCatalogExtra.mouthTeethGroup,
                    PromptChipCatalogExtra.mouthPoseGroup
                ),
                priorityOrder = 170, categoryId = "cat_d", categoryOrder = 5,
                note = "பற்கள் & கடிப்பு = பல்/சிரிப்பு நிலை · வாய் பாவனை = உதடு/வாய் Pose."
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
                priorityOrder = 180, categoryId = "cat_d", categoryOrder = 6,
                note = "வடிவம் = நாக்கின் shape · தடிமன் = மெல்லிய/தடித்த · நீளம் = வெளியே நீளும் அளவு · நுனி = கூர்மை/உருண்டை · வகைகள் = தனி ஸ்டைல்."
            ),
            PromptChipSection(
                "sec_hair_style", "7", "முடி ஸ்டைல்",
                listOf(hairLengthGroup, hairCutGroup, hairTiedGroup, hairBraidGroup),
                priorityOrder = 250, categoryId = "cat_d", categoryOrder = 7,
                note = "முடி நீளம் = எவ்வளவு நீளம் · வெட்டு = haircut style · கட்டிய விதம் = போனி/கொண்டை · பின்னல் = braid."
            ),
            PromptChipSection("sec_hair_colour", "8", "முடி நிறம்", listOf(hairColourGroup), priorityOrder = 260, categoryId = "cat_d", categoryOrder = 8),
            PromptChipSection("sec_expression", "9", "முகபாவனை", listOf(PromptChipCatalogStudio.expressionGroup), priorityOrder = 130, categoryId = "cat_d", categoryOrder = 9),

            // E. Body Anatomy & Proportions (1..6)
            PromptChipSection(
                id = PromptChipCatalogBmi.SECTION_ID,
                code = "",
                title = "BMI",
                groups = listOf(PromptChipCatalogBmi.bodyBmiGroup),
                priorityOrder = 185,
                categoryId = "cat_e",
                categoryOrder = 0,
                note = "BMI-க்கு ஏற்ப உயரம், உடல் அமைப்பு மற்றும் முதல் 5 உடல் பிரிவுகள் தானாக இணைக்கப்படும் (முகம், முடி, உடை, Pose மாறாது).\nசிவப்பு நிறம் = உயரம் · Prompt-இல் பச்சை நிறம் = மார்பகப் பகுதி · Long-press = அளவு & Prompt."
            ),
            PromptChipSection(
                "sec_bust", "1", "மார்பகம்",
                listOf(
                    PromptChipCatalogExtra.bustSizeGroup,
                    PromptChipCatalogExtra.bustShapeGroup,
                    PromptChipCatalogExtra.bustStructureGroup,
                    PromptChipCatalogExtra.bustFullnessGroup,
                    PromptChipCatalogExtra.bustVarGroup,
                    PromptChipCatalogExtra.bustNippleSizeGroup,
                    PromptChipCatalogExtra.bustAreolaSizeGroup,
                    PromptChipCatalogExtra.bustAreolaColourGroup,
                    PromptChipCatalogExtra.bustNippleCreasesGroup
                ),
                priorityOrder = 190, categoryId = "cat_e", categoryOrder = 1,
                note = "அளவு = எவ்வளவு பெருசு?\nவடிவம் = எந்த shape?\nகட்டமைப்பு = Tight-ஆ இல்ல Soft-ஆ?\nநிறைவு = மேல்பகுதி நிரம்பி இருக்கா?\nவகைகள் = உடலில் மேலே இருக்கா, கீழே இருக்கா?\nகாம்பு = காம்பு அளவு & நிலை · காம்பு வட்டம் = சுற்றியுள்ள வட்ட அளவு · நிறம் = பிங்க் முதல் கருப்பு வரை · சுருக்கங்கள் = காம்பு மேல் சுருக்கங்கள் / நெளிவுகள் (Creases)."
            ),
            PromptChipSection(
                "sec_waist", "2", "இடுப்பு",
                listOf(
                    PromptChipCatalogExtra.waistSizeGroup,
                    PromptChipCatalogExtra.waistFoldsGroup
                ),
                priorityOrder = 200, categoryId = "cat_e", categoryOrder = 2,
                note = "இடுப்பு அளவு = எவ்வளவு மெல்லியது/அகலம்? · இடுப்பு மடிப்புகள் = தட்டையா அல்லது பக்கவாட்டு/வயிற்று மடிப்புகள் எவ்வளவு?"
            ),
            PromptChipSection(
                "sec_glutes", "3", "பின்புறம்",
                listOf(
                    PromptChipCatalogExtra.glutesSizeGroup,
                    PromptChipCatalogExtra.glutesShapeGroup
                ),
                priorityOrder = 210, categoryId = "cat_e", categoryOrder = 3,
                note = "பின்புற அளவு = எவ்வளவு சிறிது/பெரிது? · பின்புற வடிவம் = எந்த shape (H, Pear, Heart, Bubble, V, Teardrop)?"
            ),
            PromptChipSection(
                "sec_limbs_size", "4", "கை & தொடை",
                listOf(
                    PromptChipCatalogExtra.armsSizeGroup,
                    PromptChipCatalogExtra.thighsSizeGroup
                ),
                priorityOrder = 220, categoryId = "cat_e", categoryOrder = 4,
                note = "கை பருமன் = கைகளின் தடிமன் · தொடை & கால் பருமன் = தொடை மற்றும் கால் அளவு."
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
                priorityOrder = 230, categoryId = "cat_e", categoryOrder = 5,
                note = "அமைப்பு/அளவு/வடிவம் = தோளின் shape & அளவு · பக்க தோள்பட்டை = சாய்வா/நேரா · அகலம் = மேல்தோள் அகலம் · அம்சம் = மென்மை/எலும்பு தோற்றம்."
            ),
            PromptChipSection(
                "sec_pussy", "6", "Pussy (அந்தரங்கம்)",
                PromptChipCatalogExtra.pussyGroups,
                priorityOrder = 240, categoryId = "cat_e", categoryOrder = 6,
                note = "வெளி உதடு அளவு & நிறம் · வடிவம் & உள் உதடு நிறம் · வெளித்தள்ளல் = நீட்சி · திறப்பு = இடைவெளி · முடி அடர்த்தி · கிளிட்டோரிஸ் · பின்புற துளை (Anus)."
            ),

            // F. Fashion (1..7)
            PromptChipSection(
                "sec_dress", "1", "உடை",
                listOf(
                    PromptChipCatalogStudio.dressTraditionalGroup,
                    PromptChipCatalogStudio.dressModernGroup
                ),
                priorityOrder = 270, categoryId = "cat_f", categoryOrder = 1,
                note = "பாரம்பரிய உடை அல்லது நவீன உடை — இரண்டில் ஏதேனும் ஒன்றை மட்டும் தேர்வு செய்யவும்."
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

    val bustNeutralGroupIds: Set<String> = setOf(
        "bust_size",
        "bust_shape",
        "bust_structure",
        "bust_fullness",
        "bust_variations"
    )

    val bustHighlightTokenKeys: Set<String> by lazy {
        (PromptChipCatalogExtra.bustSizeGroup.options +
            PromptChipCatalogExtra.bustShapeGroup.options +
            PromptChipCatalogExtra.bustStructureGroup.options +
            PromptChipCatalogExtra.bustFullnessGroup.options +
            PromptChipCatalogExtra.bustVarGroup.options)
            .flatMap { splitTokens(it.promptTag) }
            .map(::normalizeTokenKey)
            .filter { it.isNotEmpty() }
            .toSet()
    }

    val bmiLinkedGroupIds: Set<String> = setOf(
        "body_height",
        "body_type",
        "bust_size",
        "bust_shape",
        "bust_structure",
        "bust_fullness",
        "bust_variations",
        "waist_size",
        "waist_folds",
        "glutes_size",
        "glutes_shape",
        "arms_size",
        "thighs_size",
        "sh_structure",
        "sh_size",
        "sh_shape",
        "sh_side",
        "sh_width",
        "sh_features"
    )

    private fun collectBmiLinkedTags(
        orderedSections: List<PromptChipSection>,
        extraByGroup: Map<String, List<PromptChipOption>>
    ): List<String> {
        val out = mutableListOf<String>()
        orderedSections.forEach { sec ->
            sec.groups.forEach { grp ->
                if (grp.id in bmiLinkedGroupIds) {
                    (grp.options + extraByGroup[grp.id].orEmpty()).forEach { out.add(it.promptTag) }
                }
            }
        }
        return out
    }

    private val multiSpaceRegex = Regex("\\s+")
    private val lineBreakRegex = Regex("\\r?\\n+")
    private val knownEmbeddingStemRegex = Regex("(?i)(fcDetailPortrait|EasyNegative|badhandv4)")
    private val fullBodyCueRegex = Regex(
        "(?i)\\b(full[\\s-]body|head[\\s-]+to[\\s-]+toe|full[\\s-]length|full[\\s-]+figure|" +
            "full[\\s-]size[\\s-]+portrait|full[\\s-]+portrait|wide[\\s-]+shot|very[\\s-]+wide|" +
            "long[\\s-]+shot|whole[\\s-]+body|standing[\\s-]+full)\\b"
    )
    private val wideFramingOptionIds = setOf(
        "dist_full_body", "dist_wide", "dist_very_wide", "dist_long_shot"
    )

    /** Normalizes line breaks and splits known embedding stems accidentally glued to adjacent words. */
    fun normalizePromptText(prompt: String): String {
        if (prompt.isBlank()) return ""
        val withLines = lineBreakRegex.replace(prompt, ", ")
        val sb = StringBuilder(withLines.length + 12)
        var cursor = 0
        for (m in knownEmbeddingStemRegex.findAll(withLines)) {
            val start = m.range.first
            val end = m.range.last + 1
            sb.append(withLines, cursor, start)
            val prev = if (start > 0) withLines[start - 1] else ' '
            val next = if (end < withLines.length) withLines[end] else ' '
            if (prev.isLetterOrDigit() && prev != '_') {
                sb.append(", ")
            }
            sb.append(m.value)
            if (next.isLetterOrDigit() && next != '_') {
                sb.append(", ")
            }
            cursor = end
        }
        sb.append(withLines, cursor, withLines.length)
        return sb.toString()
    }

    fun normalizeTokenKey(token: String): String =
        token.trim().replace(multiSpaceRegex, " ").lowercase()

    fun dedupeTokens(tokens: List<String>): List<String> {
        if (tokens.size <= 1) return tokens
        val seen = HashSet<String>(tokens.size * 2)
        val out = ArrayList<String>(tokens.size)
        for (tok in tokens) {
            val cleaned = tok.trim().replace(multiSpaceRegex, " ")
            if (cleaned.isEmpty()) continue
            val key = cleaned.lowercase()
            if (seen.add(key)) out.add(cleaned)
        }
        return out
    }

    fun cleanPrompt(prompt: String): String {
        if (prompt.isBlank()) return ""
        return dedupeTokens(splitTokens(prompt)).joinToString(", ")
    }

    fun isFullBodyPrompt(prompt: String): Boolean {
        if (prompt.isBlank()) return false
        return fullBodyCueRegex.containsMatchIn(prompt)
    }

    private val portraitLensConflictRegex = Regex(
        "(?i)\\b(85\\s*mm|105\\s*mm|135\\s*mm|portrait\\s+lens|telephoto|bokeh\\s+background|shallow\\s+dof)\\b"
    )

    fun hasFullBodyLensConflict(prompt: String): Boolean =
        isFullBodyPrompt(prompt) && portraitLensConflictRegex.containsMatchIn(prompt)

    /** Swaps portrait telephoto lens tags for wide-angle framing when full-body is requested. */
    fun fixFullBodyLensConflicts(prompt: String): String {
        if (prompt.isBlank()) return prompt
        val tokens = splitTokens(prompt)
        var addedWide = false
        val out = mutableListOf<String>()
        for (tok in tokens) {
            val low = tok.lowercase()
            when {
                Regex("\\b(85\\s*mm|105\\s*mm|135\\s*mm|portrait\\s+lens|telephoto)\\b").containsMatchIn(low) -> {
                    if (!addedWide) {
                        out.add("24mm wide angle lens")
                        addedWide = true
                    }
                }
                "bokeh background" in low || "shallow dof" in low || "shallow depth of field" in low -> {
                    // drop tight-portrait background blur cue
                }
                else -> out.add(tok)
            }
        }
        return dedupeTokens(out).joinToString(", ")
    }

    fun splitTokens(prompt: String): List<String> {
        if (prompt.isBlank()) return emptyList()
        val normalized = normalizePromptText(prompt)
        val out = mutableListOf<String>()
        val sb = StringBuilder()
        var parenDepth = 0
        var bracketDepth = 0
        for (ch in normalized) {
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
                        val trimmed = sb.toString().trim().replace(multiSpaceRegex, " ")
                        if (trimmed.isNotEmpty()) out.add(trimmed)
                        sb.clear()
                    } else {
                        sb.append(ch)
                    }
                }
                else -> sb.append(ch)
            }
        }
        val tail = sb.toString().trim().replace(multiSpaceRegex, " ")
        if (tail.isNotEmpty()) out.add(tail)
        return out
    }

    private fun tagParts(promptTag: String): List<String> =
        splitTokens(promptTag).map(::normalizeTokenKey).filter { it.isNotEmpty() }

    private fun containsTagParts(tokensLower: List<String>, parts: List<String>): Boolean {
        if (parts.isEmpty() || tokensLower.size < parts.size) return false
        if (parts.size == 1) return parts[0] in tokensLower
        // Fast path: contiguous ordered sequence
        val limit = tokensLower.size - parts.size
        for (i in 0..limit) {
            var ok = true
            for (j in parts.indices) {
                if (tokensLower[i + j] != parts[j]) {
                    ok = false
                    break
                }
            }
            if (ok) return true
        }
        // Fallback: all parts present (handles previously split/reordered multi-comma tags)
        val counts = HashMap<String, Int>(parts.size * 2)
        for (p in parts) counts[p] = (counts[p] ?: 0) + 1
        var remaining = parts.size
        for (t in tokensLower) {
            val need = counts[t] ?: continue
            if (need > 0) {
                counts[t] = need - 1
                remaining--
                if (remaining == 0) return true
            }
        }
        return false
    }

    private fun stripTagParts(tokens: List<String>, parts: List<String>): List<String> {
        if (parts.isEmpty() || tokens.isEmpty()) return tokens
        if (parts.size == 1) {
            val target = parts[0]
            return tokens.filterNot { normalizeTokenKey(it) == target }
        }
        // Pass 1: strip every contiguous occurrence
        val afterContiguous = ArrayList<String>(tokens.size)
        val keys = tokens.map(::normalizeTokenKey)
        var i = 0
        while (i < tokens.size) {
            var matched = false
            if (i + parts.size <= tokens.size) {
                matched = true
                for (j in parts.indices) {
                    if (keys[i + j] != parts[j]) {
                        matched = false
                        break
                    }
                }
            }
            if (matched) {
                i += parts.size
            } else {
                afterContiguous.add(tokens[i])
                i++
            }
        }
        // Pass 2: strip complete scattered occurrences (only while ALL parts remain present)
        val working = afterContiguous.toMutableList()
        while (true) {
            val workKeys = working.map(::normalizeTokenKey)
            if (!containsTagParts(workKeys, parts)) break
            for (p in parts) {
                val idx = working.indexOfFirst { normalizeTokenKey(it) == p }
                if (idx >= 0) working.removeAt(idx)
            }
        }
        return working
    }

    private fun stripTags(tokens: List<String>, tags: Collection<String>): List<String> {
        if (tokens.isEmpty() || tags.isEmpty()) return tokens
        val sortedParts = tags
            .map(::tagParts)
            .filter { it.isNotEmpty() }
            .distinct()
            .sortedByDescending { it.size }
        var cur = tokens
        for (parts in sortedParts) {
            cur = stripTagParts(cur, parts)
        }
        return cur
    }

    fun findSelected(prompt: String, group: PromptChipGroup): PromptChipOption? {
        if (prompt.isBlank()) return null
        val tokensLower = splitTokens(prompt).map(::normalizeTokenKey)
        return group.options.firstOrNull { containsTagParts(tokensLower, tagParts(it.promptTag)) }
    }

    fun findAllSelected(
        prompt: String,
        group: PromptChipGroup,
        extraOptions: List<PromptChipOption> = emptyList()
    ): List<PromptChipOption> {
        if (prompt.isBlank()) return emptyList()
        val tokensLower = splitTokens(prompt).map(::normalizeTokenKey)
        return (group.options + extraOptions).filter { containsTagParts(tokensLower, tagParts(it.promptTag)) }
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
        val tokens = dedupeTokens(splitTokens(currentPrompt))
        val tokensLower = tokens.map(::normalizeTokenKey)
        val wasSelected = containsTagParts(tokensLower, tagParts(option.promptTag))
        val isBmi = group.id == PromptChipCatalogBmi.GROUP_ID
        val cleaned = when {
            isBmi && wasSelected -> stripTags(tokens, listOf(option.promptTag))
            isBmi -> stripTags(tokens, group.options.map { it.promptTag } + collectBmiLinkedTags(sections, emptyMap()))
            else -> stripTags(tokens, group.options.map { it.promptTag })
        }
        val updated = if (wasSelected) cleaned else dedupeTokens(cleaned + splitTokens(option.promptTag))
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
            val tokens = dedupeTokens(splitTokens(currentPrompt))
            val tokensLower = tokens.map(::normalizeTokenKey)
            val wasSelected = containsTagParts(tokensLower, tagParts(option.promptTag))
            val isBmi = group.id == PromptChipCatalogBmi.GROUP_ID
            val groupTags = (group.options + extraOptions).map { it.promptTag }
            val cleaned = when {
                isBmi && wasSelected -> stripTags(tokens, listOf(option.promptTag))
                isBmi -> stripTags(tokens, groupTags + collectBmiLinkedTags(orderedSections, extraByGroup))
                else -> stripTags(tokens, groupTags)
            }
            (if (wasSelected) cleaned else dedupeTokens(cleaned + splitTokens(option.promptTag)))
                .joinToString(", ")
        }
        return reorderPromptByPriority(updated, orderedSections, extraByGroup)
    }

    private data class MultiTagPriority(
        val parts: List<String>,
        val canonicalTag: String,
        val priority: Int,
        val order: Int
    )

    /**
     * Reorders known visual-picker tags by Smart Prompt Priority Order while keeping multi-comma
     * chip tags together as atomic units, removing duplicates, and prioritizing full-body framing.
     */
    fun reorderPromptByPriority(
        prompt: String,
        orderedSections: List<PromptChipSection> = sections,
        extraByGroup: Map<String, List<PromptChipOption>> = emptyMap()
    ): String {
        if (prompt.isBlank()) return ""
        val tokens = dedupeTokens(splitTokens(prompt))
        if (tokens.isEmpty()) return ""
        if (tokens.size == 1) return tokens[0]

        val boostWideFraming = isFullBodyPrompt(tokens.joinToString(", "))
        val singlePriorityMap = HashMap<String, Pair<Int, Int>>()
        val multiEntries = mutableListOf<MultiTagPriority>()
        val seenMulti = HashSet<List<String>>()
        var ord = 0
        orderedSections.forEach { sec ->
            sec.groups.forEach { grp ->
                // Composite BMI presets decompose into their individual linked sub-group tags
                // so height, body type, bust, waist, glutes, limbs, and shoulders keep natural SD priority.
                if (grp.id == PromptChipCatalogBmi.GROUP_ID) return@forEach
                (grp.options + extraByGroup[grp.id].orEmpty()).forEach { opt ->
                    val effPrio = if (boostWideFraming && opt.id in wideFramingOptionIds) 15 else sec.priorityOrder
                    val parts = tagParts(opt.promptTag)
                    if (parts.size >= 2) {
                        if (seenMulti.add(parts)) {
                            multiEntries.add(MultiTagPriority(parts, splitTokens(opt.promptTag).joinToString(", "), effPrio, ord++))
                        }
                    } else if (parts.size == 1) {
                        val k = parts[0]
                        if (k !in singlePriorityMap) {
                            singlePriorityMap[k] = effPrio to ord++
                        }
                    }
                }
            }
        }
        multiEntries.sortWith(compareByDescending<MultiTagPriority> { it.parts.size }.thenBy { it.priority }.thenBy { it.order })

        val tokensLower = tokens.map(::normalizeTokenKey)
        val used = BooleanArray(tokens.size)
        val knownTokens = mutableListOf<Triple<Int, Int, String>>()
        val freeTextTokens = mutableListOf<String>()

        // 1. Match contiguous multi-comma tags atomically
        for (entry in multiEntries) {
            val len = entry.parts.size
            if (len > tokens.size) continue
            for (i in 0..(tokens.size - len)) {
                var ok = true
                for (j in 0 until len) {
                    if (used[i + j] || tokensLower[i + j] != entry.parts[j]) {
                        ok = false
                        break
                    }
                }
                if (ok) {
                    for (j in 0 until len) used[i + j] = true
                    knownTokens.add(Triple(entry.priority, entry.order, tokens.subList(i, i + len).joinToString(", ")))
                }
            }
        }

        // 2. Reassemble scattered multi-comma tags if all their parts are still unused
        for (entry in multiEntries) {
            val indices = IntArray(entry.parts.size) { -1 }
            val claimed = HashSet<Int>()
            var allFound = true
            for (j in entry.parts.indices) {
                val target = entry.parts[j]
                val found = (tokens.indices).firstOrNull { idx ->
                    !used[idx] && idx !in claimed && tokensLower[idx] == target
                }
                if (found == null) {
                    allFound = false
                    break
                }
                indices[j] = found
                claimed.add(found)
            }
            if (allFound) {
                indices.forEach { used[it] = true }
                knownTokens.add(Triple(entry.priority, entry.order, entry.canonicalTag))
            }
        }

        // 3. Classify remaining single tokens
        for (i in tokens.indices) {
            if (used[i]) continue
            val tok = tokens[i]
            val prio = singlePriorityMap[tokensLower[i]]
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
        val tokens = dedupeTokens(splitTokens(currentPrompt))
        val allTags = allGroups.flatMap { it.options }.map { it.promptTag }
        return stripTags(tokens, allTags).joinToString(", ")
    }

    fun toggleMultiSelect(currentPrompt: String, option: PromptChipOption): String {
        val tokens = dedupeTokens(splitTokens(currentPrompt))
        val parts = tagParts(option.promptTag)
        val exists = containsTagParts(tokens.map(::normalizeTokenKey), parts)
        val updated = if (exists) {
            stripTagParts(tokens, parts)
        } else {
            dedupeTokens(tokens + splitTokens(option.promptTag))
        }
        return updated.joinToString(", ")
    }

    fun isTagSelected(prompt: String, option: PromptChipOption): Boolean {
        if (prompt.isBlank()) return false
        return containsTagParts(splitTokens(prompt).map(::normalizeTokenKey), tagParts(option.promptTag))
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
        val largeBustCues = listOf("large full breasts", "extra large heavy breasts", "very large voluptuous breasts", "large heavy bust", "very large full", "huge heavy bust", "deep cleavage", "busty")
        val smallBustCues = listOf("extra small flat chest", "small modest breasts", "small delicate bust", "petite bust", "flat chest")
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

        // 5. Framing guards (avoid stripping "portrait" when full-body prompt mentions "85mm portrait lens")
        val isFullBody = isFullBodyPrompt(positivePrompt)
        val hasCloseUpCue = !isFullBody && listOf("close-up", "close up", "headshot", "portrait")
            .any { Regex("\\b${Regex.escape(it)}\\b").containsMatchIn(lower) }
        if (hasCloseUpCue) {
            add.addAll(listOf("cropped head", "out of frame"))
            strip.add("portrait")
        }
        if (isFullBody) {
            add.addAll(listOf(
                "close-up",
                "portrait",
                "headshot",
                "upper body",
                "bust shot",
                "cropped legs",
                "cut off feet"
            ))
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

        val framingPriority = setOf(
            "close-up", "portrait", "headshot", "upper body", "bust shot",
            "cropped legs", "cut off feet", "cropped head", "out of frame"
        )
        val existingLower = kept.map { it.lowercase() }.toMutableSet()
        val prependTags = mutableListOf<String>()
        for (tag in plan.tagsToEnsure) {
            val low = tag.lowercase()
            if (existingLower.add(low)) {
                if (low in framingPriority) prependTags.add(tag) else kept.add(tag)
            }
        }
        val merged = prependTags + kept
        return merged.joinToString(", ") to nextAutoLower
    }

    fun autoCounterNegatives(positivePrompt: String): String {
        return computeAutoNegativeSync(positivePrompt).tagsToEnsure.joinToString(", ")
    }

    data class ConflictHit(
        val option: PromptChipOption,
        val groupTitle: String
    )

    private val exclusiveGroupClusters: List<Set<String>> = listOf(
        setOf("dress_traditional", "dress_modern"),
        setOf("loc_outdoor", "loc_indoor"),
        setOf("body_pose", "sitting_pose", "sleeping_pose")
    )

    private val conflictBuckets: List<Pair<Set<String>, Set<String>>> = listOf(
        // Breast contradictions
        setOf("bust_shape_upward") to setOf("bust_var_low_set"),
        setOf("bust_shape_ptosis") to setOf("bust_struct_firm", "bust_var_high_set"),
        setOf("nip_flat") to setOf("nip_large", "nip_puffy"),
        // Waist Size vs Waist Folds
        setOf("waist_size_xs", "waist_size_s") to setOf("waist_fold_visible", "waist_fold_deep"),
        setOf("waist_size_xl") to setOf("waist_fold_none"),
        // Body Type vs Waist / Butt / Thighs / Face
        setOf("body_slim", "body_lean") to setOf("waist_size_xl", "waist_fold_deep", "glute_size_xl", "thigh_sz_thick", "face_look_plump"),
        setOf("body_plus_size", "body_heavyset", "body_very_plus_size", "body_bbw") to setOf("waist_size_xs", "waist_fold_none", "glute_size_xs", "thigh_sz_slim", "face_look_slim"),
        // Hair Length vs Pixie/Braid
        setOf("len_very_short") to setOf("braid_single", "braid_side", "braid_twin", "cut_u_cut", "cut_v_cut", "cut_butterfly", "cut_hime"),
        setOf("len_mid_back", "len_waist") to setOf("cut_pixie", "cut_short_bob"),
        // Face Cheek Fullness vs Cheek Structure
        setOf("chk_f_hollow", "chk_s_hollow", "face_cheek_hollow") to setOf("chk_f_chubby", "chk_f_plump", "chk_s_chubby", "face_cheek_full", "face_cheek_chubby"),
        // Shoulder cross-subgroup contradictions
        setOf("sh_narrow", "sh_width_narrow", "sh_size_slim") to setOf("sh_broad", "sh_width_wide", "sh_size_heavy", "sh_feat_full"),
        setOf("sh_narrow", "sh_width_narrow") to setOf("sh_average", "sh_size_medium", "sh_width_average"),
        setOf("sh_broad", "sh_width_wide") to setOf("sh_average", "sh_size_medium", "sh_width_average"),
        setOf("sh_size_slim", "sh_feat_bony") to setOf("sh_size_heavy", "sh_feat_full", "sh_feat_soft"),
        setOf("sh_sloped", "sh_side_sloped") to setOf("sh_square", "sh_side_straight", "sh_side_high", "sh_shape_flat"),
        setOf("sh_shape_round", "sh_feat_soft", "sh_feat_full") to setOf("sh_shape_angular", "sh_feat_bony"),
        // Lens vs Full-Body / Wide Framing contradictions
        setOf("clq_85mm_portrait", "cam_85mm") to setOf("dist_full_body", "dist_wide", "dist_very_wide", "dist_long_shot", "ang_wide_persp"),
        setOf("clq_85mm_portrait", "cam_85mm") to setOf("clq_35mm", "clq_50mm", "cam_35mm"),
        setOf("clq_35mm", "cam_35mm") to setOf("clq_50mm"),
        setOf("clq_shallow_dof", "clq_bokeh_bg") to setOf("clq_deep_dof"),
        // Camera Angle vs Framing contradictions
        setOf("ang_top_down", "ang_aerial") to setOf("ang_bottom_up", "ang_ground"),
        setOf("ang_selfie") to setOf("dist_full_body", "dist_long_shot", "dist_very_wide", "dist_wide"),
        // Lighting contradictions (studio vs natural vs night)
        setOf("lq_natural_window", "lq_golden_hour") to setOf("light_studio", "lq_soft_studio", "light_neon", "light_candle"),
        setOf("lq_soft_studio") to setOf("light_golden", "light_window", "light_overcast", "light_neon", "light_candle"),
        setOf("light_golden", "lq_golden_hour", "light_overcast", "light_window") to setOf("light_neon", "light_candle"),
        // Pussy Shape vs Opening
        setOf("psy_shp_hidden_full", "psy_shp_closed_tight") to setOf("psy_gap_4", "psy_gap_5")
    )

    fun findCrossGroupConflicts(
        currentPrompt: String,
        targetGroup: PromptChipGroup,
        targetOption: PromptChipOption,
        orderedSections: List<PromptChipSection> = sections,
        extraByGroup: Map<String, List<PromptChipOption>> = emptyMap()
    ): List<ConflictHit> {
        if (currentPrompt.isBlank()) return emptyList()
        if (targetGroup.id == PromptChipCatalogBmi.GROUP_ID) return emptyList()
        val selectedByGroup = linkedMapOf<PromptChipGroup, List<PromptChipOption>>()
        orderedSections.forEach { sec ->
            sec.groups.forEach { grp ->
                val sel = findAllSelected(currentPrompt, grp, extraByGroup[grp.id].orEmpty())
                if (sel.isNotEmpty()) selectedByGroup[grp] = sel
            }
        }
        val hits = linkedMapOf<String, ConflictHit>()

        // 1. Exclusive section clusters (e.g. Traditional Dress vs Modern Dress, Outdoor vs Indoor, Pose types)
        val matchingCluster = exclusiveGroupClusters.firstOrNull { targetGroup.id in it }
        if (matchingCluster != null) {
            selectedByGroup.forEach { (grp, selList) ->
                if (grp.id != targetGroup.id && grp.id in matchingCluster) {
                    selList.forEach { oldOpt ->
                        hits[oldOpt.id] = ConflictHit(oldOpt, grp.title)
                    }
                }
            }
        }

        // 2. Semantic opposite pairs across sub-groups
        val opposingIds = mutableSetOf<String>()
        conflictBuckets.forEach { (left, right) ->
            if (targetOption.id in left) opposingIds.addAll(right)
            if (targetOption.id in right) opposingIds.addAll(left)
        }
        if (opposingIds.isNotEmpty()) {
            selectedByGroup.forEach { (grp, selList) ->
                if (grp.id != targetGroup.id || targetGroup.multiSelect) {
                    selList.forEach { oldOpt ->
                        if (oldOpt.id != targetOption.id && oldOpt.id in opposingIds) {
                            hits[oldOpt.id] = ConflictHit(oldOpt, grp.title)
                        }
                    }
                }
            }
        }
        return hits.values.toList()
    }

    fun replaceConflictsAndSelect(
        currentPrompt: String,
        group: PromptChipGroup,
        option: PromptChipOption,
        conflictsToRemove: List<PromptChipOption>,
        extraOptions: List<PromptChipOption> = emptyList(),
        orderedSections: List<PromptChipSection> = sections,
        extraByGroup: Map<String, List<PromptChipOption>> = emptyMap()
    ): String {
        val tokens = dedupeTokens(splitTokens(currentPrompt))
        val stripped = stripTags(tokens, conflictsToRemove.map { it.promptTag }).joinToString(", ")
        return toggleInGroup(
            currentPrompt = stripped,
            group = group,
            option = option,
            extraOptions = extraOptions,
            orderedSections = orderedSections,
            extraByGroup = extraByGroup
        )
    }

    /**
     * Merges repeated anatomical nouns across adjacent sub-group chips right before inference
     * so CLIP receives concise, natural non-redundant phrases inside its 77-token budget.
     */
    fun coalescePromptForInference(prompt: String): String {
        val tokens = dedupeTokens(splitTokens(prompt))
        if (tokens.size <= 1) return prompt.trim()

        val out = mutableListOf<String>()
        val bustMods = mutableListOf<String>()
        val eyeMods = mutableListOf<String>()
        val noseMods = mutableListOf<String>()
        val tongueMods = mutableListOf<String>()
        val shoulderMods = mutableListOf<String>()
        var nippleColorPhrase: String? = null
        var nippleSizePhrase: String? = null
        var areolaSizePhrase: String? = null

        fun flushBust() {
            if (bustMods.isNotEmpty()) {
                val cleaned = bustMods.map { m ->
                    m.replace(Regex("\\b(bust|breasts|chest|shape|silhouette|contour|placement)\\b", RegexOption.IGNORE_CASE), "")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                }.filter { it.isNotEmpty() }.distinct()
                val baseNoun = if (bustMods.any { "flat chest" in it.lowercase() }) "flat chest" else "breasts"
                out.add(if (baseNoun == "flat chest") bustMods.joinToString(", ") else "${cleaned.joinToString(" ")} $baseNoun")
                bustMods.clear()
            }
            val nipClean = nippleSizePhrase?.replace(Regex("\\bnipples\\b", RegexOption.IGNORE_CASE), "")?.trim()
            val areolaClean = areolaSizePhrase?.replace(Regex("\\bareolas\\b", RegexOption.IGNORE_CASE), "")?.trim()
            val colorClean = nippleColorPhrase?.replace(Regex("\\bnipples and areolas\\b", RegexOption.IGNORE_CASE), "")?.trim()
            if (nipClean != null || areolaClean != null || colorClean != null) {
                val parts = mutableListOf<String>()
                if (nipClean != null) parts.add("$nipClean nipples")
                val areolaDesc = listOfNotNull(areolaClean, colorClean).joinToString(" ").trim()
                if (areolaDesc.isNotEmpty()) {
                    parts.add(if (nipClean == null && colorClean != null && areolaClean == null) "$colorClean nipples and areolas" else "$areolaDesc areolas")
                }
                out.add(parts.joinToString(", "))
                nippleSizePhrase = null
                areolaSizePhrase = null
                nippleColorPhrase = null
            }
        }

        fun flushSimple(buf: MutableList<String>, noun: String, stripWords: Regex) {
            if (buf.isEmpty()) return
            val mods = buf.map { it.replace(stripWords, "").replace(Regex("\\s+"), " ").trim() }
                .filter { it.isNotEmpty() }
                .distinct()
            out.add("${mods.joinToString(" ")} $noun".trim())
            buf.clear()
        }

        val bustTagSet = (PromptChipCatalogExtra.bustSizeGroup.options +
            PromptChipCatalogExtra.bustShapeGroup.options +
            PromptChipCatalogExtra.bustStructureGroup.options +
            PromptChipCatalogExtra.bustFullnessGroup.options +
            PromptChipCatalogExtra.bustVarGroup.options).map { it.promptTag.lowercase() }.toSet()
        val nipSizeSet = PromptChipCatalogExtra.bustNippleSizeGroup.options.map { it.promptTag.lowercase() }.toSet()
        val areolaSizeSet = PromptChipCatalogExtra.bustAreolaSizeGroup.options.map { it.promptTag.lowercase() }.toSet()
        val areolaColorSet = PromptChipCatalogExtra.bustAreolaColourGroup.options.map { it.promptTag.lowercase() }.toSet()
        val eyeSet = (PromptChipCatalogExtra.eyesGroup.options +
            PromptChipCatalogExtra.eyeSizeGroup.options +
            PromptChipCatalogStudio.eyeColourGroup.options).map { it.promptTag.lowercase() }.toSet()
        val noseSet = (PromptChipCatalogExtra.noseGroup.options +
            PromptChipCatalogExtra.noseSizeGroup.options).map { it.promptTag.lowercase() }.toSet()
        val tongueSet = (PromptChipCatalogExtra.tongueShapeGroup.options +
            PromptChipCatalogExtra.tongueThicknessGroup.options +
            PromptChipCatalogExtra.tongueLengthGroup.options +
            PromptChipCatalogExtra.tongueTipGroup.options +
            PromptChipCatalogExtra.tongueVarGroup.options).map { it.promptTag.lowercase() }.toSet()
        val shoulderSet = (PromptChipCatalogExtra.shoulderStructureGroup.options +
            PromptChipCatalogExtra.shoulderSizeGroup.options +
            PromptChipCatalogExtra.shoulderShapeGroup.options +
            PromptChipCatalogExtra.shoulderSideGroup.options +
            PromptChipCatalogExtra.shoulderWidthGroup.options +
            PromptChipCatalogExtra.shoulderFeatGroup.options).map { it.promptTag.lowercase() }.toSet()

        for (tok in tokens) {
            val low = tok.lowercase()
            when {
                low in bustTagSet -> {
                    flushSimple(eyeMods, "eyes", Regex("\\beyes\\b", RegexOption.IGNORE_CASE))
                    flushSimple(noseMods, "nose", Regex("\\bnose\\b", RegexOption.IGNORE_CASE))
                    flushSimple(tongueMods, "tongue", Regex("\\btongue\\b", RegexOption.IGNORE_CASE))
                    flushSimple(shoulderMods, "shoulders", Regex("\\bshoulders\\b", RegexOption.IGNORE_CASE))
                    bustMods.add(tok)
                }
                low in nipSizeSet -> nippleSizePhrase = tok
                low in areolaSizeSet -> areolaSizePhrase = tok
                low in areolaColorSet -> nippleColorPhrase = tok
                low in eyeSet -> {
                    flushBust()
                    flushSimple(noseMods, "nose", Regex("\\bnose\\b", RegexOption.IGNORE_CASE))
                    flushSimple(tongueMods, "tongue", Regex("\\btongue\\b", RegexOption.IGNORE_CASE))
                    flushSimple(shoulderMods, "shoulders", Regex("\\bshoulders\\b", RegexOption.IGNORE_CASE))
                    eyeMods.add(tok)
                }
                low in noseSet -> {
                    flushBust()
                    flushSimple(eyeMods, "eyes", Regex("\\beyes\\b", RegexOption.IGNORE_CASE))
                    flushSimple(tongueMods, "tongue", Regex("\\btongue\\b", RegexOption.IGNORE_CASE))
                    flushSimple(shoulderMods, "shoulders", Regex("\\bshoulders\\b", RegexOption.IGNORE_CASE))
                    noseMods.add(tok)
                }
                low in tongueSet -> {
                    flushBust()
                    flushSimple(eyeMods, "eyes", Regex("\\beyes\\b", RegexOption.IGNORE_CASE))
                    flushSimple(noseMods, "nose", Regex("\\bnose\\b", RegexOption.IGNORE_CASE))
                    flushSimple(shoulderMods, "shoulders", Regex("\\bshoulders\\b", RegexOption.IGNORE_CASE))
                    tongueMods.add(tok)
                }
                low in shoulderSet -> {
                    flushBust()
                    flushSimple(eyeMods, "eyes", Regex("\\beyes\\b", RegexOption.IGNORE_CASE))
                    flushSimple(noseMods, "nose", Regex("\\bnose\\b", RegexOption.IGNORE_CASE))
                    flushSimple(tongueMods, "tongue", Regex("\\btongue\\b", RegexOption.IGNORE_CASE))
                    shoulderMods.add(tok)
                }
                else -> {
                    flushBust()
                    flushSimple(eyeMods, "eyes", Regex("\\beyes\\b", RegexOption.IGNORE_CASE))
                    flushSimple(noseMods, "nose", Regex("\\bnose\\b", RegexOption.IGNORE_CASE))
                    flushSimple(tongueMods, "tongue", Regex("\\btongue\\b", RegexOption.IGNORE_CASE))
                    flushSimple(shoulderMods, "shoulders", Regex("\\bshoulders\\b", RegexOption.IGNORE_CASE))
                    out.add(tok)
                }
            }
        }
        flushBust()
        flushSimple(eyeMods, "eyes", Regex("\\beyes\\b", RegexOption.IGNORE_CASE))
        flushSimple(noseMods, "nose", Regex("\\bnose\\b", RegexOption.IGNORE_CASE))
        flushSimple(tongueMods, "tongue", Regex("\\btongue\\b", RegexOption.IGNORE_CASE))
        flushSimple(shoulderMods, "shoulders", Regex("\\bshoulders\\b", RegexOption.IGNORE_CASE))

        return out.distinctBy { it.lowercase() }.joinToString(", ")
    }
}
