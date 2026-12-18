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
    val pussyOuterColourGroup = PromptChipGroup(
        id = "pussy_outer_colour",
        title = "வெளி உதடு நிறம்",
        subtitle = "வெளி உதடு நிறம் (8 photo cards · Single Select)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_ocol_pale", "மிக வெளிர் நிறம்", "very pale fair outer labia skin tone", info = "மிக வெளிர் சரும நிறம்", drawableRes = R.drawable.psy_ocol_pale),
            PromptChipOption("psy_ocol_pink", "இளஞ்சிவப்பு பீச்", "soft rosy peach outer labia", info = "மென்மையான இளஞ்சிவப்பு பீச் நிறம்", drawableRes = R.drawable.psy_ocol_pink),
            PromptChipOption("psy_ocol_wheat", "இளம்பழுப்பு", "warm light brown wheatish outer labia", info = "இயல்பான கோதுமை இளம்பழுப்பு", drawableRes = R.drawable.psy_ocol_wheat),
            PromptChipOption("psy_ocol_rosy_tan", "ரோஸ் பழுப்பு", "warm rosy tanned outer labia", info = "ரோஸ் கலந்த பழுப்பு நிறம்", drawableRes = R.drawable.psy_ocol_rosy_tan),
            PromptChipOption("psy_ocol_twotone", "இரு நிறம் (Two-tone)", "two-tone darker outer labia with pink inner center", info = "வெளிப்பகுதி அடர்த்தியும் உள் பகுதி இளஞ்சிவப்பும்", drawableRes = R.drawable.psy_ocol_twotone),
            PromptChipOption("psy_ocol_med_brown", "நடுத்தர பழுப்பு", "medium brown pigmented outer labia", info = "நடுத்தர பழுப்பு நிறம்", drawableRes = R.drawable.psy_ocol_med_brown),
            PromptChipOption("psy_ocol_deep_brown", "அடர் பழுப்பு", "deep chocolate brown outer labia", info = "அடர் சாக்லேட் பழுப்பு நிறம்", drawableRes = R.drawable.psy_ocol_deep_brown),
            PromptChipOption("psy_ocol_ebony", "அடர் கருப்பு", "deep dark ebony outer labia", info = "அடர் கருப்பு நிறம்", drawableRes = R.drawable.psy_ocol_ebony)
        )
    )
    val pussyInnerColourGroup = PromptChipGroup(
        id = "pussy_inner_colour",
        title = "உள் உதடு நிறம்",
        subtitle = "உள் உதடு நிறம் (6 photo cards · Single Select)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_icol_bright_pink", "இளஞ்சிவப்பு", "bright rosy pink inner labia petals", info = "தெளிவான இளஞ்சிவப்பு உள் இதழ்கள்", drawableRes = R.drawable.psy_icol_bright_pink),
            PromptChipOption("psy_icol_peach_pink", "பீச் இளஞ்சிவப்பு", "soft peach pink inner labia", info = "மென்மையான பீச் இளஞ்சிவப்பு", drawableRes = R.drawable.psy_icol_peach_pink),
            PromptChipOption("psy_icol_cherry_red", "அடர் சிவப்பு-பிங்க்", "deep cherry red-pink flushed inner labia", info = "அடர் சிவப்பு கலந்த பிங்க் இதழ்கள்", drawableRes = R.drawable.psy_icol_cherry_red),
            PromptChipOption("psy_icol_mauve", "ஊதா பழுப்பு", "mauve purplish-brown tipped inner labia", info = "ஊதா கலந்த பழுப்பு ஓரங்கள்", drawableRes = R.drawable.psy_icol_mauve),
            PromptChipOption("psy_icol_plum", "பழுப்பு ஊதா", "muted dark plum brown inner labia", info = "அடர் பழுப்பு ஊதா இதழ்கள்", drawableRes = R.drawable.psy_icol_plum),
            PromptChipOption("psy_icol_dark_charcoal", "அடர் கருப்பு-பழுப்பு", "dark charcoal-brown pigmented inner labia", info = "அடர் கருப்பு-பழுப்பு உள் இதழ்கள்", drawableRes = R.drawable.psy_icol_dark_charcoal)
        )
    )
    val pussyProtrusionGroup = PromptChipGroup(
        id = "pussy_protrusion",
        title = "வெளித்தள்ளல்",
        subtitle = "வெளித்தள்ளல் (5 photo cards · Single Select)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_shp_prot_tucked", "உள்ளடங்கிய / மறைவு", "tucked recessed inner labia", info = "உள்ளே மறைந்த அமைப்பு", drawableRes = R.drawable.psy_prot_tucked),
            PromptChipOption("psy_shp_prot_slight", "வெளித்தள்ளல்: லேசான", "slight inner labia protrusion", info = "சிறிய அளவில் வெளியே தெரியும்", drawableRes = R.drawable.psy_prot_slight),
            PromptChipOption("psy_shp_prot_clear", "வெளித்தள்ளல்: தெளிவு", "visible parted protruding inner labia", info = "தெளிவாகத் தெரியும் உள் இதழ்கள்", drawableRes = R.drawable.psy_prot_open),
            PromptChipOption("psy_shp_prot_long", "வெளித்தள்ளல்: நீண்ட", "long thin dangling inner labia", info = "நீண்ட மெல்லிய தொங்கல்", drawableRes = R.drawable.psy_prot_long),
            PromptChipOption("psy_shp_prot_verylong", "வெளித்தள்ளல்: மிக நீண்ட", "very long large pendulous hanging inner labia", info = "பெரியதாகத் தொங்கும் உள் இதழ்கள்", drawableRes = R.drawable.psy_prot_verylong)
        )
    )
    val pussyOpeningGroup = PromptChipGroup(
        id = "pussy_opening",
        title = "திறப்பு",
        subtitle = "திறப்பு (9 photo cards · Single Select)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_gap_1", "இடைவெளி: இல்லை", "closed tightly sealed slit, no gap", info = "இறுக்கமாக மூடிய நிலை", drawableRes = R.drawable.psy_gap_1),
            PromptChipOption("psy_gap_2", "இடைவெளி: மிகச் சிறு", "very narrow soft split between closed lips", info = "மிக மெல்லிய பிளவு", drawableRes = R.drawable.psy_gap_2),
            PromptChipOption("psy_gap_side", "இடைவெளி: லேசான சாய்வு", "slightly parted angled labia opening", info = "சற்று திறந்த பக்கவாட்டு நிலை", drawableRes = R.drawable.psy_gap_side),
            PromptChipOption("psy_gap_rear", "இடைவெளி: பின்பக்க லேசான", "rear angle slightly parted vulva opening", info = "பின்புறத்திலிருந்து சற்று திறந்த நிலை", drawableRes = R.drawable.psy_gap_rear),
            PromptChipOption("psy_gap_3", "இடைவெளி: நடுத்தர திறப்பு", "hands gently spreading medium parted opening", info = "கையால் சற்று விரித்த நடுத்தர திறப்பு", drawableRes = R.drawable.psy_gap_3),
            PromptChipOption("psy_gap_4", "இடைவெளி: அகன்ற திறப்பு", "wide parted open vulva showing inner folds", info = "நடுத்தர அகன்ற திறப்பு", drawableRes = R.drawable.psy_gap_4),
            PromptChipOption("psy_gap_wet", "இடைவெளி: ஈரமான தெளிவு", "glistening moist close-up parted opening", info = "ஈரமான நெருக்கமான திறப்பு", drawableRes = R.drawable.psy_gap_wet),
            PromptChipOption("psy_gap_vertical", "இடைவெளி: நீளமான திறப்பு", "elongated vertical spread visible inner opening", info = "நீளமாக விரிந்த உள் திறப்பு", drawableRes = R.drawable.psy_gap_vertical),
            PromptChipOption("psy_gap_5", "இடைவெளி: முழு திறப்பு", "fully spread wide open vulva interior visible", info = "மிக அகலமாகத் திறந்த முழு திறப்பு", drawableRes = R.drawable.psy_gap_5)
        )
    )
    val pussyHairDensityGroup = PromptChipGroup(
        id = "pussy_hair_density",
        title = "முடி அடர்த்தி",
        subtitle = "முடி அடர்த்தி (8 photo cards · Single Select)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_hd_strip", "மெல்லிய Strip", "neat narrow vertical pubic hair strip, smooth lower skin", info = "மேலே சிறிய நேர்கோடு முடி", drawableRes = R.drawable.psy_hd_strip),
            PromptChipOption("psy_hd_1", "முடி: மிகக் குறைவு", "minimal faint short stubble hair", info = "மிகக் குறைந்த மெல்லிய முடி", drawableRes = R.drawable.psy_hd_minimal),
            PromptChipOption("psy_hd_2", "முடி: குறைவு", "sparse light natural pubic hair", info = "குறைவான இயல்பான முடி", drawableRes = R.drawable.psy_hd_sparse),
            PromptChipOption("psy_hd_light_wisp", "மென் லேசான முடி", "soft thin wispy natural pubic hair", info = "மிக மென்மையான லேசான முடி", drawableRes = R.drawable.psy_hd_light_wisp),
            PromptChipOption("psy_hd_3", "முடி: நடுத்தர முக்கோணம்", "neat medium natural triangle pubic hair", info = "சீரான முக்கோண முடி அமைப்பு", drawableRes = R.drawable.psy_hd_triangle),
            PromptChipOption("psy_hd_soft_bush", "முடி: இயல்பான முழு", "full soft natural fluffy pubic hair", info = "இயல்பான முழுமையான முடி", drawableRes = R.drawable.psy_hd_soft_bush),
            PromptChipOption("psy_hd_4", "முடி: அடர்த்தி", "dense thick dark triangular pubic hair", info = "அடர்த்தியான கருப்பு முடி", drawableRes = R.drawable.psy_hd_wide_bush),
            PromptChipOption("psy_hd_5", "முடி: மிக அடர்த்தி", "very dense untrimmed full thick pubic bush", info = "மிக அடர்த்தியான முழு முடி", drawableRes = R.drawable.psy_hd_dense_bush)
        )
    )
    val pussyClitorisGroup = PromptChipGroup(
        id = "pussy_clitoris",
        title = "கிளிட்டோரிஸ்",
        subtitle = "கிளிட்டோரிஸ் (5 photo cards · Single Select)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_clit_small", "கிளிட்டோரிஸ்: சிறிய", "small delicate peeking clitoris", info = "சிறிய இயல்பான அளவு", drawableRes = R.drawable.psy_clit_small),
            PromptChipOption("psy_clit_visible", "கிளிட்டோரிஸ்: தெளிவு", "clearly visible exposed medium clitoris", info = "நடுத்தர தெளிவாகத் தெரியும் அளவு", drawableRes = R.drawable.psy_clit_visible),
            PromptChipOption("psy_clit_plump", "கிளிட்டோரிஸ்: பருத்த", "plump swollen prominent clitoral glans", info = "பருத்த / உப்பிய அமைப்பு", drawableRes = R.drawable.psy_clit_plump),
            PromptChipOption("psy_clit_erect", "கிளிட்டோரிஸ்: நீண்ட விரைத்த", "long erect extended clitoris", info = "நீளமாக விரைத்த அமைப்பு", drawableRes = R.drawable.psy_clit_erect),
            PromptChipOption("psy_clit_prominent", "கிளிட்டோரிஸ்: மிகப் பெரிய", "very large enlarged prominent clitoris", info = "மிகப் பெரிய தனித்துவ அமைப்பு", drawableRes = R.drawable.psy_clit_large)
        )
    )
    val pussyAnusGroup = PromptChipGroup(
        id = "pussy_anus",
        title = "பின்புற துளை (Anus)",
        subtitle = "பின்புற துளை அமைப்பு & நிறம் (9 photo cards · Single Select)",
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = false,
        columns = 3,
        options = listOf(
            PromptChipOption("psy_anus_tight_pink", "இறுக்கமான இளஞ்சிவப்பு", "tight smooth pale pink closed anus", info = "மிக இறுக்கமான இளஞ்சிவப்பு", drawableRes = R.drawable.psy_anus_tight_pink),
            PromptChipOption("psy_anus_smooth_peach", "மென்மையான பீச்", "smooth natural peach-tan tight anus", info = "இயல்பான மென் பீச் நிறம்", drawableRes = R.drawable.psy_anus_smooth_peach),
            PromptChipOption("psy_anus_ringed_tight", "அடர் வளைய இறுக்கம்", "tight puckered anus with subtle dark outer ring", info = "வெளிப்புற அடர் வளைய இறுக்கம்", drawableRes = R.drawable.psy_anus_ringed_tight),
            PromptChipOption("psy_anus_creased_brown", "சுருக்கமான பழுப்பு", "finely creased medium brown closed anus", info = "மென் சுருக்கமான பழுப்பு நிறம்", drawableRes = R.drawable.psy_anus_creased_brown),
            PromptChipOption("psy_anus_dark_tight", "அடர் பழுப்பு இறுக்கம்", "tight textured deep brown anus", info = "அடர் பழுப்பு இறுக்கமான அமைப்பு", drawableRes = R.drawable.psy_anus_dark_tight),
            PromptChipOption("psy_anus_ebony", "அடர் கருப்பு", "deep dark ebony relaxed anus", info = "அடர் கருப்பு நிற அமைப்பு", drawableRes = R.drawable.psy_anus_ebony),
            PromptChipOption("psy_anus_subtle_hair", "மெல்லிய முடி அமைப்பு", "natural anus with light fine surrounding hair", info = "மெல்லிய இயல்பான முடி சூழ்ந்தது", drawableRes = R.drawable.psy_anus_subtle_hair),
            PromptChipOption("psy_anus_puffy", "பருத்த / உப்பிய", "puffy slightly swollen relaxed anus folds", info = "சற்று பருத்த வெளிப்புற மடிப்புகள்", drawableRes = R.drawable.psy_anus_puffy),
            PromptChipOption("psy_anus_wide_open", "விரிந்த / திறந்த", "widely dilated open anus", info = "விரிந்த திறந்த நிலை", drawableRes = R.drawable.psy_anus_wide_open)
        )
    )

    val pussyGroups = listOf(
        pussySizeGroup,
        pussyOuterColourGroup,
        pussyShapeGroup,
        pussyInnerColourGroup,
        pussyProtrusionGroup,
        pussyOpeningGroup,
        pussyHairDensityGroup,
        pussyClitorisGroup,
        pussyAnusGroup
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
        title = "மார்பக அளவு (B–O)",
        subtitle = "Cup அளவுகள் (B – O · 14 வகைகள் · Single Select · B–E Puffy & Firm · அனைத்தும் கடினமான BMI-style வடிவம்)",
        isPillMode = true,
        options = listOf(
            PromptChipOption(
                "bust_cup_b",
                "B Cup",
                "B cup small puffy firm round sculpted high-profile lifted taut breasts",
                info = "B Cup · சிறியது · Puffy & கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Puffy · Firm"
            ),
            PromptChipOption(
                "bust_cup_c",
                "C Cup",
                "C cup medium-small puffy firm round sculpted high-profile lifted taut breasts",
                info = "C Cup · நடுத்தர-சிறியது · Puffy & கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Puffy · Firm"
            ),
            PromptChipOption(
                "bust_cup_d",
                "D Cup",
                "D cup medium-full puffy firm round sculpted high-profile lifted taut breasts",
                info = "D Cup · நடுத்தர-நிறைவு · Puffy & கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Puffy · Firm"
            ),
            PromptChipOption(
                "bust_cup_e",
                "E Cup",
                "E cup full puffy firm round sculpted high-profile projected lifted taut breasts",
                info = "E Cup · நிறைவானது · Puffy & கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Puffy · Firm"
            ),
            PromptChipOption(
                "bust_cup_f",
                "F Cup",
                "F cup large firm round sculpted high-profile projected lifted taut full lush upper slope breasts",
                info = "F Cup · பெரியது · கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Firm · Full"
            ),
            PromptChipOption(
                "bust_cup_g",
                "G Cup",
                "G cup very full large firm round sculpted high-profile projected lifted taut full lush upper slope breasts",
                info = "G Cup · மிக நிறைவானது · கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Firm · Full"
            ),
            PromptChipOption(
                "bust_cup_h",
                "H Cup",
                "H cup heavy large firm round sculpted high-profile projected lifted taut full lush upper slope breasts",
                info = "H Cup · கனமான பெரியது · கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Firm · XL"
            ),
            PromptChipOption(
                "bust_cup_i",
                "I Cup",
                "I cup extra large firm round sculpted high-profile projected lifted taut full lush upper slope breasts",
                info = "I Cup · மிகப் பெரியது · கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Firm · XL"
            ),
            PromptChipOption(
                "bust_cup_j",
                "J Cup",
                "J cup huge firm round sculpted high-profile projected lifted taut full lush upper slope breasts",
                info = "J Cup · மிகப் பெரிது (Huge) · கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Firm · Huge"
            ),
            PromptChipOption(
                "bust_cup_k",
                "K Cup",
                "K cup very huge firm round sculpted high-profile projected lifted taut full lush upper slope breasts",
                info = "K Cup · மிகவும் பெரிது · கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Firm · Huge"
            ),
            PromptChipOption(
                "bust_cup_l",
                "L Cup",
                "L cup massive firm round sculpted high-profile projected lifted taut full lush upper slope breasts",
                info = "L Cup · பிரம்மாண்டம் (Massive) · கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Firm · Massive"
            ),
            PromptChipOption(
                "bust_cup_m",
                "M Cup",
                "M cup very massive firm round sculpted high-profile projected lifted taut full lush upper slope breasts",
                info = "M Cup · மிக பிரம்மாண்டம் · கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Firm · Massive"
            ),
            PromptChipOption(
                "bust_cup_n",
                "N Cup",
                "N cup gigantic firm round sculpted high-profile projected lifted taut full lush upper slope breasts",
                info = "N Cup · ராட்சத அளவு (Gigantic) · கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Firm · Giant"
            ),
            PromptChipOption(
                "bust_cup_o",
                "O Cup",
                "O cup colossal ultra-large firm round sculpted high-profile projected lifted taut full lush upper slope breasts",
                info = "O Cup · மிக உச்சம் (Colossal) · கடினமான BMI-style உருண்டை வடிவம்",
                subLabel = "Firm · Giant"
            )
        )
    )

    val bustShapeGroup = PromptChipGroup(
        id = "bust_shape",
        title = "மார்பக வடிவம்",
        subtitle = "மார்பக அமைப்புகள் (10 வடிவங்கள் · Single Select)",
        thumbnailAspectRatio = 1.02f,
        options = listOf(
            PromptChipOption("bust_shape_round", "உருண்டை", "round full sculpted breasts", drawableRes = R.drawable.bust_shape_round),
            PromptChipOption("bust_shape_high_round", "அதீத வட்ட வடிவம்", "high-profile firm round projected breasts", drawableRes = R.drawable.bust_shape_high_round),
            PromptChipOption("bust_shape_teardrop", "நீர்த்துளி", "natural teardrop breast shape", drawableRes = R.drawable.bust_shape_teardrop),
            PromptChipOption("bust_shape_symmetric", "சமச்சீர்", "symmetric balanced natural breasts", drawableRes = R.drawable.bust_shape_symmetric),
            PromptChipOption("bust_shape_side_set", "பக்கவாட்டு", "wide side-set east-west breasts", drawableRes = R.drawable.bust_shape_side_set),
            PromptChipOption("bust_shape_upward", "மேல் நோக்கிய", "upward perky lifted breasts", drawableRes = R.drawable.bust_shape_upward),
            PromptChipOption("bust_shape_conical", "கூம்பு வடிவம்", "conical slender pointed perky breasts", drawableRes = R.drawable.bust_shape_conical),
            PromptChipOption("bust_shape_bell", "மணி வடிவம்", "bell-shaped elongated lower-full breasts", drawableRes = R.drawable.bust_shape_bell),
            PromptChipOption("bust_shape_ptosis", "இயல்பு சாய்வு", "relaxed downward-sloping natural breasts", drawableRes = R.drawable.bust_shape_ptosis),
            PromptChipOption("bust_shape_pendulous", "நீண்ட தொங்கும்", "heavy pendulous hanging natural breasts", drawableRes = R.drawable.bust_shape_pendulous)
        )
    )
    val bustStructureGroup = PromptChipGroup(
        id = "bust_structure",
        title = "மார்பக கட்டமைப்பு",
        subtitle = "மார்பக கட்டமைப்பு (4 வகைகள் · Single Select)",
        thumbnailAspectRatio = 1.02f,
        options = listOf(
            PromptChipOption("bust_struct_firm", "உறுதியான", "firm lifted taut breasts", drawableRes = R.drawable.bust_struct_firm),
            PromptChipOption("bust_struct_soft", "மென்மையான", "soft gentle natural resting breasts", drawableRes = R.drawable.bust_struct_soft),
            PromptChipOption("bust_struct_dense", "அடர்த்தியான", "dense heavy shapely breasts", drawableRes = R.drawable.bust_struct_dense),
            PromptChipOption("bust_struct_fatty", "சதைப்பற்று", "plush heavy soft fleshy breasts", drawableRes = R.drawable.bust_struct_fatty)
        )
    )
    val bustFullnessGroup = PromptChipGroup(
        id = "bust_fullness",
        title = "மார்பக நிறைவு",
        subtitle = "மார்பக பூர்த்தி நிலை (3 நிலைகள் · Single Select)",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("bust_full_less", "குறைவான நிறைவு", "subtle modest upper bust fullness", drawableRes = R.drawable.bust_full_less),
            PromptChipOption("bust_full_moderate", "மிதமான நிறைவு", "moderate balanced bust fullness", drawableRes = R.drawable.bust_full_moderate),
            PromptChipOption("bust_full_full", "முழு நிறைவு", "full lush upper breast slope", drawableRes = R.drawable.bust_full_full)
        )
    )
    val bustVarGroup = PromptChipGroup(
        id = "bust_variations",
        title = "மார்பக வகைகள்",
        subtitle = "மார்பக நிலை & அகலம் (4 வகைகள் · Single Select)",
        thumbnailAspectRatio = 0.98f,
        options = listOf(
            PromptChipOption("bust_var_high_set", "உயர் நிலை", "high-set upper chest breasts", drawableRes = R.drawable.bust_var_high_set),
            PromptChipOption("bust_var_low_set", "தாழ் நிலை", "low-set relaxed chest placement breasts", drawableRes = R.drawable.bust_var_low_set),
            PromptChipOption("bust_var_wide_base", "அகன்ற அடிப்பகுதி", "wide-base shallow chest breasts", drawableRes = R.drawable.bust_var_wide_base),
            PromptChipOption("bust_var_close_set", "நெருக்கமான", "close-set deep cleavage breasts", drawableRes = R.drawable.bust_var_close_set)
        )
    )
    val bustNippleSizeGroup = PromptChipGroup(
        id = "bust_nipple_size",
        title = "காம்பு & அளவு",
        subtitle = "காம்பு அளவு & நிலை (8 photo cards · Single Select)",
        thumbnailAspectRatio = 1.0f,
        fitFullImage = false,
        centerImage = true,
        options = listOf(
            PromptChipOption("nip_flat", "உள்வாங்கிய / தட்டை", "flat inverted recessed nipples", info = "உள்வாங்கிய அல்லது தட்டையான காம்பு", drawableRes = R.drawable.nip_flat),
            PromptChipOption("nip_tiny", "சிறிய மென் காம்பு", "small delicate soft pink nipples", info = "சிறிய மென்மையான காம்பு", drawableRes = R.drawable.nip_tiny),
            PromptChipOption("nip_small", "நடுத்தர வட்ட காம்பு", "medium round natural nipples", info = "நடுத்தர அளவு இயல்பான காம்பு", drawableRes = R.drawable.nip_small),
            PromptChipOption("nip_medium", "விரைத்த நீண்ட காம்பு", "erect elongated prominent nipples", info = "விரைத்த நீளமான காம்பு", drawableRes = R.drawable.nip_medium),
            PromptChipOption("nip_puffy", "பருத்த / அடர் காம்பு", "thick puffy dark protruding nipples", info = "பருத்த மற்றும் உப்பிய காம்பு", drawableRes = R.drawable.nip_puffy),
            PromptChipOption("nip_angled_long", "வெளியே நீட்டிய கூர் காம்பு", "widely projecting hard extended nipples", info = "வெளியே கூராக நீட்டிய காம்பு", drawableRes = R.drawable.nip_angled_long),
            PromptChipOption("nip_large", "மிக நீண்ட / தடித்த காம்பு", "very long thick cylindrical protruding nipples", info = "மிக நீளமான தடித்த காம்பு", drawableRes = R.drawable.nip_large),
            PromptChipOption("nip_xlarge", "மிகப் பெரிய உருண்டை காம்பு", "extra large thick bulbous nipples", info = "மிகப் பெரிய உருண்டையான காம்பு", drawableRes = R.drawable.nip_xlarge)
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
    val bustNippleCreasesGroup = PromptChipGroup(
        id = "bust_nipple_creases",
        title = "காம்பு சுருக்கங்கள் (Creases)",
        subtitle = "காம்பு & வட்ட சுருக்க அமைப்பு (6 photo cards · Single Select)",
        thumbnailAspectRatio = 1.0f,
        fitFullImage = false,
        centerImage = true,
        options = listOf(
            PromptChipOption("nip_crease_subtle", "மென் வட்ட சுருக்கங்கள்", "subtle fine circular creases on nipples and areolas", info = "வட்டத்தில் மெல்லிய சுருக்கங்கள் & புள்ளிகள்", drawableRes = R.drawable.nip_crease_subtle),
            PromptChipOption("nip_crease_pebbled", "பருமன் / உருண்டை சுருக்கங்கள்", "textured pebbled areola bumps and fine nipple creases", info = "உருண்டையான பருமன் கொண்ட காம்பு அமைப்பு", drawableRes = R.drawable.nip_crease_pebbled),
            PromptChipOption("nip_crease_corrugated", "ஆழமான நெளிவு (Corrugated)", "deeply corrugated ridged textured nipple creases", info = "ஆழமான நெளிவு நெளிவான காம்பு சுருக்கங்கள்", drawableRes = R.drawable.nip_crease_corrugated),
            PromptChipOption("nip_crease_fine", "நுண்ணிய மென் சுருக்கங்கள்", "delicate fine wrinkled soft nipple surface texture", info = "மிக நுண்ணிய மெல்லிய சுருக்கங்கள்", drawableRes = R.drawable.nip_crease_fine),
            PromptChipOption("nip_crease_deep_fold", "ஆழமான அடர் மடிப்புகள்", "deep folded dark textured nipple creases", info = "ஆழமான அடர் மடிப்பு சுருக்கங்கள்", drawableRes = R.drawable.nip_crease_deep_fold),
            PromptChipOption("nip_crease_radial", "அகன்ற ரேகை சுருக்கங்கள்", "wide radial corrugated wrinkled folds across areolas", info = "வட்டம் முழுவதும் பரவிய அகன்ற சுருக்க ரேகைகள்", drawableRes = R.drawable.nip_crease_radial)
        )
    )
}
