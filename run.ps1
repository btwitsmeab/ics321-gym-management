param([switch]$Mock)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$java = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/java.exe' } else { 'java' }
$javac = if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin/javac.exe' } else { 'javac' }
New-Item -ItemType Directory -Force build | Out-Null
& $javac --module-path lib --add-modules javafx.controls -d build GymData.java DatabaseConnection.java MySqlGymData.java MockGymData.java GymManagementApp.java
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed. Use JDK 21 and the included libraries.' }
Copy-Item gym.css build/gym.css
$mode = if ($Mock) { @() } else { @('--mysql') }
& $java --module-path lib --add-modules javafx.controls -cp 'build;lib/*' GymManagementApp @mode
if ($LASTEXITCODE -ne 0) { throw 'Application exited with an error.' }
