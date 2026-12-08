package com.dreamdiffusion.app.data

import com.dreamdiffusion.app.R

/**
 * Extended visual prompt chip sections (F through N).
 * Options with drawableRes = null show a clean placeholder; users can long-press ANY card
 * to assign or replace its thumbnail using the Android Photo Picker.
 */
object PromptChipCatalogExtra {

    val regionGroup = PromptChipGroup(
        id = "region_origin",
        title = "Region",
        subtitle = "பிராந்தியம் / Country (Long-press any card to change photo)",
        thumbnailAspectRatio = 0.44f,
        fitFullImage = true,
        options = listOf(
            PromptChipOption("reg_south_asian", "South Asian", "South Asian Indian woman", drawableRes = R.drawable.reg_south_asian),
            PromptChipOption("reg_uae_arab", "UAE Arab", "UAE Arab Middle Eastern woman", drawableRes = R.drawable.reg_uae_arab),
            PromptChipOption("reg_east_asian", "East Asian", "East Asian woman", drawableRes = R.drawable.reg_east_asian),
            PromptChipOption("reg_british_euro", "British / Euro", "British Northern European woman", drawableRes = R.drawable.reg_british_euro),
            PromptChipOption("reg_colombian", "Colombian", "Colombian Latina woman", drawableRes = R.drawable.reg_colombian),
            PromptChipOption("reg_african_american", "African American", "African American woman", drawableRes = R.drawable.reg_african_american),
            PromptChipOption("reg_usa", "USA", "American woman", drawableRes = R.drawable.reg_usa),
            PromptChipOption("reg_russia", "Russia", "Russian Slavic woman", drawableRes = null)
        )
    )

    val eyesGroup = PromptChipGroup(
        id = "eye_shape",
        title = "Eye Shape",
        subtitle = "கண் வடிவம் (8 full-width eye shapes)",
        thumbnailAspectRatio = 2.85f,
        fitFullImage = true,
        centerImage = true,
        columns = 2,
        options = listOf(
            PromptChipOption("eye_almond", "Almond Eyes", "almond-shaped eyes", drawableRes = R.drawable.eye_almond),
            PromptChipOption("eye_siren", "Siren Eyes", "siren elongated lifted eyes", drawableRes = R.drawable.eye_siren),
            PromptChipOption("eye_hooded", "Hooded Eyes", "hooded eyes", drawableRes = R.drawable.eye_hooded),
            PromptChipOption("eye_round", "Round Eyes", "big open round eyes", drawableRes = R.drawable.eye_round),
            PromptChipOption("eye_downturned", "Downturned", "soft downturned eyes", drawableRes = R.drawable.eye_downturned),
            PromptChipOption("eye_upturned", "Upturned", "youthful upturned eyes", drawableRes = R.drawable.eye_upturned),
            PromptChipOption("eye_monolid", "Monolid Eyes", "monolid eyes", drawableRes = R.drawable.eye_monolid),
            PromptChipOption("eye_deep_set", "Deep Set", "deep-set expressive eyes", drawableRes = R.drawable.eye_deep_set)
        )
    )

    val noseGroup = PromptChipGroup(
        id = "nose_shape",
        title = "Nose",
        subtitle = "மூக்கு வடிவம் (10 nose shapes)",
        thumbnailAspectRatio = 0.78f,
        fitFullImage = false,
        options = listOf(
            PromptChipOption("nose_straight", "Straight", "straight nose", drawableRes = R.drawable.nose_straight),
            PromptChipOption("nose_roman", "Roman", "roman nose", drawableRes = R.drawable.nose_roman),
            PromptChipOption("nose_greek", "Greek", "greek straight bridge nose", drawableRes = R.drawable.nose_greek),
            PromptChipOption("nose_button", "Button", "small button nose", drawableRes = R.drawable.nose_button),
            PromptChipOption("nose_wide", "Wide", "wide nose", drawableRes = R.drawable.nose_wide),
            PromptChipOption("nose_narrow", "Narrow", "narrow slender nose", drawableRes = R.drawable.nose_narrow),
            PromptChipOption("nose_upturned", "Upturned", "upturned celestial nose", drawableRes = R.drawable.nose_upturned),
            PromptChipOption("nose_aquiline", "Aquiline", "aquiline curved nose", drawableRes = R.drawable.nose_aquiline),
            PromptChipOption("nose_bulbous", "Bulbous", "soft bulbous nose", drawableRes = R.drawable.nose_bulbous),
            PromptChipOption("nose_round", "Round", "rounded tip nose", drawableRes = R.drawable.nose_round)
        )
    )

