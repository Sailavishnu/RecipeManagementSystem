#!/bin/bash
# Shell script to run Recipe Management System for macOS/Linux

echo "Starting Recipe Management System..."
echo ""

if [ ! -d "bin" ]; then
    echo "Error: bin directory not found!"
    echo "Please run compile.sh first to compile the Java files."
    exit 1
fi

echo "Starting application..."
java -cp bin main.RecipeApp

if [ $? -ne 0 ]; then
    echo ""
    echo "Application exited with an error."
fi
