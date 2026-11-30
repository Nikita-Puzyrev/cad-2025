param(
    [ValidateSet('Run', 'Client', 'Test', 'Database', 'Stop')]
    [string]$Mode = 'Run',
    [string]$PostgresBin = $env:PG_BIN
)

$ErrorActionPreference = 'Stop'
$project = Split-Path -Parent $PSScriptRoot
$workspace = Split-Path -Parent $project
$local = Join-Path $project '.local'
$data = Join-Path $local 'pgdata'
$adminPassword = Join-Path $local 'postgres-admin.secret'
$appPassword = Join-Path $local 'postgres-app.secret'
$port = 55433

$portableJdk = Join-Path $workspace 'work/cad-tools/temurin/jdk-17.0.14+7'
if (!$env:JAVA_HOME -and (Test-Path -LiteralPath (Join-Path $portableJdk 'bin/java.exe'))) {
    $env:JAVA_HOME = $portableJdk
}
$gradleCache = Join-Path $workspace 'work/cad-tools/gradle-home'
if (!$env:GRADLE_USER_HOME -and (Test-Path -LiteralPath $gradleCache)) {
    $env:GRADLE_USER_HOME = $gradleCache
}
if ($Mode -eq 'Client') {
    Push-Location -LiteralPath $project
    try {
        & .\gradlew.bat --console=plain :client:run
        if ($LASTEXITCODE) { throw "Gradle failed with exit code $LASTEXITCODE." }
    } finally {
        Pop-Location
    }
    return
}

if (!$PostgresBin) {
    $portable = Join-Path $workspace 'work/cad4-tools/postgresql/pgsql/bin'
    if (Test-Path -LiteralPath (Join-Path $portable 'pg_ctl.exe')) {
        $PostgresBin = $portable
    } else {
        $command = Get-Command pg_ctl.exe -ErrorAction SilentlyContinue
        if (!$command) { throw 'Set PG_BIN or pass -PostgresBin with the PostgreSQL bin directory.' }
        $PostgresBin = Split-Path -Parent $command.Source
    }
}

$pgctl = Join-Path $PostgresBin 'pg_ctl.exe'
$psql = Join-Path $PostgresBin 'psql.exe'
$clusterExists = Test-Path -LiteralPath (Join-Path $data 'PG_VERSION')
if ($Mode -eq 'Stop') {
    if ($clusterExists) {
        & $pgctl -D $data status *> $null
        if ($LASTEXITCODE -eq 0) {
            & $pgctl -D $data -m fast -w stop
            if ($LASTEXITCODE) { throw 'Could not stop PostgreSQL.' }
        }
    }
    return
}

function New-LabPassword {
    $bytes = New-Object byte[] 32
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    return (($bytes | ForEach-Object { $_.ToString('x2') }) -join '')
}

if (!$clusterExists) {
    New-Item -ItemType Directory -Path $local -Force | Out-Null
    foreach ($secret in @($adminPassword, $appPassword)) {
        if (!(Test-Path -LiteralPath $secret)) {
            Set-Content -LiteralPath $secret -Value (New-LabPassword) -Encoding Ascii
        }
    }
    & (Join-Path $PostgresBin 'initdb.exe') -D $data -U lab5_admin -A scram-sha-256 --encoding=UTF8 --locale=C "--pwfile=$adminPassword"
    if ($LASTEXITCODE) { throw 'PostgreSQL cluster initialization failed.' }
}

$startedHere = $false
$priorPgPassword = $env:PGPASSWORD
$priorPgEncoding = $env:PGCLIENTENCODING
try {
    & $pgctl -D $data status *> $null
    if ($LASTEXITCODE -ne 0) {
        & $pgctl -D $data -l (Join-Path $local 'postgres.log') -o "-h 127.0.0.1 -p $port" -w start
        if ($LASTEXITCODE) { throw 'Could not start PostgreSQL. See .local/postgres.log.' }
        $startedHere = $true
    }
    $env:PGCLIENTENCODING = 'UTF8'
    $env:PGPASSWORD = (Get-Content -LiteralPath $adminPassword -Raw).Trim()
    $connection = @('-X', '-w', '-h', '127.0.0.1', '-p', "$port", '-U', 'lab5_admin', '-d', 'postgres', '-v', 'ON_ERROR_STOP=1')
    $role = & $psql @connection -Atc "select 1 from pg_roles where rolname='lab5'"
    if ($LASTEXITCODE) { throw 'Could not inspect the PostgreSQL roles.' }
    if ($role -ne '1') {
        $password = (Get-Content -LiteralPath $appPassword -Raw).Trim()
        if ($password -notmatch '^[0-9a-f]{64}$') { throw 'Invalid local PostgreSQL secret file.' }
        "create role lab5 login password '$password';" | & $psql @connection -q
        if ($LASTEXITCODE) { throw 'Could not create the PostgreSQL application role.' }
    }
    foreach ($database in @('todo_lab5', 'todo_lab5_test')) {
        $present = & $psql @connection -Atc "select 1 from pg_database where datname='$database'"
        if ($LASTEXITCODE) { throw 'Could not inspect the PostgreSQL databases.' }
        if ($present -ne '1') {
            & $psql @connection -q -c "create database $database owner lab5"
            if ($LASTEXITCODE) { throw 'Could not create the lab database.' }
        }
    }
    if ($Mode -eq 'Database') {
        Write-Output "PostgreSQL is ready on 127.0.0.1:$port."
        return
    }

    $env:PGPASSWORD = $priorPgPassword
    $env:PGCLIENTENCODING = $priorPgEncoding
    $env:LAB_DB_USER = 'lab5'
    $env:LAB_DB_PASSWORD = (Get-Content -LiteralPath $appPassword -Raw).Trim()
    $env:LAB_DB_URL = "jdbc:postgresql://127.0.0.1:$port/todo_lab5"

    Push-Location -LiteralPath $project
    try {
        if ($Mode -eq 'Test') {
            $env:LAB_TEST_DB_URL = "jdbc:postgresql://127.0.0.1:$port/todo_lab5_test"
            & .\gradlew.bat --console=plain test
        } else {
            & .\gradlew.bat --console=plain :app:run
        }
        if ($LASTEXITCODE) { throw "Gradle failed with exit code $LASTEXITCODE." }
    } finally {
        Pop-Location
    }
} finally {
    $env:PGPASSWORD = $priorPgPassword
    $env:PGCLIENTENCODING = $priorPgEncoding
    if ($startedHere -and $Mode -ne 'Database') {
        & $pgctl -D $data -m fast -w stop
    }
}
