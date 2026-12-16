#!/bin/bash
set -e
./compile.sh

echo "Compiling unit tests..."
javac -encoding UTF-8 -cp bin -d bin -source 8 -target 8 \
  test/service/RecipeServiceTest.java \
  test/service/AuthenticationServiceTest.java

echo "Running unit tests..."
java -cp bin service.RecipeServiceTest
java -cp bin service.AuthenticationServiceTest

echo "All tests passed!"
