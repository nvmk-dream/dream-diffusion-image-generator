package com.dreamdiffusion.app.data

import com.dreamdiffusion.app.R

/**
 * Sections O through Z:
 * - Age, Arm Pose, Body Pose, Dress/Cloth, Background Location, Viewing Distance, Camera Angle (pill chips with info tips)
 * - Expression, Lighting, Makeup, Accessories, Camera Look (38 bundled photorealistic WebP photo cards)
 */
object PromptChipCatalogStudio {

    val eyeColourGroup = PromptChipGroup(
        id = "eye_colour",
        title = "கண் நிறம்",
        subtitle = "கண் நிறம் (12 வண்ணங்கள்)",
        options = listOf(
            PromptChipOption("ecol_dark_brown", "அடர் பழுப்பு", "dark brown eyes", swatchColors = listOf(0xFF2B180E, 0xFF4A2B1A)),
            PromptChipOption("ecol_black", "கருங்கருப்பு", "deep black expressive eyes", swatchColors = listOf(0xFF0E0E12, 0xFF24242C)),
            PromptChipOption("ecol_hazel", "ஹேசல் பழுப்பு", "warm hazel eyes", swatchColors = listOf(0xFF6B532B, 0xFF997A3E)),
            PromptChipOption("ecol_amber", "தேன் நிறம்", "golden honey amber eyes", swatchColors = listOf(0xFF9E661F, 0xFFD49235)),
            PromptChipOption("ecol_light_brown", "வெளிர் பழுப்பு", "light brown eyes", swatchColors = listOf(0xFF6E4326, 0xFF9E653D)),
            PromptChipOption("ecol_emerald", "மரகதப் பச்சை", "emerald green eyes", swatchColors = listOf(0xFF1F6341, 0xFF399464)),
            PromptChipOption("ecol_olive", "ஆலிவ் பச்சை", "olive green eyes", swatchColors = listOf(0xFF4E5E2D, 0xFF7B8F4A)),
            PromptChipOption("ecol_ocean_blue", "கடல் நீலம்", "deep ocean blue eyes", swatchColors = listOf(0xFF1A4B7A, 0xFF3479B8)),
            PromptChipOption("ecol_ice_blue", "பனி நீலம்", "light ice blue eyes", swatchColors = listOf(0xFF6BA3C7, 0xFFA3CFE8)),
            PromptChipOption("ecol_grey", "சாம்பல் நிறம்", "cool grey eyes", swatchColors = listOf(0xFF5D6670, 0xFF8C97A3)),
            PromptChipOption("ecol_violet", "மென் ஊதா", "subtle violet eyes", swatchColors = listOf(0xFF553B7A, 0xFF8262B0)),
            PromptChipOption("ecol_hetero", "இரு நிறக் கண்", "heterochromia one brown one green eye", swatchColors = listOf(0xFF4A2B1A, 0xFF2E7D52))
        )
    )

    val ageGroup = PromptChipGroup(
        id = "age_selection",
        title = "வயது",
        subtitle = "வயது (முதிர்ந்த வயது · Single Select)",
        isPillMode = true,
        options = listOf(
            PromptChipOption("age_18_21", "18–21 (இளமை)", "20-year-old young adult woman", info = "Fresh youthful adult appearance (18–21)"),
            PromptChipOption("age_22_25", "22–25 (இளம்பருவம்)", "24-year-old woman", info = "Balanced early twenties adult look"),
            PromptChipOption("age_26_29", "26–29 (நடுத்தர இளமை)", "28-year-old woman", info = "Poised late twenties look"),
            PromptChipOption("age_30_35", "30–35 (முப்பது தொடக்கம்)", "32-year-old woman", info = "Mature natural early thirties look"),
            PromptChipOption("age_36_40", "36–40 (நடுத்தர வயது)", "38-year-old woman", info = "Refined late thirties look"),
            PromptChipOption("age_41_50", "41–50 (நாற்பதுகள்)", "45-year-old graceful woman", info = "Confident forties mature features"),
            PromptChipOption("age_50_plus", "50+ (முதிர்ச்சி)", "55-year-old elegant mature woman", info = "Natural graceful fifties+ appearance")
        )
    )

    val expressionGroup = PromptChipGroup(
        id = "facial_expression",
        title = "முகபாவனை",
        subtitle = "முகபாவனை (8 photo cards · Single Select)",
        thumbnailAspectRatio = 0.88f,
        options = listOf(
            PromptChipOption("expr_soft_smile", "மென் புன்னகை", "gentle soft closed-lip smile", drawableRes = R.drawable.expr_soft_smile),
            PromptChipOption("expr_natural_laugh", "இயல்பு சிரிப்பு", "joyful candid natural laugh", drawableRes = R.drawable.expr_natural_laugh),
            PromptChipOption("expr_neutral_serious", "சாதாரண / தீவிரம்", "calm neutral serious expression", drawableRes = R.drawable.expr_neutral_serious),
            PromptChipOption("expr_shy_gaze", "நாணப் பார்வை", "shy modest slight downward gaze", drawableRes = R.drawable.expr_shy_gaze),
            PromptChipOption("expr_looking_away", "பக்கப் பார்வை", "candid looking away to the side", drawableRes = R.drawable.expr_looking_away),
            PromptChipOption("expr_confident", "தன்னம்பிக்கை", "confident bold direct eye contact", drawableRes = R.drawable.expr_confident),
            PromptChipOption("expr_winking", "கண் சிமிட்டல்", "playful cute one-eye wink smile", drawableRes = R.drawable.expr_winking),
            PromptChipOption("expr_surprised", "வியப்பு", "softly surprised wide eyes expression", drawableRes = R.drawable.expr_surprised)
        )
    )

