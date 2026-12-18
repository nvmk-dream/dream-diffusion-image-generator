package com.dreamdiffusion.app.data

import com.dreamdiffusion.app.R

/**
 * Curated BMI body-structure preset chips (18.0 - 38.0).
 * Built strictly from existing height, body-type, and first 5 body-structure section tags
 * so selecting a BMI chip auto-syncs those sub-groups without modifying face/hair/dress/pose.
 */
object PromptChipCatalogBmi {

    const val GROUP_ID = "body_bmi"
    const val SECTION_ID = "sec_bmi"
    const val HEIGHT_RED_ARGB = 0xFFDC2626L

    val bodyBmiGroup = PromptChipGroup(
        id = GROUP_ID,
        title = "BMI உடல் அமைப்பு",
        subtitle = "13 BMI அளவுகள் (18.0 – 38.0) · உயரம் சிவப்பு · Long-press = விவரம் & Prompt",
        thumbnailAspectRatio = 0.85f,
        fitFullImage = true,
        centerImage = true,
        columns = 2,
        options = listOf(
            PromptChipOption(
                id = "bmi_18_0",
                label = "BMI 18.0",
                promptTag = "average medium height woman, slim slender narrow-waisted woman, large full breasts, high-profile firm round projected breasts, firm lifted taut breasts, tiny narrow hourglass waist, smooth flat taut midriff, no waist folds, small firm compact buttocks, heart-shaped A-curve buttocks, narrow upper hips, slim slender toned arms, slim slender long legs and thighs, narrow shoulders, slim delicate shoulders",
                drawableRes = R.drawable.bmi_18_0,
                info = "Underweight / மெலிந்த · 47.5 kg · WHR 0.69 · இடுப்பு 62 cm · பின்புறம் 90 cm · தோள் 36 cm",
                subLabel = "162 cm (5'4\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_21_3",
                label = "BMI 21.3",
                promptTag = "average medium height woman, lean athletic toned slim woman, large full breasts, upward perky lifted breasts, firm lifted taut breasts, tiny narrow hourglass waist, smooth flat taut midriff, no waist folds, average balanced rounded buttocks, high lifted round bubble butt, slim slender toned arms, average shapely toned thighs and legs, narrow shoulders, slim delicate shoulders",
                drawableRes = R.drawable.bmi_21_3,
                info = "Normal / Hourglass · 58 kg · WHR 0.70 · இடுப்பு 66 cm · பின்புறம் 94 cm · தோள் 36 cm",
                subLabel = "165 cm (5'5\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_22_2",
                label = "BMI 22.2",
                promptTag = "average medium height woman, average natural proportionate body woman, large full breasts, symmetric balanced natural breasts, firm lifted taut breasts, slim flat toned waist, smooth flat taut midriff, no waist folds, average balanced rounded buttocks, soft natural teardrop buttocks, slim slender toned arms, average shapely toned thighs and legs, narrow shoulders, slim delicate shoulders",
                drawableRes = R.drawable.bmi_22_2,
                info = "Normal / சமநிலை · 58 kg · WHR 0.75 · இடுப்பு 72 cm · பின்புறம் 96 cm · தோள் 34 cm",
                subLabel = "162 cm (5'4\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_23_0",
                label = "BMI 23.0",
                promptTag = "average medium height woman, medium build woman with soft balanced curves, large full breasts, round full sculpted breasts, firm lifted taut breasts, slim flat toned waist, soft natural midriff, subtle natural waist curve, average balanced rounded buttocks, heart-shaped A-curve buttocks, narrow upper hips, average medium balanced arms, average shapely toned thighs and legs, average balanced shoulders, medium shoulders",
                drawableRes = R.drawable.bmi_23_0,
                info = "Healthy / நடுத்தரம் · 60 kg · WHR 0.73 · இடுப்பு 70 cm · பின்புறம் 96 cm · தோள் 38 cm",
                subLabel = "162 cm (5'4\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_24_9",
                label = "BMI 24.9",
                promptTag = "average medium height woman, medium sturdy balanced athletic body woman, extra large heavy breasts, round full sculpted breasts, firm lifted taut breasts, average natural proportionate waist, soft natural midriff, subtle natural waist curve, large full curvy buttocks, soft natural teardrop buttocks, average medium balanced arms, average shapely toned thighs and legs, average balanced shoulders, medium shoulders",
                drawableRes = R.drawable.bmi_24_9,
                info = "Normal / உறுதியான நடுத்தரம் · 68 kg · WHR 0.75 · இடுப்பு 78 cm · பின்புறம் 104 cm · தோள் 38 cm",
                subLabel = "165 cm (5'5\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_25_9",
                label = "BMI 25.9",
                promptTag = "average medium height woman, medium curvy hourglass woman with defined hips and waist, extra large heavy breasts, high-profile firm round projected breasts, firm lifted taut breasts, average natural proportionate waist, slight soft love handles, gentle side waist crease, large full curvy buttocks, heart-shaped A-curve buttocks, narrow upper hips, average medium balanced arms, thick curvy full shapely thighs and legs, average balanced shoulders, medium shoulders",
                drawableRes = R.drawable.bmi_25_9,
                info = "Curvy / நடுத்தர வளைவு · 68 kg · WHR 0.73 · இடுப்பு 76 cm · பின்புறம் 104 cm · தோள் 40 cm",
                subLabel = "162 cm (5'4\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_26_4",
                label = "BMI 26.4",
                promptTag = "average medium height woman, full curvy voluptuous thick woman with wide curvy hips, thick thighs, soft curves, extra large heavy breasts, round full sculpted breasts, firm lifted taut breasts, full lush upper breast slope, average natural proportionate waist, slight soft love handles, gentle side waist crease, large full curvy buttocks, pear-shaped bottom-heavy wide low buttocks, thick soft fuller chubby upper arms, thick curvy full shapely thighs and legs, average balanced shoulders, medium shoulders",
                drawableRes = R.drawable.bmi_26_4,
                info = "Natural Chubby / நிறைவான வளைவு · 72 kg · WHR 0.75 · இடுப்பு 84 cm · பின்புறம் 112 cm · தோள் 40 cm",
                subLabel = "165 cm (5'5\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_28_0",
                label = "BMI 28.0",
                promptTag = "average medium height woman, full-figured voluptuous curvy thick woman with wide hips and full chest, extra large heavy breasts, high-profile firm round projected breasts, firm lifted taut breasts, full lush upper breast slope, average natural proportionate waist, soft natural midriff, subtle natural waist curve, large full curvy buttocks, high lifted round bubble butt, average medium balanced arms, thick curvy full shapely thighs and legs, average balanced shoulders, medium shoulders",
                drawableRes = R.drawable.bmi_28_0,
                info = "Full-Figured / பூரண வளைவு · 73 kg · WHR 0.72 · இடுப்பு 78 cm · பின்புறம் 108 cm · தோள் 40 cm",
                subLabel = "162 cm (5'4\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_28_6",
                label = "BMI 28.6",
                promptTag = "average medium height woman, chubby soft plump woman with thick curvy body, fuller tummy and arms, extra large heavy breasts, symmetric balanced natural breasts, firm lifted taut breasts, full lush upper breast slope, wide soft curvy waist, slight soft love handles, gentle side waist crease, very large heavy voluptuous wide buttocks, pear-shaped bottom-heavy wide low buttocks, thick soft fuller chubby upper arms, thick curvy full shapely thighs and legs, broad shoulders, heavy fuller shoulders",
                drawableRes = R.drawable.bmi_28_6,
                info = "Natural Chubby / சதைப்பற்று · 78 kg · WHR 0.75 · இடுப்பு 86 cm · பின்புறம் 115 cm · தோள் 41 cm",
                subLabel = "165 cm (5'5\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_30_0",
                label = "BMI 30.0",
                promptTag = "average medium height woman, plus size full-bodied plump woman with wide hips, thick thighs, fuller waist, very large voluptuous breasts, round full sculpted breasts, firm lifted taut breasts, wide soft curvy waist, visible soft waist folds and belly crease, very large heavy voluptuous wide buttocks, soft natural teardrop buttocks, thick soft fuller chubby upper arms, thick curvy full shapely thighs and legs, average balanced shoulders, medium shoulders",
                drawableRes = R.drawable.bmi_30_0,
                info = "Plus Size · ~79 kg (படத்தில் 72 kg என print உள்ளது) · WHR 0.80 · இடுப்பு 90 cm · பின்புறம் 112 cm · தோள் 40 cm",
                subLabel = "162 cm (5'4\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_32_0",
                label = "BMI 32.0",
                promptTag = "average medium height woman, heavyset thick broad plus-size woman with heavy plump build, very large voluptuous breasts, round full sculpted breasts, firm lifted taut breasts, full lush upper breast slope, wide soft curvy waist, visible soft waist folds and belly crease, very large heavy voluptuous wide buttocks, pear-shaped bottom-heavy wide low buttocks, thick soft fuller chubby upper arms, thick curvy full shapely thighs and legs, broad shoulders, heavy fuller shoulders",
                drawableRes = R.drawable.bmi_32_0,
                info = "Heavyset · 84 kg · WHR 0.78 · இடுப்பு 94 cm · பின்புறம் 120 cm · தோள் 41 cm",
                subLabel = "162 cm (5'4\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_35_0",
                label = "BMI 35.0",
                promptTag = "average medium height woman, very plus size heavy plush curvy woman, wide hips, very thick thighs, very large voluptuous breasts, high-profile firm round projected breasts, firm lifted taut breasts, full lush upper breast slope, thick plush full waist, visible soft waist folds and belly crease, very large heavy voluptuous wide buttocks, square athletic H-shape buttocks, thick soft fuller chubby upper arms, thick curvy full shapely thighs and legs, broad shoulders, heavy fuller shoulders",
                drawableRes = R.drawable.bmi_35_0,
                info = "Very Plus Size · 92 kg · WHR 0.81 · இடுப்பு 102 cm · பின்புறம் 126 cm · தோள் 44 cm",
                subLabel = "162 cm (5'4\")",
                subLabelColor = HEIGHT_RED_ARGB
            ),
            PromptChipOption(
                id = "bmi_38_0",
                label = "BMI 38.0",
                promptTag = "average medium height woman, BBW big beautiful woman, very heavy plush full-figured curvy body, very large voluptuous breasts, round full sculpted breasts, firm lifted taut breasts, full lush upper breast slope, thick plush full waist, deep plush waist folds and full soft belly rolls, very large heavy voluptuous wide buttocks, heart-shaped A-curve buttocks, narrow upper hips, thick soft fuller chubby upper arms, thick curvy full shapely thighs and legs, broad shoulders, heavy fuller shoulders",
                drawableRes = R.drawable.bmi_38_0,
                info = "BBW · 99.5 kg · WHR 0.78 · இடுப்பு 102 cm · பின்புறம் 130 cm · தோள் 44 cm",
                subLabel = "162 cm (5'4\")",
                subLabelColor = HEIGHT_RED_ARGB
            )
        )
    )
}
