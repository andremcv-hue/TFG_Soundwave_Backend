@echo off
set JAVA_EXE=%JAVA_HOME%\bin\java.exe
set MAVEN_PROJECTBASEDIR=%~dp0
"%JAVA_EXE%" -jar "%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar" %*
