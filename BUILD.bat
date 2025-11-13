@echo off
echo ========================================
echo SmartTap Attendance System - Build Script
echo ========================================
echo.

echo [1/3] Building Server...
cd Server\SmartTap.Server
dotnet restore
if %errorlevel% neq 0 (
    echo ERROR: Server restore failed!
    pause
    exit /b 1
)
dotnet build --configuration Release
if %errorlevel% neq 0 (
    echo ERROR: Server build failed!
    pause
    exit /b 1
)
cd ..\..

echo.
echo [2/3] Building Client...
cd Client\SmartTap.Client
dotnet restore
if %errorlevel% neq 0 (
    echo ERROR: Client restore failed!
    pause
    exit /b 1
)
dotnet build --configuration Release
if %errorlevel% neq 0 (
    echo ERROR: Client build failed!
    pause
    exit /b 1
)
cd ..\..

echo.
echo [3/3] Publishing...
echo Publishing Server...
cd Server\SmartTap.Server
dotnet publish --configuration Release --output ..\..\Publish\Server
cd ..\..

echo Publishing Client...
cd Client\SmartTap.Client
dotnet publish --configuration Release --output ..\..\Publish\Client
cd ..\..

echo.
echo ========================================
echo Build completed successfully!
echo Output: Publish\Server and Publish\Client
echo ========================================
pause



