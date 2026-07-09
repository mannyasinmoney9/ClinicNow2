@REM ----------------------------------------------------------------------------
@REM Maven Start Up Batch script (Spring Boot Maven Wrapper)
@REM ----------------------------------------------------------------------------
@IF "%__MVNW_ARG0_NAME__%"=="" (SET __MVNW_ARG0_NAME__=%~nx0)
@SET ___MVNW_UNFROZEN_PROJECT_BASEDIR=%__MVNW_PROJECT_BASEDIR__%
@SET __MVNW_PROJECT_BASEDIR__=%~dp0
@SET __MVNW_PROJECT_BASEDIR__=%__MVNW_PROJECT_BASEDIR__:~0,-1%
@SET __MVNW_WRAPPER_DIR__=%__MVNW_PROJECT_BASEDIR__%.mvn\wrapper

@SET MVNW_REPOURL=
@SET __MVNW_WRAPPER_JAR__=%__MVNW_WRAPPER_DIR__%\maven-wrapper.jar
@IF EXIST "%__MVNW_WRAPPER_JAR__%" GOTO validateMavenInstallation

@SET __MVNW_DOWNLOAD_URL__=https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar
@ECHO Downloading Maven Wrapper from: %__MVNW_DOWNLOAD_URL__%
@powershell -Command "&{"^
  "$webclient = new-object System.Net.WebClient;"^
  "if (-not ([string]::IsNullOrEmpty('%MVNW_USERNAME%') -and [string]::IsNullOrEmpty('%MVNW_PASSWORD%'))) {"^
  "$webclient.Credentials = new-object System.Net.NetworkCredential('%MVNW_USERNAME%', '%MVNW_PASSWORD%');"^
  "}"^
  "$webclient.DownloadFile('%__MVNW_DOWNLOAD_URL__%', '%__MVNW_WRAPPER_JAR___%');"^
  "}"
@IF "%ERRORLEVEL%"=="0" GOTO validateMavenInstallation
@DEL /F "%__MVNW_WRAPPER_JAR__%" 2>NUL
@ECHO Failed to download Maven wrapper jar. Please install Maven manually.
@EXIT /B 1

:validateMavenInstallation
@SET MAVEN_PROJECTBASEDIR=%__MVNW_PROJECT_BASEDIR__%

@IF "%JAVA_HOME%"=="" (
  @FOR /F "tokens=*" %%i IN ('where java 2^>NUL') DO (
    @SET __MVNW_JAVA__=%%i
    @GOTO foundJava
  )
  @ECHO Error: JAVA_HOME not set and java not found in PATH.
  @EXIT /B 1
)
@SET __MVNW_JAVA__=%JAVA_HOME%\bin\java.exe

:foundJava
@SET __MVNW_CLASSPATH__=%__MVNW_WRAPPER_JAR__%
@"%__MVNW_JAVA__%" ^
  -classpath "%__MVNW_CLASSPATH__%" ^
  "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" ^
  org.apache.maven.wrapper.MavenWrapperMain %*
@IF NOT "%ERRORLEVEL%"=="0" EXIT /B %ERRORLEVEL%
