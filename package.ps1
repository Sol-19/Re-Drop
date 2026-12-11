# Builds dist/Re-Drop-windows.zip: the game with its own Java, started by Re-Drop.exe.
# Needs a JDK that has JavaFX built in, like Liberica JDK 26 Full.
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

$dist = "dist"
$classes = "$dist/classes"
$jarFolder = "$dist/jar"
$build = Join-Path $env:TEMP "Re-Drop-build" # outside the project, so VS Code doesn't lock the exe while it's being made

foreach ($folder in $dist, $build) {
    if (Test-Path $folder) { Remove-Item -Recurse -Force $folder }
}
New-Item -ItemType Directory -Force $classes, $jarFolder | Out-Null

Write-Host "Compiling..."
$sources = (Get-ChildItem -Recurse -Filter *.java -Exclude *Test.java |
    Where-Object { $_.FullName -notmatch '\\(tests|docs|dist)\\' }).FullName
javac -d $classes $sources
if ($LASTEXITCODE -ne 0) { exit 1 }

Write-Host "Copying pictures, fonts and sounds..."
foreach ($file in Get-ChildItem graphics/assets, sounds -Recurse -File | Where-Object Extension -ne ".java") {
    $path = Resolve-Path -Relative $file.FullName
    $target = Join-Path $classes $path
    New-Item -ItemType Directory -Force (Split-Path $target) | Out-Null
    Copy-Item $file.FullName $target
}

Write-Host "Making the jar..."
jar --create --file "$jarFolder/Re-Drop.jar" --main-class Main -C $classes .
if ($LASTEXITCODE -ne 0) { exit 1 }

Write-Host "Making the exe..."
jpackage --type app-image --name Re-Drop --app-version 1.0 `
    --input $jarFolder --main-jar Re-Drop.jar --main-class Main `
    --icon graphics/assets/icon.ico `
    --add-modules javafx.controls,javafx.media `
    --java-options "--enable-native-access=javafx.graphics,javafx.media" `
    --dest $build
if ($LASTEXITCODE -ne 0) { exit 1 }

Write-Host "Zipping..."
Add-Type -AssemblyName System.IO.Compression.FileSystem
[IO.Compression.ZipFile]::CreateFromDirectory("$build/Re-Drop", "$PSScriptRoot/$dist/Re-Drop-windows.zip", "Optimal", $true)
Write-Host "Done: $dist/Re-Drop-windows.zip"