    val lipsGroup = PromptChipGroup(
        id = "lip_shape",
        title = "Lips",
        subtitle = "உதடு வடிவம் (14 lip styles)",
        thumbnailAspectRatio = 1.25f,
        fitFullImage = false,
        options = listOf(
            PromptChipOption("lip_natural", "Natural Lips", "natural balanced lips", drawableRes = R.drawable.lip_natural),
            PromptChipOption("lip_full", "Full Lips", "full plump lips", drawableRes = R.drawable.lip_full),
            PromptChipOption("lip_thin", "Thin Lips", "thin delicate lips", drawableRes = R.drawable.lip_thin),
            PromptChipOption("lip_heart", "Heart Shape", "heart-shaped lips", drawableRes = R.drawable.lip_heart),
            PromptChipOption("lip_round", "Round Lips", "round soft lips", drawableRes = R.drawable.lip_round),
            PromptChipOption("lip_oval", "Oval Lips", "oval smooth lips", drawableRes = R.drawable.lip_oval),
            PromptChipOption("lip_bow", "Bow Lips", "defined cupid bow lips", drawableRes = R.drawable.lip_bow),
            PromptChipOption("lip_downturned", "Downturned", "slightly downturned lips", drawableRes = R.drawable.lip_downturned),
            PromptChipOption("lip_upturned", "Upturned", "upturned smiling lips", drawableRes = R.drawable.lip_upturned),
            PromptChipOption("lip_thin_upper", "Thin Upper", "thin upper lip with full lower lip", drawableRes = R.drawable.lip_thin_upper),
            PromptChipOption("lip_thick_upper", "Thick Upper", "thick upper lip with thin lower lip", drawableRes = R.drawable.lip_thick_upper),
            PromptChipOption("lip_both_thin", "Both Thin", "both lips thin", drawableRes = R.drawable.lip_both_thin),
            PromptChipOption("lip_asymmetrical", "Asymmetrical", "natural asymmetrical lips", drawableRes = R.drawable.lip_asymmetrical),
            PromptChipOption("lip_large_upper", "Large Upper", "full heavy upper lip and small lower lip", drawableRes = R.drawable.lip_large_upper)
        )
    )

    val mouthTeethGroup = PromptChipGroup(
        id = "mouth_teeth",
        title = "Teeth & Mouth",
        subtitle = "வாய் & பற்கள் அமைப்பு",
        thumbnailAspectRatio = 2.15f,
        fitFullImage = true,
        centerImage = true,
        columns = 2,
        options = listOf(
            PromptChipOption("mouth_normal_teeth", "Normal Teeth", "neat straight teeth natural smile", drawableRes = R.drawable.mouth_normal_teeth),
            PromptChipOption("mouth_protruding", "Protruding", "slightly protruding front teeth", drawableRes = R.drawable.mouth_protruding),
            PromptChipOption("mouth_crowded", "Crowded", "natural slightly crowded teeth", drawableRes = R.drawable.mouth_crowded),
            PromptChipOption("mouth_gapped", "Gapped Teeth", "cute front teeth gap diastema", drawableRes = R.drawable.mouth_gapped),
            PromptChipOption("mouth_overbite", "Overbite", "subtle overbite smile", drawableRes = R.drawable.mouth_overbite),
            PromptChipOption("mouth_underbite", "Underbite", "subtle underbite jaw", drawableRes = R.drawable.mouth_underbite),
            PromptChipOption("mouth_open_bite", "Open Bite", "slightly parted open mouth smile", drawableRes = R.drawable.mouth_open_bite),
            PromptChipOption("mouth_deep_bite", "Deep Bite", "closed deep bite smile", drawableRes = R.drawable.mouth_deep_bite),
            PromptChipOption("mouth_small", "Small Mouth", "small petite closed mouth", drawableRes = R.drawable.mouth_small),
            PromptChipOption("mouth_large", "Large Mouth", "wide broad radiant smile", drawableRes = R.drawable.mouth_large)
        )
    )

