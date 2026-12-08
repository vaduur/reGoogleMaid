#!/system/bin/sh
# GPL-3.0-only. Verified PLR110 / ColorOS 17.0.1.200 / launcher 17.5.5.
# No installation commit, package disabling, data clearing or firmware writes.
set -u
work=/data/local/tmp/regooglemaid-discover17
uri=content://com.oplus.customize.coreapp.configmanager.configprovider.AppFeatureProvider/app_feature
apk="$1"
action() { CLASSPATH="$apk" app_process /system/bin dev.local.ace6tdiscover.DiscoverConfigAction "$@"; }
snapshot() { content query --uri "$uri" --projection featurename:parameters:lists --sort featurename 2>&1 | sed 's/^Row: [0-9]* //' | sort; }
native_bound() { dumpsys activity services com.google.android.googlequicksearchbox 2>/dev/null | grep 'DrawerOverlayService c:com.android.launcher' >/dev/null; }
restore_table() {
    action restore || return 1
    sleep 2
    snapshot > "$work/after.txt"
    cmp -s "$work/before.txt" "$work/after.txt" || { echo ERROR_ORIGINAL_TABLE_NOT_RESTORED; return 1; }
    echo ORIGINAL_TABLE_RESTORED
}
cleanup() {
    if restore_table; then
        pm install-abandon "$session" >/dev/null 2>&1 || { echo ERROR_ABANDON_STAGE; return 1; }
        rm -f "$work/active"
        rmdir "$work/lock" 2>/dev/null
    fi
}
if [ "${2:-}" = failsafe ]; then
    session="$3"; token="$4"
    sleep 30
    [ "$(cat "$work/active" 2>/dev/null)" = "$token" ] || exit 0
    cleanup
    exit 0
fi
[ "$(id -u)" = 2000 ] || { echo ERROR_SHIZUKU_SHELL_REQUIRED; exit 1; }
if native_bound; then echo NATIVE_ALREADY_ACTIVE; exit 0; fi
[ "$(getprop ro.product.model)" = PLR110 ] || { echo ERROR_UNREVIEWED_MODEL; exit 1; }
[ "$(getprop ro.build.version.sdk)" = 37 ] || { echo ERROR_UNREVIEWED_ANDROID; exit 1; }
[ "$(getprop ro.build.display.id)" = 'PLR110_17.0.1.200(CN01)' ] || { echo ERROR_UNREVIEWED_FIRMWARE; exit 1; }
version=$(dumpsys package com.android.launcher | sed -n 's/.*versionCode=\([0-9]*\).*/\1/p' | sed -n '1p')
[ "$version" = 170050005 ] || { echo ERROR_UNREVIEWED_LAUNCHER; exit 1; }
if dumpsys window policy | grep 'showing=true' >/dev/null; then echo ERROR_UNLOCK_HOME_FIRST; exit 1; fi
timeout 8s dumpsys activity provider com.oplus.customize.appfeature.configprovider.AppFeatureProvider | grep 'ActionFolder action_featureId countrySwitch_0:CN$' >/dev/null || { echo ERROR_UNEXPECTED_COUNTRY_CONFIGURATION; exit 1; }
mkdir "$work/lock" 2>/dev/null || { echo ERROR_TRANSACTION_LOCKED; exit 1; }
snapshot > "$work/before.txt"
if ! grep -Fx 'featurename=com.android.launcher.CN_VERSION, parameters=NULL, lists=NULL' "$work/before.txt" >/dev/null; then rmdir "$work/lock"; echo ERROR_UNEXPECTED_BASELINE; exit 1; fi
bytes=$(wc -c <"$work/discover17.xml" | tr -d ' ')
result=$(pm install-create --pkg dev.local.maidconfigstage -S "$bytes" 2>&1)
session=$(printf '%s\n' "$result" | sed -n 's/.*\[\([0-9]*\)\].*/\1/p')
if [ -z "$session" ]; then rmdir "$work/lock"; echo ERROR_CREATE_STAGE; exit 1; fi
if ! pm install-write -S "$bytes" "$session" maid.xml "$work/discover17.xml" >/dev/null 2>&1; then pm install-abandon "$session" >/dev/null; rmdir "$work/lock"; echo ERROR_WRITE_STAGE; exit 1; fi
token="$session"
echo "$token" > "$work/active"
trap cleanup EXIT HUP INT TERM
nohup sh "$work/bootstrap17.sh" "$apk" failsafe "$session" "$token" </dev/null >"$work/failsafe.log" 2>&1 &
action apply "$session" || exit 1
sleep 2
snapshot > "$work/during.txt"
grep -F 'featurename=com.android.launcher.CN_VERSION, parameters=boolean:false,' "$work/during.txt" >/dev/null || { echo ERROR_CN_FLAG_NOT_APPLIED; exit 1; }
grep -F 'featurename=com.android.launcher.OVERLAY_GOOGLE_DISCOVER, parameters=boolean:true,' "$work/during.txt" >/dev/null || { echo ERROR_GOOGLE_FLAG_NOT_APPLIED; exit 1; }
sed '/featurename=com.android.launcher.CN_VERSION,/d; /featurename=com.android.launcher.OVERLAY_GOOGLE_DISCOVER,/d' "$work/before.txt" > "$work/other-before.txt"
sed '/featurename=com.android.launcher.CN_VERSION,/d; /featurename=com.android.launcher.OVERLAY_GOOGLE_DISCOVER,/d' "$work/during.txt" > "$work/other-during.txt"
cmp -s "$work/other-before.txt" "$work/other-during.txt" || { echo ERROR_UNRELATED_FEATURE_CHANGE; exit 1; }
echo ONLY_DISCOVER_FLAGS_CHANGED
settings put secure assistant_screen_type 2 || exit 1
am force-stop com.android.launcher || exit 1
am start -a android.intent.action.MAIN -c android.intent.category.HOME || exit 1
sleep 8
restore_table || exit 1
pm install-abandon "$session" >/dev/null 2>&1 || exit 1
rm -f "$work/active"
rmdir "$work/lock"
trap - EXIT HUP INT TERM
if native_bound; then echo NATIVE_READY; else echo ERROR_NATIVE_NOT_BOUND; exit 1; fi
