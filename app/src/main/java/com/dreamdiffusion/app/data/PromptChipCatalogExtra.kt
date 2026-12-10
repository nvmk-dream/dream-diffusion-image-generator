package com.dreamdiffusion.app.data

import com.dreamdiffusion.app.R

/**
 * Extended visual prompt chip groups (Region, Hips & Glutes, Lower Grooming, Limbs Size,
 * Face & Cheeks, Eyes Size/Shape, Nose Size/Shape, Lips, Mouth, Tongue, Shoulders, Bust).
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
            PromptChipOption("reg_russia", "Russia", "Russian Slavic woman", drawableRes = R.drawable.reg_russia)
        )
    )

    val hipsGlutesGroup = PromptChipGroup(
        id = "hips_glutes_size",
        title = "Hips & Glutes",
        subtitle = "இடுப்பு & பின்புற அளவு (Athletic Size · Single Select)",
        thumbnailAspectRatio = 0.72f,
        options = listOf(
            PromptChipOption("hips_slim", "Slim / Narrow", "slim narrow hips athletic straight silhouette", drawableRes = R.drawable.hips_slim),
            PromptChipOption("hips_average", "Average", "average balanced rounded hips", drawableRes = R.drawable.hips_average),
            PromptChipOption("hips_medium_toned", "Medium Waist", "shapely medium hourglass waist and hips", drawableRes = R.drawable.limbs_medium_balanced),
            PromptChipOption("hips_curvy", "Curvy Wide", "wide curvy hourglass hips with full round glutes", drawableRes = R.drawable.hips_curvy),
            PromptChipOption("hips_heavy", "Thick / Plush", "very wide plush curvy hips, full heavy thighs and glutes", drawableRes = R.drawable.hips_heavy)
        )
    )

    val glutesShapeGroup = PromptChipGroup(
        id = "glutes_shape",
        title = "Glutes Shape",
        subtitle = "உண்மையான வடிவம் (H · Pear · Heart · Bubble · V · Teardrop)",
        isPillMode = true,
        options = listOf(
            PromptChipOption("gshp_square", "Square (H-Shape)", "square athletic H-shape glutes and straight hip line", info = "மேலும் கீழும் சம அகலம் கொண்ட சதுர வடிவம் (H-Shape)"),
            PromptChipOption("gshp_pear", "Pear (Wide Low)", "pear shaped bottom-heavy wide low hips and fuller lower glutes", info = "இடுப்பை விட கீழ் பகுதி அகலமாக இருக்கும் பேரிக்காய் வடிவம்"),
            PromptChipOption("gshp_heart", "Heart (A-Curve)", "heart shaped A-curve glutes, narrow upper waist with full lower curves", info = "மேலே குறுகி கீழே நிறைவாக வளைந்த இதய வடிவம் (A-Shape)"),
            PromptChipOption("gshp_bubble", "Round / Bubble", "full high lifted round bubble butt silhouette, firm projecting curve", info = "முழுமையாக உருண்டு உயர்ந்த Bubble வடிவம்"),
            PromptChipOption("gshp_v", "V-Shape Narrow", "V-shaped narrow lower glutes with slim athletic taper", info = "கீழே குறுகி வரும் V-வடிவ அமைப்பு"),
            PromptChipOption("gshp_teardrop", "Teardrop Soft", "soft natural teardrop glute contour, gentle downward fullness", info = "இயல்பான மென்மையான Teardrop வடிவம்")
        )
    )

    val lowerContourGroup = PromptChipGroup(
        id = "lower_contour",
        title = "Contour / Build",
        subtitle = "கீழ் உடல் அமைப்பு (5 photo cards · Single Select)",
        thumbnailAspectRatio = 0.88f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("lcon_petite", "Petite Slim", "petite slim lower torso proportion", info = "Slender narrow lower body silhouette", drawableRes = R.drawable.lcon_petite),
            PromptChipOption("lcon_toned", "Toned Athletic", "toned athletic narrow lower silhouette", info = "Fit sculpted lower torso line", drawableRes = R.drawable.lcon_toned),
            PromptChipOption("lcon_natural", "Natural Balanced", "natural balanced lower body silhouette", info = "Proportionate everyday natural build", drawableRes = R.drawable.lcon_natural),
            PromptChipOption("lcon_soft_curvy", "Soft Curvy", "soft curvy lower pelvic proportion", info = "Soft feminine curved silhouette", drawableRes = R.drawable.lcon_soft_curvy),
            PromptChipOption("lcon_full_plump", "Full Plump", "full plump curvy lower body contour", info = "Fuller voluptuous lower figure", drawableRes = R.drawable.lcon_full_plump)
        )
    )

    val lowerGroomingGroup = PromptChipGroup(
        id = "lower_grooming",
        title = "Grooming / Trim",
        subtitle = "Trim & Neatness Style (6 photo cards · Single Select)",
        thumbnailAspectRatio = 0.90f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("lgrm_smooth", "Smooth Bare", "completely smooth clean-shaven bikini line", info = "No hair / smooth clean finish", drawableRes = R.drawable.lgrm_smooth),
            PromptChipOption("lgrm_light_trim", "Lightly Trimmed", "neatly short-trimmed minimal bikini grooming", info = "Very short neat trim", drawableRes = R.drawable.lgrm_light_trim),
            PromptChipOption("lgrm_strip", "Narrow Strip", "neat narrow landing-strip bikini grooming", info = "Clean thin vertical trim", drawableRes = R.drawable.lgrm_strip),
            PromptChipOption("lgrm_triangle", "Small Triangle", "small tidy natural triangle grooming", info = "Compact natural shape", drawableRes = R.drawable.lgrm_triangle),
            PromptChipOption("lgrm_moderate", "Moderate Natural", "moderate natural untrimmed body hair", info = "Natural everyday medium volume", drawableRes = R.drawable.lgrm_moderate),
            PromptChipOption("lgrm_full", "Full Natural", "full natural unshaven body hair", info = "Untrimmed natural look", drawableRes = R.drawable.lgrm_full)
        )
    )

    val pussyGroup = PromptChipGroup(
        id = "pussy_style",
        title = "pussy",
        subtitle = "உண்மையான வடிவம் & அளவு (12 tags · Multi Select · Long-press = photo)",
        isPillMode = true,
        multiSelect = true,
        options = listOf(
            PromptChipOption("psy_size_petite", "Size: Petite & Tight", "petite narrow tight vulva, compact delicate anatomy", info = "மிகச் சிறிய / இறுக்கமான அளவு"),
            PromptChipOption("psy_size_slim", "Size: Slim & Neat", "slim neat compact vulva, minimal soft outer contour", info = "மெல்லிய / நேர்த்தியான சிறிய அளவு"),
            PromptChipOption("psy_size_avg", "Size: Average Natural", "average medium proportional vulva, balanced natural anatomy", info = "சாதாரண நடுத்தர அளவு"),
            PromptChipOption("psy_size_full", "Size: Full & Plump", "full plump soft vulva, rounded prominent mons pubis", info = "நிறைவான / சதைப்பற்றுள்ள அமைப்பு"),
            PromptChipOption("psy_size_thick", "Size: Thick & Prominent", "thick plush protruding vulva, puffy rounded outer labia", info = "தடித்த / எடுப்பான வடிவம்"),
            PromptChipOption("psy_size_wide", "Size: Extra Full", "very full wide fleshy vulva, pronounced thick soft contours", info = "மிக நிறைவான / அகன்ற அமைப்பு"),
            PromptChipOption("psy_shp_innie", "Shape: Closed / Innie", "neat tucked innie vulva, smooth closed slit, outer labia enclosing inner", info = "உள்ளடங்கிய நேர்த்தியான Innie வடிவம்"),
            PromptChipOption("psy_shp_outie", "Shape: Delicate Fold", "natural soft outie contour with delicate visible inner folds, realistic", info = "இயல்பான வெளிப்புற மடிப்பு வடிவம்"),
            PromptChipOption("psy_trm_bare", "Trim: Smooth Bare", "completely smooth hairless clean-shaven lower skin", info = "முடி இல்லாத சுத்தமான Smooth"),
            PromptChipOption("psy_trm_strip", "Trim: Light / Strip", "neat light trim or thin vertical landing strip pubic hair", info = "மெல்லிய Trim / நேர்கோடு வடிவம்"),
            PromptChipOption("psy_trm_triangle", "Trim: Natural Triangle", "neat medium natural triangle pubic hair", info = "இயல்பான முக்கோண வடிவம்"),
            PromptChipOption("psy_trm_full", "Trim: Full Natural", "full untouched natural dense pubic hair", info = "முழு இயல்பான அடர்த்தியான முடி")
        )
    )

    val armsSizeGroup = PromptChipGroup(
        id = "arms_size",
        title = "Arms Size",
        subtitle = "கை பருமன் (Slim · Medium · Full)",
        thumbnailAspectRatio = 0.78f,
        options = listOf(
            PromptChipOption("arm_sz_slim", "Slim Arms", "slim slender toned arms", drawableRes = R.drawable.arm_size_slim),
            PromptChipOption("arm_sz_medium", "Medium Arms", "average medium balanced arms", drawableRes = R.drawable.limbs_medium_balanced),
            PromptChipOption("arm_sz_full", "Thick / Full Arms", "thick soft fuller chubby upper arms", drawableRes = R.drawable.arm_size_full)
        )
    )

    val thighsSizeGroup = PromptChipGroup(
        id = "thighs_size",
        title = "Thighs & Legs",
        subtitle = "தொடை & கால் பருமன் (Slim · Medium · Thick)",
        thumbnailAspectRatio = 0.72f,
        options = listOf(
            PromptChipOption("thigh_sz_slim", "Slim Thighs", "slim slender long legs and thighs", drawableRes = R.drawable.thigh_size_slim),
            PromptChipOption("thigh_sz_medium", "Average Legs", "average shapely toned thighs and legs", drawableRes = R.drawable.limbs_medium_balanced),
            PromptChipOption("thigh_sz_thick", "Thick Curvy Thighs", "thick curvy full shapely thighs and legs", drawableRes = R.drawable.thigh_size_thick)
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

    val eyeSizeGroup = PromptChipGroup(
        id = "eye_size",
        title = "Eye Size",
        subtitle = "கண் அளவு (Small · Medium · Large)",
        thumbnailAspectRatio = 1.65f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("eye_sz_small", "Small Eyes", "small delicate narrow eyes", drawableRes = R.drawable.eye_size_small),
            PromptChipOption("eye_sz_medium", "Average Eyes", "medium proportional balanced eyes", drawableRes = R.drawable.eye_size_medium),
            PromptChipOption("eye_sz_large", "Large Big Eyes", "large wide expressive big eyes", drawableRes = R.drawable.eye_size_large)
        )
    )

    val noseGroup = PromptChipGroup(
        id = "nose_shape",
        title = "Nose Shape",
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

    val noseSizeGroup = PromptChipGroup(
        id = "nose_size",
        title = "Nose Size",
        subtitle = "மூக்கு அளவு / பருமன்",
        thumbnailAspectRatio = 1.15f,
        options = listOf(
            PromptChipOption("nose_sz_small", "Petite / Thin", "small petite delicate thin nose", drawableRes = R.drawable.nose_size_small),
            PromptChipOption("nose_sz_medium", "Average Nose", "average proportional balanced nose", drawableRes = R.drawable.nose_size_medium),
            PromptChipOption("nose_sz_wide", "Broad / Thick", "broad wider fuller nose", drawableRes = R.drawable.nose_size_wide)
        )
    )

    val lipsGroup = PromptChipGroup(
        id = "lip_shape",
        title = "Lips",
        subtitle = "உதடு வடிவம் & பருமன் (14 lip styles)",
        thumbnailAspectRatio = 1.25f,
        fitFullImage = false,
        options = listOf(
            PromptChipOption("lip_natural", "Natural Lips", "natural balanced lips", drawableRes = R.drawable.lip_natural),
            PromptChipOption("lip_full", "Full Plump Lips", "full plump thick lips", drawableRes = R.drawable.lip_full),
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

    val faceCheekFullnessGroup = PromptChipGroup(
        id = "face_cheek_fullness",
        title = "Cheek Fullness",
        subtitle = "கன்னத்தின் நிறைவு (Hollow → Full)",
        thumbnailAspectRatio = 0.86f,
        options = listOf(
            PromptChipOption("chk_f_hollow", "Hollow / Thin", "hollow lean cheeks", drawableRes = R.drawable.cheek_full_hollow),
            PromptChipOption("chk_f_moderate", "Moderate", "moderate softly filled cheeks", drawableRes = R.drawable.cheek_full_moderate),
            PromptChipOption("chk_f_chubby", "Chubby Cheeks", "cute full chubby cheeks", drawableRes = R.drawable.cheek_full_chubby),
            PromptChipOption("chk_f_plump", "Very Full", "very full plump soft rounded cheeks", drawableRes = R.drawable.cheek_full_plump)
        )
    )

    val faceCheekSideGroup = PromptChipGroup(
        id = "face_cheek_side",
        title = "Cheek Profile",
        subtitle = "பக்கவாட்டு கன்ன அமைப்பு",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("chk_s_hollow", "Hollow Profile", "hollow side cheek contour", drawableRes = R.drawable.cheek_side_hollow),
            PromptChipOption("chk_s_mild", "Mild Fullness", "mild side cheek fullness", drawableRes = R.drawable.cheek_side_mild),
            PromptChipOption("chk_s_balanced", "Well Balanced", "well balanced side cheek and jaw", drawableRes = R.drawable.cheek_side_balanced),
            PromptChipOption("chk_s_chubby", "Chubby Profile", "full soft rounded side cheek profile", drawableRes = R.drawable.cheek_side_chubby)
        )
    )

    val faceCheekGroup = PromptChipGroup(
        id = "face_cheeks",
        title = "Cheek Style",
        subtitle = "கன்னத்தின் அமைப்பு",
        thumbnailAspectRatio = 0.92f,
        options = listOf(
            PromptChipOption("face_cheek_hollow", "Hollow Cheeks", "hollow sculpted cheeks", drawableRes = R.drawable.face_cheek_hollow),
            PromptChipOption("face_cheek_normal", "Normal Cheeks", "balanced natural cheeks", drawableRes = R.drawable.face_cheek_normal),
            PromptChipOption("face_cheek_full", "Full Cheeks", "soft full cheeks", drawableRes = R.drawable.face_cheek_full),
            PromptChipOption("face_cheek_chubby", "Chubby Rosy", "cute chubby rosy cheeks", drawableRes = R.drawable.face_cheek_chubby)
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
            PromptChipOption("bust_size_xs", "Extra Small", "extra small petite flat chest", drawableRes = R.drawable.bust_size_xs),
            PromptChipOption("bust_size_s", "Small", "small modest bust size", drawableRes = R.drawable.bust_size_s),
            PromptChipOption("bust_size_avg", "Average", "average medium proportionate bust", drawableRes = R.drawable.bust_size_avg),
            PromptChipOption("bust_size_l", "Large", "large full voluptuous bust", drawableRes = R.drawable.bust_size_l),
            PromptChipOption("bust_size_xl", "Extra Large", "extra large heavy full bust", drawableRes = R.drawable.bust_size_xl),
            PromptChipOption("bust_size_xxl", "Very Large", "very large heavy voluptuous bust", drawableRes = R.drawable.bust_size_xxl)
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
}
