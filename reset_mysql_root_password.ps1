$ErrorActionPreference = "Stop"

function Test-Administrator {
    $identity = [Security.Principal.WindowsIdentity]::GetCurrent()
    $principal = New-Object Security.Principal.WindowsPrincipal($identity)
    return $principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)
}

if (-not (Test-Administrator)) {
    Write-Host ""
    Write-Host "Administrator permission is required. Opening UAC prompt..."
    $script = $MyInvocation.MyCommand.Path
    Start-Process powershell -Verb RunAs -ArgumentList @(
        "-NoProfile",
        "-ExecutionPolicy", "Bypass",
        "-File", "`"$script`""
    )
    exit
}

$projectDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $projectDir

$serviceName = "MySQL80"
$mysqlDir = Join-Path $env:ProgramFiles "MySQL\MySQL Server 8.0"
$mysqld = Join-Path $mysqlDir "bin\mysqld.exe"
$mysql = Join-Path $mysqlDir "bin\mysql.exe"
$myIni = Join-Path $env:ProgramData "MySQL\MySQL Server 8.0\my.ini"
$initFile = Join-Path $env:TEMP "mysql-root-reset.sql"
$dbFile = Join-Path $projectDir "db.properties"
$dbUrl = "jdbc:mysql://localhost:3306/blood_donor_system?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"

Write-Host ""
Write-Host "============================================================"
Write-Host " MySQL Root Password Reset"
Write-Host "============================================================"
Write-Host ""

if (-not (Test-Path $mysqld)) {
    throw "mysqld.exe was not found at: $mysqld"
}

if (-not (Test-Path $myIni)) {
    throw "my.ini was not found at: $myIni"
}

$newPassword = Read-Host "New root password (press Enter to use admin123)"
if ([string]::IsNullOrWhiteSpace($newPassword)) {
    $newPassword = "admin123"
}

if ($newPassword -notmatch "^[A-Za-z0-9]+$") {
    throw "For this reset helper, use only letters and numbers. Example: admin123"
}

$sql = @"
ALTER USER 'root'@'localhost' IDENTIFIED BY '$newPassword';
FLUSH PRIVILEGES;
"@
[IO.File]::WriteAllText($initFile, $sql, [Text.Encoding]::ASCII)

Write-Host ""
Write-Host "[1/6] Stopping MySQL service..."
try {
    Stop-Service -Name $serviceName -Force -ErrorAction Stop
} catch {
    Write-Host "      Service may already be stopped. Continuing..."
}
Start-Sleep -Seconds 3

Write-Host "[2/6] Starting MySQL once with reset file..."
$outLog = Join-Path $env:TEMP "mysql-root-reset.out.log"
$errLog = Join-Path $env:TEMP "mysql-root-reset.err.log"
Remove-Item $outLog, $errLog -ErrorAction SilentlyContinue

$args = @(
    "--defaults-file=`"$myIni`"",
    "--init-file=`"$initFile`"",
    "--console"
)

$process = Start-Process -FilePath $mysqld `
    -ArgumentList $args `
    -WindowStyle Hidden `
    -RedirectStandardOutput $outLog `
    -RedirectStandardError $errLog `
    -PassThru

Write-Host "[3/6] Waiting for password reset..."
Start-Sleep -Seconds 15

if ($process.HasExited) {
    $errorText = ""
    if (Test-Path $errLog) {
        $errorText = Get-Content $errLog -Raw
    }
    throw "Temporary MySQL server exited early. Details: $errorText"
}

Write-Host "[4/6] Closing temporary MySQL server..."
Stop-Process -Id $process.Id -Force -ErrorAction SilentlyContinue
Start-Sleep -Seconds 3

Write-Host "[5/6] Starting MySQL service again..."
Start-Service -Name $serviceName
Start-Sleep -Seconds 5

Write-Host "[6/6] Verifying new root password..."
if (Test-Path $mysql) {
    & $mysql -u root "-p$newPassword" -e "SELECT VERSION();" | Out-Null
    if ($LASTEXITCODE -ne 0) {
        throw "Password reset could not be verified. Try running this script again."
    }
}

$properties = @(
    "BLOOD_DB_URL=$dbUrl",
    "BLOOD_DB_USER=root",
    "BLOOD_DB_PASSWORD=$newPassword"
)
Set-Content -LiteralPath $dbFile -Value $properties -Encoding ASCII

Remove-Item $initFile, $outLog, $errLog -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "[OK] MySQL root password reset complete."
Write-Host "[OK] This project now uses password: $newPassword"
Write-Host ""
Write-Host "Next: double-click build.bat to import the database and run the app."
Write-Host ""
Read-Host "Press Enter to close"
