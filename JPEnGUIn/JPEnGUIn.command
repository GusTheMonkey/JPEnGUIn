#!/bin/bash
# Launches JPEnGUIn. Keep this file in the game folder (next to the
# .class files and the lib folder). Make an alias to it for the Desktop.

# Move into the folder this file lives in, wherever it is launched from
cd "$(dirname "$0")"

# Stop with a message if Java isn't installed
if ! command -v java >/dev/null 2>&1; then
    echo "Java was not found. Install a JDK, then try again."
    read -n 1 -s -r -p "Press any key to close..."
    exit 1
fi

# Optional: uncomment to recompile on every launch (slower)
# javac -cp "lib/gson-2.15.0.jar" *.java

java -cp ".:lib/gson-2.15.0.jar" Jpenguin
