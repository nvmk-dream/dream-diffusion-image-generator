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
        setOf("bust_size_xs") to setOf("bust_full_full", "bust_var_wide_base"),
        setOf("bust_shape_upward") to setOf("bust_var_low_set"),
        setOf("bust_shape_ptosis") to setOf("bust_struct_firm", "bust_var_high_set"),
        setOf("nip_flat") to setOf("nip_large", "nip_puffy"),
        // Waist Size vs Waist Folds
        setOf("waist_size_xs", "waist_size_s") to setOf("waist_fold_visible", "waist_fold_deep"),
        setOf("waist_size_xl") to setOf("waist_fold_none"),
        // Body Type vs Waist / Butt / Thighs / Face
        setOf("body_slim", "body_lean") to setOf("waist_size_xl", "waist_fold_deep", "glute_size_xl", "thighs_thick", "face_ov_full"),
        setOf("body_plus_size", "body_heavyset", "body_very_plus_size", "body_bbw") to setOf("waist_size_xs", "waist_fold_none", "glute_size_xs", "thighs_slim", "face_ov_slim"),
        // Hair Length vs Pixie/Braid
        setOf("len_very_short") to setOf("braid_single", "braid_side", "braid_twin", "cut_u_cut", "cut_v_cut", "cut_butterfly", "cut_hime"),
        setOf("len_waist", "len_hip") to setOf("cut_pixie", "cut_short_bob"),
        // Face Cheek Fullness vs Cheek Structure
        setOf("fc_full_hollow") to setOf("fc_chubby", "fc_plump"),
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
                if (grp.id != targetGroup.id) {
                    selList.forEach { oldOpt ->
                        if (oldOpt.id in opposingIds) {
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
        val removeTagsLower = conflictsToRemove.map { it.promptTag.lowercase() }.toSet()
        val stripped = splitTokens(currentPrompt)
            .filterNot { it.lowercase() in removeTagsLower }
            .joinToString(", ")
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
        val tokens = splitTokens(prompt)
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
