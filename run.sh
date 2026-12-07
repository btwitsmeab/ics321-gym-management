#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${JAVAFX_LIB:?Set JAVAFX_LIB to the JavaFX 21 lib directory for your OS}"
: "${MYSQL_JAR:?Set MYSQL_JAR to mysql-connector-j-8.4.0.jar}"
mkdir -p build
javac --module-path "$JAVAFX_LIB" --add-modules javafx.controls -d build GymData.java DatabaseConnection.java MySqlGymData.java MockGymData.java GymManagementApp.java
cp gym.css build/
java --module-path "$JAVAFX_LIB" --add-modules javafx.controls -cp "build:$MYSQL_JAR" GymManagementApp --mysql
