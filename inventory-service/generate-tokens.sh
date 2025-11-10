#!/bin/bash

# Script to generate JWT tokens for testing
# This script compiles the project and runs the JwtTokenGenerator utility

cd "$(dirname "$0")"

echo "Compiling project..."
mvn compile -q

if [ $? -ne 0 ]; then
    echo "Compilation failed!"
    exit 1
fi

echo "Generating JWT tokens..."
echo ""

# Get classpath with all dependencies
CLASSPATH="target/classes"
for jar in $(mvn dependency:build-classpath -q -Dmdep.outputFile=/dev/stdout 2>/dev/null | tr ':' '\n'); do
    CLASSPATH="$CLASSPATH:$jar"
done

# Run the token generator
java -cp "$CLASSPATH" com.example.inventory_service.util.JwtTokenGenerator