    val mouthPoseGroup = PromptChipGroup(
        id = "mouth_pose",
        title = "Mouth Pose",
        subtitle = "புன்னகை / வாய் பாவனை",
        thumbnailAspectRatio = 1.15f,
        fitFullImage = false,
        options = listOf(
            PromptChipOption("mouth_pose_playful", "Playful Tongue", "playful parted lips with tongue tip at corner", drawableRes = R.drawable.mouth_pose_playful_tongue),
            PromptChipOption("mouth_pose_bright", "Bright Smile", "bright red lipstick toothy smile", drawableRes = R.drawable.mouth_pose_bright_smile),
            PromptChipOption("mouth_pose_cheeky", "Cheeky Smile", "cheeky open smile touching tongue behind teeth", drawableRes = R.drawable.mouth_pose_cheeky_smile),
            PromptChipOption("mouth_pose_soft", "Soft Smile", "sweet natural toothy smile", drawableRes = R.drawable.mouth_pose_soft_smile)
        )
    )

    val tongueShapeGroup = PromptChipGroup(
        id = "tongue_shape",
        title = "Shape",
        subtitle = "நாக்கின் வடிவங்கள்",
        thumbnailAspectRatio = 0.92f,
        options = listOf(
            PromptChipOption("tongue_u", "U-Shaped", "U-shaped tongue out", drawableRes = R.drawable.tongue_u_shaped),
            PromptChipOption("tongue_v", "V-Shaped", "V-shaped pointed tongue out", drawableRes = R.drawable.tongue_v_shaped),
            PromptChipOption("tongue_flat", "Flat", "flat wide tongue out", drawableRes = R.drawable.tongue_flat),
            PromptChipOption("tongue_rounded", "Rounded", "rounded cylindrical tongue out", drawableRes = R.drawable.tongue_rounded),
            PromptChipOption("tongue_pointed", "Pointed", "sharply pointed tongue out", drawableRes = R.drawable.tongue_pointed),
            PromptChipOption("tongue_broad", "Broad", "broad full tongue out", drawableRes = R.drawable.tongue_broad)
        )
    )

    val tongueThicknessGroup = PromptChipGroup(
        id = "tongue_thickness",
        title = "Thickness",
        subtitle = "நாக்கின் தடிமன்",
        thumbnailAspectRatio = 1.25f,
        options = listOf(
            PromptChipOption("tongue_thin", "Thin", "thin delicate tongue", drawableRes = R.drawable.tongue_thin),
            PromptChipOption("tongue_normal", "Normal", "normal thickness tongue", drawableRes = R.drawable.tongue_normal),
            PromptChipOption("tongue_thick", "Thick", "thick fleshy tongue", drawableRes = R.drawable.tongue_thick),
            PromptChipOption("tongue_very_thick", "Very Thick", "very thick full tongue", drawableRes = R.drawable.tongue_very_thick)
        )
    )

    val tongueLengthGroup = PromptChipGroup(
        id = "tongue_length",
        title = "Length",
        subtitle = "நாக்கின் நீளம்",
        thumbnailAspectRatio = 1.0f,
        options = listOf(
            PromptChipOption("tongue_short", "Short", "short tongue sticking out", drawableRes = R.drawable.tongue_short),
            PromptChipOption("tongue_avg_len", "Average", "average length tongue sticking out", drawableRes = R.drawable.tongue_avg_len),
            PromptChipOption("tongue_long", "Long", "long tongue sticking out", drawableRes = R.drawable.tongue_long)
        )
    )

