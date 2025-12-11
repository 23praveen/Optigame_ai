#!/bin/bash

set -e

# Find the directory where this script is located
DIR="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

# Download and extract gradle if needed
GRADLE_HOME="$DIR/.gradle/gradle-8.4"
if [ ! -d "$GRADLE_HOME" ]; then
    echo "Downloading Gradle 8.4..."
    mkdir -p "$DIR/.gradle"
    cd "$DIR/.gradle"
    wget -q https://services.gradle.org/distributions/gradle-8.4-bin.zip
    unzip -q gradle-8.4-bin.zip
    rm gradle-8.4-bin.zip
    cd "$DIR"
fi

# Run gradle
exec "$GRADLE_HOME/bin/gradle" "$@"
