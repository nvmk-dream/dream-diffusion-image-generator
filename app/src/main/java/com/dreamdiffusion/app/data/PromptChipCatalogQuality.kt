package com.dreamdiffusion.app.data

/**
 * High-priority studio quality, photography style, photorealism, camera/lens,
 * lighting quality, and professional image finishing multi-select pill groups.
 * Ordered first in prompt assembly via [PromptChipSection.priorityOrder] = 1..6.
 */
object PromptChipCatalogQuality {

    val imageQualityGroup = PromptChipGroup(
        id = "image_quality_master",
        title = "Image Quality – படத்தின் தரம்",
        subtitle = "படத்தின் தரம் (13 tags · Multi Select · Tap (i) for தமிழ் விளக்கம்)",
        isPillMode = true,
        multiSelect = true,
        options = listOf(
            PromptChipOption("iq_masterpiece", "Masterpiece", "masterpiece", info = "தலைசிறந்த படைப்பு"),
            PromptChipOption("iq_best_quality", "Best Quality", "best quality", info = "மிகச் சிறந்த தரம்"),
            PromptChipOption("iq_high_quality", "High Quality", "high quality", info = "உயர் தரம்"),
            PromptChipOption("iq_ultra_detailed", "Ultra Detailed", "ultra detailed", info = "மிக நுணுக்கமான விவரங்கள்"),
            PromptChipOption("iq_highly_detailed", "Highly Detailed", "highly detailed", info = "அதிக நுணுக்கமான விவரங்கள்"),
            PromptChipOption("iq_fine_details", "Fine Details", "fine details", info = "நுண்ணிய விவரங்கள்"),
            PromptChipOption("iq_intricate_details", "Intricate Details", "intricate details", info = "மிக நுட்பமான விவரங்கள்"),
            PromptChipOption("iq_sharp_focus", "Sharp Focus", "sharp focus", info = "தெளிவான Focus"),
            PromptChipOption("iq_crystal_clear", "Crystal Clear", "crystal clear", info = "மிகத் தெளிவான படம்"),
            PromptChipOption("iq_high_definition", "High Definition", "high definition", info = "உயர் வரையறைத் தரம்"),
            PromptChipOption("iq_ultra_high_res", "Ultra High Resolution", "ultra high resolution", info = "மிக உயர்ந்த தெளிவுத்திறன்"),
            PromptChipOption("iq_8k", "8K", "8k", info = "8K தெளிவுத்திறன்"),
            PromptChipOption("iq_4k", "4K", "4k", info = "4K தெளிவுத்திறன்")
        )
    )

    val photographyStyleGroup = PromptChipGroup(
        id = "photography_style_pro",
        title = "Photography Style – புகைப்பட பாணி",
        subtitle = "புகைப்பட பாணி (14 tags · Multi Select · Tap (i) for தமிழ் விளக்கம்)",
        isPillMode = true,
        multiSelect = true,
        options = listOf(
            PromptChipOption("ps_raw_photo", "RAW Photo", "RAW photo", info = "RAW புகைப்படத் தோற்றம்"),
            PromptChipOption("ps_professional", "Professional Photography", "professional photography", info = "தொழில்முறை புகைப்படம்"),
            PromptChipOption("ps_dslr", "DSLR Photography", "DSLR photography", info = "DSLR கேமரா புகைப்படம்"),
            PromptChipOption("ps_medium_portrait", "Medium Portrait Photography", "medium portrait photography", info = "நடுத்தர அளவிலான Portrait புகைப்படம்"),
            PromptChipOption("ps_studio", "Studio Photography", "studio photography", info = "ஸ்டுடியோ புகைப்படம்"),
            PromptChipOption("ps_editorial", "Editorial Photography", "editorial photography", info = "இதழ் அட்டைப் புகைப்பட பாணி"),
            PromptChipOption("ps_fashion", "Fashion Photography", "fashion photography", info = "ஃபேஷன் புகைப்படம்"),
            PromptChipOption("ps_beauty", "Beauty Photography", "beauty photography", info = "அழகியல் புகைப்படம்"),
            PromptChipOption("ps_cinematic", "Cinematic Photography", "cinematic photography", info = "சினிமா பாணி புகைப்படம்"),
            PromptChipOption("ps_documentary", "Documentary Photography", "documentary photography", info = "ஆவணப் புகைப்பட பாணி"),
            PromptChipOption("ps_candid", "Candid Photography", "candid photography", info = "இயல்பான தருணப் புகைப்படம்"),
            PromptChipOption("ps_fine_art", "Fine Art Photography", "fine art photography", info = "கலைநயமிக்க புகைப்படம்"),
            PromptChipOption("ps_lifestyle", "Lifestyle Photography", "lifestyle photography", info = "வாழ்க்கைமுறை புகைப்படம்"),
            PromptChipOption("ps_commercial", "Commercial Photography", "commercial photography", info = "விளம்பரப் புகைப்படம்")
        )
    )

