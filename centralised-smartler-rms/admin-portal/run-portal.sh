#!/bin/bash
# Run the admin portal (skips tests for faster startup).
# Usage: ./run-portal.sh   or   bash run-portal.sh

cd "$(dirname "$0")"

# Optional: free port 8081 if already in use
if lsof -ti :8081 >/dev/null 2>&1; then
  echo "Stopping existing process on port 8081..."
  lsof -ti :8081 | xargs kill 2>/dev/null || true
  sleep 2
fi

mkdir -p ./tmp
echo "Starting Admin Portal (tests skipped)..."
exec mvn spring-boot:run -Dmaven.test.skip=true -Dspring-boot.run.jvmArguments="-Djava.io.tmpdir=./tmp"
