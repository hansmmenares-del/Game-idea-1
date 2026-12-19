#!/bin/bash

PROJECT_DIR="$HOME/Desktop/projects/game/nogunnofun/nogunnofun"

cd "$PROJECT_DIR" || exit 1

export JDK_JAVA_OPTIONS="--sun-misc-unsafe-memory-access=allow"

mvn -q compile exec:java