    val photorealismGroup = PromptChipGroup(
        id = "photorealism_natural",
        title = "Photorealism – இயற்கையான புகைப்படத் தோற்றம்",
        subtitle = "இயற்கையான புகைப்படத் தோற்றம் (12 tags · Multi Select · Tap (i) for தமிழ் விளக்கம்)",
        isPillMode = true,
        multiSelect = true,
        options = listOf(
            PromptChipOption("pr_photorealistic", "Photorealistic", "photorealistic", info = "உண்மையான புகைப்படம் போன்ற தோற்றம்"),
            PromptChipOption("pr_hyperrealistic", "Hyperrealistic", "hyperrealistic", info = "மிகைப்படுத்தப்பட்ட நிஜத்தன்மை"),
            PromptChipOption("pr_ultra_realistic", "Ultra Realistic", "ultra realistic", info = "மிக உயர்ந்த நிஜத்தன்மை"),
            PromptChipOption("pr_true_to_life", "True-to-Life", "true-to-life", info = "இயல்பான நிஜத் தோற்றம்"),
            PromptChipOption("pr_natural_appearance", "Natural Appearance", "natural appearance", info = "இயற்கையான தோற்றம்"),
            PromptChipOption("pr_realistic_anatomy", "Realistic Human Anatomy", "realistic human anatomy", info = "இயல்பான மனித உடற்கூறியல்"),
            PromptChipOption("pr_natural_skin", "Natural Skin Texture", "natural skin texture", info = "இயற்கையான சருமப் பரப்பு"),
            PromptChipOption("pr_skin_pores", "Realistic Skin Pores", "realistic skin pores", info = "இயற்கையான சருமத் துளைகள்"),
            PromptChipOption("pr_hair_strands", "Detailed Hair Strands", "detailed hair strands", info = "நுணுக்கமான தலைமுடி இழைகள்"),
            PromptChipOption("pr_realistic_lighting", "Realistic Lighting", "realistic lighting", info = "இயற்கையான ஒளியமைப்பு"),
            PromptChipOption("pr_natural_shadows", "Natural Shadows", "natural shadows", info = "இயற்கையான நிழல்கள்"),
            PromptChipOption("pr_accurate_color", "Accurate Color Reproduction", "accurate color reproduction", info = "துல்லியமான நிறப் பிரதிபலிப்பு")
        )
    )

    val cameraLensQualityGroup = PromptChipGroup(
        id = "camera_lens_quality",
        title = "Camera & Lens Quality",
        subtitle = "கேமரா & லென்ஸ் தரம் (10 tags · Multi Select · Tap (i) for தமிழ் விளக்கம்)",
        isPillMode = true,
        multiSelect = true,
        options = listOf(
            PromptChipOption("clq_85mm_portrait", "85mm Portrait Lens", "85mm portrait lens", info = "85mm Portrait லென்ஸ்"),
            PromptChipOption("clq_50mm", "50mm Lens", "50mm lens", info = "50mm லென்ஸ்"),
            PromptChipOption("clq_35mm", "35mm Lens", "35mm lens", info = "35mm லென்ஸ்"),
            PromptChipOption("clq_dslr_camera", "DSLR Camera", "DSLR camera", info = "DSLR கேமரா"),
            PromptChipOption("clq_mirrorless", "Mirrorless Camera", "mirrorless camera", info = "Mirrorless கேமரா"),
            PromptChipOption("clq_shallow_dof", "Shallow Depth of Field", "shallow depth of field", info = "குறைந்த ஆழக் குவியத் தெளிவு"),
            PromptChipOption("clq_deep_dof", "Deep Depth of Field", "deep depth of field", info = "அதிக ஆழக் குவியத் தெளிவு"),
            PromptChipOption("clq_bokeh_bg", "Bokeh Background", "bokeh background", info = "மங்கலான பின்னணி ஒளிவட்டம்"),
            PromptChipOption("clq_tack_sharp", "Tack Sharp Details", "tack sharp details", info = "மிகத் துல்லியமான விவரங்கள்"),
            PromptChipOption("clq_natural_lens", "Natural Lens Rendering", "natural lens rendering", info = "இயல்பான லென்ஸ் தோற்றம்")
        )
    )

