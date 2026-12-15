package com.dreamdiffusion.app.data

import com.dreamdiffusion.app.R

/**
 * Extended visual prompt chip groups (Region, Hips & Glutes, Lower Grooming, Limbs Size,
 * Face & Cheeks, Eyes Size/Shape, Nose Size/Shape, Lips, Mouth, Tongue, Shoulders, Bust, Pussy).
 */
object PromptChipCatalogExtra {

    val regionGroup = PromptChipGroup(
        id = "region_origin",
        title = "நாடு / இனம்",
        subtitle = "பிராந்தியம் / நாடு (Long-press செய்து photo மாற்றலாம்)",
        thumbnailAspectRatio = 0.44f,
        fitFullImage = true,
        options = listOf(
            PromptChipOption("reg_south_asian", "தெற்காசிய (இந்திய)", "South Asian Indian woman", drawableRes = R.drawable.reg_south_asian),
            PromptChipOption("reg_uae_arab", "அரபு (UAE)", "UAE Arab Middle Eastern woman", drawableRes = R.drawable.reg_uae_arab),
            PromptChipOption("reg_east_asian", "கிழக்காசிய", "East Asian woman", drawableRes = R.drawable.reg_east_asian),
            PromptChipOption("reg_british_euro", "ஐரோப்பிய / பிரிட்டிஷ்", "British Northern European woman", drawableRes = R.drawable.reg_british_euro),
            PromptChipOption("reg_colombian", "கொலம்பிய / லத்தீன்", "Colombian Latina woman", drawableRes = R.drawable.reg_colombian),
            PromptChipOption("reg_african_american", "ஆப்பிரிக்க அமெரிக்க", "African American woman", drawableRes = R.drawable.reg_african_american),
            PromptChipOption("reg_usa", "அமெரிக்க", "American woman", drawableRes = R.drawable.reg_usa),
            PromptChipOption("reg_russia", "ரஷ்ய", "Russian Slavic woman", drawableRes = R.drawable.reg_russia)
        )
    )