    val tongueTipGroup = PromptChipGroup(
        id = "tongue_tip",
        title = "Tip",
        subtitle = "நாக்கின் முனை வடிவம்",
        thumbnailAspectRatio = 0.85f,
        options = listOf(
            PromptChipOption("tongue_tip_rounded", "Rounded Tip", "rounded tongue tip", drawableRes = R.drawable.tongue_tip_rounded),
            PromptChipOption("tongue_tip_pointed", "Pointed Tip", "pointed tongue tip", drawableRes = R.drawable.tongue_tip_pointed),
            PromptChipOption("tongue_tip_square", "Square Tip", "square tongue tip", drawableRes = R.drawable.tongue_tip_square),
            PromptChipOption("tongue_tip_bifid", "Bifid Tip", "cleft bifid tongue tip", drawableRes = R.drawable.tongue_tip_bifid),
            PromptChipOption("tongue_tip_flat", "Flat Tip", "flat straight tongue tip", drawableRes = R.drawable.tongue_tip_flat)
        )
    )

    val tongueVarGroup = PromptChipGroup(
        id = "tongue_variations",
        title = "Variations",
        subtitle = "கூடுதல் வகைகள்",
        thumbnailAspectRatio = 1.05f,
        options = listOf(
            PromptChipOption("tongue_curled", "Curled", "rolled curled tongue", drawableRes = R.drawable.tongue_curled),
            PromptChipOption("tongue_heart", "Heart-Shaped", "heart-shaped tongue", drawableRes = R.drawable.tongue_heart),
            PromptChipOption("tongue_spoon", "Spoon-Shaped", "cupped spoon-shaped tongue", drawableRes = R.drawable.tongue_spoon),
            PromptChipOption("tongue_grooved", "Grooved", "center grooved tongue texture", drawableRes = R.drawable.tongue_grooved),
            PromptChipOption("tongue_fissured", "Fissured", "fissured textured tongue", drawableRes = R.drawable.tongue_fissured),
            PromptChipOption("tongue_undulating", "Undulating", "wavy undulating tongue", drawableRes = R.drawable.tongue_undulating)
        )
    )

    val faceShapeGroup = PromptChipGroup(
        id = "face_shape",
        title = "Face Shape",
        subtitle = "முகத்தின் வடிவங்கள்",
        thumbnailAspectRatio = 0.80f,
        options = listOf(
            PromptChipOption("face_oval", "Oval", "oval face shape", drawableRes = R.drawable.face_oval),
            PromptChipOption("face_round", "Round", "round soft face shape", drawableRes = R.drawable.face_round),
            PromptChipOption("face_square", "Square", "square sculpted face shape", drawableRes = R.drawable.face_square),
            PromptChipOption("face_heart", "Heart-Shaped", "heart-shaped face", drawableRes = R.drawable.face_heart),
            PromptChipOption("face_diamond", "Diamond", "diamond cheekbones face shape", drawableRes = R.drawable.face_diamond),
            PromptChipOption("face_long", "Long", "long slender face shape", drawableRes = R.drawable.face_long)
        )
    )

    val faceCheekGroup = PromptChipGroup(
        id = "face_cheeks",
        title = "Cheeks",
        subtitle = "கன்னத்தின் அமைப்பு",
        thumbnailAspectRatio = 0.92f,
        options = listOf(
            PromptChipOption("face_cheek_hollow", "Hollow Cheeks", "hollow sculpted cheeks", drawableRes = R.drawable.face_cheek_hollow),
            PromptChipOption("face_cheek_normal", "Normal Cheeks", "balanced natural cheeks", drawableRes = R.drawable.face_cheek_normal),
            PromptChipOption("face_cheek_full", "Full Cheeks", "soft full cheeks", drawableRes = R.drawable.face_cheek_full),
            PromptChipOption("face_cheek_chubby", "Chubby Cheeks", "cute chubby rosy cheeks", drawableRes = R.drawable.face_cheek_chubby)
        )
    )