    val lightingQualityGroup = PromptChipGroup(
        id = "lighting_quality_pro",
        title = "Lighting Quality – ஒளியமைப்பு",
        subtitle = "ஒளியமைப்பு (10 tags · Multi Select · Tap (i) for தமிழ் விளக்கம்)",
        isPillMode = true,
        multiSelect = true,
        options = listOf(
            PromptChipOption("lq_soft_studio", "Soft Studio Lighting", "soft studio lighting", info = "மென்மையான ஸ்டுடியோ ஒளி"),
            PromptChipOption("lq_natural_window", "Natural Window Light", "natural window light", info = "இயற்கையான ஜன்னல் ஒளி"),
            PromptChipOption("lq_golden_hour", "Golden Hour Lighting", "golden hour lighting", info = "மாலை நேர தங்க ஒளி"),
            PromptChipOption("lq_cinematic", "Cinematic Lighting", "cinematic lighting", info = "சினிமா ஒளியமைப்பு"),
            PromptChipOption("lq_three_point", "Three-Point Lighting", "three-point lighting", info = "மூன்று திசை ஒளியமைப்பு"),
            PromptChipOption("lq_rembrandt", "Rembrandt Lighting", "Rembrandt lighting", info = "Rembrandt பாணி ஒளியமைப்பு"),
            PromptChipOption("lq_soft_diffused", "Soft Diffused Lighting", "soft diffused lighting", info = "பரவலான மென்மையான ஒளி"),
            PromptChipOption("lq_volumetric", "Volumetric Lighting", "volumetric lighting", info = "ஒளிக்கதிர் பரவல்"),
            PromptChipOption("lq_balanced_exposure", "Balanced Exposure", "balanced exposure", info = "சமநிலையான ஒளிப்பதிவு"),
            PromptChipOption("lq_hdr", "High Dynamic Range", "high dynamic range", info = "விரிவான ஒளி–நிழல் விவரம்")
        )
    )

    val imageFinishingGroup = PromptChipGroup(
        id = "professional_image_finishing",
        title = "Professional Image Finishing",
        subtitle = "தொழில்முறை பட மெருகூட்டல் (10 tags · Multi Select · Tap (i) for தமிழ் விளக்கம்)",
        isPillMode = true,
        multiSelect = true,
        options = listOf(
            PromptChipOption("pif_color_grading", "Color Grading", "color grading", info = "நிறச் சீரமைப்பு"),
            PromptChipOption("pif_natural_grading", "Natural Color Grading", "natural color grading", info = "இயற்கையான நிறச் சீரமைப்பு"),
            PromptChipOption("pif_film_color", "Film Color Science", "film color science", info = "திரைப்பட நிறத் தொழில்நுட்பத் தோற்றம்"),
            PromptChipOption("pif_pro_retouch", "Professional Retouching", "professional retouching", info = "தொழில்முறை படத் திருத்தம்"),
            PromptChipOption("pif_fine_texture", "Fine Texture Preservation", "fine texture preservation", info = "நுண்ணிய Texture பாதுகாப்பு"),
            PromptChipOption("pif_detailed_highlights", "Detailed Highlights", "detailed highlights", info = "நுணுக்கமான ஒளிப் பிரகாசம்"),
            PromptChipOption("pif_detailed_shadows", "Detailed Shadows", "detailed shadows", info = "நுணுக்கமான நிழல்கள்"),
            PromptChipOption("pif_clean_render", "Clean Image Rendering", "clean image rendering", info = "தெளிவான பட உருவாக்கம்"),
            PromptChipOption("pif_natural_contrast", "Natural Contrast", "natural contrast", info = "இயற்கையான Contrast"),
            PromptChipOption("pif_hdr_detail", "High Dynamic Range Detail", "high dynamic range detail", info = "விரிவான ஒளி–நிழல் விவரம்")
        )
    )
}
