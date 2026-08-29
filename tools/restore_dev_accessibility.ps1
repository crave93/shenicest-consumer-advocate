param(
    [string]$Adb = 'C:\Users\wange\AppData\Local\Android\Sdk\platform-tools\adb.exe',
    [string]$Component = 'com.example.consumeradvocatespike/com.example.consumeradvocatespike.ExecutorAccessibilityService'
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$evidencePath = Join-Path $projectRoot 'debug\dev_accessibility_restore_latest.json'

function Invoke-AdbText([string[]]$Arguments) {
    (& $Adb @Arguments 2>&1 | Out-String).Trim()
}

$beforeEnabled = Invoke-AdbText @('shell', 'settings', 'get', 'secure', 'accessibility_enabled')
$beforeComponents = Invoke-AdbText @('shell', 'settings', 'get', 'secure', 'enabled_accessibility_services')
$beforeDumpsys = Invoke-AdbText @('shell', 'dumpsys', 'accessibility')

$componentList = @()
if ($beforeComponents -and $beforeComponents -ne 'null') {
    $componentList = $beforeComponents -split ':' | Where-Object { $_ -and $_ -ne 'null' }
}
if ($componentList -notcontains $Component) { $componentList += $Component }
$mergedComponents = $componentList -join ':'

Invoke-AdbText @('shell', 'settings', 'put', 'secure', 'enabled_accessibility_services', $mergedComponents) | Out-Null
Invoke-AdbText @('shell', 'settings', 'put', 'secure', 'accessibility_enabled', '1') | Out-Null

$afterEnabled = Invoke-AdbText @('shell', 'settings', 'get', 'secure', 'accessibility_enabled')
$afterComponents = Invoke-AdbText @('shell', 'settings', 'get', 'secure', 'enabled_accessibility_services')
$afterDumpsys = Invoke-AdbText @('shell', 'dumpsys', 'accessibility')
$bound = $afterDumpsys -match 'Bound services:.*Consumer Advocate Executor' -or $afterDumpsys -match 'Consumer Advocate Executor.*Bound services'
$success = $afterEnabled -eq '1' -and $afterComponents -match [regex]::Escape($Component) -and $bound

$record = [ordered]@{
    timestamp = (Get-Date).ToString('o')
    component = $Component
    before = [ordered]@{ accessibility_enabled = $beforeEnabled; enabled_services = $beforeComponents; bound = ($beforeDumpsys -match 'Consumer Advocate Executor') }
    after = [ordered]@{ accessibility_enabled = $afterEnabled; enabled_services = $afterComponents; bound = $bound }
    result = if ($success) { 'PASS' } else { 'NEED_USER_ACCESSIBILITY_REENABLE' }
    note = 'DEV restore only; no install, uninstall, force-stop, launch, input, or Case action.'
}
$record | ConvertTo-Json -Depth 5 | Set-Content -LiteralPath $evidencePath -Encoding UTF8
Write-Output ($record | ConvertTo-Json -Depth 5)
if (-not $success) { exit 2 }
