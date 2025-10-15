@ECHO OFF
REM --- This script fixes the compilation and execution errors for the JavaFX map ---

REM 1. Define the CLASSPATH variable, including the current directory (.)
SET JAVAFX_JARS=javafx.base.jar;javafx.controls.jar;javafx.fxml.jar;javafx.web.jar;javafx.swing.jar;javafx.graphics.jar
SET CLASSPATH=.;%JAVAFX_JARS%

REM 2. Define the MODULEPATH needed for compilation and running
SET MODULEPATH=.;%JAVAFX_JARS%
SET MODULES=javafx.base,javafx.controls,javafx.fxml,javafx.web,javafx.swing,javafx.graphics

ECHO Compiling with module support to find all symbols...
javac --module-path %MODULEPATH% --add-modules %MODULES% -cp %CLASSPATH% *.java

IF %ERRORLEVEL% NEQ 0 (
    ECHO.
    ECHO --- COMPILATION FAILED! ---
    ECHO Error: Cannot find JavaFX symbols. Ensure all JAR files are in this folder.
) ELSE (
    ECHO.
    ECHO --- COMPILATION SUCCESSFUL! ---
    ECHO Running the Actual Map Application...
    
    REM 3. Run the application with the graphics fix and module path, bypassing the PowerShell errors
    java -Dprism.order=es2 --module-path %MODULEPATH% --add-modules %MODULES% -cp . InteractiveMapSimulator
)

PAUSE