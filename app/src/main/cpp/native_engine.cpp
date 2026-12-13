#include <jni.h>
#include <string>
#include <sstream>
#include <thread>
#include <sys/utsname.h>
#include <unistd.h>

static bool exists(const char* path) { return access(path, F_OK) == 0; }
static bool readable(const char* path) { return access(path, R_OK) == 0; }

static std::string abi() {
#if defined(__aarch64__)
    return "arm64-v8a";
#elif defined(__x86_64__)
    return "x86_64";
#elif defined(__arm__)
    return "armeabi-v7a";
#else
    return "unknown";
#endif
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_primepc_app_MainActivity_nativeEngineReport(JNIEnv* env, jobject) {
    std::ostringstream o;
    struct utsname u {};
    o << "PRIME PC 0.4.0 NATIVE DIAGNOSTICS\n";
    o << "Native library: loaded\nABI: " << abi() << "\n";
    o << "Logical CPU threads: " << std::thread::hardware_concurrency() << "\n";
    if (uname(&u) == 0) o << "Kernel: " << u.sysname << " " << u.release << "\nMachine: " << u.machine << "\n";
    const char* paths[] = {"/dev/kvm", "/dev/gunyah", "/dev/gzvm"};
    const char* names[] = {"Linux KVM", "Qualcomm Gunyah", "MediaTek GenieZone"};
    o << "\nVirtualization device visibility (app sandbox):\n";
    for (int i = 0; i < 3; ++i) {
        o << names[i] << ": " << (exists(paths[i]) ? (readable(paths[i]) ? "visible/readable" : "visible, access restricted") : "not visible") << "\n";
    }
    o << "\nThis check is informational only. A visible node does not prove VM access or acceleration.";
    return env->NewStringUTF(o.str().c_str());
}
