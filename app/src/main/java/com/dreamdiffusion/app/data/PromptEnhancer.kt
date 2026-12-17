package com.dreamdiffusion.app.data

object PromptEnhancer {
    private val samplePrompts = listOf(
        "RAW candid photograph of a 28-year-old Tamil South Indian woman standing outdoors in soft morning daylight, wearing a teal cotton silk saree, natural olive brown skin with visible pores, subtle smile, fine stray dark hair strands, shot on Sony A7IV 50mm f/1.8, unedited real photo, slight film grain, Kodak Portra 400",
        "unedited candid portrait photograph of a graceful Indian woman near a stone temple veranda in natural shade, jasmine flowers tucked in hair, authentic skin texture, natural lighting, shot on Canon EOS R5 85mm f/2, true-to-life colors, sharp eyes, natural depth of field",
        "natural street fashion photograph, young South Indian woman in an emerald green kurta walking outside a sunlit balcony, realistic fabric folds, natural shadows, shot on Nikon Z6 50mm lens, authentic skin tone, documentary photography style",
        "candid morning photograph of Kerala backwaters with a traditional wooden houseboat, soft overcast daylight, realistic water ripples, coconut palms, shot on Fujifilm X-T5 35mm lens, unedited travel photo, natural colors",
        "real documentary photograph of a rainy Chennai cafe table by the window, brass filter coffee davara tumbler with steam, raindrops on glass, natural moody daylight, shot on Leica Q2 28mm, subtle film grain",
        "natural daylight photograph of a golden retriever puppy sitting in green grass, crisp realistic fur strands, candid moment, shot on Sony A7III 85mm f/2.0, soft natural background blur, true colors"
    )

    private var lastIndex = -1

    fun randomPrompt(): String {
        val next = (samplePrompts.indices.filter { it != lastIndex }).random()
        lastIndex = next
        return samplePrompts[next]
    }

    /**
     * Smart Context-Aware Offline Prompt Expander:
     * Analyzes style, pose (sleeping/sitting/standing/portrait), hands, lighting, and camera cues,
     * appends only missing non-conflicting details, and respects the CLIP 75-token budget.
     */
    fun enhance(
        raw: String,
        maxTargetTokens: Int = 75,
        tokenCounter: ((String) -> Int)? = null
    ): String {
        val clean = raw.trim().trim(',').trim()
        if (clean.isEmpty()) return randomPrompt()

        val measure: (String) -> Int = tokenCounter ?: { s ->
            if (s.isBlank()) 2 else (PromptChipCatalog.estimateClipTokens(s) * 1.18f).toInt() + 2
        }

        val lower = clean.lowercase()
        val isArtStyle = listOf(
            "anime", "illustration", "painting", "watercolor", "sketch",
            "cartoon", "3d render", "cgi", "concept art", "manga"
        ).any { it in lower }

        val isSleeping = listOf("sleeping", "asleep", "lying", "pillow", "straw mat", "fetal", "prone")
            .any { it in lower }
        val isSittingOrLow = listOf("sitting", "squatting", "crouch", "kneeling", "seated", "cross-legged")
            .any { it in lower }
        val isPortrait = isSleeping || isSittingOrLow || listOf(
            "woman", "girl", "man", "boy", "portrait", "face", "lady", "headshot",
            "tamil", "indian", "saree", "kurta", "smile", "bride", "model", "selfie", "person"
        ).any { it in lower }
        val isFullBody = PromptChipCatalog.isFullBodyPrompt(clean)
        val isClosePortrait = !isSleeping && !isSittingOrLow && !isFullBody && listOf(
            "close-up", "close up", "headshot", "portrait", "face", "selfie", "chin", "smile"
        ).any { it in lower }
        val mentionsHands = isSittingOrLow || isSleeping || listOf(
            "hand", "hands", "finger", "holding", "waving", "namaste", "chin", "hair", "hug", "cuddle"
        ).any { it in lower }

        val hasPhotoPrefix = listOf("raw ", "photograph", "photo", "candid", "unedited", "dslr").any { it in lower }
        val hasSkinCue = listOf("skin texture", "skin pores", "visible pores", "authentic skin").any { it in lower }
        val hasHandCue = listOf("five fingers", "accurate hands", "natural hands", "proportioned hands").any { it in lower }
        val hasEyeCue = listOf("eyes closed", "sharp eyes", "expressive eyes", "detailed eyes").any { it in lower }
        val hasLightingCue = listOf(
            "daylight", "sunlight", "golden hour", "overcast", "studio light", "window light",
            "ambient light", "night", "neon", "lamp", "candle", "shadow", "lighting", "backlit"
        ).any { it in lower }
        val hasCameraCue = listOf(
            "sony", "canon", "nikon", "leica", "fujifilm", "kodak",
            "35mm", "50mm", "85mm", "28mm", "f/1.", "f/2.", "lens", "film grain"
        ).any { it in lower }

        val additions = mutableListOf<String>()

        if (isArtStyle) {
            if (!hasLightingCue) additions.add("cinematic lighting, soft balanced shadows")
            if ("detailed" !in lower && "intricate" !in lower) additions.add("crisp linework, clean detailed shading")
            if (mentionsHands && !hasHandCue) additions.add("accurate natural five-finger hands")
        } else {
            val prefixNeeded = !hasPhotoPrefix
            if (isPortrait) {
                if (!hasSkinCue) additions.add("natural skin texture with visible pores")
                if (isSleeping) {
                    if (!hasEyeCue) additions.add("peaceful eyes closed, calm natural expression")
                    if (!hasHandCue) additions.add("relaxed natural hands and feet")
                } else {
                    if (!hasEyeCue) additions.add("sharp expressive eyes")
                    if (mentionsHands && !hasHandCue) additions.add("natural well-proportioned five-finger hands")
                }
            } else {
                additions.add("authentic natural textures, sharp lens focus")
            }

            if (!hasLightingCue) {
                val isIndoorNight = isSleeping || listOf(
                    "night", "evening", "rain", "cafe", "bedroom", "bed", "indoor", "room", "studio"
                ).any { it in lower }
                additions.add(
                    when {
                        "night" in lower || "rain" in lower -> "moody realistic ambient night lighting, soft shadows"
                        isIndoorNight -> "soft warm ambient window light, gentle natural shadows"
                        else -> "soft natural golden daylight, realistic shadows"
                    }
                )
            }

            if (!hasCameraCue) {
                val lens = when {
                    isClosePortrait -> "shot on Canon EOS R5 85mm f/1.8"
                    isSleeping || isSittingOrLow || isFullBody || "wide" in lower -> "shot on Sony A7IV 35mm f/2.0"
                    else -> "shot on Sony A7IV 50mm f/1.8"
                }
                additions.add(lens)
            }

            if ("true-to-life" !in lower && "film grain" !in lower && "unedited" !in lower) {
                additions.add("unedited real photo, true-to-life colors")
            }

            // Build candidate respecting prefix + 75-token budget
            var current = if (prefixNeeded) {
                val withPrefix = "RAW candid photograph, $clean"
                if (measure(withPrefix) <= maxTargetTokens) withPrefix else clean
            } else {
                clean
            }

            for (cue in additions) {
                val candidate = "$current, $cue"
                if (measure(candidate) <= maxTargetTokens) {
                    current = candidate
                }
            }
            return current
        }

        var current = clean
        for (cue in additions) {
            val candidate = "$current, $cue"
            if (measure(candidate) <= maxTargetTokens) {
                current = candidate
            }
        }
        return current
    }
}
