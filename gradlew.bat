@ECHO OFF
IF EXIST "%~dp0\gradle\wrapper\gradle-wrapper.jar" (
  "%JAVA_HOME%\bin\java" -classpath "%~dp0\gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*
) ELSE (
  ECHO Gradle wrapper JAR missing. Please run "gradle wrapper" to regenerate.>&2
  EXIT /B 1
)
