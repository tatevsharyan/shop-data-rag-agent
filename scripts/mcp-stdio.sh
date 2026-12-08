#!/usr/bin/env bash
# Starts the MCP server over stdio. Point an MCP client (e.g. Claude Desktop) at this script.
# Build the jar first: mvn -DskipTests package
set -euo pipefail
cd "$(dirname "$0")/.."
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/java}"
if [ -z "$JAVA" ]; then JAVA="$(/usr/libexec/java_home -v 21+ 2>/dev/null)/bin/java" || JAVA=java; fi
exec "$JAVA" -jar target/shop-assistant-0.1.0.jar --spring.profiles.active=stdio
