#Requires -Version 5.1
<#
.SYNOPSIS
    Собирает все цели репозитория и печатает таблицу: цель, статус, jar, размер, SHA-256, время.

.DESCRIPTION
    Цель — папка со своим gradlew. JDK 21 берётся из JAVA_HOME (или ищется в стандартных местах),
    JDK 17 для 1.20.1 Gradle подтягивает сам через toolchain.

.PARAMETER Targets
    Список целей. По умолчанию все четыре цели мода.

.EXAMPLE
    .\tools\build-all.ps1
    .\tools\build-all.ps1 -Targets neoforge-1.21.1
#>
[CmdletBinding()]
param(
    [string[]] $Targets = @('fabric-1.21.1', 'forge-1.21.1', 'neoforge-1.21.1', 'forge-1.20.1')
)

$ErrorActionPreference = 'Stop'

$repo = Split-Path -Parent $PSScriptRoot
$logDir = Join-Path $repo '_build-logs'
if (-not (Test-Path $logDir)) { New-Item -ItemType Directory -Path $logDir | Out-Null }

$targetDirs = @{
    'fabric-1.21.1'   = 'loaders/fabric-1.21.1'
    'forge-1.21.1'    = 'loaders/forge-1.21.1'
    'neoforge-1.21.1' = 'loaders/neoforge-1.21.1'
    'forge-1.20.1'    = 'versions/forge-1.20.1/forge'
    'fabric-1.16.5'   = 'versions/1.16.5/fabric'
}

if ($Targets.Count -eq 1 -and $Targets[0] -like '*,*') { $Targets = $Targets[0] -split ',' }

function Find-Jdk21 {
    $candidates = @()
    if ($env:JAVA_HOME) { $candidates += $env:JAVA_HOME }
    $candidates += @(
        'C:\Program Files\Java\jdk-21*',
        'C:\Program Files\Eclipse Adoptium\jdk-21*',
        'C:\Program Files\Microsoft\jdk-21*',
        'D:\need\projects\mods\_tools\jdk\jdk-21*'
    )
    foreach ($pattern in $candidates) {
        $paths = if ($pattern -like '*`**') { Get-Item $pattern -ErrorAction SilentlyContinue | ForEach-Object { $_.FullName } } else { @($pattern) }
        foreach ($path in $paths) {
            if (-not $path) { continue }
            $release = Join-Path $path 'release'
            if ((Test-Path (Join-Path $path 'bin\javac.exe')) -and (Test-Path $release)) {
                if ((Get-Content $release -Raw) -match 'JAVA_VERSION="21') { return $path }
            }
        }
    }
    throw 'JDK 21 не найден. Укажите JAVA_HOME на JDK 21 (для 1.20.1 JDK 17 Gradle подтянет сам).'
}

$env:JAVA_HOME = Find-Jdk21
Write-Output ("JDK: " + $env:JAVA_HOME)
Write-Output ("Репозиторий: " + $repo)
Write-Output ''

$results = @()

foreach ($name in $Targets) {
    if (-not $targetDirs.ContainsKey($name)) {
        Write-Output ("! неизвестная цель: " + $name)
        continue
    }

    $dir = Join-Path $repo $targetDirs[$name]
    $log = Join-Path $logDir ($name + '.log')
    $started = Get-Date

    Write-Output ("==> " + $name + "  (" + $targetDirs[$name] + ")")

    Push-Location $dir
    try {
        cmd /c "gradlew.bat build --console=plain --no-daemon > `"$log`" 2>&1"
        $exit = $LASTEXITCODE
    }
    finally {
        Pop-Location
    }

    $seconds = [int]((Get-Date) - $started).TotalSeconds
    $ok = ($exit -eq 0)

    $jar = $null
    $jarPath = Join-Path $dir 'build\libs'
    if (Test-Path $jarPath) {
        $jar = Get-ChildItem $jarPath -Filter '*.jar' |
            Where-Object { $_.Name -notmatch '(-sources|-javadoc|-dev|-slim)' } |
            Sort-Object LastWriteTime -Descending |
            Select-Object -First 1
    }

    $hash = ''
    $size = ''
    if ($jar) {
        $hash = (Get-FileHash $jar.FullName -Algorithm SHA256).Hash
        $size = ('{0:N1} МБ' -f ($jar.Length / 1MB))
    }

    $reason = ''
    if (-not $ok) {
        $tail = Get-Content $log -Encoding UTF8 -ErrorAction SilentlyContinue | Select-String -Pattern 'error:|FAILED|What went wrong' | Select-Object -First 3
        $reason = ($tail | ForEach-Object { $_.Line.Trim() }) -join ' | '
        if (-not $reason) { $reason = 'см. ' + $log }
    }

    Write-Output ("    " + ($(if ($ok) { 'ok' } else { 'FAIL' })) + "  " + $seconds + " c" + $(if ($jar) { "  " + $jar.Name + "  " + $size } else { '' }))
    if (-not $ok) { Write-Output ("    " + $reason) }
    Write-Output ''

    $results += [pscustomobject]@{
        Цель   = $name
        Статус = $(if ($ok) { 'ok' } else { 'FAIL' })
        Сек    = $seconds
        Jar    = $(if ($jar) { $jar.Name } else { '' })
        Размер = $size
        SHA256 = $hash
        Лог    = $log
    }
}

Write-Output '### Сводка'
$results | ForEach-Object {
    Write-Output ("  {0,-18} {1,-5} {2,4} c  {3,-34} {4}" -f $_.Цель, $_.Статус, $_.Сек, $_.Jar, $_.Размер)
}
$failed = @($results | Where-Object { $_.Статус -ne 'ok' })
if ($failed.Count -gt 0) {
    Write-Output ''
    Write-Output ('Провалено целей: ' + $failed.Count)
    exit 1
}
Write-Output ''
Write-Output 'Все цели собраны.'
