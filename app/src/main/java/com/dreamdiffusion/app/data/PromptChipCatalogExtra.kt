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

    val hipsGlutesGroup = PromptChipGroup(
        id = "hips_glutes_size",
        title = "இடுப்பு & பின்புறம்",
        subtitle = "இடுப்பு & பின்புற அளவு (5 photo cards · Single Select)",
        thumbnailAspectRatio = 0.72f,
        options = listOf(
            PromptChipOption("hips_slim", "மெலிந்த / குறுகிய", "slim narrow hips athletic straight silhouette", drawableRes = R.drawable.hips_slim),
            PromptChipOption("hips_average", "சாதாரண அளவு", "average balanced rounded hips", drawableRes = R.drawable.hips_average),
            PromptChipOption("hips_medium_toned", "நடுத்தர இடுப்பு", "shapely medium hourglass waist and hips", drawableRes = R.drawable.limbs_medium_balanced),
            PromptChipOption("hips_curvy", "வளைவான அகலம்", "wide curvy hourglass hips with full round glutes", drawableRes = R.drawable.hips_curvy),
            PromptChipOption("hips_heavy", "தடித்த / நிறைவான", "very wide plush curvy hips, full heavy thighs and glutes", drawableRes = R.drawable.hips_heavy)
        )
    )

    val glutesShapeGroup = PromptChipGroup(
        id = "glutes_shape",
        title = "பின்புற வடிவம்",
        subtitle = "உண்மையான வடிவம் (H · Pear · Heart · Bubble · V · Teardrop)",
        isPillMode = true,
        options = listOf(
            PromptChipOption("gshp_square", "சதுரம் (H-வடிவம்)", "square athletic H-shape glutes and straight hip line", info = "மேலும் கீழும் சம அகலம் கொண்ட சதுர வடிவம் (H-Shape)"),
            PromptChipOption("gshp_pear", "பேரிக்காய் (கீழ் அகலம்)", "pear shaped bottom-heavy wide low hips and fuller lower glutes", info = "இடுப்பை விட கீழ் பகுதி அகலமாக இருக்கும் பேரிக்காய் வடிவம்"),
            PromptChipOption("gshp_heart", "இதயம் (A-வளைவு)", "heart shaped A-curve glutes, narrow upper waist with full lower curves", info = "மேலே குறுகி கீழே நிறைவாக வளைந்த இதய வடிவம் (A-Shape)"),
            PromptChipOption("gshp_bubble", "உருண்டை / Bubble", "full high lifted round bubble butt silhouette, firm projecting curve", info = "முழுமையாக உருண்டு உயர்ந்த Bubble வடிவம்"),
            PromptChipOption("gshp_v", "V-வடிவம் (குறுகியது)", "V-shaped narrow lower glutes with slim athletic taper", info = "கீழே குறுகி வரும் V-வடிவ அமைப்பு"),
            PromptChipOption("gshp_teardrop", "நீர்த்துளி (Teardrop)", "soft natural teardrop glute contour, gentle downward fullness", info = "இயல்பான மென்மையான Teardrop வடிவம்")
        )
    )

    val lowerContourGroup = PromptChipGroup(
        id = "lower_contour",
        title = "கீழ் உடல் அமைப்பு",
        subtitle = "கீழ் உடல் அமைப்பு (5 photo cards · Single Select)",
        thumbnailAspectRatio = 0.88f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("lcon_petite", "மெலிந்த சின்னது", "petite slim lower torso proportion", info = "Slender narrow lower body silhouette", drawableRes = R.drawable.lcon_petite),
            PromptChipOption("lcon_toned", "உறுதியான உடலமைப்பு", "toned athletic narrow lower silhouette", info = "Fit sculpted lower torso line", drawableRes = R.drawable.lcon_toned),
            PromptChipOption("lcon_natural", "சீரான இயல்பு", "natural balanced lower body silhouette", info = "Proportionate everyday natural build", drawableRes = R.drawable.lcon_natural),
            PromptChipOption("lcon_soft_curvy", "மென்மையான வளைவு", "soft curvy lower pelvic proportion", info = "Soft feminine curved silhouette", drawableRes = R.drawable.lcon_soft_curvy),
            PromptChipOption("lcon_full_plump", "நிறைவான சதைப்பற்று", "full plump curvy lower body contour", info = "Fuller voluptuous lower figure", drawableRes = R.drawable.lcon_full_plump)
        )
    )

    val lowerGroomingGroup = PromptChipGroup(
        id = "lower_grooming",
        title = "Trim & சுத்தம்",
        subtitle = "Trim & நேர்த்தியான ஸ்டைல் (6 photo cards · Single Select)",
        thumbnailAspectRatio = 0.90f,
        fitFullImage = true,
        centerImage = true,
        options = listOf(
            PromptChipOption("lgrm_smooth", "சுத்தமான Smooth", "completely smooth clean-shaven bikini line", info = "No hair / smooth clean finish", drawableRes = R.drawable.lgrm_smooth),
            PromptChipOption("lgrm_light_trim", "மெல்லிய Trim", "neatly short-trimmed minimal bikini grooming", info = "Very short neat trim", drawableRes = R.drawable.lgrm_light_trim),
            PromptChipOption("lgrm_strip", "நேர்கோடு (Strip)", "neat narrow landing-strip bikini grooming", info = "Clean thin vertical trim", drawableRes = R.drawable.lgrm_strip),
            PromptChipOption("lgrm_triangle", "சிறிய முக்கோணம்", "small tidy natural triangle grooming", info = "Compact natural shape", drawableRes = R.drawable.lgrm_triangle),
            PromptChipOption("lgrm_moderate", "மிதமான இயல்பு", "moderate natural untrimmed body hair", info = "Natural everyday medium volume", drawableRes = R.drawable.lgrm_moderate),
            PromptChipOption("lgrm_full", "முழு இயல்பு", "full natural unshaven body hair", info = "Untrimmed natural look", drawableRes = R.drawable.lgrm_full)
        )
    )

    val pussySizeGroup = PromptChipGroup(
        id = "pussy_style",
        title = "அளவு",
        subtitle = "அளவு (6 tags · Multi Select · Long-press = photo)",
        drawableRes = R.drawable.psy_size,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = true,
        columns = 3,
        options = listOf(
             // A. அளவு (6)
            PromptChipOption("psy_size_petite", "அளவு: மிகச் சிறிய / இறுக்கம்", "petite narrow tight vulva, compact delicate anatomy", info = "மிகச் சிறிய / இறுக்கமான அளவு"),
            PromptChipOption("psy_size_slim", "அளவு: மெல்லிய / நேர்த்தி", "slim neat compact vulva, minimal soft outer contour", info = "மெல்லிய / நேர்த்தியான சிறிய அளவு"),
            PromptChipOption("psy_size_avg", "அளவு: சாதாரண நடுத்தரம்", "average medium proportional vulva, balanced natural anatomy", info = "சாதாரண நடுத்தர அளவு"),
            PromptChipOption("psy_size_full", "அளவு: நிறைவான / சதைப்பற்று", "full plump soft vulva, rounded prominent mons pubis", info = "நிறைவான / சதைப்பற்றுள்ள அமைப்பு"),
            PromptChipOption("psy_size_thick", "அளவு: தடித்த / எடுப்பான", "thick plush protruding vulva, puffy rounded outer labia", info = "தடித்த / எடுப்பான வடிவம்"),
            PromptChipOption("psy_size_wide", "அளவு: மிக நிறைவான / அகன்ற", "very full wide fleshy vulva, pronounced thick soft contours", info = "மிக நிறைவான / அகன்ற அமைப்பு"),
            ).map { it.copy(drawableRes = R.drawable.psy_size) }
        )
    val pussyShapeGroup = PromptChipGroup(
        id = "pussy_shape",
        title = "வடிவம்",
        subtitle = "வடிவம் (12 tags · Multi Select · Long-press = photo)",
        drawableRes = R.drawable.psy_shape,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = true,
        columns = 3,
        options = listOf(    
            // B. வடிவம் (12)
            PromptChipOption("psy_shp_hidden_full", "வடிவம்: முழு மறைவு", "fully hidden vulva, closed outer lips, thin slit line", info = "சிறிய உதடுகள் முழுவதும் மறைந்தது"),
            PromptChipOption("psy_shp_hidden_partial", "வடிவம்: பகுதி மறைவு", "partially hidden vulva, only upper edge showing", info = "மேல் ஓரம் மட்டும் தெரியும்"),
            PromptChipOption("psy_shp_closed_tight", "வடிவம்: இறுக்கமாக மூடியது", "tightly closed sealed labia, narrow tight line", info = "உதடுகள் இறுக்கமாக ஒட்டியது"),
            PromptChipOption("psy_shp_tulip_small", "வடிவம்: சிறு Tulip", "small tulip, gentle petal fold at the edges", info = "மெல்லிய இதழ் மடிப்பு"),
            PromptChipOption("psy_shp_tulip_medium", "வடிவம்: நடுத்தர Tulip", "medium tulip, clearly spread petals", info = "இதழ்கள் தெளிவாக விரிந்தது"),
            PromptChipOption("psy_shp_tulip_open", "வடிவம்: திறந்த Tulip", "large open tulip, fully spread wide", info = "முழுமையாக விரிந்த மலர் வடிவம்"),
            PromptChipOption("psy_shp_puff_light", "வடிவம்: லேசான பருத்தம்", "slight puffiness, soft plush mound", info = "லேசான பஞ்சு போன்ற வீக்கம்"),
            PromptChipOption("psy_shp_puff_medium", "வடிவம்: நடுத்தர பருத்தம்", "medium puffy, thick padded labia", info = "தடிமனான சதைப்பற்று"),
            PromptChipOption("psy_shp_puff_extreme", "வடிவம்: அதிக பருத்தம்", "extreme puffy, heavy swollen cushion mound", info = "மிக அதிக வீக்கம்"),
            PromptChipOption("psy_shp_horse_faint", "வடிவம்: மெல்லிய குதிரைலாட", "faint horseshoe, slight lower outward flare", info = "லேசான U வளைவு"),
            PromptChipOption("psy_shp_horse_clear", "வடிவம்: தெளிவான குதிரைலாட", "clear horseshoe curve widening downward", info = "கீழ் நோக்கி அகலும் வளைவு"),
            PromptChipOption("psy_shp_horse_broad", "வடிவம்: பரந்த குதிரைலாட", "deep broad horseshoe, wide lower sweep", info = "மிக அகன்ற ஆழ்ந்த வளைவு"),
            ).map { it.copy(drawableRes = R.drawable.psy_shape) }
        )
    val pussyFoldGroup = PromptChipGroup(
        id = "pussy_fold",
        title = "மடிப்பு",
        subtitle = "மூடிய / மடிப்பு (2 tags · Multi Select · Long-press = photo)",
        drawableRes = R.drawable.psy_fold,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = true,
        columns = 3,
        options = listOf(    
            // C. Innie / Outie (2)
            PromptChipOption("psy_shp_innie", "வடிவம்: மூடிய Innie", "neat tucked innie vulva, smooth closed slit, outer labia enclosing inner", info = "உள்ளடங்கிய நேர்த்தியான Innie வடிவம்"),
            PromptChipOption("psy_shp_outie", "வடிவம்: மடிப்பு Outie", "natural soft outie contour with delicate visible inner folds, realistic", info = "இயல்பான வெளிப்புற மடிப்பு வடிவம்"),
            ).map { it.copy(drawableRes = R.drawable.psy_fold) }
        )
    val pussyProtrusionGroup = PromptChipGroup(
        id = "pussy_protrusion",
        title = "வெளித்தள்ளல்",
        subtitle = "வெளித்தள்ளல் (4 tags · Multi Select · Long-press = photo)",
        drawableRes = R.drawable.psy_protrusion,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = true,
        columns = 3,
        options = listOf(
            // D. வெளித்தள்ளல் (4)
            PromptChipOption("psy_shp_prot_slight", "வெளித்தள்ளல்: லேசான", "slight protrusion, edge barely past the lips", info = "ஓரம் சற்று வெளியே"),
            PromptChipOption("psy_shp_prot_clear", "வெளித்தள்ளல்: தெளிவு", "clear protrusion, visible inner rims outside", info = "தெளிவாக வெளியே நீட்டியது"),
            PromptChipOption("psy_shp_prot_long", "வெளித்தள்ளல்: நீண்ட", "long protrusion, elongated hanging inner lips", info = "நீண்டு தொங்கும் உதடுகள்"),
            PromptChipOption("psy_shp_prot_verylong", "வெளித்தள்ளல்: மிக நீண்ட", "very long protrusion, long drooping folds", info = "மிக நீண்ட தொங்கல்"),
            ).map { it.copy(drawableRes = R.drawable.psy_protrusion) }
        )
    val pussyThicknessGroup = PromptChipGroup(
        id = "pussy_thickness",
        title = "உதடு பருமன்",
        subtitle = "உதடு பருமன் (5 tags · Multi Select · Long-press = photo)",
        drawableRes = R.drawable.psy_thickness,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = true,
        columns = 3,
        options = listOf(
            // E. உதடு பருமன் 1–5
            PromptChipOption("psy_thk_1", "பருமன்: 1/5 மிக மெல்லிய", "extremely thin paper-like labia edges, almost no flesh", info = "மிக மெல்லிய ஓரம்"),
            PromptChipOption("psy_thk_2", "பருமன்: 2/5 மெல்லிய", "thin lips with a little flesh, slender narrow rims", info = "மெல்லிய சதை"),
            PromptChipOption("psy_thk_3", "பருமன்: 3/5 நடுத்தர", "medium average thickness, moderate natural flesh", info = "சாதாரண பருமன்"),
            PromptChipOption("psy_thk_4", "பருமன்: 4/5 பருத்த", "clearly plump thick lips with dense fleshy volume", info = "தெளிவான சதைப்பற்று"),
            PromptChipOption("psy_thk_5", "பருமன்: 5/5 மிகப் பருத்த", "very thick heavy fleshy lips, dense padded tissue", info = "மிகப் பருத்த சதை"),
            ).map { it.copy(drawableRes = R.drawable.psy_thickness) }
        )
    val pussyOpeningGroup = PromptChipGroup(
        id = "pussy_opening",
        title = "திறப்பு",
        subtitle = "திறப்பு (5 tags · Multi Select · Long-press = photo)",
        drawableRes = R.drawable.psy_opening,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = true,
        columns = 3,
        options = listOf(
            // F. இடைவெளி 1–5
            PromptChipOption("psy_gap_1", "இடைவெளி: 1/5 இல்லை", "fully sealed, lips joined together, no visible gap", info = "இடைவெளி இல்லை"),
            PromptChipOption("psy_gap_2", "இடைவெளி: 2/5 மிகச் சிறு", "very small gap, only a thin line of separation", info = "மெல்லிய கோடு"),
            PromptChipOption("psy_gap_3", "இடைவெளி: 3/5 நடுத்தர", "medium gap, clearly visible split between the lips", info = "தெளிவான பிளவு"),
            PromptChipOption("psy_gap_4", "இடைவெளி: 4/5 அகன்ற", "wide gap, lips parted broadly, inner vestibule showing", info = "பரந்து திறந்தது"),
            PromptChipOption("psy_gap_5", "இடைவெளி: 5/5 முழு திறப்பு", "maximum opening, lips fully parted wide, inner vestibule exposed", info = "முழுமையாகத் திறந்தது"),
            ).map { it.copy(drawableRes = R.drawable.psy_opening) }
        )
    val pussyHairDensityGroup = PromptChipGroup(
        id = "pussy_hair_density",
        title = "முடி அடர்த்தி",
        subtitle = "முடி அடர்த்தி (5 tags · Multi Select · Long-press = photo)",
        drawableRes = R.drawable.psy_hair_density,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = true,
        columns = 3,
        options = listOf(
            // G. முடி அடர்த்தி 1–5
            PromptChipOption("psy_hd_1", "முடி அடர்த்தி: 1/5 மிகக் குறைவு", "very sparse pubic hair, few scattered fine hairs", info = "மிகக் குறைந்த முடி"),
            PromptChipOption("psy_hd_2", "முடி அடர்த்தி: 2/5 குறைவு", "sparse thin light pubic hair coverage, skin visible", info = "குறைந்த முடி"),
            PromptChipOption("psy_hd_3", "முடி அடர்த்தி: 3/5 நடுத்தர", "medium even pubic hair coverage, skin partly visible", info = "நடுத்தர முடி"),
            PromptChipOption("psy_hd_4", "முடி அடர்த்தி: 4/5 அடர்த்தி", "dense thick pubic hair, very little skin visible", info = "அடர்ந்த முடி"),
            PromptChipOption("psy_hd_5", "முடி அடர்த்தி: 5/5 மிக அடர்த்தி", "very dense heavy full pubic bush, skin barely visible", info = "மிக அடர்ந்த முடி"),
            ).map { it.copy(drawableRes = R.drawable.psy_hair_density) }
        )
    val pussyHairStyleGroup = PromptChipGroup(
        id = "pussy_hair_style",
        title = "முடி வடிவம்",
        subtitle = "முடி வடிவம் (14 tags · Multi Select · Long-press = photo)",
        drawableRes = R.drawable.psy_hair_style,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = true,
        columns = 3,
        options = listOf(
            // H. முடி வடிவம் (14)
            PromptChipOption("psy_hs_natural", "முடி: இயற்கை வளர்ப்பு", "natural unshaped pubic hair, ragged edges", info = "வெட்டப்படாத இயற்கை"),
            PromptChipOption("psy_hs_triangle", "முடி: முக்கோணம்", "dense neat triangle pointing downward", info = "கீழ்நோக்கி முக்கோணம்"),
            PromptChipOption("psy_hs_inv_triangle", "முடி: தலைகீழ் முக்கோணம்", "wide block at top narrowing down to a point", info = "தலைகீழ் முக்கோணம்"),
            PromptChipOption("psy_hs_rect", "முடி: செவ்வகம்", "straight-edged rectangular block, clean square borders", info = "செவ்வக வடிவம்"),
            PromptChipOption("psy_hs_strip", "முடி: செங்குத்து பட்டை", "one narrow vertical strip down the center, sides bare", info = "Landing strip"),
            PromptChipOption("psy_hs_pencil", "முடி: மெல்லிய கோடு", "single very thin vertical pencil line", info = "மிக மெல்லிய கோடு"),
            PromptChipOption("psy_hs_heart", "முடி: இதயம்", "hair trimmed into a clear heart outline", info = "இதய வடிவம்"),
            PromptChipOption("psy_hs_diamond", "முடி: வைரம்", "hair shaped into a sharp diamond", info = "வைர வடிவம்"),
            PromptChipOption("psy_hs_v", "முடி: V / அம்பு", "hair forming a downward V arrow shape", info = "V வடிவம்"),
            PromptChipOption("psy_hs_side_strips", "முடி: இரு பக்கப் பட்டைகள்", "two parallel vertical side strips, center bare", info = "இரு பக்கப் பட்ட பட்டைகள்"),
            PromptChipOption("psy_hs_patch", "முடி: சிறு மேல் திட்டு", "small compact patch only at the upper mons", info = "சிறு திட்டு மட்டும்"),
            PromptChipOption("psy_hs_wild", "முடி: காட்டு வடிவம்", "asymmetric unshaped wild growth, uneven edges", info = "ஒழுங்கற்ற வடிவம்"),
            PromptChipOption("psy_hs_brazilian", "முடி: Brazilian", "all removed except a small neat triangle at the top", info = "சிறு முக்கோணம் மட்டும்"),
            PromptChipOption("psy_hs_hollywood", "முடி: Hollywood (முழு அகற்றம்)", "completely bare, fully shaved, zero hair", info = "முடி முழுவதும் அகற்றம்"),
            ).map { it.copy(drawableRes = R.drawable.psy_hair_style) }
        )
    val pussyHairLengthGroup = PromptChipGroup(
        id = "pussy_hair_length",
        title = "முடி நீளம்",
        subtitle = "முடி நீளம் (5 tags · Multi Select · Long-press = photo)",
        drawableRes = R.drawable.psy_hair_length,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = true,
        columns = 3,
        options = listOf(
            // I. முடி நீளம் 1–5
            PromptChipOption("psy_hl_1", "முடி நீளம்: 1/5 மழித்த தாடி", "fresh stubble 1-2 mm, sandpaper texture", info = "மிகக் குறுகிய ஸ்டப்பிள்"),
            PromptChipOption("psy_hl_2", "முடி நீளம்: 2/5 குறுகிய", "short trimmed 3-5 mm, neat and even", info = "குறுகிய ட்ரிம்"),
            PromptChipOption("psy_hl_3", "முடி நீளம்: 3/5 நடுத்தர", "medium about 1 cm, soft visible strands", info = "நடுத்தர நீளம்"),
            PromptChipOption("psy_hl_4", "முடி நீளம்: 4/5 நீண்ட", "long 2-3 cm, strands clearly extending", info = "நீண்ட முடி"),
            PromptChipOption("psy_hl_5", "முடி நீளம்: 5/5 மிக நீண்ட", "very long 4 cm plus, loose curly growth", info = "மிக நீண்ட சுருள்"),
            ).map { it.copy(drawableRes = R.drawable.psy_hair_length) }
        )
    val pussyClitorisGroup = PromptChipGroup(
        id = "pussy_clitoris",
        title = "கிளிட்டோரிஸ்",
        subtitle = "கிளிட்டோரிஸ் (4 tags · Multi Select · Long-press = photo)",
        drawableRes = R.drawable.psy_clitoris,
        thumbnailAspectRatio = 0.96f,
        fitFullImage = true,
        centerImage = true,
        isPillMode = false,
        multiSelect = true,
        columns = 3,
        options = listOf(
            // J. கிளிட்டோரிஸ் (4)
            PromptChipOption("psy_clit_hidden", "கிளிட்டோரிஸ்: மறைந்த", "clitoris fully hidden under the hood, not visible", info = "முழுவதும் மறைந்தது"),
            PromptChipOption("psy_clit_small", "கிளிட்டோரிஸ்: சிறிய தெரிவு", "small clitoris barely peeking from the hood", info = "சற்று தெரியும்"),
            PromptChipOption("psy_clit_visible", "கிளிட்டோரிஸ்: தெளிவாகத் தெரியும்", "clearly visible clitoris with retracted hood", info = "தெளிவாகத் தெரியும்"),
            PromptChipOption("psy_clit_prominent", "கிளிட்டோரிஸ்: பெரிதாக நீட்டியது", "prominent large protruding clitoris, hood pulled back", info = "பெரிதாக நீட்டியது"),
            ).map { it.copy(drawableRes = R.drawable.psy_clitoris) }
        )

    val pussyGroups = listOf(
        pussySizeGroup,
        pussyShapeGroup,
        pussyFoldGroup,
        pussyProtrusionGroup,
        pussyThicknessGroup,
        pussyOpeningGroup,
        pussyHairDensityGroup,
        pussyHairStyleGroup,
        pussyHairLengthGroup,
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
        subtitle = "மார்பக அளவுகள் (6 வகைகள்)",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("bust_size_xs", "மிகச் சிறிய (XS)", "extra small petite flat chest", drawableRes = R.drawable.bust_size_xs),
            PromptChipOption("bust_size_s", "சிறிய (S)", "small modest bust size", drawableRes = R.drawable.bust_size_s),
            PromptChipOption("bust_size_avg", "நடுத்தரம் (M)", "average medium proportionate bust", drawableRes = R.drawable.bust_size_avg),
            PromptChipOption("bust_size_l", "பெரிய (L)", "large full voluptuous bust", drawableRes = R.drawable.bust_size_l),
            PromptChipOption("bust_size_xl", "மிகப் பெரிய (XL)", "extra large heavy full bust", drawableRes = R.drawable.bust_size_xl),
            PromptChipOption("bust_size_xxl", "மிக அதிகம் (XXL)", "very large heavy voluptuous bust", drawableRes = R.drawable.bust_size_xxl)
        )
    )

    val bustShapeGroup = PromptChipGroup(
        id = "bust_shape",
        title = "மார்பக வடிவம்",
        subtitle = "மார்பக அமைப்புகள் (6 வடிவங்கள்)",
        thumbnailAspectRatio = 1.02f,
        options = listOf(
            PromptChipOption("bust_shape_round", "உருண்டை", "round full bust shape", drawableRes = R.drawable.bust_shape_round),
            PromptChipOption("bust_shape_teardrop", "நீர்த்துளி", "natural teardrop bust shape", drawableRes = R.drawable.bust_shape_teardrop),
            PromptChipOption("bust_shape_symmetric", "சமச்சீர்", "symmetric balanced bust shape", drawableRes = R.drawable.bust_shape_symmetric),
            PromptChipOption("bust_shape_side_set", "பக்கவாட்டு", "wide side-set bust shape", drawableRes = R.drawable.bust_shape_side_set),
            PromptChipOption("bust_shape_upward", "மேல் நோக்கிய", "lifted upward perky bust shape", drawableRes = R.drawable.bust_shape_upward),
            PromptChipOption("bust_shape_ptosis", "இயல்பு சாய்வு", "natural relaxed downward-sloping bust shape", drawableRes = R.drawable.bust_shape_ptosis)
        )
    )

    val bustStructureGroup = PromptChipGroup(
        id = "bust_structure",
        title = "மார்பக கட்டமைப்பு",
        subtitle = "மார்பக கட்டமைப்பு (4 வகைகள்)",
        thumbnailAspectRatio = 1.02f,
        options = listOf(
            PromptChipOption("bust_struct_firm", "உறுதியான", "firm lifted bust silhouette", drawableRes = R.drawable.bust_struct_firm),
            PromptChipOption("bust_struct_soft", "மென்மையான", "soft natural bust silhouette", drawableRes = R.drawable.bust_struct_soft),
            PromptChipOption("bust_struct_dense", "அடர்த்தியான", "dense shapely bust silhouette", drawableRes = R.drawable.bust_struct_dense),
            PromptChipOption("bust_struct_fatty", "சதைப்பற்று", "plush fuller soft bust silhouette", drawableRes = R.drawable.bust_struct_fatty)
        )
    )

    val bustFullnessGroup = PromptChipGroup(
        id = "bust_fullness",
        title = "மார்பக நிறைவு",
        subtitle = "மார்பக பூர்த்தி நிலை (3 நிலைகள்)",
        thumbnailAspectRatio = 0.96f,
        options = listOf(
            PromptChipOption("bust_full_less", "குறைவான நிறைவு", "subtle less-full upper bust", drawableRes = R.drawable.bust_full_less),
            PromptChipOption("bust_full_moderate", "மிதமான நிறைவு", "moderate balanced bust fullness", drawableRes = R.drawable.bust_full_moderate),
            PromptChipOption("bust_full_full", "முழு நிறைவு", "rich full bust contour", drawableRes = R.drawable.bust_full_full)
        )
    )

    val bustVarGroup = PromptChipGroup(
        id = "bust_variations",
        title = "மார்பக வகைகள்",
        subtitle = "மார்பக வடிவ மாற்றங்கள் (3 வகைகள்)",
        thumbnailAspectRatio = 0.98f,
        options = listOf(
            PromptChipOption("bust_var_high_set", "உயர் நிலை", "high-set bust placement", drawableRes = R.drawable.bust_var_high_set),
            PromptChipOption("bust_var_low_set", "தாழ் நிலை", "low-set natural bust placement", drawableRes = R.drawable.bust_var_low_set),
            PromptChipOption("bust_var_wide_base", "அகன்ற அடிப்பகுதி", "wide-base full bust contour", drawableRes = R.drawable.bust_var_wide_base)
        )
    )
}
