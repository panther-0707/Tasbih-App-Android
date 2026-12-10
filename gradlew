#!/bin/bash

# Gradle wrapper script for Unix
# This file should be replaced with the actual gradlew from Android Studio

APP_BASE_NAME="${0##*/}"
APP_HOME="$( cd "${0%/*}" &> /dev/null && pwd )"

# Resolve the actual gradle command
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

exec gradle "$@"
