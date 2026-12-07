#include <jni.h>
#include <android/log.h>
#include <atomic>
#include <cstdint>
#include <cstring>
#include <mutex>
#include <string>
#include <vector>

#include "stable-diffusion.h"

#define LOG_TAG "DreamSDJNI"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace {

JavaVM* g_jvm = nullptr;
std::mutex g_ctx_mutex;
sd_ctx_t* g_ctx = nullptr;
std::atomic<sd_ctx_t*> g_active_ctx{nullptr};
std::string g_loaded_sig;
std::string g_last_error;

std::mutex g_cb_mutex;
jobject g_listener_global = nullptr;
jmethodID g_on_progress_mid = nullptr;
std::atomic<bool> g_log_registered{false};

std::string jstringToStd(JNIEnv* env, jstring jstr) {
    if (!jstr) return "";
    const char* chars = env->GetStringUTFChars(jstr, nullptr);
    if (!chars) return "";
    std::string out(chars);
    env->ReleaseStringUTFChars(jstr, chars);
    return out;
}

void setLastError(const std::string& msg) {
    g_last_error = msg;
    if (!msg.empty()) {
        LOGE("%s", msg.c_str());
    }
}

void sdLogCallback(enum sd_log_level_t level, const char* text, void* /*data*/) {
    if (!text) return;
    switch (level) {
        case SD_LOG_ERROR:
            __android_log_print(ANDROID_LOG_ERROR, "SDCPP", "%s", text);
            break;
        case SD_LOG_WARN:
            __android_log_print(ANDROID_LOG_WARN, "SDCPP", "%s", text);
            break;
        case SD_LOG_INFO:
            __android_log_print(ANDROID_LOG_INFO, "SDCPP", "%s", text);
            break;
        default:
            break;
    }
}

void sdProgressCallback(const sd_generation_progress_t* progress, void* /*userdata*/) {
    if (!progress || !g_jvm) return;

    JNIEnv* env = nullptr;
    bool attached = false;
    int getEnvRes = g_jvm->GetEnv(reinterpret_cast<void**>(&env), JNI_VERSION_1_6);
    if (getEnvRes == JNI_EDETACHED) {
        if (g_jvm->AttachCurrentThread(&env, nullptr) != JNI_OK || !env) {
            return;
        }
        attached = true;
    } else if (getEnvRes != JNI_OK || !env) {
        return;
    }

    jobject listenerLocal = nullptr;
    jmethodID mid = nullptr;
    {
        std::lock_guard<std::mutex> lock(g_cb_mutex);
        if (g_listener_global && g_on_progress_mid) {
            listenerLocal = env->NewLocalRef(g_listener_global);
            mid = g_on_progress_mid;
        }
    }

    if (listenerLocal && mid) {
        const char* stageC = progress->stage ? progress->stage : "working";
        const char* detailC = progress->detail ? progress->detail : "";
        jstring jStage = env->NewStringUTF(stageC);
        jstring jDetail = env->NewStringUTF(detailC);
        env->CallVoidMethod(
            listenerLocal,
            mid,
            jStage,
            jDetail,
            static_cast<jlong>(progress->completed),
            static_cast<jlong>(progress->total)
        );
        if (env->ExceptionCheck()) {
            env->ExceptionClear();
        }
        if (jStage) env->DeleteLocalRef(jStage);
        if (jDetail) env->DeleteLocalRef(jDetail);
        env->DeleteLocalRef(listenerLocal);
    }

    if (attached) {
        g_jvm->DetachCurrentThread();
    }
}

void clearProgressListenerLocked(JNIEnv* env) {
    if (g_listener_global) {
        env->DeleteGlobalRef(g_listener_global);
        g_listener_global = nullptr;
    }
    g_on_progress_mid = nullptr;
}

} // namespace

JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM* vm, void* /*reserved*/) {
    g_jvm = vm;
    return JNI_VERSION_1_6;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_dreamdiffusion_app_engine_NativeSdEngine_nativeGetLastError(JNIEnv* env, jobject /*thiz*/) {
    std::string err = g_last_error;
    if (err.empty()) {
        const char* sdErr = sd_get_last_error();
        if (sdErr) err = sdErr;
    }
    return env->NewStringUTF(err.c_str());
}

extern "C" JNIEXPORT jint JNICALL
Java_com_dreamdiffusion_app_engine_NativeSdEngine_nativeGetPhysicalCores(JNIEnv* /*env*/, jobject /*thiz*/) {
    int32_t cores = sd_get_num_physical_cores();
    return cores > 0 ? cores : 4;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_dreamdiffusion_app_engine_NativeSdEngine_nativeListDevices(JNIEnv* env, jobject /*thiz*/) {
    char buf[1024];
    std::memset(buf, 0, sizeof(buf));
    size_t written = sd_list_devices(buf, sizeof(buf) - 1);
    if (written == 0) {
        return env->NewStringUTF("CPU (ARMv8.2 NEON)");
    }
    buf[sizeof(buf) - 1] = '\0';
    return env->NewStringUTF(buf);
}

extern "C" JNIEXPORT jboolean JNICALL
Java_com_dreamdiffusion_app_engine_NativeSdEngine_nativeLoadModel(
    JNIEnv* env,
    jobject /*thiz*/,
    jstring jModelPath,
    jstring jTaesdPath,
    jstring jBackend,
    jint threads,
    jboolean convDirect,
    jobject jListener
) {
    if (!g_log_registered.exchange(true)) {
        sd_set_log_callback(sdLogCallback, nullptr, false);
    }

    const std::string modelPath = jstringToStd(env, jModelPath);
    const std::string taesdPath = jstringToStd(env, jTaesdPath);
    const std::string backend = jstringToStd(env, jBackend);
    const int safeThreads = threads > 0 ? threads : 4;
    if (modelPath.empty()) {
        setLastError("Model path is empty.");
        return JNI_FALSE;
    }

    const std::string sig = modelPath + "|" + taesdPath + "|" + backend + "|" +
                            std::to_string(safeThreads) + "|" + (convDirect == JNI_TRUE ? "1" : "0");

    {
        std::lock_guard<std::mutex> cbLock(g_cb_mutex);
        clearProgressListenerLocked(env);
        if (jListener) {
            jclass cls = env->GetObjectClass(jListener);
            if (cls) {
                g_on_progress_mid = env->GetMethodID(cls, "onProgress", "(Ljava/lang/String;Ljava/lang/String;JJ)V");
                if (g_on_progress_mid) {
                    g_listener_global = env->NewGlobalRef(jListener);
                }
                env->DeleteLocalRef(cls);
            }
        }
    }

    std::lock_guard<std::mutex> lock(g_ctx_mutex);
    g_last_error.clear();

    if (g_ctx && g_loaded_sig == sig) {
        LOGI("Model context already loaded with matching options.");
        return JNI_TRUE;
    }

    if (g_ctx) {
        LOGI("Unloading previous model context...");
        sd_ctx_set_progress_callback(g_ctx, nullptr, nullptr, nullptr);
        sd_ctx_free(g_ctx);
        g_active_ctx.store(nullptr, std::memory_order_release);
        g_ctx = nullptr;
        g_loaded_sig.clear();
    }

    sd_ctx_opt_t* opt = sd_ctx_opt_create();
    if (!opt) {
        setLastError("Failed to allocate sd_ctx_opt_t.");
        return JNI_FALSE;
    }

    sd_status_t st = sd_opt_set_string(opt, "model_path", modelPath.c_str());
    if (st != SD_STATUS_OK) {
        setLastError(std::string("Invalid model_path option: ") + (sd_get_last_error() ? sd_get_last_error() : ""));
        sd_opt_free(opt);
        return JNI_FALSE;
    }

    if (!taesdPath.empty()) {
        if (sd_opt_set_string(opt, "taesd_path", taesdPath.c_str()) == SD_STATUS_OK) {
            sd_opt_set_bool(opt, "tae_preview_only", false);
            LOGI("Fast TAESD enabled: %s", taesdPath.c_str());
        } else {
            LOGW("Could not set taesd_path: %s", sd_get_last_error() ? sd_get_last_error() : "");
        }
    }

    if (!backend.empty() && backend != "auto") {
        if (sd_opt_set_string(opt, "backend", backend.c_str()) != SD_STATUS_OK) {
            LOGW("Backend '%s' not accepted, using auto", backend.c_str());
        }
    }

    sd_opt_set_int(opt, "n_threads", safeThreads);
    sd_opt_set_bool(opt, "enable_mmap", true);
    sd_opt_set_bool(opt, "flash_attn", true);
    sd_opt_set_bool(opt, "auto_fit", true);
    sd_opt_set_bool(opt, "vae_conv_direct", convDirect == JNI_TRUE);
    sd_opt_set_bool(opt, "diffusion_conv_direct", convDirect == JNI_TRUE);
    sd_opt_set_string(opt, "lora_apply_mode", "immediately");

    LOGI("Creating sd_ctx: model=%s backend=%s threads=%d taesd=%s convDirect=%d",
         modelPath.c_str(), backend.c_str(), safeThreads,
         taesdPath.empty() ? "off" : "on", convDirect == JNI_TRUE ? 1 : 0);

    sd_ctx_t* newCtx = nullptr;
    st = sd_ctx_create(opt, &newCtx);

    // If explicit GPU backend failed (e.g. Vulkan driver issue), retry automatically on CPU!
    if ((st != SD_STATUS_OK || !newCtx) && backend != "cpu") {
        LOGW("Primary backend failed (status=%d), retrying with CPU fallback...", (int)st);
        sd_opt_set_string(opt, "backend", "cpu");
        st = sd_ctx_create(opt, &newCtx);
    }
    sd_opt_free(opt);

    if (st != SD_STATUS_OK || !newCtx) {
        const char* err = sd_get_last_error();
        setLastError(std::string("Failed to load model (status=") + std::to_string((int)st) + "): " + (err ? err : "unknown error"));
        return JNI_FALSE;
    }

    sd_progress_options_t progOpt{};
    progOpt.console_progress = false;
    progOpt.preview.mode = "none";
    progOpt.preview.interval = 0;
    progOpt.preview.denoised = false;
    progOpt.preview.noisy = false;
    sd_ctx_set_progress_callback(newCtx, sdProgressCallback, nullptr, &progOpt);

    g_ctx = newCtx;
    g_active_ctx.store(newCtx, std::memory_order_release);
    g_loaded_sig = sig;
    LOGI("Model ready: %s (version=%s)", modelPath.c_str(), sd_get_model_version_name(g_ctx));
    return JNI_TRUE;
}

extern "C" JNIEXPORT jintArray JNICALL
Java_com_dreamdiffusion_app_engine_NativeSdEngine_nativeGenerateImage(
    JNIEnv* env,
    jobject /*thiz*/,
    jstring jPrompt,
    jstring jNegativePrompt,
    jint width,
    jint height,
    jint steps,
    jfloat cfgScale,
    jlong seed,
    jstring jSampler,
    jstring jScheduler,
    jboolean vaeTiling,
    jstring jLoraPath,
    jfloat loraMultiplier,
    jbyteArray jInitImageRgb,
    jint initWidth,
    jint initHeight,
    jfloat strength,
    jobject jListener
) {
    {
        std::lock_guard<std::mutex> cbLock(g_cb_mutex);
        clearProgressListenerLocked(env);
        if (jListener) {
            jclass cls = env->GetObjectClass(jListener);
            if (cls) {
                g_on_progress_mid = env->GetMethodID(cls, "onProgress", "(Ljava/lang/String;Ljava/lang/String;JJ)V");
                if (g_on_progress_mid) {
                    g_listener_global = env->NewGlobalRef(jListener);
                }
                env->DeleteLocalRef(cls);
            }
        }
    }

    std::lock_guard<std::mutex> lock(g_ctx_mutex);
    g_last_error.clear();

    if (!g_ctx) {
        setLastError("Model is not loaded.");
        return nullptr;
    }

    sd_cancel_generation(g_ctx, SD_CANCEL_RESET);

    sd_img_gen_opt_t* gen = sd_img_gen_opt_create();
    if (!gen) {
        setLastError("Failed to allocate sd_img_gen_opt_t.");
        return nullptr;
    }

    const std::string prompt = jstringToStd(env, jPrompt);
    const std::string negPrompt = jstringToStd(env, jNegativePrompt);
    const std::string sampler = jstringToStd(env, jSampler);
    const std::string scheduler = jstringToStd(env, jScheduler);
    const std::string loraPath = jstringToStd(env, jLoraPath);

    sd_opt_set_string(gen, "prompt", prompt.c_str());
    if (!negPrompt.empty()) {
        sd_opt_set_string(gen, "negative_prompt", negPrompt.c_str());
    }
    sd_opt_set_int(gen, "width", width);
    sd_opt_set_int(gen, "height", height);
    sd_opt_set_int(gen, "batch_count", 1);
    sd_opt_set_int(gen, "seed", static_cast<int64_t>(seed));
    sd_opt_set_int(gen, "sample.steps", steps);
    sd_opt_set_float(gen, "sample.guidance.txt_cfg", static_cast<double>(cfgScale));
    sd_opt_set_bool(gen, "vae_tiling.enabled", vaeTiling == JNI_TRUE);

    if (!sampler.empty() && sampler != "auto") {
        if (sd_opt_set_string(gen, "sample.method", sampler.c_str()) != SD_STATUS_OK) {
            LOGW("Sampler '%s' not accepted, falling back to auto", sampler.c_str());
        }
    }
    if (!scheduler.empty() && scheduler != "auto") {
        if (sd_opt_set_string(gen, "sample.scheduler", scheduler.c_str()) != SD_STATUS_OK) {
            LOGW("Scheduler '%s' not accepted, falling back to auto", scheduler.c_str());
        }
    }
    if (sampler == "tcd") {
        sd_opt_set_float(gen, "sample.eta", 0.5);
    }

    if (!loraPath.empty()) {
        sd_lora_t lora{};
        lora.is_high_noise = false;
        lora.multiplier = loraMultiplier > 0.0f ? loraMultiplier : 0.85f;
        lora.path = loraPath.c_str();
        if (sd_opt_set_loras(gen, "loras", &lora, 1) != SD_STATUS_OK) {
            LOGW("Could not attach LoRA '%s': %s", loraPath.c_str(), sd_get_last_error() ? sd_get_last_error() : "");
        }
    }

    if (jInitImageRgb != nullptr && initWidth > 0 && initHeight > 0) {
        const size_t expectedBytes = static_cast<size_t>(initWidth) * static_cast<size_t>(initHeight) * 3u;
        const jsize actualLen = env->GetArrayLength(jInitImageRgb);
        if (static_cast<size_t>(actualLen) >= expectedBytes) {
            jbyte* rawRgb = env->GetByteArrayElements(jInitImageRgb, nullptr);
            if (rawRgb) {
                int64_t shape[3] = {3, initWidth, initHeight};
                sd_tensor_t* initTensor = sd_tensor_create(SD_TENSOR_U8, 3, shape, rawRgb, expectedBytes);
                env->ReleaseByteArrayElements(jInitImageRgb, rawRgb, JNI_ABORT);
                if (initTensor) {
                    sd_opt_set_tensor(gen, "init_image", initTensor);
                    sd_tensor_free(initTensor);
                    double clampedStrength = static_cast<double>(strength);
                    if (clampedStrength < 0.05) clampedStrength = 0.05;
                    if (clampedStrength > 0.98) clampedStrength = 0.98;
                    sd_opt_set_float(gen, "strength", clampedStrength);
                    LOGI("Img2Img enabled: %dx%d strength=%.2f", initWidth, initHeight, clampedStrength);
                }
            }
        }
    }

    LOGI("Generating %dx%d steps=%d cfg=%.2f sampler=%s scheduler=%s tiling=%d loraMul=%.2f",
         width, height, steps, cfgScale, sampler.c_str(), scheduler.c_str(),
         vaeTiling == JNI_TRUE ? 1 : 0, loraMultiplier);

    sd_result_t* result = nullptr;
    sd_status_t st = sd_generate_image(g_ctx, gen, &result);
    sd_opt_free(gen);

    if (st == SD_STATUS_CANCELLED) {
        setLastError("CANCELLED");
        if (result) sd_result_free(result);
        return nullptr;
    }

    if (st != SD_STATUS_OK || !result) {
        const char* err = sd_get_last_error();
        setLastError(std::string("Generation failed (status=") + std::to_string((int)st) + "): " + (err ? err : "unknown error"));
        if (result) sd_result_free(result);
        return nullptr;
    }

    if (sd_result_get_image_count(result) == 0) {
        setLastError("Engine returned 0 images.");
        sd_result_free(result);
        return nullptr;
    }

    const sd_tensor_t* img = sd_result_get_image(result, 0);
    if (!img || sd_tensor_type(img) != SD_TENSOR_U8 || sd_tensor_rank(img) < 3) {
        setLastError("Unexpected output image tensor format.");
        sd_result_free(result);
        return nullptr;
    }

    const int64_t outC = sd_tensor_dim(img, 0);
    const int64_t outW = sd_tensor_dim(img, 1);
    const int64_t outH = sd_tensor_dim(img, 2);
    const uint8_t* data = static_cast<const uint8_t*>(sd_tensor_data(img));
    const size_t totalPixels = static_cast<size_t>(outW) * static_cast<size_t>(outH);

    if (!data || outC < 3 || outW <= 0 || outH <= 0) {
        setLastError("Invalid output image dimensions.");
        sd_result_free(result);
        return nullptr;
    }

    std::vector<jint> packed(2 + totalPixels);
    packed[0] = static_cast<jint>(outW);
    packed[1] = static_cast<jint>(outH);

    for (size_t i = 0; i < totalPixels; ++i) {
        const size_t base = i * static_cast<size_t>(outC);
        const uint32_t r = data[base + 0];
        const uint32_t g = data[base + 1];
        const uint32_t b = data[base + 2];
        const uint32_t a = (outC >= 4) ? data[base + 3] : 0xFFu;
        packed[2 + i] = static_cast<jint>((a << 24) | (r << 16) | (g << 8) | b);
    }

    sd_result_free(result);

    jintArray outArr = env->NewIntArray(static_cast<jsize>(packed.size()));
    if (!outArr) {
        setLastError("Out of memory allocating output bitmap array.");
        return nullptr;
    }
    env->SetIntArrayRegion(outArr, 0, static_cast<jsize>(packed.size()), packed.data());
    return outArr;
}

extern "C" JNIEXPORT void JNICALL
Java_com_dreamdiffusion_app_engine_NativeSdEngine_nativeCancel(JNIEnv* /*env*/, jobject /*thiz*/) {
    sd_ctx_t* ctx = g_active_ctx.load(std::memory_order_acquire);
    if (ctx) {
        sd_cancel_generation(ctx, SD_CANCEL_ALL);
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_dreamdiffusion_app_engine_NativeSdEngine_nativeUnload(JNIEnv* env, jobject /*thiz*/) {
    std::lock_guard<std::mutex> lock(g_ctx_mutex);
    if (g_ctx) {
        sd_ctx_set_progress_callback(g_ctx, nullptr, nullptr, nullptr);
        sd_ctx_free(g_ctx);
        g_active_ctx.store(nullptr, std::memory_order_release);
        g_ctx = nullptr;
        g_loaded_sig.clear();
    }
    std::lock_guard<std::mutex> cbLock(g_cb_mutex);
    clearProgressListenerLocked(env);
}
