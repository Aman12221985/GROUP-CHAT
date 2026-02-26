# GroupChat - Java Version Fix Script (PowerShell)

Write-Host "============================================" -ForegroundColor Cyan
Write-Host "GroupChat - Java Version Fix Script" -ForegroundColor Cyan
Write-Host "============================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "Current Java version:" -ForegroundColor Yellow
java -version
Write-Host ""

Write-Host "Searching for Java 17 installations..." -ForegroundColor Yellow
Write-Host ""

# Common JDK installation paths
$jdk17Paths = @(
    "C:\Program Files\Eclipse Adoptium\jdk-17*",
    "C:\Program Files\Java\jdk-17*",
    "C:\Program Files\OpenJDK\jdk-17*",
    "C:\Program Files (x86)\Eclipse Adoptium\jdk-17*",
    "C:\Program Files (x86)\Java\jdk-17*"
)

$foundJdk = $null
foreach ($path in $jdk17Paths) {
    $found = Get-Item $path -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($found) {
        $foundJdk = $found.FullName
        break
    }
}

if ($foundJdk) {
    Write-Host "✓ Found Java 17 at: $foundJdk" -ForegroundColor Green
    Write-Host ""
    
    # Add to gradle.properties
    $gradlePropsPath = "gradle.properties"
    $javaHomeLine = "org.gradle.java.home=$foundJdk"
    
    # Check if line already exists
    $content = Get-Content $gradlePropsPath -ErrorAction SilentlyContinue
    if ($content -notcontains $javaHomeLine) {
        Add-Content -Path $gradlePropsPath -Value "`n$javaHomeLine"
        Write-Host "✓ Added to gradle.properties" -ForegroundColor Green
    } else {
        Write-Host "! Already configured in gradle.properties" -ForegroundColor Yellow
    }
    
    Write-Host ""
    Write-Host "============================================" -ForegroundColor Cyan
    Write-Host "SUCCESS! Java 17 configured" -ForegroundColor Green
    Write-Host "============================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Next steps:" -ForegroundColor Yellow
    Write-Host "1. ./gradlew clean" -ForegroundColor White
    Write-Host "2. ./gradlew assembleDebug" -ForegroundColor White
    Write-Host "3. ./gradlew installDebug" -ForegroundColor White
    
} else {
    Write-Host "✗ Java 17 NOT FOUND!" -ForegroundColor Red
    Write-Host ""
    Write-Host "Please download and install Java 17 from:" -ForegroundColor Yellow
    Write-Host "https://adoptium.net/temurin/releases/?version=17" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Or use chocolatey:" -ForegroundColor Yellow
    Write-Host "choco install temurin17" -ForegroundColor White
    Write-Host ""
    Write-Host "After installation, run this script again." -ForegroundColor Yellow
}

Write-Host ""
Read-Host "Press Enter to exit"
