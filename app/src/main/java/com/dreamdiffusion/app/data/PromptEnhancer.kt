package com.dreamdiffusion.app.data

object PromptEnhancer {
    private val samplePrompts = listOf(
        "photorealistic DSLR portrait, natural skin texture, cinematic soft bokeh lighting, 85mm lens, portrait of a 28-year-old Tamil South Indian woman, luminous olive brown skin, warm brown eyes, wavy dark hair, gentle smile, silk saree in peacock blue and gold",
        "cinematic golden hour portrait of a graceful Indian woman by a sunlit temple veranda, jasmine flowers in hair, warm rim light, shallow depth of field, 85mm f/1.4, ultra-detailed film grain",
        "editorial fashion photograph, modern South Indian model in emerald green gown, soft studio key lighting, crisp catchlights in eyes, luxury magazine cover aesthetic, sharp focus",
        "serene misty morning over Kerala backwaters with a wooden houseboat, golden sunrise reflections on calm water, lush coconut palms, National Geographic landscape photography, 35mm lens",
        "cozy rainy Chennai cafe window at dusk, warm amber fairy lights, steaming filter coffee brass davara tumbler, soft bokeh droplets on glass, photorealistic mood shot",
        "cute golden retriever puppy sitting in a sunlit wildflower meadow, soft pastel bokeh background, crisp fur detail, warm morning light, DSLR 85mm photograph",
        "dreamy royal peacock with iridescent turquoise and gold feathers unfolding in a sunlit palace courtyard, baroque filigree shadows, ultra sharp wildlife photography",
        "futuristic neo-tokyo night street after rain, glowing cyan and gold neon reflections on wet asphalt, cinematic blade runner color grading, 24mm wide angle"
    )

    private var lastIndex = -1

    fun randomPrompt(): String {
        val next = (samplePrompts.indices.filter { it != lastIndex }).random()
        lastIndex = next
        return samplePrompts[next]
    }

    /**
     * Zero-MB instant offline prompt expander — turns a short idea into a rich DSLR prompt
     * without requiring a 1 GB LLM download.
     */
    fun enhance(raw: String): String {
        val clean = raw.trim()
        if (clean.isEmpty()) return randomPrompt()
        val lower = clean.lowercase()
        val hasPhotoCue = listOf("photoreal", "dslr", "85mm", "cinematic", "anime", "illustration", "painting").any { it in lower }
        if (hasPhotoCue && clean.length > 110) return clean

        val isPortrait = listOf("woman", "girl", "man", "boy", "portrait", "face", "lady", "tamil", "indian", "saree", "smile", "bride", "model").any { it in lower }
        return if (isPortrait) {
            "photorealistic DSLR portrait, natural skin texture, warm soft bokeh lighting, 85mm f/1.4 lens, sharp catchlights in eyes, $clean, ultra detailed, authentic film tones, masterpiece"
        } else {
            "photorealistic high-resolution photograph, cinematic golden lighting, rich textures, sharp focus, balanced composition, $clean, 35mm lens, crisp detail, stunning atmosphere"
        }
    }
}
