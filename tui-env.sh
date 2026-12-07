#!/bin/bash
set -e

if [ "$#" -eq 0 ]; then
    printf 'Usage: bash tui-env.sh <command> [arguments...]\n' >&2
    exit 2
fi

export TUI_ROOT="$HOME/tui-tools/assessment"
export JAVA_HOME="${JAVA_HOME:-$(/usr/libexec/java_home -v 21)}"
export ANDROID_HOME="$TUI_ROOT/sdk-view"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export ANDROID_USER_HOME="$TUI_ROOT/android"
export ANDROID_EMULATOR_HOME="$ANDROID_USER_HOME"
export ANDROID_AVD_HOME="$ANDROID_USER_HOME/avd"
export APPIUM_HOME="$TUI_ROOT/cache/appium"
export npm_config_cache="$TUI_ROOT/cache/npm"
export npm_config_userconfig="$TUI_ROOT/npmrc"
export npm_config_globalconfig="$TUI_ROOT/npm-globalrc"
export npm_config_registry="https://registry.npmjs.org/"
export ANDROID_SERIAL=emulator-5556
unset ADB_SERVER_SOCKET ANDROID_ADB_SERVER_PORT ANDROID_ADB_SERVER_ADDRESS
export PATH="$TUI_ROOT/runtime/node_modules/.bin:$TUI_ROOT/tools/apache-maven-3.10.2/bin:$TUI_ROOT/tools/node-v24.23.0-darwin-arm64/bin:$ANDROID_HOME/cmdline-tools/22.0/bin:$JAVA_HOME/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:/usr/bin:/bin:/usr/sbin:/sbin"

if [ "$1" = mvn ]; then
    project_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
    shift
    exec mvn -s "$project_dir/.mvn/tui-settings.xml" "-Dmaven.repo.local=$TUI_ROOT/cache/maven" "$@"
fi

exec "$@"