    val armPoseGroup = PromptChipGroup(
        id = "arm_pose",
        title = "கை Pose",
        subtitle = "கரங்களின் நிலை (14 photo cards · Single Select)",
        thumbnailAspectRatio = 0.78f,
        options = listOf(
            PromptChipOption("arm_relaxed", "பக்கத்தில் இயல்பு", "arms relaxed naturally at sides", info = "Natural resting arms down along body", drawableRes = R.drawable.arm_relaxed),
            PromptChipOption("arm_hips", "இடுப்பில் கை", "hands resting on hips", info = "Confident fashion pose with hands on waist/hips", drawableRes = R.drawable.arm_hips),
            PromptChipOption("arm_crossed", "கை கட்டிய நிலை", "arms folded across chest", info = "Poised crossed-arm stance", drawableRes = R.drawable.arm_crossed),
            PromptChipOption("arm_one_head", "ஒரு கை தலையில்", "one hand resting behind head", info = "Casual open shoulder gesture", drawableRes = R.drawable.arm_one_head),
            PromptChipOption("arm_both_head", "இரு கை தலையில்", "both hands behind head elbows out", info = "Relaxed stretching / portrait frame", drawableRes = R.drawable.arm_both_head),
            PromptChipOption("arm_chin", "தாடையில் கை", "hand gently resting on chin", info = "Thoughtful close-up portrait pose", drawableRes = R.drawable.arm_chin),
            PromptChipOption("arm_hair", "முடியைத் தொடுதல்", "fingers gently tucking hair behind ear", info = "Candid natural feminine gesture", drawableRes = R.drawable.arm_hair),
            PromptChipOption("arm_waving", "கையசைத்தல்", "one hand raised waving warmly", info = "Friendly greeting pose", drawableRes = R.drawable.arm_waving),
            PromptChipOption("arm_namaste", "வணக்கம் நிலை", "palms pressed together in namaste gesture", info = "Traditional warm Indian greeting", drawableRes = R.drawable.arm_namaste),
            PromptChipOption("arm_pocket", "பாக்கெட்டில் கை", "hands tucked casually in pockets", info = "Laid-back street style pose", drawableRes = R.drawable.arm_pocket),
            PromptChipOption("arm_behind_back", "முதுகின் பின் கை", "hands clasped gently behind back", info = "Polite upright posture", drawableRes = R.drawable.arm_behind_back),
            PromptChipOption("arm_elbow_lean", "முழங்கை சாய்வு", "leaning comfortably on one elbow", info = "Seated table or cafe candid pose", drawableRes = R.drawable.arm_elbow_lean),
            PromptChipOption("arm_reaching", "முன் நீட்டும் கை", "one arm reaching toward camera", info = "Dynamic depth perspective", drawableRes = R.drawable.arm_reaching),
            PromptChipOption("arm_holding_dup", "துப்பட்டா பிடித்தல்", "one hand gracefully holding saree pallu", info = "Classic traditional portrait hand pose", drawableRes = R.drawable.arm_holding_dup)
        )
    )

