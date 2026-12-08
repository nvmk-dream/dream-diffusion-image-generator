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
     * Zero-MB instant offline RAW camera prompt expander — avoids painterly buzzwords
     * like "masterpiece" or "cinematic" so SD 1.5 renders genuine photographic textures.
     */
    fun enhance(raw: String): String {
        val clean = raw.trim()
        if (clean.isEmpty()) return randomPrompt()
        val lower = clean.lowercase()
        val hasCameraCue = listOf("raw candid", "sony a7", "canon eos", "kodak portra", "unedited", "anime", "illustration", "painting").any { it in lower }
        if (hasCameraCue && clean.length > 120) return clean

        val isPortrait = listOf(
            "woman", "girl", "man", "boy", "portrait", "face", "lady",
            "tamil", "indian", "saree", "smile", "bride", "model", "selfie", "person"
        ).any { it in lower }

        return if (isPortrait) {
            "RAW candid photograph, $clean, visible skin pores, natural skin texture, fine stray hairs, soft natural daylight, shot on Sony A7IV 50mm f/1.8, unedited real photo, true-to-life colors, slight Kodak Portra 400 film grain"
        } else {
            "RAW unedited photograph, $clean, natural daylight, authentic textures, realistic shadows, sharp lens focus, shot on Canon EOS R5 35mm f/2.8, true-to-life colors, subtle natural film grain"
        }
    }
}
