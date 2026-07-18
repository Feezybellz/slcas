#!/bin/bash
cd "$(dirname "$0")"
mkdir -p bin
javac -d bin src/*/*.java
if [ $? -eq 0 ]; then
    echo "Compilation successful. Starting application..."
    java -cp bin gui.MainWindow
else
    echo "Compilation failed."
fi