    val bodyPoseGroup = PromptChipGroup(
        id = "body_pose",
        title = "உடல் Pose",
        subtitle = "நிற்றல் & அசைவு நிலைகள் (12 photo cards · Single Select)",
        thumbnailAspectRatio = 0.78f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("pose_standing", "நேர் நிற்றல்", "standing naturally facing camera", info = "Balanced full or medium upright pose", drawableRes = R.drawable.pose_standing),
            PromptChipOption("pose_contrapposto", "இடுப்பு சாய்வு", "standing in relaxed contrapposto hip tilt pose", info = "Weight shifted on one leg for natural curve", drawableRes = R.drawable.pose_contrapposto),
            PromptChipOption("pose_walking", "நடை போஸ்", "walking forward mid-stride candid photo", info = "Natural street motion shot", drawableRes = R.drawable.pose_walking),
            PromptChipOption("pose_leaning_wall", "சுவரில் சாய்ந்து", "leaning casually against a wall", info = "Relaxed urban or indoor backdrop pose", drawableRes = R.drawable.pose_leaning_wall),
            PromptChipOption("pose_over_shoulder", "திரும்பிப் பார்த்தல்", "turned away looking back over shoulder", info = "Highlights hair, profile, and candid mood", drawableRes = R.drawable.pose_over_shoulder),
            PromptChipOption("pose_side_profile", "பக்கவாட்டு போஸ்", "standing in clean side profile pose", info = "Shows side silhouette and jawline", drawableRes = R.drawable.pose_side_profile),
            PromptChipOption("pose_turning", "திரும்பும் அசைவு", "gently turning around candid motion", info = "Great for flowing sarees, dresses & hair", drawableRes = R.drawable.pose_turning),
            PromptChipOption("pose_kneeling", "முழங்கால் நிலை", "kneeling gracefully upright", info = "Soft indoor or garden portrait", drawableRes = R.drawable.pose_kneeling),
            PromptChipOption("pose_stretching", "உடல் நீட்டல்", "gentle morning stretch posture", info = "Natural relaxed lifestyle shot", drawableRes = R.drawable.pose_stretching),
            PromptChipOption("pose_lounging", "சாய்ந்து ஓய்வு", "lounging relaxed on sofa leaning back", info = "Comfortable cozy indoor frame", drawableRes = R.drawable.pose_lounging),
            PromptChipOption("pose_dancing", "நடன போஸ்", "graceful expressive Indian dance pose", info = "Dynamic artistic movement", drawableRes = R.drawable.pose_dancing),
            PromptChipOption("pose_railing", "கைப்பிடியில் சாய்வு", "leaning forward gently on balcony railing", info = "Scenic outdoor / sunset portrait", drawableRes = R.drawable.pose_railing)
        )
    )

    val sittingPoseGroup = PromptChipGroup(
        id = "sitting_pose",
        title = "அமரும் Pose (Sitting)",
        subtitle = "அமர்வு & குந்து நிலைகள் (10 photo cards · Single Select)",
        thumbnailAspectRatio = 0.80f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("pose_sitting_casual", "சாதாரண அமர்வு", "sitting comfortably in a casual pose", info = "Relaxed chair, bench, or sofa pose", drawableRes = R.drawable.pose_sitting_casual),
            PromptChipOption("pose_sitting_cross", "சம்மணமிட்டு அமர்வு", "sitting cross-legged relaxed posture", info = "Cozy floor, bed, or terrace pose", drawableRes = R.drawable.pose_sitting_cross),
            PromptChipOption("pose_sitting_edge", "விளிம்பில் அமர்வு", "sitting gracefully on edge of seat", info = "Elongated posture portrait", drawableRes = R.drawable.pose_sitting_edge),
            PromptChipOption("pose_sit_wide_front", "தரையில் அகல அமர்வு", "sitting on floor facing front with knees wide apart and hands resting on lap", info = "Traditional open-knee floor portrait pose", drawableRes = R.drawable.pose_sit_wide_front),
            PromptChipOption("pose_sit_cross_side", "சம்மணம் பக்கப் பார்வை", "sitting cross-legged on floor looking calmly to the side with hands clasped", info = "Serene side-gaze seated floor pose", drawableRes = R.drawable.pose_sit_cross_side),
            PromptChipOption("pose_sit_hug_knees", "முழங்கால் கட்டி சாய்வு", "sitting curled up hugging knees with head resting down on crossed arms", info = "Intimate introspective huddled sitting pose", drawableRes = R.drawable.pose_sit_hug_knees),
            PromptChipOption("pose_sit_ankle_hold", "கணுக்கால் பிடித்த அமர்வு", "sitting in side profile with knees bent forward and both hands holding ankles", info = "Side-angle seated stretch posture", drawableRes = R.drawable.pose_sit_ankle_hold),
            PromptChipOption("pose_sit_one_knee_up", "ஒரு கால் உயர்த்தி அமர்வு", "sitting on floor with one knee raised upright and arm resting comfortably on knee", info = "Casual asymmetrical seated floor pose", drawableRes = R.drawable.pose_sit_one_knee_up),
            PromptChipOption("pose_sit_squat_low", "குந்து / மண்டியிட்ட அமர்வு", "squatting low close to the ground in saree with forearms resting on knees", info = "Traditional village courtyard low crouch pose", drawableRes = R.drawable.pose_sit_squat_low),
            PromptChipOption("pose_sit_wide_crouch", "அகல குந்து நிலை", "deep wide squat pose facing camera with one knee angled out and hands down", info = "Grounded low squat portrait stance", drawableRes = R.drawable.pose_sit_wide_crouch)
        )
    )

    val sleepingPoseGroup = PromptChipGroup(
        id = "sleeping_pose",
        title = "தூங்கும் Pose (Sleeping)",
        subtitle = "பாய் & படுக்கை தூக்க நிலைகள் (17 photo cards · Single Select)",
        thumbnailAspectRatio = 0.78f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("pose_sleep_mat_back", "பாயில் மல்லாந்து தூக்கம்", "sleeping peacefully flat on back on a woven straw mat with pillow, eyes closed, hands relaxed", info = "Traditional floor mat back-sleeping pose", drawableRes = R.drawable.pose_sleep_mat_back),
            PromptChipOption("pose_sleep_mat_side", "பாயில் பக்கவாட்டு தூக்கம்", "sleeping calmly on side on a woven straw mat with head on pillow, knees softly bent", info = "Natural side-lying mat sleeping pose", drawableRes = R.drawable.pose_sleep_mat_side),
            PromptChipOption("pose_sleep_01_half_bend", "ஒரு கால் மடக்கி தூக்கம்", "lying on back asleep on bed with one knee bent outward and relaxed arms", info = "Overhead relaxed half-bent sleeping pose", drawableRes = R.drawable.pose_sleep_01_half_bend),
            PromptChipOption("pose_sleep_02_fetal_left", "சுருண்டு பக்கவாட்டு (இடது)", "curled fetal side sleeping pose facing left on bed with knees tucked", info = "Cozy curled side-sleep posture", drawableRes = R.drawable.pose_sleep_02_fetal_left),
            PromptChipOption("pose_sleep_03_prone_turn", "குப்புற தலை திருப்பி தூக்கம்", "sleeping face down on stomach with head turned sideways and knees slightly angled", info = "Relaxed prone stomach sleeping pose", drawableRes = R.drawable.pose_sleep_03_prone_turn),
            PromptChipOption("pose_sleep_04_back_spread", "நேராக விரிந்த மல்லாந்து", "sleeping flat on back on bed with legs slightly spread and arms resting calmly", info = "Centered peaceful supine bed sleep", drawableRes = R.drawable.pose_sleep_04_back_spread),
            PromptChipOption("pose_sleep_05_side_hug_right", "பக்கவாட்டு போர்வை அணைப்பு", "side sleeping tucked closely into blanket facing right with eyes closed", info = "Warm tucked side-sleep pose", drawableRes = R.drawable.pose_sleep_05_side_hug_right),
            PromptChipOption("pose_sleep_06_pillow_cuddle", "தலையணை அணைத்து தூக்கம்", "sleeping on side cuddling a soft white pillow closely with bent legs", info = "Cozy pillow-hugging side pose", drawableRes = R.drawable.pose_sleep_06_pillow_cuddle),
            PromptChipOption("pose_sleep_07_prone_flat", "நேர் குப்புற தூக்கம்", "sleeping straight face down flat on stomach on bed with arms relaxed at sides", info = "Top-down straight prone sleeping pose", drawableRes = R.drawable.pose_sleep_07_prone_flat),
            PromptChipOption("pose_sleep_08_back_waist", "இடுப்பில் கை வைத்து தூக்கம்", "lying on back asleep with one knee bent sideways and one hand resting on waist", info = "Casual asymmetric supine rest", drawableRes = R.drawable.pose_sleep_08_back_waist),
            PromptChipOption("pose_sleep_09_hands_head", "தலைக்கு கீழ் கை தூக்கம்", "sleeping flat on back with both hands tucked behind head on pillow", info = "Relaxed arms-behind-head bed pose", drawableRes = R.drawable.pose_sleep_09_hands_head),
            PromptChipOption("pose_sleep_10_hands_cheek", "கன்னத்தில் கை வைத்து தூக்கம்", "sleeping curled gently on side with both hands tucked under cheek on pillow", info = "Sweet side-sleep hands-under-cheek pose", drawableRes = R.drawable.pose_sleep_10_hands_cheek),
            PromptChipOption("pose_sleep_11_arms_up_twist", "கைகள் உயர்த்தி சாய்ந்து", "sleeping twisted softly with knees to side and arms raised relaxed overhead", info = "Expressive stretched bed sleep", drawableRes = R.drawable.pose_sleep_11_arms_up_twist),
            PromptChipOption("pose_sleep_12_prone_knee_up", "ஒரு கால் மடக்கி குப்புற", "sleeping on stomach turned away with one knee bent up and arm under pillow", info = "Natural three-quarter prone sleep pose", drawableRes = R.drawable.pose_sleep_12_prone_knee_up),
            PromptChipOption("pose_sleep_13_starfish", "ஆழ்ந்த ஓய்வு மல்லாந்து", "sleeping deeply on back in relaxed open starfish posture with arms out", info = "Wide relaxed supine sleeping pose", drawableRes = R.drawable.pose_sleep_13_starfish),
            PromptChipOption("pose_sleep_14_curled_arms", "கைகள் மடக்கி சுருண்ட தூக்கம்", "sleeping curled gently on side with arms folded close to chest", info = "Soft side-lying calm sleep pose", drawableRes = R.drawable.pose_sleep_14_curled_arms),
            PromptChipOption("pose_sleep_15_one_arm_up", "ஒரு கை நீட்டி தூக்கம்", "sleeping stretched on bed with one arm extended above head and one knee bent", info = "Airy natural stretching sleep posture", drawableRes = R.drawable.pose_sleep_15_one_arm_up)
        )
    )

    val dressTraditionalGroup = PromptChipGroup(
        id = "dress_traditional",
        title = "பாரம்பரிய உடை",
        subtitle = "பாரம்பரிய உடைகள் (8 photo cards · Single Select)",
        thumbnailAspectRatio = 0.72f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("dr_silk_saree", "பட்டுப் புடவை", "wearing traditional Kanchipuram silk saree with matching blouse", info = "Rich festive woven silk saree", drawableRes = R.drawable.dr_silk_saree),
            PromptChipOption("dr_cotton_saree", "பருத்திப் புடவை", "wearing soft handloom cotton saree neatly draped", info = "Everyday authentic South Indian look", drawableRes = R.drawable.dr_cotton_saree),
            PromptChipOption("dr_designer_saree", "டிசைனர் புடவை", "wearing modern chiffon designer saree", info = "Light flowing party / event saree", drawableRes = R.drawable.dr_designer_saree),
            PromptChipOption("dr_half_saree", "பாவாடை தாவணி", "wearing traditional South Indian half saree langa voni", info = "Classic festive South Indian outfit", drawableRes = R.drawable.dr_half_saree),
            PromptChipOption("dr_lehenga", "லெஹங்கா சோளி", "wearing embroidered festive lehenga choli with dupatta", info = "Wedding / celebration outfit", drawableRes = R.drawable.dr_lehenga),
            PromptChipOption("dr_anarkali", "அனார்கலி உடை", "wearing flowing floor-length Anarkali kurta with dupatta", info = "Graceful flared ethnic dress", drawableRes = R.drawable.dr_anarkali),
            PromptChipOption("dr_salwar", "சல்வார் / சுடிதார்", "wearing colorful salwar kameez churidar with dupatta", info = "Classic comfortable Indian wear", drawableRes = R.drawable.dr_salwar),
            PromptChipOption("dr_kurti", "குர்த்தி & லெக்கின்ஸ்", "wearing casual printed cotton kurti with pants", info = "Simple everyday college/office wear", drawableRes = R.drawable.dr_kurti)
        )
    )

    val dressModernGroup = PromptChipGroup(
        id = "dress_modern",
        title = "நவீன உடை",
        subtitle = "நவீன உடைகள் (9 photo cards · Single Select)",
        thumbnailAspectRatio = 0.76f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("dr_tshirt_jeans", "டீ-சர்ட் & ஜீன்ஸ்", "wearing casual fitted cotton t-shirt and blue denim jeans", info = "Relaxed everyday western wear", drawableRes = R.drawable.dr_tshirt_jeans),
            PromptChipOption("dr_crop_skirt", "கிராப் டாப் & பாவாடை", "wearing stylish casual top and flowing midi skirt", info = "Trendy daytime outing look", drawableRes = R.drawable.dr_crop_skirt),
            PromptChipOption("dr_sundress", "சம்மர் சண்ட்ரெஸ்", "wearing light floral summer sundress", info = "Breezy beach, park or garden dress", drawableRes = R.drawable.dr_sundress),
            PromptChipOption("dr_maxi", "மேக்சி உடை", "wearing elegant full-length casual maxi dress", info = "Flowing comfortable resort look", drawableRes = R.drawable.dr_maxi),
            PromptChipOption("dr_gown", "ஈவினிங் கவுன்", "wearing elegant formal evening gown dress", info = "Glamorous night event / party look", drawableRes = R.drawable.dr_gown),
            PromptChipOption("dr_blazer", "ஃபார்மல் பிளேசர்", "wearing tailored modern office blazer and shirt", info = "Sharp professional corporate portrait", drawableRes = R.drawable.dr_blazer),
            PromptChipOption("dr_hoodie", "ஹூடி & ஜாகர்ஸ்", "wearing cozy oversized hoodie and joggers", info = "Streetwear / home relaxed vibe", drawableRes = R.drawable.dr_hoodie),
            PromptChipOption("dr_activewear", "ஜிம் / ஸ்போர்ட்ஸ் உடை", "wearing modern fitted athletic sports top and leggings", info = "Fitness / yoga lifestyle shot", drawableRes = R.drawable.dr_activewear),
            PromptChipOption("dr_resort", "பீச் / ரிசார்ட் உடை", "wearing breezy white linen beach cover-up dress", info = "Coastal holiday aesthetic", drawableRes = R.drawable.dr_resort)
        )
    )

    val locationOutdoorGroup = PromptChipGroup(
        id = "loc_outdoor",
        title = "வெளிப்புற இடம்",
        subtitle = "வெளிப்புற இடம் (Single Select)",
        isPillMode = true,
        options = listOf(
            PromptChipOption("loc_beach", "கடற்கரை மாலை", "on a scenic sandy beach at golden sunset ocean waves", info = "Warm coastal horizon backdrop"),
            PromptChipOption("loc_temple", "கோவில் முற்றம்", "in a historic South Indian stone temple courtyard", info = "Carved pillars and warm heritage light"),
            PromptChipOption("loc_park", "பசுமைப் பூங்கா", "in a lush green botanical garden park with trees", info = "Soft natural leafy bokeh"),
            PromptChipOption("loc_street_day", "நகர வீதி (பகல்)", "on a bustling candid Indian city street background", info = "Authentic urban street photography"),
            PromptChipOption("loc_street_night", "இரவு நகர விளக்கு", "on a city street at night with soft glowing bokeh lights", info = "Rich evening atmosphere"),
            PromptChipOption("loc_mountain", "மலைக் காட்சி", "with misty green hills and mountain valley view", info = "Hill station scenic backdrop"),
            PromptChipOption("loc_rooftop", "மொட்டை மாடி", "on an open city rooftop terrace at dusk", info = "Open sky and skyline view"),
            PromptChipOption("loc_flowers", "பூந்தோட்டம்", "surrounded by blooming colorful outdoor flower field", info = "Bright vibrant natural colors"),
            PromptChipOption("loc_rain", "மழைத் தெரு", "on a wet rainy street holding clear umbrella", info = "Moody reflections & soft diffused light")
        )
    )

    val locationIndoorGroup = PromptChipGroup(
        id = "loc_indoor",
        title = "உட்புற இடம்",
        subtitle = "உட்புற இடம் (Single Select)",
        isPillMode = true,
        options = listOf(
            PromptChipOption("loc_bedroom", "படுக்கையறை", "inside a cozy sunlit modern bedroom soft bedding", info = "Warm relaxed home setting"),
            PromptChipOption("loc_living", "வரவேற்பறை", "in a stylish modern living room with indoor plants", info = "Clean lifestyle interior"),
            PromptChipOption("loc_cafe", "அழகிய கஃபே", "sitting inside a cozy warm coffee shop cafe", info = "Soft wooden tables and warm bulbs"),
            PromptChipOption("loc_studio_grey", "ஸ்டுடியோ சாம்பல்", "against a clean neutral light grey photography studio backdrop", info = "Classic distraction-free portrait"),
            PromptChipOption("loc_window", "பிரகாச ஜன்னல்", "standing beside a sunlit window with sheer white curtains", info = "Flattering soft directional light"),
            PromptChipOption("loc_veranda", "திண்ணை / தாழ்வாரம்", "on a traditional South Indian wooden house veranda", info = "Warm heritage home ambience"),
            PromptChipOption("loc_office", "நவீன அலுவலகம்", "inside a bright modern glass office workspace", info = "Clean corporate portrait backdrop"),
            PromptChipOption("loc_hotel", "ஆடம்பர ஹோட்டல்", "inside an upscale warm-lit luxury hotel lobby", info = "Elegant eveningwear backdrop")
        )
    )

    val viewingDistanceGroup = PromptChipGroup(
        id = "viewing_distance",
        title = "Viewing Distance",
        subtitle = "கேமரா தூரம் (15 photo cards · Single Select)",
        thumbnailAspectRatio = 0.80f,
        centerImage = true,
        options = listOf(
            PromptChipOption("dist_bust", "Bust Shot", "bust shot framing chest up", info = "Frames head, shoulders, and upper chest", drawableRes = R.drawable.dist_bust),
            PromptChipOption("dist_close_up", "Close Up", "close-up portrait framing", info = "Tight frame focused tightly on face", drawableRes = R.drawable.dist_close_up),
            PromptChipOption("dist_cowboy", "Cowboy Shot", "cowboy shot framing mid-thigh up", info = "Frames from mid-thigh to top of head", drawableRes = R.drawable.dist_cowboy),
            PromptChipOption("dist_extreme_cu", "Extreme Close-Up", "extreme close-up detail shot", info = "Very tight crop on eyes, lips, or expression", drawableRes = R.drawable.dist_extreme_cu),
            PromptChipOption("dist_face_focus", "Face Focus", "face focus tight portrait", info = "Full frame dedicated to facial detail", drawableRes = R.drawable.dist_face_focus),
            PromptChipOption("dist_full_body", "Full Body", "full body shot head to toe visible", info = "Shows complete body, outfit, and feet", drawableRes = R.drawable.dist_full_body),
            PromptChipOption("dist_headshot", "Headshot", "classic headshot portrait", info = "Professional head and upper neck crop", drawableRes = R.drawable.dist_headshot),
            PromptChipOption("dist_long_shot", "Long Shot", "long shot subject small in environment", info = "Wide scene emphasizing surroundings", drawableRes = R.drawable.dist_long_shot),
            PromptChipOption("dist_med_cu", "Medium Close-Up", "medium close-up shoulders up", info = "Head and shoulders portrait", drawableRes = R.drawable.dist_med_cu),
            PromptChipOption("dist_medium", "Medium Shot", "medium shot waist up", info = "Balanced framing from waist to head", drawableRes = R.drawable.dist_medium),
            PromptChipOption("dist_portrait", "Portrait", "classic portrait photography framing", info = "Natural head-and-chest portrait", drawableRes = R.drawable.dist_portrait),
            PromptChipOption("dist_upper_body", "Upper Body", "upper body shot torso and head", info = "Shows upper outfit and arms clearly", drawableRes = R.drawable.dist_upper_body),
            PromptChipOption("dist_very_wide", "Very Wide Shot", "very wide establishing shot", info = "Expansive landscape with distant subject", drawableRes = R.drawable.dist_very_wide),
            PromptChipOption("dist_waist", "Waist Shot", "waist-up shot", info = "Clean cut right at the natural waist", drawableRes = R.drawable.dist_waist),
            PromptChipOption("dist_wide", "Wide Shot", "wide shot full figure and surroundings", info = "Shows full body plus rich background", drawableRes = R.drawable.dist_wide)
        )
    )

    val cameraAngleGroup = PromptChipGroup(
        id = "camera_angle",
        title = "Camera Angle",
        subtitle = "கேமரா கோணம் (18 photo cards · Multi Select)",
        thumbnailAspectRatio = 0.78f,
        centerImage = true,
        multiSelect = true,
        options = listOf(
            PromptChipOption("ang_aerial", "Aerial View", "aerial high-altitude view", info = "High camera looking far downward", drawableRes = R.drawable.ang_aerial),
            PromptChipOption("ang_birds_eye", "Bird's-Eye View", "bird's-eye view looking down", info = "Steep overhead perspective", drawableRes = R.drawable.ang_birds_eye),
            PromptChipOption("ang_bottom_up", "Bottom Up", "low angle bottom-up camera shot", info = "Upward angle making subject look taller", drawableRes = R.drawable.ang_bottom_up),
            PromptChipOption("ang_dutch", "Dutch Angle", "tilted dutch angle dynamic shot", info = "Slightly slanted creative horizon", drawableRes = R.drawable.ang_dutch),
            PromptChipOption("ang_eye_level", "Eye Level", "natural eye-level camera angle", info = "Most realistic candid human perspective", drawableRes = R.drawable.ang_eye_level),
            PromptChipOption("ang_foreshorten", "Foreshortening", "dramatic foreshortening perspective", info = "Exaggerated depth toward lens", drawableRes = R.drawable.ang_foreshorten),
            PromptChipOption("ang_front", "Front View", "straight-on front view", info = "Directly facing the camera", drawableRes = R.drawable.ang_front),
            PromptChipOption("ang_ground", "Ground-Level View", "ground-level low camera angle", info = "Camera resting close to the floor", drawableRes = R.drawable.ang_ground),
            PromptChipOption("ang_isometric", "Isometric View", "elevated three-quarter isometric angle", info = "Clean angled spatial framing", drawableRes = R.drawable.ang_isometric),
            PromptChipOption("ang_ots", "Over the Shoulder", "over-the-shoulder camera perspective", info = "Framed past the subject's shoulder", drawableRes = R.drawable.ang_ots),
            PromptChipOption("ang_pov", "POV", "first-person POV natural perspective", info = "Viewer's eye direct intimate viewpoint", drawableRes = R.drawable.ang_pov),
            PromptChipOption("ang_rear", "Rear View", "rear view from behind", info = "Shows back of hairstyle and outfit", drawableRes = R.drawable.ang_rear),
            PromptChipOption("ang_selfie", "Selfie Angle", "natural handheld selfie camera angle", info = "Slightly elevated arm's-length angle", drawableRes = R.drawable.ang_selfie),
            PromptChipOption("ang_side", "Side View", "clean side profile view", info = "90-degree lateral angle", drawableRes = R.drawable.ang_side),
            PromptChipOption("ang_three_qtr", "Three-Quarter View", "flattering three-quarter view", info = "Turned 45° for balanced facial depth", drawableRes = R.drawable.ang_three_qtr),
            PromptChipOption("ang_top_down", "Top Down", "top-down flat overhead view", info = "Directly overhead 90° camera", drawableRes = R.drawable.ang_top_down),
            PromptChipOption("ang_wide_persp", "Wide-Angle Perspective", "24mm wide-angle lens perspective", info = "Broad dynamic environmental field", drawableRes = R.drawable.ang_wide_persp),
            PromptChipOption("ang_worms_eye", "Worm's-Eye View", "worm's-eye extreme low angle", info = "Very low angle looking dramatically up", drawableRes = R.drawable.ang_worms_eye)
        )
    )

    val lightingGroup = PromptChipGroup(
        id = "lighting_style",
        title = "Lighting",
        subtitle = "வெளிச்சம் (8 photo cards · Single Select)",
        thumbnailAspectRatio = 0.88f,
        options = listOf(
            PromptChipOption("light_golden", "Golden Hour", "warm golden hour sunset sunlight", drawableRes = R.drawable.light_golden_hour),
            PromptChipOption("light_window", "Window Light", "soft natural diffused side window daylight", drawableRes = R.drawable.light_window_soft),
            PromptChipOption("light_overcast", "Overcast Soft", "soft even overcast cloudy outdoor daylight", drawableRes = R.drawable.light_overcast),
            PromptChipOption("light_studio", "Studio Softbox", "balanced crisp studio softbox portrait lighting", drawableRes = R.drawable.light_studio_softbox),
            PromptChipOption("light_lamp", "Warm Indoor", "cozy warm tungsten indoor lamp light", drawableRes = R.drawable.light_warm_lamp),
            PromptChipOption("light_rim", "Rim Backlight", "glowing hair rim backlight halo", drawableRes = R.drawable.light_rim_backlight),
            PromptChipOption("light_neon", "Neon Night", "moody pink and blue neon night street lighting", drawableRes = R.drawable.light_neon_night),
            PromptChipOption("light_candle", "Candlelight", "warm soft flickering candlelight glow", drawableRes = R.drawable.light_candlelight)
        )
    )

    val makeupGroup = PromptChipGroup(
        id = "makeup_style",
        title = "மேக்கப்",
        subtitle = "மேக்கப் (8 photo cards · Single Select)",
        thumbnailAspectRatio = 0.82f,
        options = listOf(
            PromptChipOption("mkp_none", "மேக்கப் இல்லை (இயல்பு)", "bare no-makeup natural skin with visible pores", drawableRes = R.drawable.mkp_no_makeup),
            PromptChipOption("mkp_light", "இலகு தினசரி மேக்கப்", "minimal light everyday natural makeup", drawableRes = R.drawable.mkp_light_everyday),
            PromptChipOption("mkp_kajal", "கண் மை & நியூட்", "classic dark kajal eyeliner with matte nude lips", drawableRes = R.drawable.mkp_kajal_nude),
            PromptChipOption("mkp_gold", "மென் தங்க ஒப்பனை", "warm soft gold shimmer eye makeup", drawableRes = R.drawable.mkp_soft_gold_glam),
            PromptChipOption("mkp_festive", "விழா / மணப்பெண்", "traditional South Indian festive bridal makeup", drawableRes = R.drawable.mkp_festive_bridal),
            PromptChipOption("mkp_red_lip", "அடர் சிவப்பு உதடு", "classic bold matte red lipstick with winged eyeliner", drawableRes = R.drawable.mkp_bold_red_lip),
            PromptChipOption("mkp_smokey", "ஸ்மோக்கி கண்கள்", "defined dark smokey eye makeup with nude lips", drawableRes = R.drawable.mkp_smokey_eyes),
            PromptChipOption("mkp_dewy", "பளபளப்பு மேக்கப்", "radiant dewy glass-skin makeup with glossy lips", drawableRes = R.drawable.mkp_dewy_glossy)
        )
    )

    val accessoriesGroup = PromptChipGroup(
        id = "accessories",
        title = "நகை & அணிகலன்",
        subtitle = "நகை & அணிகலன்கள் (8 photo cards · Multi Select)",
        thumbnailAspectRatio = 0.90f,
        multiSelect = true,
        options = listOf(
            PromptChipOption("acc_jhumka", "ஜிமிக்கி கம்மல்", "wearing traditional gold jhumka earrings", drawableRes = R.drawable.acc_jhumka),
            PromptChipOption("acc_bindi", "பொட்டு / திலகம்", "small traditional maroon bindi pottu on forehead", drawableRes = R.drawable.acc_bindi),
            PromptChipOption("acc_jasmine", "மல்லிகைப் பூ", "fresh white jasmine mallipoo flowers in hair", drawableRes = R.drawable.acc_jasmine),
            PromptChipOption("acc_necklace", "தங்க நெக்லஸ்", "traditional gold temple necklace", drawableRes = R.drawable.acc_gold_necklace),
            PromptChipOption("acc_bangles", "கண்ணாடி வளையல்", "colorful traditional glass and gold bangles", drawableRes = R.drawable.acc_bangles),
            PromptChipOption("acc_nose_ring", "மூக்குத்தி", "delicate small gold stud nose ring mookuthi", drawableRes = R.drawable.acc_nose_ring),
            PromptChipOption("acc_sunglasses", "கூலிங் கிளாஸ்", "wearing stylish dark aviator sunglasses", drawableRes = R.drawable.acc_sunglasses),
            PromptChipOption("acc_watch", "கைக்கடிகாரம்", "wearing classic analog metal wrist watch", drawableRes = R.drawable.acc_watch)
        )
    )

    val cameraLookGroup = PromptChipGroup(
        id = "camera_look",
        title = "Camera Look",
        subtitle = "போட்டோ ஸ்டைல் (6 photo cards · Single Select)",
        thumbnailAspectRatio = 0.88f,
        options = listOf(
            PromptChipOption("cam_85mm", "85mm Bokeh", "shot on 85mm f/1.4 portrait lens creamy bokeh", drawableRes = R.drawable.cam_85mm_bokeh),
            PromptChipOption("cam_35mm", "35mm Candid", "candid 35mm DSLR street photography natural depth", drawableRes = R.drawable.cam_35mm_candid),
            PromptChipOption("cam_phone", "Phone Snapshot", "authentic casual smartphone camera photo", drawableRes = R.drawable.cam_phone_snapshot),
            PromptChipOption("cam_kodak", "Kodak Film", "shot on Kodak Portra 400 analog 35mm film grain", drawableRes = R.drawable.cam_kodak_film),
            PromptChipOption("cam_bw", "Black & White", "high-contrast timeless black and white monochrome photo", drawableRes = R.drawable.cam_bw_mono),
            PromptChipOption("cam_editorial", "Editorial Crisp", "crisp magazine editorial studio photograph", drawableRes = R.drawable.cam_editorial)
        )
    )

}
