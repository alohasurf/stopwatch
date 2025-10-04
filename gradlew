#!/usr/bin/env bash

##############################################################################
##
##  Gradle start up script for UN*X
##
##############################################################################

# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass
# any JVM options to this script.
DEFAULT_JVM_OPTS=""

APP_NAME="Gradle"
APP_BASE_NAME=`basename "$0"`

# Use the maximum available, or set MAX_FD != -1 to use that value.
MAX_FD="maximum"

# For Darwin, add options to specify how the application appears in the dock
# and the menu bar.
if [ `uname -s` = "Darwin" ]; then
    GRADLE_OPTS="-Xdock:name=$APP_NAME -Xdock:icon=\"$GRADLE_HOME/media/gradle.icns\""
fi

# OS specific support (must be 'true' or 'false').
cygwin=false
msys=false
darwin=false
nonstop=false
case "`uname`" in
  CYGWIN* )
    cygwin=true
    ;;
  Darwin* )
    darwin=true
    ;;
  MINGW* )
    msys=true
    ;;
  NONSTOP* )
    nonstop=true
    ;;
esac

# Attempt to set APP_HOME
# Resolve links: $0 may be a link
PRG="$0"
# Need this for relative symlinks.
while [ -h "$PRG" ] ; do
    ls=`ls -ld "$PRG"`
    link=`expr "$ls" : '.*-> \(.*\)$'`
    if expr "$link" : '/.*' > /dev/null; then
        PRG="$link"
    else
        PRG=`dirname "$PRG"`"/$link"
    fi
done
SAVED="`pwd`"
cd "`dirname \"$PRG\"`/" >/dev/null
APP_HOME="`pwd -P`"
cd "$SAVED" >/dev/null

# Add the gradle binary to the path
export PATH=$APP_HOME/bin:$PATH

# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the executables
        JAVACMD="$JAVA_HOME/jre/sh/java"
    else
        JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
else
    JAVACMD="java"
    which java >/dev/null 2>&1 || die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
fi

# Increase the maximum number of open file descriptors on solaris
if [ `uname -s` = "SunOS" ]; then
    if [ "$MAX_FD" = "maximum" -o "$MAX_FD" = "max" ]; then
        # Use the system maximum
        MAX_FD=`ulimit -H -n`
    fi
    ulimit -n $MAX_FD
fi

# For Cygwin, switch paths to Windows format before running java
if $cygwin ; then
    APP_HOME=`cygpath --path --windows "$APP_HOME"`
    CLASSPATH=`cygpath --path --windows "$CLASSPATH"`
    JAVACMD=`cygpath --unix "$JAVACMD"`

    # We build the pattern for arguments to be converted to Windows paths
    ROOTDIRSRAW=`find -L / -maxdepth 1 -mindepth 1 -type d 2>/dev/null`
    SEP=""
    for dir in $ROOTDIRSRAW ; do
        ROOTDIRS="$ROOTDIRS$SEP$dir"
        SEP="|"
    done
    NATIVE_PAT="^($ROOTDIRS|/cygdrive/[a-zA-Z])"
    # The following arguments have to be converted
    # These/this patterns reasoning can be found here:
    # https://github.com/gradle/gradle/issues/1207
    CONVERT_REQUIRED_PAT="^(--init-script|--system-prop|-D|--build-file|-b|-p|--project-dir|-I)"
    # A list of arguments which should not be converted
    CONVERT_EXCLUDE_ARGS="--version|-v"
fi

# Escape application args
save () {
    for i do
        if $cygwin ; then
            i=`cygpath --path --windows "$i"`
        fi
        printf %s\\n "$i" | sed "s/'/'\\\\''/g;1s/^/'/;\$s/\$/'/"
    done
    echo " "
}
APP_ARGS_EXPANDED=$(save "$@")

# Collect all arguments for the java command, following the shell quoting and substitution rules
eval set -- $DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS -Dorg.gradle.appname="$APP_BASE_NAME" -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$APP_ARGS_EXPANDED"

if $cygwin ; then
    # Convert paths for Cygwin
    ARGS=
    while [ $# -gt 0 ]; do
        ARG=$1
        if [[ $ARG == --*=* ]]; then
          # --foo=bar is seen as a single argument
          ARG_NAME=`expr -- "$ARG" : '\([^=]*\)'`
          ARG_VALUE=`expr -- "$ARG" : '[^=]*=\(.*\)'`
          if [[ $ARG_NAME =~ $CONVERT_REQUIRED_PAT ]]; then
              if [[ $ARG_VALUE =~ $NATIVE_PAT ]]; then
                  ARG_VALUE=`cygpath -w "$ARG_VALUE"`
              fi
          fi
          ARGS="$ARGS '$ARG_NAME=$ARG_VALUE'"
        else
            if [[ $ARG =~ $CONVERT_REQUIRED_PAT && $# -gt 1 ]]; then
                # Convert the next argument
                if [[ $2 =~ $NATIVE_PAT ]]; then
                    ARG2=`cygpath -w "$2"`
                    ARGS="$ARGS '$ARG' '$ARG2'"
                    shift
                else
                    ARGS="$ARGS '$ARG' '$2'"
                    shift
                fi
            elif [[ $ARG =~ $CONVERT_EXCLUDE_ARGS ]]; then
                # This argument should not be converted
                ARGS="$ARGS '$ARG'"
            else
                # This argument should be converted if it is a path
                if [[ $ARG =~ $NATIVE_PAT ]]; then
                    ARG=`cygpath -w "$ARG"`
                fi
                ARGS="$ARGS '$ARG'"
            fi
        fi
        shift
    done
    eval set -- $ARGS
fi

# Start the wrapper
exec "$JAVACMD" "$@"