# Dream Diffusion — Offline AI Image Generator

Lightweight Android (`arm64-v8a`) offline AI image generator powered by **`stable-diffusion.cpp`** with **1-tap resumable GGUF model downloads**, **Text-to-Image & Img2Img (Photo-to-Photo)**, frosted glassmorphism UI, and **1-tap Cloudinary backup**.

## Features
- **100% Offline Generation:** Runs natively on-device using `stable-diffusion.cpp` (`arm64-v8a`, `mmap`, `flash_attn`, VAE tiling).
- **1-Tap Auto-Download Models (Resumable HTTP `Range` + Foreground Service):**
  - **Realistic SD 1.5** (`realisticVisionV60B1_v51HyperVAE-Q8_0.gguf` + `Hyper-SD15-4steps-lora.safetensors` · ~1.9 GB · 4–8 steps, CFG 1.0)
  - **SDXL Lightning** (`sdxl_lightning_4step.q4_0.gguf` · ~2.4 GB · 4-step distilled SDXL, CFG 1.0)
  - **Import local `.gguf` / `.safetensors`** directly from phone storage.
- **Text-to-Image & Img2Img (Photo-to-Photo):** Adjustable denoising strength slider + zero-permission Android Photo Picker.
- **Instant Offline Smart Prompt Helper:** 0 MB RAM built-in DSLR portrait expander + random prompt dice.
- **Gallery (`All` & `Favorites`):** Heart favorites, delete confirmation, fullscreen pinch-zoom, Reuse Prompt, Use in Img2Img, Save to `Pictures/DreamDiffusion`, Share, and **1-tap Cloudinary upload** (`my-girls/offline-dream`).
- **App Bridge:** Supports `com.dreamdiffusion.action.GENERATE` and `ACTION_SEND` (`text/plain` / `prompt` extra).