    val faceJawGroup = PromptChipGroup(
        id = "face_jaw",
        title = "Jaw & Chin",
        subtitle = "தாடை அமைப்பு",
        thumbnailAspectRatio = 1.05f,
        options = listOf(
            PromptChipOption("face_jaw_narrow", "Narrow Jaw", "narrow slender jawline", drawableRes = R.drawable.face_jaw_narrow),
            PromptChipOption("face_jaw_average", "Average Jaw", "balanced jawline", drawableRes = R.drawable.face_jaw_average),
            PromptChipOption("face_jaw_wide", "Wide Jaw", "wide strong jawline", drawableRes = R.drawable.face_jaw_wide),
            PromptChipOption("face_small_jaw", "Small Chin", "soft small recessed chin", drawableRes = R.drawable.face_small_jaw),
            PromptChipOption("face_defined_jaw", "Defined Jaw", "sharp defined jawline and chin", drawableRes = R.drawable.face_defined_jaw)
        )
    )

    val faceOverallGroup = PromptChipGroup(
        id = "face_overall",
        title = "Overall Look",
        subtitle = "முகத்தின் மொத்த தோற்றம்",
        thumbnailAspectRatio = 1.25f,
        options = listOf(
            PromptChipOption("face_look_slim", "Slim Look", "slim lean face", drawableRes = R.drawable.face_look_slim),
            PromptChipOption("face_look_balanced", "Balanced Look", "balanced proportionate face", drawableRes = R.drawable.face_look_balanced),
            PromptChipOption("face_look_plump", "Plump Look", "soft plump youthful face", drawableRes = R.drawable.face_look_plump)
        )
    )

    val shoulderStructureGroup = PromptChipGroup(
        id = "sh_structure",
        title = "Structure",
        subtitle = "தோள்பட்டை அமைப்பு",
        thumbnailAspectRatio = 0.90f,
        options = listOf(
            PromptChipOption("sh_narrow", "Narrow", "narrow shoulders", drawableRes = R.drawable.sh_narrow),
            PromptChipOption("sh_average", "Average", "average balanced shoulders", drawableRes = R.drawable.sh_average),
            PromptChipOption("sh_broad", "Broad", "broad shoulders", drawableRes = R.drawable.sh_broad),
            PromptChipOption("sh_sloped", "Sloped", "sloped graceful shoulders", drawableRes = R.drawable.sh_sloped),
            PromptChipOption("sh_square", "Square", "square structured shoulders", drawableRes = R.drawable.sh_square)
        )
    )

