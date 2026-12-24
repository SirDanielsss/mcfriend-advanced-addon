#Requires -Version 5.1
<#
.SYNOPSIS
    Отчёт для ревью ветки: коммиты, файлы по слоям, чистота common/, чек-лист владельца.

.DESCRIPTION
    Ничего не меняет и не сливает. Показывает, что именно принесёт слияние и какие цели
    затронуты, чтобы решение принималось по факту, а не по описанию в PR.

.PARAMETER Branch
    Ветка, которую проверяем. По умолчанию текущая.

.PARAMETER Base
    База сравнения. По умолчанию main.

.PARAMETER Build
    Собрать затронутые цели через tools/build-all.ps1.

.EXAMPLE
    .\tools\review.ps1
    .\tools\review.ps1 -Branch port/neoforge-1.21.1 -Build
#>
[CmdletBinding()]
param(
    [string] $Branch = '',
    [string] $Base = 'main',
    [switch] $Build
)

$ErrorActionPreference = 'Stop'

$repo = Split-Path -Parent $PSScriptRoot

if (-not (Test-Path (Join-Path $repo '.git'))) {
    Write-Output 'Репозиторий ещё не инициализирован (.git нет).'
    exit 1
}

$head = (& git -C $repo rev-parse --verify HEAD 2>$null)
if (-not $head) {
    Write-Output 'В репозитории нет ни одного коммита — сравнивать нечего.'
    exit 1
}

if (-not $Branch) {
    $Branch = (& git -C $repo rev-parse --abbrev-ref HEAD).Trim()
}

$baseExists = (& git -C $repo rev-parse --verify $Base 2>$null)
if (-not $baseExists) {
    Write-Output ("Нет ветки " + $Base + " — не с чем сравнивать.")
    exit 1
}

Write-Output ("Ревью: " + $Branch + "  →  " + $Base)
Write-Output ''

Write-Output '### Коммиты'
$commits = & git -C $repo log --oneline ("{0}..{1}" -f $Base, $Branch) 2>$null
if (-not $commits) {
    Write-Output '  (нет коммитов — ветка совпадает с базой)'
    exit 0
}
$commits | ForEach-Object { Write-Output ('  ' + $_) }
Write-Output ''

$files = & git -C $repo diff --name-only ("{0}...{1}" -f $Base, $Branch) 2>$null
$files = @($files | Where-Object { $_ })

function Group-Of([string] $path) {
    if ($path -like 'common/*') { return 'common (общий код 1.21.1)' }
    if ($path -like 'loaders/fabric*') { return 'loaders/fabric-1.21.1' }
    if ($path -like 'loaders/forge*') { return 'loaders/forge-1.21.1' }
    if ($path -like 'loaders/neoforge*') { return 'loaders/neoforge-1.21.1' }
    if ($path -like 'versions/forge-1.20.1*') { return 'versions/forge-1.20.1' }
    if ($path -like 'docs/*') { return 'docs' }
    if ($path -like 'tools/*') { return 'tools' }
    if ($path -like '.github/*') { return '.github (CI/ревью)' }
    return 'корень'
}

Write-Output '### Файлы по слоям'
$grouped = $files | Group-Object { Group-Of $_ } | Sort-Object Name
foreach ($group in $grouped) {
    Write-Output ('  ' + $group.Name + ': ' + $group.Count + ' файл(ов)')
    $group.Group | Select-Object -First 12 | ForEach-Object { Write-Output ('      ' + $_) }
    if ($group.Count -gt 12) { Write-Output ('      … ещё ' + ($group.Count - 12)) }
}
Write-Output ''

$commonTouched = @($files | Where-Object { $_ -like 'common/*.java' })
$versionCommonTouched = @($files | Where-Object { $_ -like 'versions/forge-1.20.1/common/*.java' })

if ($commonTouched.Count -gt 0 -or $versionCommonTouched.Count -gt 0) {
    Write-Output '### Чистота common/'
    $offenders = @()
    foreach ($file in ($commonTouched + $versionCommonTouched)) {
        $full = Join-Path $repo $file
        if (-not (Test-Path $full)) { continue }
        $hit = Select-String -Path $full -Pattern 'net\.fabricmc|net\.minecraftforge|net\.neoforged' -ErrorAction SilentlyContinue
        if ($hit) {
            $offenders += [pscustomobject]@{ Файл = $file; Строка = $hit[0].LineNumber; Код = $hit[0].Line.Trim() }
        }
    }
    if ($offenders.Count -eq 0) {
        Write-Output '  лоадерных импортов нет'
    }
    else {
        Write-Output '  ! лоадерные импорты в общем коде:'
        $offenders | ForEach-Object { Write-Output ('      ' + $_.Файл + ':' + $_.Строка + '  ' + $_.Код) }
    }
    Write-Output ''
}

Write-Output '### Затронутые цели'
$affected = New-Object System.Collections.Generic.List[string]
if (@($files | Where-Object { $_ -like 'common/*' }).Count -gt 0) {
    $affected.AddRange([string[]]@('fabric-1.21.1', 'forge-1.21.1', 'neoforge-1.21.1'))
}
if (@($files | Where-Object { $_ -like 'versions/forge-1.20.1/*' }).Count -gt 0) { $affected.Add('forge-1.20.1') }
if (@($files | Where-Object { $_ -like 'loaders/fabric*' }).Count -gt 0) { $affected.Add('fabric-1.21.1') }
if (@($files | Where-Object { $_ -like 'loaders/forge*' }).Count -gt 0) { $affected.Add('forge-1.21.1') }
if (@($files | Where-Object { $_ -like 'loaders/neoforge*' }).Count -gt 0) { $affected.Add('neoforge-1.21.1') }

$affected = @($affected | Sort-Object -Unique)
if ($affected.Count -eq 0) {
    Write-Output '  только документация/инструменты — сборка не требуется'
}
else {
    $affected | ForEach-Object { Write-Output ('  ' + $_) }
}
Write-Output ''

if ($Build -and $affected.Count -gt 0) {
    Write-Output '### Сборка'
    $buildArgs = @('-Targets', ($affected -join ','), '-File', (Join-Path $PSScriptRoot 'build-all.ps1'))
    & powershell -NoProfile -ExecutionPolicy Bypass @buildArgs
    Write-Output ''
}

Write-Output '### Чек-лист владельца'
@(
    '[ ] карта изменений понятна: тронут слой common / loaders / versions / docs',
    '[ ] checkCommonPurity зелёный (нет лоадерных импортов в common)',
    '[ ] сборка всех затронутых целей зелёная, jar-ы на месте',
    '[ ] миксины применились: в логе есть "Mixing ... into ..." для каждого',
    '[ ] в игре проверено то, что затронуто правкой (инварианты ARCHITECTURE §7)',
    '[ ] непроверенное названо честно, а не выдано за проверенное',
    '[ ] нет потери фич: старые возможности живы',
    '[ ] поведение мода не менялось: правка только про совместимость',
    '[ ] нет мусора: build/, run/, *.log, .bak, закомментированный код',
    '[ ] русские идентификаторы сохранены, форматирование не перемешано со смыслом'
) | ForEach-Object { Write-Output ('  ' + $_) }

Write-Output ''
Write-Output 'Решение: одобрено / на доработку / отклонено. Молчание — не одобрение.'
