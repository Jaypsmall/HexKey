#include <jni.h>
#include <string>
#include <cmath>
#include <cstdio>
#include <algorithm>
#include <android/bitmap.h>

namespace {

struct HexKeyState {
    float targetR = 1.0f;
    float targetG = 1.0f;
    float targetB = 1.0f;
    float tolerance = 0.30f;
    float goldBrightness = 1.00f;
    int outputMode = 0;      // 0 = GOLD, 1 = CROMA
    int effectMode = 1;      // 0 = ONDA, 1 = ATOMO
    bool effectEnabled = true;
    int lastTapX = 0;
    int lastTapY = 0;
};

HexKeyState g_state;

bool parseHexColor(const std::string& raw, float& outR, float& outG, float& outB) {
    std::string hex = raw;
    if (!hex.empty() && hex[0] == '#') {
        hex.erase(0, 1);
    }
    if (hex.size() == 3) {
        std::string expanded;
        expanded.reserve(6);
        for (char c : hex) {
            expanded.push_back(c);
            expanded.push_back(c);
        }
        hex = expanded;
    }
    if (hex.size() != 6) {
        return false;
    }

    unsigned int value = 0;
    if (std::sscanf(hex.c_str(), "%x", &value) != 1) {
        return false;
    }

    outR = static_cast<float>((value >> 16) & 0xFF) / 255.0f;
    outG = static_cast<float>((value >> 8) & 0xFF) / 255.0f;
    outB = static_cast<float>(value & 0xFF) / 255.0f;
    return true;
}

std::string rgbToHex(int r, int g, int b) {
    int cr = std::clamp(r, 0, 255);
    int cg = std::clamp(g, 0, 255);
    int cb = std::clamp(b, 0, 255);
    char buf[8];
    std::snprintf(buf, sizeof(buf), "#%02X%02X%02X", cr, cg, cb);
    return std::string(buf);
}

} // namespace

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_jaylizapp_hexkey_engine_HexKeyEngine_setTargetHex(
        JNIEnv* env,
        jobject /* thiz */,
        jstring hexStr) {
    if (!hexStr) return JNI_FALSE;
    const char* chars = env->GetStringUTFChars(hexStr, nullptr);
    if (!chars) return JNI_FALSE;

    float r = 1.0f, g = 1.0f, b = 1.0f;
    bool ok = parseHexColor(chars, r, g, b);
    env->ReleaseStringUTFChars(hexStr, chars);

    if (ok) {
        g_state.targetR = r;
        g_state.targetG = g;
        g_state.targetB = b;
        return JNI_TRUE;
    }
    return JNI_FALSE;
}

JNIEXPORT void JNICALL
Java_com_jaylizapp_hexkey_engine_HexKeyEngine_setShaderParams(
        JNIEnv* /* env */,
        jobject /* thiz */,
        jfloat tolerance,
        jfloat goldBrightness,
        jint outputMode,
        jint effectMode,
        jboolean effectEnabled) {
    g_state.tolerance = std::clamp(tolerance, 0.01f, 1.50f);
    g_state.goldBrightness = std::clamp(goldBrightness, 0.10f, 3.00f);
    g_state.outputMode = outputMode;
    g_state.effectMode = effectMode;
    g_state.effectEnabled = (effectEnabled == JNI_TRUE);
}

JNIEXPORT jstring JNICALL
Java_com_jaylizapp_hexkey_engine_HexKeyEngine_onTapSampleRgb(
        JNIEnv* env,
        jobject /* thiz */,
        jint tapX,
        jint tapY,
        jint r,
        jint g,
        jint b) {
    g_state.lastTapX = tapX;
    g_state.lastTapY = tapY;
    g_state.targetR = std::clamp(r, 0, 255) / 255.0f;
    g_state.targetG = std::clamp(g, 0, 255) / 255.0f;
    g_state.targetB = std::clamp(b, 0, 255) / 255.0f;

    std::string hex = rgbToHex(r, g, b);
    return env->NewStringUTF(hex.c_str());
}

JNIEXPORT void JNICALL
Java_com_jaylizapp_hexkey_engine_HexKeyEngine_processBitmapNative(
        JNIEnv* env,
        jobject /* thiz */,
        jobject bitmap) {
    AndroidBitmapInfo info;
    void* pixels = nullptr;
    if (AndroidBitmap_getInfo(env, bitmap, &info) < 0) return;
    if (info.format != ANDROID_BITMAP_FORMAT_RGBA_8888) return;
    if (AndroidBitmap_lockPixels(env, bitmap, &pixels) < 0) return;

    int width = info.width;
    int height = info.height;
    uint32_t* line = static_cast<uint32_t*>(pixels);

    for (int y = 0; y < height; ++y) {
        uint32_t* px = line;
        for (int x = 0; x < width; ++x) {
            uint32_t color = *px;
            int a = (color >> 24) & 0xFF;
            int r = (color >> 16) & 0xFF;
            int g = (color >> 8) & 0xFF;
            int b = color & 0xFF;

            float rf = r / 255.0f;
            float gf = g / 255.0f;
            float bf = b / 255.0f;

            if (g_state.outputMode == 0) {
                // GOLD Mode: Cinematic Metallic Gold Color Grading & Shader
                float lum = rf * 0.299f + gf * 0.587f + bf * 0.114f;
                float intensity = lum * g_state.goldBrightness;
                intensity = std::clamp(intensity, 0.0f, 1.0f);

                float nr = (0.76f + (1.0f - 0.76f) * intensity) * intensity;
                float ng = (0.60f + (0.95f - 0.60f) * intensity) * intensity;
                float nb = (0.28f + (0.66f - 0.28f) * intensity) * intensity;

                if (g_state.effectEnabled) {
                    if (g_state.effectMode == 0) {
                        float wave = std::sin(y * 0.05f + x * 0.03f) * 0.2f + 0.8f;
                        nr *= wave; ng *= wave; nb *= wave;
                    } else {
                        float cx = width / 2.0f;
                        float cy = height / 2.0f;
                        float dx = x - cx;
                        float dy = y - cy;
                        float r_dist = std::sqrt(dx*dx + dy*dy);
                        float atom = std::sin(r_dist * 0.03f) * 0.2f + 0.8f;
                        nr *= atom; ng *= atom; nb *= atom;
                    }
                }

                // Blend original color with gold tone (50% original + 50% gold shader)
                float blend = 0.55f;
                float finalR = rf * (1.0f - blend) + nr * blend;
                float finalG = gf * (1.0f - blend) + ng * blend;
                float finalB = bf * (1.0f - blend) + nb * blend;

                r = static_cast<int>(std::clamp(finalR * 255.0f, 0.0f, 255.0f));
                g = static_cast<int>(std::clamp(finalG * 255.0f, 0.0f, 255.0f));
                b = static_cast<int>(std::clamp(finalB * 255.0f, 0.0f, 255.0f));
            } else {
                // CROMA Mode: Chroma key / color matching
                float dr = rf - g_state.targetR;
                float dg = gf - g_state.targetG;
                float db = bf - g_state.targetB;
                float dist = std::sqrt(dr * dr + dg * dg + db * db);

                if (dist <= g_state.tolerance) {
                    r = 0; g = 255; b = 0;
                }
            }

            *px = (a << 24) | (r << 16) | (g << 8) | b;
            px++;
        }
        line = reinterpret_cast<uint32_t*>(reinterpret_cast<char*>(line) + info.stride);
    }

    AndroidBitmap_unlockPixels(env, bitmap);
}

} // extern "C"