    val waistSizeGroup = PromptChipGroup(
        id = "waist_size",
        title = "இடுப்பு அளவு",
        subtitle = "இடுப்பு அளவு (5 photo cards · Single Select)",
        thumbnailAspectRatio = 0.86f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("waist_size_xs", "மிக மெல்லிய (Hourglass)", "tiny narrow hourglass waist", info = "மிகக் குறுகிய அழகிய இடுப்பு", drawableRes = R.drawable.waist_size_xs),
            PromptChipOption("waist_size_s", "மெல்லிய / Flat", "slim flat toned waist", info = "தட்டையான மெல்லிய இடுப்பு", drawableRes = R.drawable.waist_size_s),
            PromptChipOption("waist_size_m", "நடுத்தர இடுப்பு", "average natural proportionate waist", info = "சமநிலையான நடுத்தர இடுப்பு", drawableRes = R.drawable.waist_size_m),
            PromptChipOption("waist_size_l", "அகன்ற இடுப்பு", "wide soft curvy waist", info = "சற்று அகன்ற வளைவான இடுப்பு", drawableRes = R.drawable.waist_size_l),
            PromptChipOption("waist_size_xl", "சதைப்பற்று இடுப்பு", "thick plush full waist", info = "நிறைவான சதைப்பற்று இடுப்பு", drawableRes = R.drawable.waist_size_xl)
        )
    )

    val waistFoldsGroup = PromptChipGroup(
        id = "waist_folds",
        title = "இடுப்பு மடிப்புகள்",
        subtitle = "இடுப்பு & வயிறு மடிப்பு (5 photo cards · Single Select)",
        thumbnailAspectRatio = 0.86f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("waist_fold_none", "மடிப்பு இல்லை (தட்டை)", "smooth flat taut midriff, no waist folds", info = "மடிப்பு இல்லாத தட்டையான அமைப்பு", drawableRes = R.drawable.waist_fold_none),
            PromptChipOption("waist_fold_soft", "மென்மையான இயல்பு", "soft natural midriff, subtle natural waist curve", info = "மென்மையான இயல்பான இடுப்பு", drawableRes = R.drawable.waist_fold_soft),
            PromptChipOption("waist_fold_slight", "லேசான பக்க மடிப்பு", "slight soft love handles, gentle side waist crease", info = "பக்கவாட்டில் லேசான மடிப்பு", drawableRes = R.drawable.waist_fold_slight),
            PromptChipOption("waist_fold_visible", "தெளிவான இடுப்பு மடிப்பு", "visible soft waist folds and belly crease", info = "தெளிவாகத் தெரியும் இடுப்பு மடிப்பு", drawableRes = R.drawable.waist_fold_visible),
            PromptChipOption("waist_fold_deep", "அதிக அடுக்கு மடிப்பு", "deep plush waist folds and full soft belly rolls", info = "அதிக அடுக்குகளுடன் கூடிய மடிப்புகள்", drawableRes = R.drawable.waist_fold_deep)
        )
    )

    val glutesSizeGroup = PromptChipGroup(
        id = "glutes_size",
        title = "பின்புற அளவு",
        subtitle = "பின்புற அளவு (5 photo cards · Single Select)",
        thumbnailAspectRatio = 0.86f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("glute_size_xs", "மிகச் சிறிய / Flat", "small flat petite buttocks", info = "மிகச் சிறிய தட்டையான பின்புறம்", drawableRes = R.drawable.glute_size_xs),
            PromptChipOption("glute_size_s", "சிறிய / அளவான", "small firm compact buttocks", info = "சிறிய உறுதியான பின்புறம்", drawableRes = R.drawable.glute_size_s),
            PromptChipOption("glute_size_m", "நடுத்தரம்", "average balanced rounded buttocks", info = "சீரான நடுத்தர பின்புறம்", drawableRes = R.drawable.glute_size_m),
            PromptChipOption("glute_size_l", "பெரிய / வளைவான", "large full curvy buttocks", info = "பெரிய வளைவான பின்புறம்", drawableRes = R.drawable.glute_size_l),
            PromptChipOption("glute_size_xl", "மிகப் பெரிய / சதைப்பற்று", "very large heavy voluptuous wide buttocks", info = "மிகப் பெரிய சதைப்பற்று பின்புறம்", drawableRes = R.drawable.glute_size_xl)
        )
    )

    val glutesShapeGroup = PromptChipGroup(
        id = "glutes_shape",
        title = "பின்புற வடிவம்",
        subtitle = "பின்புற வடிவம் (6 photo cards · Single Select)",
        thumbnailAspectRatio = 0.86f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        options = listOf(
            PromptChipOption("gshp_square", "சதுரம் (H-வடிவம்)", "square athletic H-shape buttocks", info = "மேலும் கீழும் சம அகலம் கொண்ட சதுர வடிவம் (H-Shape)", drawableRes = R.drawable.gshp_square),
            PromptChipOption("gshp_pear", "பேரிக்காய் (கீழ் அகலம்)", "pear-shaped bottom-heavy wide low buttocks", info = "இடுப்பை விட கீழ் பகுதி அகலமாக இருக்கும் பேரிக்காய் வடிவம்", drawableRes = R.drawable.gshp_pear),
            PromptChipOption("gshp_heart", "இதயம் (A-வளைவு)", "heart-shaped A-curve buttocks, narrow upper hips", info = "மேலே குறுகி கீழே நிறைவாக வளைந்த இதய வடிவம் (A-Shape)", drawableRes = R.drawable.gshp_heart),
            PromptChipOption("gshp_bubble", "உருண்டை / Bubble", "high lifted round bubble butt", info = "முழுமையாக உருண்டு உயர்ந்த Bubble வடிவம்", drawableRes = R.drawable.gshp_bubble),
            PromptChipOption("gshp_v", "V-வடிவம் (குறுகியது)", "V-shaped narrow tapered lower buttocks", info = "கீழே குறுகி வரும் V-வடிவ அமைப்பு", drawableRes = R.drawable.gshp_v),
            PromptChipOption("gshp_teardrop", "நீர்த்துளி (Teardrop)", "soft natural teardrop buttocks", info = "இயல்பான மென்மையான Teardrop வடிவம்", drawableRes = R.drawable.gshp_teardrop)
        )
    )

    val pussySizeGroup = PromptChipGroup(
        id = "pussy_style",
        title = "Outer lips அளவு",
        subtitle = "Outer lips அளவு (6 photo cards · Single Select)",
        drawableRes = R.drawable.psy_outerlips_avg,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_size_tiny_tight", "அளவு: மிகச் சிறிய / இறுக்கம்", "petite tight vulva, thin compact outer lips", drawableRes = R.drawable.psy_outerlips_tiny_tight),
            PromptChipOption("psy_size_slim", "அளவு: மெல்லிய / குறைந்த சதை", "slim neat vulva, slender outer lips", drawableRes = R.drawable.psy_outerlips_thin_flash),
            PromptChipOption("psy_size_avg", "அளவு: சாதாரண நடுத்தரம்", "average proportional vulva, soft outer lips", drawableRes = R.drawable.psy_outerlips_avg),
            PromptChipOption("psy_size_full plump", "அளவு: நிறைவான / சதைப்பற்று", "full plump vulva, rounded fleshy outer lips", drawableRes = R.drawable.psy_outerlips_full),
            PromptChipOption("psy_size_thick", "அளவு: தடித்த / எடுப்பான", "thick puffy protruding outer lips", drawableRes = R.drawable.psy_outerlips_thick),
            PromptChipOption("psy_size_wide", "அளவு: மிக நிறைவான / அகன்ற", "very full broad fleshy outer lips", drawableRes = R.drawable.psy_outerlips_wide),
        )
    )
    val pussyShapeGroup = PromptChipGroup(
        id = "pussy_shape",
        title = "வடிவம்",
        subtitle = "வடிவம் (8 photo cards · Single Select)",
        drawableRes = R.drawable.psy_shp_petal_medium,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_shp_hidden_full", "வடிவம்: முழு மறைவு", "innie vulva, hidden inner lips, thin slit", drawableRes = R.drawable.psy_shp_hidden_full),
            PromptChipOption("psy_shp_hidden_partial", "வடிவம்: பகுதி மறைவு", "partially hidden inner lips, upper edge showing", drawableRes = R.drawable.psy_shp_hidden_partial),
            PromptChipOption("psy_shp_closed_tight", "வடிவம்: இறுக்கமாக மூடியது", "tightly closed sealed labia", drawableRes = R.drawable.psy_shp_closed_tight),
            PromptChipOption("psy_shp_petal _small", "வடிவம்: சிறு Tulip", "small delicate petal inner folds", drawableRes = R.drawable.psy_shp_petal_small),
            PromptChipOption("psy_shp_petal_medium", "வடிவம்: நடுத்தர Tulip", "medium petal inner folds spreading", drawableRes = R.drawable.psy_shp_petal_medium),
            PromptChipOption("psy_shp_petal_open", "வடிவம்: திறந்த Tulip", "open petal inner folds spread", drawableRes = R.drawable.psy_shp_petal_open),
            PromptChipOption("psy_shp_petal_extreme_open", "வடிவம்: மிகத் திறந்த Tulip", "fully bloomed open inner petals exposed", drawableRes = R.drawable.psy_shp_petal_extreme),
            PromptChipOption("psy_shp_petal_wide", "வடிவம்: லேசான பருத்தம்", "soft plush puffy mound", drawableRes = R.drawable.psy_shp_petal_wide),
        )
    )
    val pussyProtrusionGroup = PromptChipGroup(
        id = "pussy_protrusion",
        title = "வெளித்தள்ளல்",
        subtitle = "வெளித்தள்ளல் (4 tags · Single Select · Long-press = photo)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_shp_prot_slight", "வெளித்தள்ளல்: லேசான", "slight inner labia protrusion"),
            PromptChipOption("psy_shp_prot_clear", "வெளித்தள்ளல்: தெளிவு", "visible protruding inner labia"),
            PromptChipOption("psy_shp_prot_long", "வெளித்தள்ளல்: நீண்ட", "long elongated inner labia"),
            PromptChipOption("psy_shp_prot_verylong", "வெளித்தள்ளல்: மிக நீண்ட", "very long drooping inner labia"),
        )
    )
    val pussyOpeningGroup = PromptChipGroup(
        id = "pussy_opening",
        title = "திறப்பு",
        subtitle = "திறப்பு (5 tags · Single Select · Long-press = photo)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_gap_1", "இடைவெளி: இல்லை", "closed sealed slit, no gap"),
            PromptChipOption("psy_gap_2", "இடைவெளி: மிகச் சிறு", "very narrow split between lips"),
            PromptChipOption("psy_gap_3", "இடைவெளி: நடுத்தர", "medium parted labia slit"),
            PromptChipOption("psy_gap_4", "இடைவெளி: அகன்ற", "wide parted labia"),
            PromptChipOption("psy_gap_5", "இடைவெளி: முழு திறப்பு", "fully parted open vulva"),
        )
    )
    val pussyHairDensityGroup = PromptChipGroup(
        id = "pussy_hair_density",
        title = "முடி அடர்த்தி",
        subtitle = "முடி அடர்த்தி (5 tags · Single Select · Long-press = photo)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_hd_1", "முடி: மிகக் குறைவு", "smooth shaved hairless mons"),
            PromptChipOption("psy_hd_2", "முடி: குறைவு", "sparse light pubic hair"),
            PromptChipOption("psy_hd_3", "முடி: நடுத்தர", "medium natural pubic hair"),
            PromptChipOption("psy_hd_4", "முடி: அடர்த்தி", "dense thick pubic hair"),
            PromptChipOption("psy_hd_5", "முடி: மிக அடர்த்தி", "very dense full pubic bush"),
        )
    )
    val pussyClitorisGroup = PromptChipGroup(
        id = "pussy_clitoris",
        title = "கிளிட்டோரிஸ்",
        subtitle = "கிளிட்டோரிஸ் (4 tags · Single Select · Long-press = photo)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_clit_hidden", "கிளிட்டோரிஸ்: மறைந்த", "hooded hidden clitoris"),
            PromptChipOption("psy_clit_small", "கிளிட்டோரிஸ்: சிறிய தெரிவு", "small peeking clitoris"),
            PromptChipOption("psy_clit_visible", "கிளிட்டோரிஸ்: தெளிவு", "clearly visible clitoris"),
            PromptChipOption("psy_clit_prominent", "கிளிட்டோரிஸ்: பெரிதாக நீட்டியது", "prominent protruding clitoris"),
        )
    )

    val pussyGroups = listOf(
        pussySizeGroup,
        pussyShapeGroup,
        pussyProtrusionGroup,
        pussyOpeningGroup,
        pussyHairDensityGroup,
        pussyClitorisGroup
    )

    val armsSizeGroup = PromptChipGroup(
        id = "arms_size",
        title = "கை பருமன்",
        subtitle = "கை பருமன் (மெல்லிய · நடுத்தர · பருத்த)",
        thumbnailAspectRatio = 0.78f,
        options = listOf(
            PromptChipOption("arm_sz_slim", "மெலிந்த கைகள்", "slim slender toned arms", drawableRes = R.drawable.arm_size_slim),
            PromptChipOption("arm_sz_medium", "நடுத்தர கைகள்", "average medium balanced arms", drawableRes = R.drawable.limbs_medium_balanced),
            PromptChipOption("arm_sz_full", "தடித்த கைகள்", "thick soft fuller chubby upper arms", drawableRes = R.drawable.arm_size_full)
        )
    )

    val thighsSizeGroup = PromptChipGroup(
        id = "thighs_size",
        title = "தொடை & கால் பருமன்",
        subtitle = "தொடை & கால் அளவு (மெல்லிய · நடுத்தர · தடித்த)",
        thumbnailAspectRatio = 0.72f,
        options = listOf(
            PromptChipOption("thigh_sz_slim", "மெலிந்த தொடைகள்", "slim slender long legs and thighs", drawableRes = R.drawable.thigh_size_slim),
            PromptChipOption("thigh_sz_medium", "சீரான கால்கள்", "average shapely toned thighs and legs", drawableRes = R.drawable.limbs_medium_balanced),
            PromptChipOption("thigh_sz_thick", "தடித்த வளைவு தொடைகள்", "thick curvy full shapely thighs and legs", drawableRes = R.drawable.thigh_size_thick)
        )
    )

    val eyesGroup = PromptChipGroup(
        id = "eye_shape",
        title = "கண் வடிவம்",
        subtitle = "கண் வடிவம் (8 வகைகள்)",
        thumbnailAspectRatio = 2.85f,
        fitFullImage = true,
        centerImage = true,
        columns = 2,
        options = listOf(
            PromptChipOption("eye_almond", "பாதாம் கண்கள்", "almond-shaped eyes", drawableRes = R.drawable.eye_almond),
            PromptChipOption("eye_siren", "கூர்மையான Siren கண்", "siren elongated lifted eyes", drawableRes = R.drawable.eye_siren),
            PromptChipOption("eye_hooded", "மூடிய இமை கண்", "hooded eyes", drawableRes = R.drawable.eye_hooded),
            PromptChipOption("eye_round", "வட்டக் கண்கள்", "big open round eyes", drawableRes = R.drawable.eye_round),
            PromptChipOption("eye_downturned", "கீழ் சாய்வு கண்", "soft downturned eyes", drawableRes = R.drawable.eye_downturned),
            PromptChipOption("eye_upturned", "மேல் சாய்வு கண்", "youthful upturned eyes", drawableRes = R.drawable.eye_upturned),
            PromptChipOption("eye_monolid", "ஒற்றை இமை கண்", "monolid eyes", drawableRes = R.drawable.eye_monolid),
            PromptChipOption("eye_deep_set", "ஆழமான கண்கள்", "deep-set expressive eyes", drawableRes = R.drawable.eye_deep_set)
        )
    )

    val eyeSizeGroup = PromptChipGroup(
        id = "eye_size",
        title = "கண் அளவு",
        subtitle = "கண் அளவு (சிறிய · நடுத்தர · பெரிய)",
        thumbnailAspectRatio = 1.65f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("eye_sz_small", "சிறிய கண்கள்", "small delicate narrow eyes", drawableRes = R.drawable.eye_size_small),
            PromptChipOption("eye_sz_medium", "நடுத்தர கண்கள்", "medium proportional balanced eyes", drawableRes = R.drawable.eye_size_medium),
            PromptChipOption("eye_sz_large", "பெரிய கண்கள்", "large wide expressive big eyes", drawableRes = R.drawable.eye_size_large)
        )
    )

    val noseGroup = PromptChipGroup(
        id = "nose_shape",
        title = "மூக்கு வடிவம்",
        subtitle = "மூக்கு வடிவம் (10 வகைகள்)",
        thumbnailAspectRatio = 0.78f,
        fitFullImage = false,
        options = listOf(
            PromptChipOption("nose_straight", "நேர் மூக்கு", "straight nose", drawableRes = R.drawable.nose_straight),
            PromptChipOption("nose_roman", "ரோமன் மூக்கு", "roman nose", drawableRes = R.drawable.nose_roman),
            PromptChipOption("nose_greek", "கிரேக்க மூக்கு", "greek straight bridge nose", drawableRes = R.drawable.nose_greek),
            PromptChipOption("nose_button", "பட்டன் சின்ன மூக்கு", "small button nose", drawableRes = R.drawable.nose_button),
            PromptChipOption("nose_wide", "அகன்ற மூக்கு", "wide nose", drawableRes = R.drawable.nose_wide),
            PromptChipOption("nose_narrow", "ஒல்லி மூக்கு", "narrow slender nose", drawableRes = R.drawable.nose_narrow),
            PromptChipOption("nose_upturned", "மேல் தூக்கிய மூக்கு", "upturned celestial nose", drawableRes = R.drawable.nose_upturned),
            PromptChipOption("nose_aquiline", "வளைந்த நுனி மூக்கு", "aquiline curved nose", drawableRes = R.drawable.nose_aquiline),
            PromptChipOption("nose_bulbous", "உருண்டை நுனி மூக்கு", "soft bulbous nose", drawableRes = R.drawable.nose_bulbous),
            PromptChipOption("nose_round", "வட்ட மூக்கு", "rounded tip nose", drawableRes = R.drawable.nose_round)
        )
    )

    val noseSizeGroup = PromptChipGroup(
        id = "nose_size",
        title = "மூக்கு அளவு",
        subtitle = "மூக்கு அளவு (மெல்லிய · நடுத்தர · அகன்ற)",
        thumbnailAspectRatio = 1.15f,
        options = listOf(
            PromptChipOption("nose_sz_small", "மெல்லிய சின்ன மூக்கு", "small petite delicate thin nose", drawableRes = R.drawable.nose_size_small),
            PromptChipOption("nose_sz_medium", "சாதாரண மூக்கு", "average proportional balanced nose", drawableRes = R.drawable.nose_size_medium),
            PromptChipOption("nose_sz_wide", "அகன்ற பெரிய மூக்கு", "broad wider fuller nose", drawableRes = R.drawable.nose_size_wide)
        )
    )

    val lipsGroup = PromptChipGroup(
        id = "lip_shape",
        title = "உதடு அமைப்பு",
        subtitle = "உதட்டின் வடிவம் (14 வகைகள்)",
        thumbnailAspectRatio = 1.25f,
        fitFullImage = false,
        options = listOf(
            PromptChipOption("lip_natural", "இயற்கை உதடு", "natural balanced lips", drawableRes = R.drawable.lip_natural),
            PromptChipOption("lip_full", "நிறைவான உதடு", "full plump thick lips", drawableRes = R.drawable.lip_full),
            PromptChipOption("lip_thin", "மெல்லிய உதடு", "thin delicate lips", drawableRes = R.drawable.lip_thin),
            PromptChipOption("lip_heart", "இதய வடிவ உதடு", "heart-shaped lips", drawableRes = R.drawable.lip_heart),
            PromptChipOption("lip_round", "வட்ட உதடு", "round soft lips", drawableRes = R.drawable.lip_round),
            PromptChipOption("lip_oval", "நீள்வட்ட உதடு", "oval smooth lips", drawableRes = R.drawable.lip_oval),
            PromptChipOption("lip_bow", "வில் வடிவ உதடு", "defined cupid bow lips", drawableRes = R.drawable.lip_bow),
            PromptChipOption("lip_downturned", "கீழ் சாய்வு உதடு", "slightly downturned lips", drawableRes = R.drawable.lip_downturned),
            PromptChipOption("lip_upturned", "மேல் சாய்வு உதடு", "upturned smiling lips", drawableRes = R.drawable.lip_upturned),
            PromptChipOption("lip_thin_upper", "மெல்லிய மேல் உதடு", "thin upper lip with full lower lip", drawableRes = R.drawable.lip_thin_upper),
            PromptChipOption("lip_thick_upper", "தடித்த மேல் உதடு", "thick upper lip with thin lower lip", drawableRes = R.drawable.lip_thick_upper),
            PromptChipOption("lip_both_thin", "இரு உதடும் மெல்லிய", "both lips thin", drawableRes = R.drawable.lip_both_thin),
            PromptChipOption("lip_asymmetrical", "சீரற்ற உதடு", "natural asymmetrical lips", drawableRes = R.drawable.lip_asymmetrical),
            PromptChipOption("lip_large_upper", "பெரிய மேல் உதடு", "full heavy upper lip and small lower lip", drawableRes = R.drawable.lip_large_upper)
        )
    )

    val mouthTeethGroup = PromptChipGroup(
        id = "mouth_teeth",
        title = "பற்கள் & கடிப்பு",
        subtitle = "பற்கள் மற்றும் தாடை அமைப்பு",
        thumbnailAspectRatio = 2.15f,
        fitFullImage = true,
        centerImage = true,
        columns = 2,
        options = listOf(
            PromptChipOption("mouth_normal_teeth", "சீரான பற்கள்", "neat straight teeth natural smile", drawableRes = R.drawable.mouth_normal_teeth),
            PromptChipOption("mouth_protruding", "முன் துருத்திய பல்", "slightly protruding front teeth", drawableRes = R.drawable.mouth_protruding),
            PromptChipOption("mouth_crowded", "நெருக்கமான பற்கள்", "natural slightly crowded teeth", drawableRes = R.drawable.mouth_crowded),
            PromptChipOption("mouth_gapped", "இடைவெளி பற்கள்", "cute front teeth gap diastema", drawableRes = R.drawable.mouth_gapped),
            PromptChipOption("mouth_overbite", "மேல் கடிப்பு", "subtle overbite smile", drawableRes = R.drawable.mouth_overbite),
            PromptChipOption("mouth_underbite", "கீழ் கடிப்பு", "subtle underbite jaw", drawableRes = R.drawable.mouth_underbite),
            PromptChipOption("mouth_open_bite", "திறந்த கடிப்பு", "slightly parted open mouth smile", drawableRes = R.drawable.mouth_open_bite),
            PromptChipOption("mouth_deep_bite", "ஆழ கடிப்பு", "closed deep bite smile", drawableRes = R.drawable.mouth_deep_bite),
            PromptChipOption("mouth_small", "சிறிய வாய்", "small petite closed mouth", drawableRes = R.drawable.mouth_small),
            PromptChipOption("mouth_large", "பெரிய வாய்", "wide broad radiant smile", drawableRes = R.drawable.mouth_large)
        )
    )

    val mouthPoseGroup = PromptChipGroup(
        id = "mouth_pose",
        title = "வாய் பாவனை",
        subtitle = "வாய் மற்றும் சிரிப்பு பாவனை",
        thumbnailAspectRatio = 1.15f,
        fitFullImage = false,
        options = listOf(
            PromptChipOption("mouth_pose_playful", "விளையாட்டு நாக்கு", "playful parted lips with tongue tip at corner", drawableRes = R.drawable.mouth_pose_playful_tongue),
            PromptChipOption("mouth_pose_bright", "பிரகாச சிரிப்பு", "bright red lipstick toothy smile", drawableRes = R.drawable.mouth_pose_bright_smile),
            PromptChipOption("mouth_pose_cheeky", "குறும்பு சிரிப்பு", "cheeky open smile touching tongue behind teeth", drawableRes = R.drawable.mouth_pose_cheeky_smile),
            PromptChipOption("mouth_pose_soft", "மென் புன்னகை", "sweet natural toothy smile", drawableRes = R.drawable.mouth_pose_soft_smile)
        )
    )

    val tongueShapeGroup = PromptChipGroup(
        id = "tongue_shape",
        title = "நாக்கு வடிவம்",
        subtitle = "நாக்கின் வடிவம் (6 வகைகள்)",
        thumbnailAspectRatio = 0.92f,
        options = listOf(
            PromptChipOption("tongue_u", "U-வடிவம்", "U-shaped tongue out", drawableRes = R.drawable.tongue_u_shaped),
            PromptChipOption("tongue_v", "V-வடிவம்", "V-shaped pointed tongue out", drawableRes = R.drawable.tongue_v_shaped),
            PromptChipOption("tongue_flat", "தட்டையான", "flat wide tongue out", drawableRes = R.drawable.tongue_flat),
            PromptChipOption("tongue_rounded", "உருண்டையான", "rounded cylindrical tongue out", drawableRes = R.drawable.tongue_rounded),
            PromptChipOption("tongue_pointed", "கூர்மையான", "sharply pointed tongue out", drawableRes = R.drawable.tongue_pointed),
            PromptChipOption("tongue_broad", "அகன்ற", "broad full tongue out", drawableRes = R.drawable.tongue_broad)
        )
    )

    val tongueThicknessGroup = PromptChipGroup(
        id = "tongue_thickness",
        title = "நாக்கு தடிமன்",
        subtitle = "நாக்கின் தடிமன்",
        thumbnailAspectRatio = 1.25f,
        options = listOf(
            PromptChipOption("tongue_thin", "மெல்லிய", "thin delicate tongue", drawableRes = R.drawable.tongue_thin),
            PromptChipOption("tongue_normal", "சாதாரண", "normal thickness tongue", drawableRes = R.drawable.tongue_normal),
            PromptChipOption("tongue_thick", "தடித்த", "thick fleshy tongue", drawableRes = R.drawable.tongue_thick),
            PromptChipOption("tongue_very_thick", "மிகத் தடித்த", "very thick full tongue", drawableRes = R.drawable.tongue_very_thick)
        )
    )

    val tongueLengthGroup = PromptChipGroup(
        id = "tongue_length",
        title = "நாக்கு நீளம்",
        subtitle = "நாக்கின் நீளம்",
        thumbnailAspectRatio = 1.0f,
        options = listOf(
            PromptChipOption("tongue_short", "குட்டையான", "short tongue sticking out", drawableRes = R.drawable.tongue_short),
            PromptChipOption("tongue_avg_len", "நடுத்தர", "average length tongue sticking out", drawableRes = R.drawable.tongue_avg_len),
            PromptChipOption("tongue_long", "நீளமான", "long tongue sticking out", drawableRes = R.drawable.tongue_long)
        )
    )

    val tongueTipGroup = PromptChipGroup(
        id = "tongue_tip",
        title = "நாக்கு நுனி",
        subtitle = "நாக்கின் நுனி வடிவம்",
        thumbnailAspectRatio = 0.85f,
        options = listOf(
            PromptChipOption("tongue_tip_rounded", "உருண்டை நுனி", "rounded tongue tip", drawableRes = R.drawable.tongue_tip_rounded),
            PromptChipOption("tongue_tip_pointed", "கூர்மை நுனி", "pointed tongue tip", drawableRes = R.drawable.tongue_tip_pointed),
            PromptChipOption("tongue_tip_square", "சதுர நுனி", "square tongue tip", drawableRes = R.drawable.tongue_tip_square),
            PromptChipOption("tongue_tip_bifid", "இரட்டை நுனி", "cleft bifid tongue tip", drawableRes = R.drawable.tongue_tip_bifid),
            PromptChipOption("tongue_tip_flat", "தட்டை நுனி", "flat straight tongue tip", drawableRes = R.drawable.tongue_tip_flat)
        )
    )

    val tongueVarGroup = PromptChipGroup(
        id = "tongue_variations",
        title = "நாக்கு வகைகள்",
        subtitle = "நாக்கின் தனித்தன்மை",
        thumbnailAspectRatio = 1.05f,
        options = listOf(
            PromptChipOption("tongue_curled", "சுருண்ட நாக்கு", "rolled curled tongue", drawableRes = R.drawable.tongue_curled),
            PromptChipOption("tongue_heart", "இதய வடிவ நாக்கு", "heart-shaped tongue", drawableRes = R.drawable.tongue_heart),
            PromptChipOption("tongue_spoon", "கரண்டி வடிவம்", "cupped spoon-shaped tongue", drawableRes = R.drawable.tongue_spoon),
            PromptChipOption("tongue_grooved", "பள்ளமான நாக்கு", "center grooved tongue texture", drawableRes = R.drawable.tongue_grooved),
            PromptChipOption("tongue_fissured", "வரி நாக்கு", "fissured textured tongue", drawableRes = R.drawable.tongue_fissured),
            PromptChipOption("tongue_undulating", "அலை வடிவம்", "wavy undulating tongue", drawableRes = R.drawable.tongue_undulating)
        )
    )

    val faceShapeGroup = PromptChipGroup(
        id = "face_shape",
        title = "முக வடிவம்",
        subtitle = "முகத்தின் வடிவம் (6 வகைகள்)",
        thumbnailAspectRatio = 0.80f,
        options = listOf(
            PromptChipOption("face_oval", "நீள்வட்டம் (Oval)", "oval face shape", drawableRes = R.drawable.face_oval),
            PromptChipOption("face_round", "வட்ட முகம்", "round soft face shape", drawableRes = R.drawable.face_round),
            PromptChipOption("face_square", "சதுர முகம்", "square sculpted face shape", drawableRes = R.drawable.face_square),
            PromptChipOption("face_heart", "இதய முகம்", "heart-shaped face", drawableRes = R.drawable.face_heart),
            PromptChipOption("face_diamond", "வைர முகம்", "diamond cheekbones face shape", drawableRes = R.drawable.face_diamond),
            PromptChipOption("face_long", "நீள முகம்", "long slender face shape", drawableRes = R.drawable.face_long)
        )
    )

    val faceCheekFullnessGroup = PromptChipGroup(
        id = "face_cheek_fullness",
        title = "கன்னம் நிறைவு",
        subtitle = "கன்னத்தின் நிறைவு (மெல்லிய → சதைப்பற்று)",
        thumbnailAspectRatio = 0.86f,
        options = listOf(
            PromptChipOption("chk_f_hollow", "ஒட்டிய கன்னம்", "hollow lean cheeks", drawableRes = R.drawable.cheek_full_hollow),
            PromptChipOption("chk_f_moderate", "மிதமான கன்னம்", "moderate softly filled cheeks", drawableRes = R.drawable.cheek_full_moderate),
            PromptChipOption("chk_f_chubby", "கொழுகொழு கன்னம்", "cute full chubby cheeks", drawableRes = R.drawable.cheek_full_chubby),
            PromptChipOption("chk_f_plump", "மிக நிறைவான கன்னம்", "very full plump soft rounded cheeks", drawableRes = R.drawable.cheek_full_plump)
        )
    )

    val faceCheekSideGroup = PromptChipGroup(
        id = "face_cheek_side",
        title = "பக்க கன்னம்",
        subtitle = "பக்கவாட்டு கன்ன அமைப்பு",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("chk_s_hollow", "ஒட்டிய பக்கவாட்டு", "hollow side cheek contour", drawableRes = R.drawable.cheek_side_hollow),
            PromptChipOption("chk_s_mild", "லேசான நிறைவு", "mild side cheek fullness", drawableRes = R.drawable.cheek_side_mild),
            PromptChipOption("chk_s_balanced", "சீரான பக்கவாட்டு", "well balanced side cheek and jaw", drawableRes = R.drawable.cheek_side_balanced),
            PromptChipOption("chk_s_chubby", "உப்பிய பக்கவாட்டு", "full soft rounded side cheek profile", drawableRes = R.drawable.cheek_side_chubby)
        )
    )

    val faceCheekGroup = PromptChipGroup(
        id = "face_cheeks",
        title = "கன்னம் அமைப்பு",
        subtitle = "கன்னத்தின் அமைப்பு",
        thumbnailAspectRatio = 0.92f,
        options = listOf(
            PromptChipOption("face_cheek_hollow", "உள் வாங்கிய கன்னம்", "hollow sculpted cheeks", drawableRes = R.drawable.face_cheek_hollow),
            PromptChipOption("face_cheek_normal", "சாதாரண கன்னம்", "balanced natural cheeks", drawableRes = R.drawable.face_cheek_normal),
            PromptChipOption("face_cheek_full", "நிறைவான கன்னம்", "soft full cheeks", drawableRes = R.drawable.face_cheek_full),
            PromptChipOption("face_cheek_chubby", "சிவந்த கொழு கன்னம்", "cute chubby rosy cheeks", drawableRes = R.drawable.face_cheek_chubby)
        )
    )

    val faceJawGroup = PromptChipGroup(
        id = "face_jaw",
        title = "தாடை & முகவாய்",
        subtitle = "தாடை அமைப்பு",
        thumbnailAspectRatio = 1.05f,
        options = listOf(
            PromptChipOption("face_jaw_narrow", "மெல்லிய தாடை", "narrow slender jawline", drawableRes = R.drawable.face_jaw_narrow),
            PromptChipOption("face_jaw_average", "சாதாரண தாடை", "balanced jawline", drawableRes = R.drawable.face_jaw_average),
            PromptChipOption("face_jaw_wide", "அகன்ற தாடை", "wide strong jawline", drawableRes = R.drawable.face_jaw_wide),
            PromptChipOption("face_small_jaw", "சிறிய முகவாய்", "soft small recessed chin", drawableRes = R.drawable.face_small_jaw),
            PromptChipOption("face_defined_jaw", "கூர்மையான தாடை", "sharp defined jawline and chin", drawableRes = R.drawable.face_defined_jaw)
        )
    )

    val faceOverallGroup = PromptChipGroup(
        id = "face_overall",
        title = "மொத்த முக தோற்றம்",
        subtitle = "முகத்தின் ஒட்டுமொத்த தோற்றம்",
        thumbnailAspectRatio = 1.25f,
        options = listOf(
            PromptChipOption("face_look_slim", "மெலிந்த முகத் தோற்றம்", "slim lean face", drawableRes = R.drawable.face_look_slim),
            PromptChipOption("face_look_balanced", "சீரான முகத் தோற்றம்", "balanced proportionate face", drawableRes = R.drawable.face_look_balanced),
            PromptChipOption("face_look_plump", "பூரண முகத் தோற்றம்", "soft plump youthful face", drawableRes = R.drawable.face_look_plump)
        )
    )

    val shoulderStructureGroup = PromptChipGroup(
        id = "sh_structure",
        title = "தோள்பட்டை அமைப்பு",
        subtitle = "தோள்பட்டை கட்டமைப்பு",
        thumbnailAspectRatio = 0.90f,
        options = listOf(
            PromptChipOption("sh_narrow", "குறுகிய தோள்", "narrow shoulders", drawableRes = R.drawable.sh_narrow),
            PromptChipOption("sh_average", "சாதாரண தோள்", "average balanced shoulders", drawableRes = R.drawable.sh_average),
            PromptChipOption("sh_broad", "அகன்ற தோள்", "broad shoulders", drawableRes = R.drawable.sh_broad),
            PromptChipOption("sh_sloped", "சாய்வான தோள்", "sloped graceful shoulders", drawableRes = R.drawable.sh_sloped),
            PromptChipOption("sh_square", "சதுர தோள்", "square structured shoulders", drawableRes = R.drawable.sh_square)
        )
    )

    val shoulderSizeGroup = PromptChipGroup(
        id = "sh_size",
        title = "தோள் அளவு",
        subtitle = "தோள்களின் அளவு",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("sh_size_slim", "மெலிந்த", "slim delicate shoulders", drawableRes = R.drawable.sh_size_slim),
            PromptChipOption("sh_size_medium", "நடுத்தர", "medium shoulders", drawableRes = R.drawable.sh_size_medium),
            PromptChipOption("sh_size_heavy", "பருத்த", "heavy fuller shoulders", drawableRes = R.drawable.sh_size_heavy)
        )
    )

    val shoulderShapeGroup = PromptChipGroup(
        id = "sh_shape",
        title = "தோள் வடிவம்",
        subtitle = "தோள்களின் வடிவம்",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("sh_shape_round", "உருண்டை", "rounded smooth shoulders", drawableRes = R.drawable.sh_shape_round),
            PromptChipOption("sh_shape_angular", "கோண வடிவம்", "angular defined shoulders", drawableRes = R.drawable.sh_shape_angular),
            PromptChipOption("sh_shape_flat", "தட்டை", "flat straight shoulders", drawableRes = R.drawable.sh_shape_flat)
        )
    )

    val shoulderSideGroup = PromptChipGroup(
        id = "sh_side",
        title = "பக்க தோள்பட்டை",
        subtitle = "பக்கவாட்டு தோற்றம்",
        thumbnailAspectRatio = 1.0f,
        options = listOf(
            PromptChipOption("sh_side_sloped", "சாய்வு பக்கம்", "sloped posture shoulders", drawableRes = R.drawable.sh_side_sloped),
            PromptChipOption("sh_side_straight", "நேர் பக்கம்", "straight upright shoulders", drawableRes = R.drawable.sh_side_straight),
            PromptChipOption("sh_side_high", "உயர்ந்த பக்கம்", "high squared posture shoulders", drawableRes = R.drawable.sh_side_high)
        )
    )

    val shoulderWidthGroup = PromptChipGroup(
        id = "sh_width",
        title = "தோள் அகலம்",
        subtitle = "தோள்களின் அகலம்",
        thumbnailAspectRatio = 1.0f,
        options = listOf(
            PromptChipOption("sh_width_narrow", "குறுகிய அகலம்", "narrow upper back shoulders", drawableRes = R.drawable.sh_width_narrow),
            PromptChipOption("sh_width_average", "சாதாரண அகலம்", "average upper back shoulders", drawableRes = R.drawable.sh_width_average),
            PromptChipOption("sh_width_wide", "விரிந்த அகலம்", "wide upper back shoulders", drawableRes = R.drawable.sh_width_wide)
        )
    )

    val shoulderFeatGroup = PromptChipGroup(
        id = "sh_features",
        title = "தோள் அம்சம்",
        subtitle = "தனித்துவ அம்சங்கள்",
        thumbnailAspectRatio = 1.25f,
        options = listOf(
            PromptChipOption("sh_feat_soft", "மென்மையான", "soft smooth shoulders", drawableRes = R.drawable.sh_feat_soft),
            PromptChipOption("sh_feat_toned", "உறுதியான", "toned athletic shoulders", drawableRes = R.drawable.sh_feat_toned),
            PromptChipOption("sh_feat_bony", "எலும்பு தோற்றம்", "visible collarbone slender shoulders", drawableRes = R.drawable.sh_feat_bony),
            PromptChipOption("sh_feat_full", "நிறைவான", "full plump shoulders", drawableRes = R.drawable.sh_feat_full)
        )
    )

    val bustSizeGroup = PromptChipGroup(
        id = "bust_size",
        title = "மார்பக அளவு",
        subtitle = "மார்பக அளவுகள் (6 வகைகள் · Single Select)",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("bust_size_xs", "மிகச் சிறிய (XS)", "extra small flat chest", drawableRes = R.drawable.bust_size_xs),
            PromptChipOption("bust_size_s", "சிறிய (S)", "small modest breasts", drawableRes = R.drawable.bust_size_s),
            PromptChipOption("bust_size_avg", "நடுத்தரம் (M)", "medium proportionate breasts", drawableRes = R.drawable.bust_size_avg),
            PromptChipOption("bust_size_l", "பெரிய (L)", "large full breasts", drawableRes = R.drawable.bust_size_l),
            PromptChipOption("bust_size_xl", "மிகப் பெரிய (XL)", "extra large heavy breasts", drawableRes = R.drawable.bust_size_xl),
            PromptChipOption("bust_size_xxl", "மிக அதிகம் (XXL)", "very large voluptuous breasts", drawableRes = R.drawable.bust_size_xxl)
        )
    )

    val bustShapeGroup = PromptChipGroup(
        id = "bust_shape",
        title = "மார்பக வடிவம்",
        subtitle = "மார்பக அமைப்புகள் (6 வடிவங்கள் · Single Select)",
        thumbnailAspectRatio = 1.02f,
        options = listOf(
            PromptChipOption("bust_shape_round", "உருண்டை", "round bust shape", drawableRes = R.drawable.bust_shape_round),
            PromptChipOption("bust_shape_teardrop", "நீர்த்துளி", "teardrop bust shape", drawableRes = R.drawable.bust_shape_teardrop),
            PromptChipOption("bust_shape_symmetric", "சமச்சீர்", "symmetric balanced bust", drawableRes = R.drawable.bust_shape_symmetric),
            PromptChipOption("bust_shape_side_set", "பக்கவாட்டு", "wide side-set bust", drawableRes = R.drawable.bust_shape_side_set),
            PromptChipOption("bust_shape_upward", "மேல் நோக்கிய", "upward perky bust", drawableRes = R.drawable.bust_shape_upward),
            PromptChipOption("bust_shape_ptosis", "இயல்பு சாய்வு", "relaxed downward-sloping bust", drawableRes = R.drawable.bust_shape_ptosis)
        )
    )

    val bustStructureGroup = PromptChipGroup(
        id = "bust_structure",
        title = "மார்பக கட்டமைப்பு",
        subtitle = "மார்பக கட்டமைப்பு (4 வகைகள் · Single Select)",
        thumbnailAspectRatio = 1.02f,
        options = listOf(
            PromptChipOption("bust_struct_firm", "உறுதியான", "firm lifted bust", drawableRes = R.drawable.bust_struct_firm),
            PromptChipOption("bust_struct_soft", "மென்மையான", "soft natural bust", drawableRes = R.drawable.bust_struct_soft),
            PromptChipOption("bust_struct_dense", "அடர்த்தியான", "dense shapely bust", drawableRes = R.drawable.bust_struct_dense),
            PromptChipOption("bust_struct_fatty", "சதைப்பற்று", "plush soft bust", drawableRes = R.drawable.bust_struct_fatty)
        )
    )

    val bustFullnessGroup = PromptChipGroup(
        id = "bust_fullness",
        title = "மார்பக நிறைவு",
        subtitle = "மார்பக பூர்த்தி நிலை (3 நிலைகள் · Single Select)",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("bust_full_less", "குறைவான நிறைவு", "subtle upper bust fullness", drawableRes = R.drawable.bust_full_less),
            PromptChipOption("bust_full_moderate", "மிதமான நிறைவு", "moderate bust fullness", drawableRes = R.drawable.bust_full_moderate),
            PromptChipOption("bust_full_full", "முழு நிறைவு", "full upper bust", drawableRes = R.drawable.bust_full_full)
        )
    )

    val bustVarGroup = PromptChipGroup(
        id = "bust_variations",
        title = "மார்பக வகைகள்",
        subtitle = "மார்பக நிலை & அகலம் (3 வகைகள் · Single Select)",
        thumbnailAspectRatio = 0.98f,
        options = listOf(
            PromptChipOption("bust_var_high_set", "உயர் நிலை", "high-set bust", drawableRes = R.drawable.bust_var_high_set),
            PromptChipOption("bust_var_low_set", "தாழ் நிலை", "low-set bust", drawableRes = R.drawable.bust_var_low_set),
            PromptChipOption("bust_var_wide_base", "அகன்ற அடிப்பகுதி", "wide-base bust", drawableRes = R.drawable.bust_var_wide_base)
        )
    )

    val bustNippleSizeGroup = PromptChipGroup(
        id = "bust_nipple_size",
        title = "காம்பு & அளவு",
        subtitle = "காம்பு அளவு & நிலை (6 photo cards · Single Select)",
        thumbnailAspectRatio = 1.0f,
        fitFullImage = false,
        centerImage = true,
        options = listOf(
            PromptChipOption("nip_tiny", "மிகச் சிறிய காம்பு", "tiny petite nipples", info = "மிகச் சிறிய மென்மையான காம்பு", drawableRes = R.drawable.nip_tiny),
            PromptChipOption("nip_small", "சிறிய காம்பு", "small delicate nipples", info = "சிறிய இயல்பான காம்பு", drawableRes = R.drawable.nip_small),
            PromptChipOption("nip_medium", "நடுத்தர காம்பு", "medium natural nipples", info = "நடுத்தர அளவு காம்பு", drawableRes = R.drawable.nip_medium),
            PromptChipOption("nip_large", "பெரிய / நீண்ட காம்பு", "large prominent protruding nipples", info = "பெரியதாக வெளியே நீட்டிய காம்பு", drawableRes = R.drawable.nip_large),
            PromptChipOption("nip_puffy", "விரைத்த / உப்பிய காம்பு", "hard erect puffy nipples", info = "விரைத்த மற்றும் உப்பிய காம்பு", drawableRes = R.drawable.nip_puffy),
            PromptChipOption("nip_flat", "தட்டையான / உள்வாங்கிய", "flat inverted nipples", info = "தட்டையான அல்லது உள்வாங்கிய காம்பு", drawableRes = R.drawable.nip_flat)
        )
    )

    val bustAreolaSizeGroup = PromptChipGroup(
        id = "bust_areola_size",
        title = "காம்பு வட்ட அளவு",
        subtitle = "காம்பைச் சுற்றிய வட்ட அளவு (5 photo cards · Single Select)",
        thumbnailAspectRatio = 1.0f,
        fitFullImage = false,
        centerImage = true,
        options = listOf(
            PromptChipOption("areola_tiny", "மிகச் சிறிய வட்டம்", "tiny narrow areolas", info = "மிகக் குறுகிய காம்பு வட்டம்", drawableRes = R.drawable.areola_tiny),
            PromptChipOption("areola_small", "சிறிய வட்டம்", "small compact areolas", info = "சிறிய அளவு காம்பு வட்டம்", drawableRes = R.drawable.areola_small),
            PromptChipOption("areola_medium", "நடுத்தர வட்டம்", "medium balanced areolas", info = "சீரான நடுத்தர வட்டம்", drawableRes = R.drawable.areola_medium),
            PromptChipOption("areola_large", "பெரிய வட்டம்", "large wide areolas", info = "பெரிய அகன்ற காம்பு வட்டம்", drawableRes = R.drawable.areola_large),
            PromptChipOption("areola_xlarge", "மிகப் பெரிய வட்டம்", "very large wide puffy areolas", info = "மிகப் பெரிய சதைப்பற்று வட்டம்", drawableRes = R.drawable.areola_xlarge)
        )
    )

    val bustAreolaColourGroup = PromptChipGroup(
        id = "bust_areola_colour",
        title = "காம்பு & வட்ட நிறம்",
        subtitle = "காம்பு & வட்ட நிறம் (8 shades · Single Select)",
        thumbnailAspectRatio = 1.0f,
        fitFullImage = false,
        centerImage = true,
        options = listOf(
            PromptChipOption("areola_col_light_pink", "இளஞ்சிவப்பு", "light pink nipples and areolas", swatchColors = listOf(0xFFF4B6C2), drawableRes = R.drawable.areola_col_light_pink),
            PromptChipOption("areola_col_rosy_pink", "ரோஸ் பிங்க்", "rosy pink nipples and areolas", swatchColors = listOf(0xFFE07A8C), drawableRes = R.drawable.areola_col_rosy_pink),
            PromptChipOption("areola_col_peach", "பீச் / இளம்பழுப்பு", "peach tan nipples and areolas", swatchColors = listOf(0xFFD89A7C), drawableRes = R.drawable.areola_col_peach),
            PromptChipOption("areola_col_light_brown", "வெளிர் பழுப்பு", "light brown nipples and areolas", swatchColors = listOf(0xFFB57C58), drawableRes = R.drawable.areola_col_light_brown),
            PromptChipOption("areola_col_med_brown", "நடுத்தர பழுப்பு", "medium brown nipples and areolas", swatchColors = listOf(0xFF8C5338), drawableRes = R.drawable.areola_col_med_brown),
            PromptChipOption("areola_col_dark_brown", "அடர் பழுப்பு", "dark brown nipples and areolas", swatchColors = listOf(0xFF5D3422), drawableRes = R.drawable.areola_col_dark_brown),
            PromptChipOption("areola_col_black", "கருப்பு", "black dark-toned nipples and areolas", swatchColors = listOf(0xFF33221D), drawableRes = R.drawable.areola_col_black),
            PromptChipOption("areola_col_dark_black", "அடர் கருப்பு", "deep dark black nipples and areolas", swatchColors = listOf(0xFF1A110E), drawableRes = R.drawable.areola_col_dark_black)
        )
    )

    val bustVeinsGroup = PromptChipGroup(
        id = "bust_veins",
        title = "மார்பக ரேகைகள்",
        subtitle = "காம்பு மேல் & மார்பக நரம்பு ரேகைகள் (5 photo cards · Single Select)",
        thumbnailAspectRatio = 1.0f,
        fitFullImage = false,
        centerImage = true,
        options = listOf(
            PromptChipOption("bust_veins_none", "இல்லை", "smooth veinless breast skin", info = "நரம்பு ரேகைகள் இல்லாத சருமம்", drawableRes = R.drawable.bust_veins_none),
            PromptChipOption("bust_veins_slight", "குறைவு", "faint subtle veins on breasts", info = "மிக மெல்லிய ரேகைகள்", drawableRes = R.drawable.bust_veins_slight),
            PromptChipOption("bust_veins_medium", "நடுத்தர", "moderate visible veins on breasts", info = "மிதமாகத் தெரியும் ரேகைகள்", drawableRes = R.drawable.bust_veins_medium),
            PromptChipOption("bust_veins_high", "அதிகம்", "prominent visible veins on breasts", info = "தெளிவாகத் தெரியும் நரம்பு ரேகைகள்", drawableRes = R.drawable.bust_veins_high),
            PromptChipOption("bust_veins_extreme", "மிக அதிகம்", "very prominent dense veins across breasts", info = "மிக அடர்த்தியாகத் தெரியும் ரேகைகள்", drawableRes = R.drawable.bust_veins_extreme)
        )
    )
}
