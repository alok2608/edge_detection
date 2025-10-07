#include <jni.h>
#include <vector>
#include <android/log.h>
#include <opencv2/core.hpp>
#include <opencv2/imgproc.hpp>

#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, "edgelib", __VA_ARGS__)

static void rgbaBytesToMat(const jbyte* rgba, int width, int height, cv::Mat& out) {
    out.create(height, width, CV_8UC4);
    memcpy(out.data, rgba, width * height * 4);
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_example_edgedetection_NativeBridge_processEdges(
        JNIEnv* env, jobject /*thiz*/, jbyteArray inputRGBA,
        jint width, jint height, jint mode) {

    const jsize len = env->GetArrayLength(inputRGBA);
    std::vector<jbyte> input(len);
    env->GetByteArrayRegion(inputRGBA, 0, len, input.data());

    cv::Mat rgba;
    rgbaBytesToMat(input.data(), width, height, rgba);

    cv::Mat outputRGBA(height, width, CV_8UC4);
    if (mode == 1) {
        cv::Mat gray, edges;
        cv::cvtColor(rgba, gray, cv::COLOR_RGBA2GRAY);
        cv::Canny(gray, edges, 80, 150);
        cv::cvtColor(edges, outputRGBA, cv::COLOR_GRAY2RGBA);
    } else {
        outputRGBA = rgba.clone();
    }

    jbyteArray out = env->NewByteArray(width * height * 4);
    env->SetByteArrayRegion(out, 0, width * height * 4, reinterpret_cast<jbyte*>(outputRGBA.data));
    return out;
}

