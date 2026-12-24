# Launches the installed Forge 1.16.5 client on JDK 8 with the given mod jar.
# Usage: .\run-forge-1165.ps1 -ModJar <path> [-RunDir <dir>] [-LogName <name>]
param(
    [string]$ModJar = '',
    [string]$RunDir = 'D:\need\projects\mods\_tools\mc\run-forge-1165',
    [string]$LogName = 'forge-client-1165.txt',
    [string]$UserName = 'Dev',
    [int]$MemoryMb = 4096
)

$ErrorActionPreference = 'Stop'
$mc = 'D:\need\projects\mods\_tools\mc'
$java = 'D:\need\projects\mods\_tools\jdk\jdk8u514-b01\bin\java.exe'
$forgeVersion = '1.16.5-forge-36.2.39'
$natives = Join-Path $mc 'natives-1.16.5'

New-Item -ItemType Directory -Force -Path $RunDir, (Join-Path $RunDir 'mods'), $natives | Out-Null

$child = Get-Content (Join-Path $mc "versions\$forgeVersion\$forgeVersion.json") -Raw -Encoding UTF8 | ConvertFrom-Json
$parent = Get-Content (Join-Path $mc 'versions\1.16.5\1.16.5.json') -Raw -Encoding UTF8 | ConvertFrom-Json

$classpath = New-Object 'System.Collections.Generic.List[string]'
$nativeJars = New-Object 'System.Collections.Generic.List[string]'
$seen = New-Object 'System.Collections.Generic.HashSet[string]'

function Add-Lib([object]$lib) {
    if (-not $lib) { return }
    if ($lib.rules) {
        $match = $false
        foreach ($rule in $lib.rules) {
            $ok = $true
            if ($rule.os) {
                if ($rule.os.name -and $rule.os.name -ne 'windows') { $ok = $false }
                if ($rule.os.arch -and $rule.os.arch -ne 'x86_64') { $ok = $false }
            }
            if ($ok) { $match = ($rule.action -eq 'allow') }
        }
        if (-not $match) { return }
    }
    if ($lib.downloads.artifact.path) {
        $p = Join-Path $mc ("libraries\" + $lib.downloads.artifact.path.Replace('/', '\'))
        if ((Test-Path $p) -and $seen.Add($p)) { $classpath.Add($p) }
    }
    if ($lib.downloads.classifiers.'natives-windows'.path) {
        $p = Join-Path $mc ("libraries\" + $lib.downloads.classifiers.'natives-windows'.path.Replace('/', '\'))
        if (Test-Path $p) { $nativeJars.Add($p) }
    }
}

foreach ($lib in @($child.libraries) + @($parent.libraries)) { Add-Lib $lib }

$patched = Join-Path $mc "libraries\net\minecraftforge\forge\1.16.5-36.2.39\forge-1.16.5-36.2.39-client.jar"
if (Test-Path $patched) { $classpath.Insert(0, $patched) } else { Write-Output "WARNING: patched client jar missing: $patched" }
$vanilla = Join-Path $mc 'versions\1.16.5\1.16.5.jar'
if ($seen.Add($vanilla)) { $classpath.Add($vanilla) }

# natives
Add-Type -AssemblyName System.IO.Compression.FileSystem
foreach ($jar in $nativeJars) {
    $zip = [System.IO.Compression.ZipFile]::OpenRead($jar)
    try {
        foreach ($entry in $zip.Entries) {
            if ($entry.Name -eq '' -or $entry.FullName -like 'META-INF/*') { continue }
            [System.IO.Compression.ZipFileExtensions]::ExtractToFile($entry, (Join-Path $natives $entry.Name), $true)
        }
    } finally { $zip.Dispose() }
}

# mod
Get-ChildItem (Join-Path $RunDir 'mods') -Filter *.jar -ErrorAction SilentlyContinue | Remove-Item -Force
if ($ModJar -and (Test-Path $ModJar)) {
    Copy-Item $ModJar (Join-Path $RunDir 'mods\mcfriend.jar') -Force
    Write-Output ('  mod: ' + (Split-Path $ModJar -Leaf) + '  ' + [math]::Round((Get-Item $ModJar).Length / 1MB, 2) + ' MB')
} else {
    Write-Output ('  WARNING: mod jar not found: ' + $ModJar)
}

function OfflineUuid([string]$name) {
    $md5 = [System.Security.Cryptography.MD5]::Create()
    $h = $md5.ComputeHash([System.Text.Encoding]::UTF8.GetBytes("OfflinePlayer:$name"))
    $h[6] = ($h[6] -band 0x0f) -bor 0x30
    $h[8] = ($h[8] -band 0x3f) -bor 0x80
    return (($h | ForEach-Object { $_.ToString('x2') }) -join '')
}

$assetIndex = $parent.assetIndex.id
$args = @(
    "-Xmx${MemoryMb}M",
    "-Djava.library.path=$natives",
    "-Dmixin.debug=true",
    "-Dmixin.debug.verbose=true",
    "-Dmixin.checks.interfaces=true",
    "-Dforge.logging.console.level=debug",
    "-Dforge.logging.marker.console.level=debug",
    "-Dminecraft.launcher.brand=mcfriend-qa",
    "-Dminecraft.launcher.version=1",
    '-cp', ($classpath -join ';'),
    'cpw.mods.modlauncher.Launcher',
    '--launchTarget', 'fmlclient',
    '--fml.forgeVersion', '36.2.39',
    '--fml.mcVersion', '1.16.5',
    '--fml.forgeGroup', 'net.minecraftforge',
    '--fml.mcpVersion', '20210115.111550',
    '--username', $UserName,
    '--version', $forgeVersion,
    '--gameDir', $RunDir,
    '--assetsDir', (Join-Path $mc 'assets'),
    '--assetIndex', $assetIndex,
    '--uuid', (OfflineUuid $UserName),
    '--accessToken', '0',
    '--userType', 'legacy',
    '--versionType', 'release'
)

$log = Join-Path 'D:\need\projects\mods\_tools' $LogName
if (Test-Path $log) { Remove-Item $log -Force }
Write-Output ('  classpath entries: ' + $classpath.Count)
Write-Output ('  gameDir: ' + $RunDir)

$proc = Start-Process -FilePath $java -ArgumentList $args -WorkingDirectory $RunDir -PassThru -RedirectStandardOutput $log -RedirectStandardError ($log + '.err')
Write-Output ('  PID: ' + $proc.Id)
Write-Output ('  log: ' + $log)
