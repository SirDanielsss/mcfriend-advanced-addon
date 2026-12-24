#Requires -Version 5.1
<#
.SYNOPSIS
    Собирает оба порта 1.16.5: Fabric (gradlew) и Forge (транспайл в Java 8 + ремап + reobfJar).

.DESCRIPTION
    Fabric 1.16.5 собирается обычным `gradlew build` на JDK 21.

    Forge 1.16.5 собирается конвейером, потому что общий код написан под yarn и Java 16:
      1. gradlew extractSrg createMcpToSrg — таблицы SRG/MCP из ForgeGradle;
      2. tools/transpile_java8.py — record/switch/Java 9+ API в копию forge/build/src8;
      3. tools/transpile_switch.py + tools/post_fixes.py — доводка копии;
      4. tools/mixin_srg.py — селекторы и @Shadow в SRG-имена (refmap на этом железе не работает);
      5. tools/build-forge.py — javac --release 8, ремап yarn→MCP, сборка common-mcp.jar;
         ресурсы кладутся из common/ версии и общие реплики и переводы (lines/, lines_<код>/, lang/)
         из корневого common/src/main/resources; свой файл версии перекрывает общий (#70);
      6. gradlew jar reobfJar — обвязка + MCP→SRG, готовый jar в forge/build/reobfJar/output.jar.

    Нужны: JDK 21 (Fabric), JDK 8 (Forge), Python 3.

.EXAMPLE
    .\versions\1.16.5\build.ps1
    .\versions\1.16.5\build.ps1 -Targets forge
#>
[CmdletBinding()]
param(
    [string[]] $Targets = @('fabric', 'forge'),
    [string] $Jdk21 = 'D:\need\projects\mods\_tools\jdk\jdk-21.0.13.1+2',
    [string] $Jdk8  = 'D:\need\projects\mods\_tools\jdk\jdk8u514-b01',
    [string] $Python = 'python'
)

$ErrorActionPreference = 'Stop'
$here = $PSScriptRoot
$repo = Split-Path -Parent (Split-Path -Parent $here)

function Invoke-Step([string] $title, [scriptblock] $body, [string] $javaHome) {
    Write-Output ('==> ' + $title)
    $old = $env:JAVA_HOME
    if ($javaHome) { $env:JAVA_HOME = $javaHome }
    try { & $body } finally { $env:JAVA_HOME = $old }
}

function Invoke-Gradle([string] $dir, [string] $arguments, [string] $javaHome) {
    Push-Location $dir
    try {
        $old = $env:JAVA_HOME
        $env:JAVA_HOME = $javaHome
        try {
            cmd /c ("gradlew.bat " + $arguments + " --console=plain 2>&1")
            if ($LASTEXITCODE -ne 0) { throw ("gradlew " + $arguments + " failed: " + $LASTEXITCODE) }
        }
        finally { $env:JAVA_HOME = $old }
    }
    finally { Pop-Location }
}

$failed = @()

foreach ($target in $Targets) {
    if ($target -eq 'fabric') {
        $dir = Join-Path $here 'fabric'
        try {
            Invoke-Gradle $dir 'build -x test' $Jdk21
            $jar = Get-ChildItem (Join-Path $dir 'build\libs') -Filter '*.jar' |
                Where-Object { $_.Name -notmatch '(-sources|-javadoc|-dev|-slim)' } |
                Sort-Object LastWriteTime -Descending | Select-Object -First 1
            Write-Output ('    fabric ok: ' + $jar.Name + '  ' + ('{0:N1} МБ' -f ($jar.Length / 1MB)))
        } catch {
            $failed += 'fabric'
            Write-Output ('    fabric FAIL: ' + $_.Exception.Message)
        }
        continue
    }

    if ($target -ne 'forge') {
        Write-Output ('! неизвестная цель: ' + $target)
        continue
    }

    $dir = Join-Path $here 'forge'
    try {
        & $Python (Join-Path $here 'tools\forge_pipeline.py') '--jdk8' $Jdk8 '--jdk21' $Jdk21
        if ($LASTEXITCODE -ne 0) { throw 'Forge build failed' }
    } catch {
        $failed += 'forge'
        Write-Output ('    forge FAIL: ' + $_.Exception.Message)
    }
}

Write-Output ''
if ($failed.Count -gt 0) {
    Write-Output ('Провалено: ' + ($failed -join ', '))
    exit 1
}
Write-Output 'Все цели 1.16.5 собраны.'
