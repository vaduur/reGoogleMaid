package dev.local.ace6tdiscover;
interface IDiscoverBridge {
    String inspect();
    String restore(String apkPath);
    void destroy();
}
