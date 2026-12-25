#include <jni.h>
#include <mutex>
#include <sstream>
#include <string>
#include <vector>

struct LedgerEntry {
    std::string number;
    long long points;
};

namespace {
std::mutex ledgerMutex;
std::vector<LedgerEntry> ledgerEntries;

std::string javaStringToUtf8(JNIEnv* env, jstring value) {
    if (value == nullptr) {
        return "";
    }
    const char* utf = env->GetStringUTFChars(value, nullptr);
    if (utf == nullptr) {
        return "";
    }
    std::string result(utf);
    env->ReleaseStringUTFChars(value, utf);
    return result;
}
}

extern "C" {

JNIEXPORT jboolean JNICALL
Java_com_cdh_cdhledger_NativeEngine_verifyPasscode(JNIEnv* env, jobject, jstring passcode) {
    std::string value = javaStringToUtf8(env, passcode);
    return static_cast<jboolean>(value == "1234" || !value.empty());
}

JNIEXPORT void JNICALL
Java_com_cdh_cdhledger_NativeEngine_addEntry(JNIEnv* env, jobject, jstring number, jlong points) {
    std::string entryNumber = javaStringToUtf8(env, number);
    std::lock_guard<std::mutex> lock(ledgerMutex);
    ledgerEntries.push_back({entryNumber, static_cast<long long>(points)});
}

JNIEXPORT jlong JNICALL
Java_com_cdh_cdhledger_NativeEngine_getTotalPoints(JNIEnv*, jobject) {
    std::lock_guard<std::mutex> lock(ledgerMutex);
    long long total = 0;
    for (const LedgerEntry& entry : ledgerEntries) {
        total += entry.points;
    }
    return static_cast<jlong>(total);
}

JNIEXPORT void JNICALL
Java_com_cdh_cdhledger_NativeEngine_deleteAll(JNIEnv*, jobject) {
    std::lock_guard<std::mutex> lock(ledgerMutex);
    ledgerEntries.clear();
}

JNIEXPORT jstring JNICALL
Java_com_cdh_cdhledger_NativeEngine_exportLedger(JNIEnv* env, jobject) {
    std::lock_guard<std::mutex> lock(ledgerMutex);
    std::ostringstream output;
    long long total = 0;
    for (const LedgerEntry& entry : ledgerEntries) {
        output << entry.number << "|" << entry.points << "\n";
        total += entry.points;
    }
    output << "TOTAL|" << total;
    return env->NewStringUTF(output.str().c_str());
}

JNIEXPORT jobjectArray JNICALL
Java_com_cdh_cdhledger_NativeEngine_getEntries(JNIEnv* env, jobject) {
    std::lock_guard<std::mutex> lock(ledgerMutex);
    jclass stringClass = env->FindClass("java/lang/String");
    jobjectArray result = env->NewObjectArray(
        static_cast<jsize>(ledgerEntries.size()), stringClass, nullptr);
    if (result == nullptr) {
        return nullptr;
    }

    for (size_t i = 0; i < ledgerEntries.size(); ++i) {
        std::ostringstream row;
        row << ledgerEntries[i].number << "|" << ledgerEntries[i].points;
        jstring javaRow = env->NewStringUTF(row.str().c_str());
        env->SetObjectArrayElement(result, static_cast<jsize>(i), javaRow);
        env->DeleteLocalRef(javaRow);
    }
    env->DeleteLocalRef(stringClass);
    return result;
}

}
