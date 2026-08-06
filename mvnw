#!/bin/sh
# Maven Wrapper startup script

# Determine the project base directory
PRG="$0"
while [ -h "$PRG" ]; do
  ls=`ls -ld "$PRG"`
  link=`expr "$ls" : '.*-> \(.*\)$'`
  if expr "$link" : '/.*' > /dev/null; then
    PRG="$link"
  else
    PRG="`dirname "$PRG"`/$link"
  fi
done
SAVED="`pwd`"
cd "`dirname "$PRG"`/" >/dev/null
APP_HOME="`pwd -P`"
cd "$SAVED" >/dev/null

# Use the Java from JAVA_HOME if set, otherwise from PATH
if [ -n "$JAVA_HOME" ]; then
  JAVA_EXEC="$JAVA_HOME/bin/java"
else
  JAVA_EXEC="java"
fi

# Build classpath
CLASSPATH="$APP_HOME/.mvn/wrapper/maven-wrapper.jar"

# Maven wrapper properties
MAVEN_OPTS="${MAVEN_OPTS} -Dmaven.multiModuleProjectDirectory=$APP_HOME"
MAVEN_OPTS="${MAVEN_OPTS} -Dfile.encoding=UTF-8"

exec "$JAVA_EXEC" -classpath "$CLASSPATH" \
  $MAVEN_OPTS \
  org.apache.maven.wrapper.MavenWrapperMain \
  "$@"
