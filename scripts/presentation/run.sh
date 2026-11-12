#!/bin/sh
# Run from repository root. Dependencies come from the project's existing Maven cache.
set -eu
PRESENTATION_CP="$HOME/.m2/repository/com/mysql/mysql-connector-j/8.3.0/mysql-connector-j-8.3.0.jar:$HOME/.m2/repository/org/springframework/security/spring-security-crypto/6.2.2/spring-security-crypto-6.2.2.jar:$HOME/.m2/repository/org/springframework/spring-jcl/6.1.4/spring-jcl-6.1.4.jar"
exec java -cp "$PRESENTATION_CP" scripts/presentation/PresentationData.java "$@"
