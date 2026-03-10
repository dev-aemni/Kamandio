@echo off
title Kamandio Builder
color 0A

echo ==========================================
echo      CLEANING OLD CLASS FILES...
echo ==========================================
:: /S = Recursive (all subfolders), /Q = Quiet (no ask)
if exist "com\kamandio" (
    del /S /Q "com\kamandio\*.class"
) else (
    echo Error: 'src' folder not found!
    pause
    exit
)

echo.
echo ==========================================
echo      COMPILING JAVA SOURCES...
echo ==========================================
:: Compile starting from com.kamandio.Main, including all dependencies
javac -sourcepath . com/kamandio/Main.java

:: Check if javac failed
if %errorlevel% neq 0 (
    color 0C
    echo.
    echo [ERROR] COMPILATION FAILED!
    echo Check the errors above.
    pause
    exit
)

echo.
echo ==========================================
echo      RUNNING KAMANDIO...
echo ==========================================
:: Run the compiled program
java com.kamandio.Main

pause