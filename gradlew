#!/bin/sh
set -e
DIR="$(dirname "$0")"
if [ -f "$DIR/gradle/wrapper/gradle-wrapper.jar" ]; then
  exec "${JAVA_HOME:-java}" -classpath "$DIR/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"
else
  echo "Gradle wrapper JAR missing. Please run 'gradle wrapper' with your local Gradle installation to regenerate." >&2
  exit 1
fi