    val shoulderSizeGroup = PromptChipGroup(
        id = "sh_size",
        title = "Size",
        subtitle = "தோள்களின் அளவு",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("sh_size_slim", "Slim", "slim delicate shoulders", drawableRes = R.drawable.sh_size_slim),
            PromptChipOption("sh_size_medium", "Medium", "medium shoulders", drawableRes = R.drawable.sh_size_medium),
            PromptChipOption("sh_size_heavy", "Heavy", "heavy fuller shoulders", drawableRes = R.drawable.sh_size_heavy)
        )
    )

    val shoulderShapeGroup = PromptChipGroup(
        id = "sh_shape",
        title = "Shape",
        subtitle = "தோள்களின் வடிவம்",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("sh_shape_round", "Round", "rounded smooth shoulders", drawableRes = R.drawable.sh_shape_round),
            PromptChipOption("sh_shape_angular", "Angular", "angular defined shoulders", drawableRes = R.drawable.sh_shape_angular),
            PromptChipOption("sh_shape_flat", "Flat", "flat straight shoulders", drawableRes = R.drawable.sh_shape_flat)
        )
    )

    val shoulderSideGroup = PromptChipGroup(
        id = "sh_side",
        title = "Side View",
        subtitle = "பக்கத் தோற்றம்",
        thumbnailAspectRatio = 1.0f,
        options = listOf(
            PromptChipOption("sh_side_sloped", "Sloped Side", "sloped posture shoulders", drawableRes = R.drawable.sh_side_sloped),
            PromptChipOption("sh_side_straight", "Straight Side", "straight upright shoulders", drawableRes = R.drawable.sh_side_straight),
            PromptChipOption("sh_side_high", "High Side", "high squared posture shoulders", drawableRes = R.drawable.sh_side_high)
        )
    )

    val shoulderWidthGroup = PromptChipGroup(
        id = "sh_width",
        title = "Width",
        subtitle = "தோள்களின் அகலம்",
        thumbnailAspectRatio = 1.0f,
        options = listOf(
            PromptChipOption("sh_width_narrow", "Narrow Width", "narrow upper back shoulders", drawableRes = R.drawable.sh_width_narrow),
            PromptChipOption("sh_width_average", "Average Width", "average upper back shoulders", drawableRes = R.drawable.sh_width_average),
            PromptChipOption("sh_width_wide", "Wide Width", "wide upper back shoulders", drawableRes = R.drawable.sh_width_wide)
        )
    )

    val shoulderFeatGroup = PromptChipGroup(
        id = "sh_features",
        title = "Features",
        subtitle = "தனித்துவ அம்சங்கள்",
        thumbnailAspectRatio = 1.25f,
        options = listOf(
            PromptChipOption("sh_feat_soft", "Soft", "soft smooth shoulders", drawableRes = R.drawable.sh_feat_soft),
            PromptChipOption("sh_feat_toned", "Toned", "toned athletic shoulders", drawableRes = R.drawable.sh_feat_toned),
            PromptChipOption("sh_feat_bony", "Bony", "visible collarbone slender shoulders", drawableRes = R.drawable.sh_feat_bony),
            PromptChipOption("sh_feat_full", "Full", "full plump shoulders", drawableRes = R.drawable.sh_feat_full)
        )
    )

    val bustSizeGroup = PromptChipGroup(
        id = "bust_size",
        title = "Size",
        subtitle = "மார்பக அளவுகள் (6 sizes)",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("bust_size_xs", "Extra Small", "extra small petite bust", drawableRes = R.drawable.bust_size_xs),
            PromptChipOption("bust_size_s", "Small", "small bust size", drawableRes = R.drawable.bust_size_s),
            PromptChipOption("bust_size_avg", "Average", "average medium bust size", drawableRes = R.drawable.bust_size_avg),
            PromptChipOption("bust_size_l", "Large", "large full bust size", drawableRes = R.drawable.bust_size_l),
            PromptChipOption("bust_size_xl", "Extra Large", "extra large heavy bust size", drawableRes = R.drawable.bust_size_xl),
            PromptChipOption("bust_size_xxl", "Very Large", "very large voluptuous bust size", drawableRes = R.drawable.bust_size_xxl)
        )
    )

    val bustShapeGroup = PromptChipGroup(
        id = "bust_shape",
        title = "Shapes",
        subtitle = "மார்பக அமைப்புகள் (6 shapes)",
        thumbnailAspectRatio = 1.02f,
        options = listOf(
            PromptChipOption("bust_shape_round", "Round", "round full bust shape", drawableRes = R.drawable.bust_shape_round),
            PromptChipOption("bust_shape_teardrop", "Teardrop", "natural teardrop bust shape", drawableRes = R.drawable.bust_shape_teardrop),
            PromptChipOption("bust_shape_symmetric", "Symmetric", "symmetric balanced bust shape", drawableRes = R.drawable.bust_shape_symmetric),
            PromptChipOption("bust_shape_side_set", "Side Set", "wide side-set bust shape", drawableRes = R.drawable.bust_shape_side_set),
            PromptChipOption("bust_shape_upward", "Upward", "lifted upward perky bust shape", drawableRes = R.drawable.bust_shape_upward),
            PromptChipOption("bust_shape_ptosis", "Ptosis", "natural relaxed downward-sloping bust shape", drawableRes = R.drawable.bust_shape_ptosis)
        )
    )

    val bustStructureGroup = PromptChipGroup(
        id = "bust_structure",
        title = "Structure",
        subtitle = "மார்பக கட்டமைப்பு (4 types)",
        thumbnailAspectRatio = 1.02f,
        options = listOf(
            PromptChipOption("bust_struct_firm", "Firm", "firm lifted bust silhouette", drawableRes = R.drawable.bust_struct_firm),
            PromptChipOption("bust_struct_soft", "Soft", "soft natural bust silhouette", drawableRes = R.drawable.bust_struct_soft),
            PromptChipOption("bust_struct_dense", "Dense", "dense shapely bust silhouette", drawableRes = R.drawable.bust_struct_dense),
            PromptChipOption("bust_struct_fatty", "Fatty / Plush", "plush fuller soft bust silhouette", drawableRes = R.drawable.bust_struct_fatty)
        )
    )

    val bustFullnessGroup = PromptChipGroup(
        id = "bust_fullness",
        title = "Fullness",
        subtitle = "மார்பக பூர்த்தி நிலை (3 levels)",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("bust_full_less", "Less Full", "subtle less-full upper bust", drawableRes = R.drawable.bust_full_less),
            PromptChipOption("bust_full_moderate", "Moderate", "moderate balanced bust fullness", drawableRes = R.drawable.bust_full_moderate),
            PromptChipOption("bust_full_full", "Full", "rich full bust contour", drawableRes = R.drawable.bust_full_full)
        )
    )

    val bustVarGroup = PromptChipGroup(
        id = "bust_variations",
        title = "Variations",
        subtitle = "மார்பக வடிவ மாற்றங்கள் (3 variations)",
        thumbnailAspectRatio = 0.98f,
        options = listOf(
            PromptChipOption("bust_var_high_set", "High Set", "high-set bust placement", drawableRes = R.drawable.bust_var_high_set),
            PromptChipOption("bust_var_low_set", "Low Set", "low-set natural bust placement", drawableRes = R.drawable.bust_var_low_set),
            PromptChipOption("bust_var_wide_base", "Wide Base", "wide-base full bust contour", drawableRes = R.drawable.bust_var_wide_base)
        )
    )

    val extraSections: List<PromptChipSection> = listOf(
        PromptChipSection("sec_region", "F", "Region", listOf(regionGroup)),
        PromptChipSection("sec_eyes", "G", "Eyes", listOf(eyesGroup, PromptChipCatalogStudio.eyeColourGroup)),
        PromptChipSection("sec_nose", "H", "Nose", listOf(noseGroup)),
        PromptChipSection("sec_lips", "I", "Lips", listOf(lipsGroup)),
        PromptChipSection("sec_mouth", "J", "Mouth", listOf(mouthTeethGroup, mouthPoseGroup)),
        PromptChipSection(
            "sec_tongue", "K", "Tongue",
            listOf(tongueShapeGroup, tongueThicknessGroup, tongueLengthGroup, tongueTipGroup, tongueVarGroup)
        ),
        PromptChipSection(
            "sec_face", "L", "Face",
            listOf(faceShapeGroup, faceCheekGroup, faceJawGroup, faceOverallGroup)
        ),
        PromptChipSection(
            "sec_shoulders", "M", "Shoulders",
            listOf(
                shoulderStructureGroup, shoulderSizeGroup, shoulderShapeGroup,
                shoulderSideGroup, shoulderWidthGroup, shoulderFeatGroup
            )
        ),
        PromptChipSection(
            "sec_bust", "N", "Bust",
            listOf(bustSizeGroup, bustShapeGroup, bustStructureGroup, bustFullnessGroup, bustVarGroup)
        )
    )
}
