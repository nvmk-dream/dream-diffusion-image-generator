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
        title = "Eye Colour",
        subtitle = "கண் நிறம் (12 Color Swatches)",
        options = listOf(
            PromptChipOption("ecol_dark_brown", "Dark Brown", "dark brown eyes", swatchColors = listOf(0xFF2B180E, 0xFF4A2B1A)),
            PromptChipOption("ecol_black", "Deep Black", "deep black expressive eyes", swatchColors = listOf(0xFF0E0E12, 0xFF24242C)),
            PromptChipOption("ecol_hazel", "Warm Hazel", "warm hazel eyes", swatchColors = listOf(0xFF6B532B, 0xFF997A3E)),
            PromptChipOption("ecol_amber", "Honey Amber", "golden honey amber eyes", swatchColors = listOf(0xFF9E661F, 0xFFD49235)),
            PromptChipOption("ecol_light_brown", "Light Brown", "light brown eyes", swatchColors = listOf(0xFF6E4326, 0xFF9E653D)),
            PromptChipOption("ecol_emerald", "Emerald Green", "emerald green eyes", swatchColors = listOf(0xFF1F6341, 0xFF399464)),
            PromptChipOption("ecol_olive", "Olive Green", "olive green eyes", swatchColors = listOf(0xFF4E5E2D, 0xFF7B8F4A)),
            PromptChipOption("ecol_ocean_blue", "Ocean Blue", "deep ocean blue eyes", swatchColors = listOf(0xFF1A4B7A, 0xFF3479B8)),
            PromptChipOption("ecol_ice_blue", "Ice Blue", "light ice blue eyes", swatchColors = listOf(0xFF6BA3C7, 0xFFA3CFE8)),
            PromptChipOption("ecol_grey", "Storm Grey", "cool grey eyes", swatchColors = listOf(0xFF5D6670, 0xFF8C97A3)),
            PromptChipOption("ecol_violet", "Soft Violet", "subtle violet eyes", swatchColors = listOf(0xFF553B7A, 0xFF8262B0)),
            PromptChipOption("ecol_hetero", "Heterochromia", "heterochromia one brown one green eye", swatchColors = listOf(0xFF4A2B1A, 0xFF2E7D52))
        )
    )

    val ageGroup = PromptChipGroup(
        id = "age_selection",
        title = "Age",
        subtitle = "வயது (Adult age range · Single Select)",
        isPillMode = true,
        options = listOf(
            PromptChipOption("age_18_21", "18–21 (Young Adult)", "20-year-old young adult woman", info = "Fresh youthful adult appearance (18–21)"),
            PromptChipOption("age_22_25", "22–25 (Early 20s)", "24-year-old woman", info = "Balanced early twenties adult look"),
            PromptChipOption("age_26_29", "26–29 (Late 20s)", "28-year-old woman", info = "Poised late twenties look"),
            PromptChipOption("age_30_35", "30–35 (Early 30s)", "32-year-old woman", info = "Mature natural early thirties look"),
            PromptChipOption("age_36_40", "36–40 (Late 30s)", "38-year-old woman", info = "Refined late thirties look"),
            PromptChipOption("age_41_50", "41–50 (40s)", "45-year-old graceful woman", info = "Confident forties mature features"),
            PromptChipOption("age_50_plus", "50+ (Mature)", "55-year-old elegant mature woman", info = "Natural graceful fifties+ appearance")
        )
    )

    val expressionGroup = PromptChipGroup(
        id = "facial_expression",
        title = "Expression",
        subtitle = "முகபாவனை (8 photo cards · Single Select)",
        thumbnailAspectRatio = 0.88f,
        options = listOf(
            PromptChipOption("expr_soft_smile", "Soft Smile", "gentle soft closed-lip smile", drawableRes = R.drawable.expr_soft_smile),
            PromptChipOption("expr_natural_laugh", "Natural Laugh", "joyful candid natural laugh", drawableRes = R.drawable.expr_natural_laugh),
            PromptChipOption("expr_neutral_serious", "Neutral / Serious", "calm neutral serious expression", drawableRes = R.drawable.expr_neutral_serious),
            PromptChipOption("expr_shy_gaze", "Shy Gaze", "shy modest slight downward gaze", drawableRes = R.drawable.expr_shy_gaze),
            PromptChipOption("expr_looking_away", "Looking Away", "candid looking away to the side", drawableRes = R.drawable.expr_looking_away),
            PromptChipOption("expr_confident", "Confident", "confident bold direct eye contact", drawableRes = R.drawable.expr_confident),
            PromptChipOption("expr_winking", "Winking", "playful cute one-eye wink smile", drawableRes = R.drawable.expr_winking),
            PromptChipOption("expr_surprised", "Surprised", "softly surprised wide eyes expression", drawableRes = R.drawable.expr_surprised)
        )
    )

    val armPoseGroup = PromptChipGroup(
        id = "arm_pose",
        title = "Arm Pose",
        subtitle = "கரங்களின் நிலை (14 photo cards · Single Select)",
        thumbnailAspectRatio = 0.78f,
        options = listOf(
            PromptChipOption("arm_relaxed", "Relaxed at Sides", "arms relaxed naturally at sides", info = "Natural resting arms down along body", drawableRes = R.drawable.arm_relaxed),
            PromptChipOption("arm_hips", "Hands on Hips", "hands resting on hips", info = "Confident fashion pose with hands on waist/hips", drawableRes = R.drawable.arm_hips),
            PromptChipOption("arm_crossed", "Arms Crossed", "arms folded across chest", info = "Poised crossed-arm stance", drawableRes = R.drawable.arm_crossed),
            PromptChipOption("arm_one_head", "One Hand Behind Head", "one hand resting behind head", info = "Casual open shoulder gesture", drawableRes = R.drawable.arm_one_head),
            PromptChipOption("arm_both_head", "Both Hands Behind Head", "both hands behind head elbows out", info = "Relaxed stretching / portrait frame", drawableRes = R.drawable.arm_both_head),
            PromptChipOption("arm_chin", "Hand on Chin", "hand gently resting on chin", info = "Thoughtful close-up portrait pose", drawableRes = R.drawable.arm_chin),
            PromptChipOption("arm_hair", "Touching Hair", "fingers gently tucking hair behind ear", info = "Candid natural feminine gesture", drawableRes = R.drawable.arm_hair),
            PromptChipOption("arm_waving", "Waving", "one hand raised waving warmly", info = "Friendly greeting pose", drawableRes = R.drawable.arm_waving),
            PromptChipOption("arm_namaste", "Namaste / Folded", "palms pressed together in namaste gesture", info = "Traditional warm Indian greeting", drawableRes = R.drawable.arm_namaste),
            PromptChipOption("arm_pocket", "Hands in Pockets", "hands tucked casually in pockets", info = "Laid-back street style pose", drawableRes = R.drawable.arm_pocket),
            PromptChipOption("arm_behind_back", "Hands Behind Back", "hands clasped gently behind back", info = "Polite upright posture", drawableRes = R.drawable.arm_behind_back),
            PromptChipOption("arm_elbow_lean", "Leaning on Elbow", "leaning comfortably on one elbow", info = "Seated table or cafe candid pose", drawableRes = R.drawable.arm_elbow_lean),
            PromptChipOption("arm_reaching", "Reaching Out", "one arm reaching toward camera", info = "Dynamic depth perspective", drawableRes = R.drawable.arm_reaching),
            PromptChipOption("arm_holding_dup", "Holding Saree / Dupatta", "one hand gracefully holding saree pallu", info = "Classic traditional portrait hand pose", drawableRes = R.drawable.arm_holding_dup)
        )
    )

    val bodyPoseGroup = PromptChipGroup(
        id = "body_pose",
        title = "Body Pose",
        subtitle = "உடல் நிலை / போஸ் (15 photo cards · Single Select)",
        thumbnailAspectRatio = 0.78f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("pose_standing", "Standing Straight", "standing naturally facing camera", info = "Balanced full or medium upright pose", drawableRes = R.drawable.pose_standing),
            PromptChipOption("pose_contrapposto", "Hip Tilt", "standing in relaxed contrapposto hip tilt pose", info = "Weight shifted on one leg for natural curve", drawableRes = R.drawable.pose_contrapposto),
            PromptChipOption("pose_walking", "Walking Candid", "walking forward mid-stride candid photo", info = "Natural street motion shot", drawableRes = R.drawable.pose_walking),
            PromptChipOption("pose_sitting_casual", "Sitting Casual", "sitting comfortably in a casual pose", info = "Relaxed chair, bench, or sofa pose", drawableRes = R.drawable.pose_sitting_casual),
            PromptChipOption("pose_sitting_cross", "Cross-Legged", "sitting cross-legged relaxed posture", info = "Cozy floor, bed, or terrace pose", drawableRes = R.drawable.pose_sitting_cross),
            PromptChipOption("pose_sitting_edge", "Sitting on Edge", "sitting gracefully on edge of seat", info = "Elongated posture portrait", drawableRes = R.drawable.pose_sitting_edge),
            PromptChipOption("pose_leaning_wall", "Leaning on Wall", "leaning casually against a wall", info = "Relaxed urban or indoor backdrop pose", drawableRes = R.drawable.pose_leaning_wall),
            PromptChipOption("pose_over_shoulder", "Looking Back", "turned away looking back over shoulder", info = "Highlights hair, profile, and candid mood", drawableRes = R.drawable.pose_over_shoulder),
            PromptChipOption("pose_side_profile", "Side Profile", "standing in clean side profile pose", info = "Shows side silhouette and jawline", drawableRes = R.drawable.pose_side_profile),
            PromptChipOption("pose_turning", "Mid-Turn Twirl", "gently turning around candid motion", info = "Great for flowing sarees, dresses & hair", drawableRes = R.drawable.pose_turning),
            PromptChipOption("pose_kneeling", "Kneeling", "kneeling gracefully upright", info = "Soft indoor or garden portrait", drawableRes = R.drawable.pose_kneeling),
            PromptChipOption("pose_stretching", "Stretching", "gentle morning stretch posture", info = "Natural relaxed lifestyle shot", drawableRes = R.drawable.pose_stretching),
            PromptChipOption("pose_lounging", "Lounging / Reclining", "lounging relaxed on sofa leaning back", info = "Comfortable cozy indoor frame", drawableRes = R.drawable.pose_lounging),
            PromptChipOption("pose_dancing", "Graceful Dance", "graceful expressive Indian dance pose", info = "Dynamic artistic movement", drawableRes = R.drawable.pose_dancing),
            PromptChipOption("pose_railing", "Leaning on Railing", "leaning forward gently on balcony railing", info = "Scenic outdoor / sunset portrait", drawableRes = R.drawable.pose_railing)
        )
    )

    val dressTraditionalGroup = PromptChipGroup(
        id = "dress_traditional",
        title = "Indian Traditional",
        subtitle = "பாரம்பரிய உடைகள் (8 photo cards · Single Select)",
        thumbnailAspectRatio = 0.72f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("dr_silk_saree", "Silk Saree", "wearing traditional Kanchipuram silk saree with matching blouse", info = "Rich festive woven silk saree", drawableRes = R.drawable.dr_silk_saree),
            PromptChipOption("dr_cotton_saree", "Cotton Saree", "wearing soft handloom cotton saree neatly draped", info = "Everyday authentic South Indian look", drawableRes = R.drawable.dr_cotton_saree),
            PromptChipOption("dr_designer_saree", "Designer Saree", "wearing modern chiffon designer saree", info = "Light flowing party / event saree", drawableRes = R.drawable.dr_designer_saree),
            PromptChipOption("dr_half_saree", "Half Saree", "wearing traditional South Indian half saree langa voni", info = "Classic festive South Indian outfit", drawableRes = R.drawable.dr_half_saree),
            PromptChipOption("dr_lehenga", "Lehenga Choli", "wearing embroidered festive lehenga choli with dupatta", info = "Wedding / celebration outfit", drawableRes = R.drawable.dr_lehenga),
            PromptChipOption("dr_anarkali", "Anarkali Suit", "wearing flowing floor-length Anarkali kurta with dupatta", info = "Graceful flared ethnic dress", drawableRes = R.drawable.dr_anarkali),
            PromptChipOption("dr_salwar", "Salwar / Churidar", "wearing colorful salwar kameez churidar with dupatta", info = "Classic comfortable Indian wear", drawableRes = R.drawable.dr_salwar),
            PromptChipOption("dr_kurti", "Kurti & Leggings", "wearing casual printed cotton kurti with pants", info = "Simple everyday college/office wear", drawableRes = R.drawable.dr_kurti)
        )
    )

    val dressModernGroup = PromptChipGroup(
        id = "dress_modern",
        title = "Modern & Casual",
        subtitle = "நவீன உடைகள் (9 photo cards · Single Select)",
        thumbnailAspectRatio = 0.76f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("dr_tshirt_jeans", "T-Shirt & Jeans", "wearing casual fitted cotton t-shirt and blue denim jeans", info = "Relaxed everyday western wear", drawableRes = R.drawable.dr_tshirt_jeans),
            PromptChipOption("dr_crop_skirt", "Crop Top & Skirt", "wearing stylish casual top and flowing midi skirt", info = "Trendy daytime outing look", drawableRes = R.drawable.dr_crop_skirt),
            PromptChipOption("dr_sundress", "Summer Sundress", "wearing light floral summer sundress", info = "Breezy beach, park or garden dress", drawableRes = R.drawable.dr_sundress),
            PromptChipOption("dr_maxi", "Maxi Dress", "wearing elegant full-length casual maxi dress", info = "Flowing comfortable resort look", drawableRes = R.drawable.dr_maxi),
            PromptChipOption("dr_gown", "Evening Gown", "wearing elegant formal evening gown dress", info = "Glamorous night event / party look", drawableRes = R.drawable.dr_gown),
            PromptChipOption("dr_blazer", "Formal Blazer", "wearing tailored modern office blazer and shirt", info = "Sharp professional corporate portrait", drawableRes = R.drawable.dr_blazer),
            PromptChipOption("dr_hoodie", "Hoodie & Joggers", "wearing cozy oversized hoodie and joggers", info = "Streetwear / home relaxed vibe", drawableRes = R.drawable.dr_hoodie),
            PromptChipOption("dr_activewear", "Activewear / Gym", "wearing modern fitted athletic sports top and leggings", info = "Fitness / yoga lifestyle shot", drawableRes = R.drawable.dr_activewear),
            PromptChipOption("dr_resort", "Resort / Beach Dress", "wearing breezy white linen beach cover-up dress", info = "Coastal holiday aesthetic", drawableRes = R.drawable.dr_resort)
        )
    )

    val locationOutdoorGroup = PromptChipGroup(
        id = "loc_outdoor",
        title = "Outdoor",
        subtitle = "வெளிப்புற இடம் (Single Select)",
        isPillMode = true,
        options = listOf(
            PromptChipOption("loc_beach", "Beach Sunset", "on a scenic sandy beach at golden sunset ocean waves", info = "Warm coastal horizon backdrop"),
            PromptChipOption("loc_temple", "Temple Courtyard", "in a historic South Indian stone temple courtyard", info = "Carved pillars and warm heritage light"),
            PromptChipOption("loc_park", "Lush Garden / Park", "in a lush green botanical garden park with trees", info = "Soft natural leafy bokeh"),
            PromptChipOption("loc_street_day", "City Street", "on a bustling candid Indian city street background", info = "Authentic urban street photography"),
            PromptChipOption("loc_street_night", "Night City Lights", "on a city street at night with soft glowing bokeh lights", info = "Rich evening atmosphere"),
            PromptChipOption("loc_mountain", "Mountain View", "with misty green hills and mountain valley view", info = "Hill station scenic backdrop"),
            PromptChipOption("loc_rooftop", "Rooftop Terrace", "on an open city rooftop terrace at dusk", info = "Open sky and skyline view"),
            PromptChipOption("loc_flowers", "Flower Field", "surrounded by blooming colorful outdoor flower field", info = "Bright vibrant natural colors"),
            PromptChipOption("loc_rain", "Rainy Street", "on a wet rainy street holding clear umbrella", info = "Moody reflections & soft diffused light")
        )
    )

    val locationIndoorGroup = PromptChipGroup(
        id = "loc_indoor",
        title = "Indoor",
        subtitle = "உட்புற இடம் (Single Select)",
        isPillMode = true,
        options = listOf(
            PromptChipOption("loc_bedroom", "Cozy Bedroom", "inside a cozy sunlit modern bedroom soft bedding", info = "Warm relaxed home setting"),
            PromptChipOption("loc_living", "Living Room", "in a stylish modern living room with indoor plants", info = "Clean lifestyle interior"),
            PromptChipOption("loc_cafe", "Aesthetic Cafe", "sitting inside a cozy warm coffee shop cafe", info = "Soft wooden tables and warm bulbs"),
            PromptChipOption("loc_studio_grey", "Studio Plain Grey", "against a clean neutral light grey photography studio backdrop", info = "Classic distraction-free portrait"),
            PromptChipOption("loc_window", "Near Bright Window", "standing beside a sunlit window with sheer white curtains", info = "Flattering soft directional light"),
            PromptChipOption("loc_veranda", "Traditional Veranda", "on a traditional South Indian wooden house veranda", info = "Warm heritage home ambience"),
            PromptChipOption("loc_office", "Modern Office", "inside a bright modern glass office workspace", info = "Clean corporate portrait backdrop"),
            PromptChipOption("loc_hotel", "Luxury Lobby", "inside an upscale warm-lit luxury hotel lobby", info = "Elegant eveningwear backdrop")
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
        title = "Makeup",
        subtitle = "மேக்கப் (8 photo cards · Single Select)",
        thumbnailAspectRatio = 0.82f,
        options = listOf(
            PromptChipOption("mkp_none", "No Makeup", "bare no-makeup natural skin with visible pores", drawableRes = R.drawable.mkp_no_makeup),
            PromptChipOption("mkp_light", "Light Everyday", "minimal light everyday natural makeup", drawableRes = R.drawable.mkp_light_everyday),
            PromptChipOption("mkp_kajal", "Kajal & Nude", "classic dark kajal eyeliner with matte nude lips", drawableRes = R.drawable.mkp_kajal_nude),
            PromptChipOption("mkp_gold", "Soft Gold Glam", "warm soft gold shimmer eye makeup", drawableRes = R.drawable.mkp_soft_gold_glam),
            PromptChipOption("mkp_festive", "Festive Bridal", "traditional South Indian festive bridal makeup", drawableRes = R.drawable.mkp_festive_bridal),
            PromptChipOption("mkp_red_lip", "Bold Red Lip", "classic bold matte red lipstick with winged eyeliner", drawableRes = R.drawable.mkp_bold_red_lip),
            PromptChipOption("mkp_smokey", "Smokey Eyes", "defined dark smokey eye makeup with nude lips", drawableRes = R.drawable.mkp_smokey_eyes),
            PromptChipOption("mkp_dewy", "Dewy Glossy", "radiant dewy glass-skin makeup with glossy lips", drawableRes = R.drawable.mkp_dewy_glossy)
        )
    )

    val accessoriesGroup = PromptChipGroup(
        id = "accessories",
        title = "Accessories",
        subtitle = "நகை & அணிகலன்கள் (8 photo cards · Multi Select)",
        thumbnailAspectRatio = 0.90f,
        multiSelect = true,
        options = listOf(
            PromptChipOption("acc_jhumka", "Jhumka", "wearing traditional gold jhumka earrings", drawableRes = R.drawable.acc_jhumka),
            PromptChipOption("acc_bindi", "Bindi / Pottu", "small traditional maroon bindi pottu on forehead", drawableRes = R.drawable.acc_bindi),
            PromptChipOption("acc_jasmine", "Jasmine Flowers", "fresh white jasmine mallipoo flowers in hair", drawableRes = R.drawable.acc_jasmine),
            PromptChipOption("acc_necklace", "Gold Necklace", "traditional gold temple necklace", drawableRes = R.drawable.acc_gold_necklace),
            PromptChipOption("acc_bangles", "Glass Bangles", "colorful traditional glass and gold bangles", drawableRes = R.drawable.acc_bangles),
            PromptChipOption("acc_nose_ring", "Nose Ring", "delicate small gold stud nose ring mookuthi", drawableRes = R.drawable.acc_nose_ring),
            PromptChipOption("acc_sunglasses", "Sunglasses", "wearing stylish dark aviator sunglasses", drawableRes = R.drawable.acc_sunglasses),
            PromptChipOption("acc_watch", "Wrist Watch", "wearing classic analog metal wrist watch", drawableRes = R.drawable.acc_watch)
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
