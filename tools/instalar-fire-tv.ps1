# Uso no Windows com o ZIP do Actions extraído, incluindo SHA256SUMS.
[CmdletBinding()]
param(
    [Parameter(Mandatory=$true)][ipaddress]$IP,
    [string]$Apk = (Join-Path (Get-Location) 'Nexo-Media-debug.apk'),
    [string]$Adb,
    [switch]$SomenteVerificar
)
$ErrorActionPreference = 'Stop'
if ($IP.AddressFamily -ne [Net.Sockets.AddressFamily]::InterNetwork -or
    $IP.IPAddressToString -notmatch '^(10\.|192\.168\.|172\.(1[6-9]|2[0-9]|3[01])\.)') {
    throw 'Informe o IPv4 local exibido em Meu Fire TV > Sobre > Rede.'
}
if (-not $Adb) {
    $adbProgram = Get-Command adb.exe -ErrorAction SilentlyContinue
    if ($adbProgram) { $Adb = $adbProgram.Source }
    else {
        foreach ($root in @($env:ANDROID_HOME, $env:ANDROID_SDK_ROOT, "$env:LOCALAPPDATA\Android\Sdk")) {
            if ($root -and (Test-Path -LiteralPath "$root\platform-tools\adb.exe")) {
                $Adb = "$root\platform-tools\adb.exe"
                break
            }
        }
    }
}
if (-not $Adb -or -not (Test-Path -LiteralPath $Adb -PathType Leaf)) {
    throw 'ADB ausente. Passe -Adb com o caminho de adb.exe das Android Platform Tools.'
}
$serial = "$($IP.IPAddressToString):5555"
function Invoke-FireTvAdb {
    $output = & $Adb -s $serial @args
    if ($LASTEXITCODE -ne 0) { throw "Falha na comunicacao com a TV. $output" }
    return ($output -join [Environment]::NewLine).Trim()
}
if (-not $SomenteVerificar) {
    $Apk = (Resolve-Path -LiteralPath $Apk).Path
    $sums = Join-Path (Split-Path -Parent $Apk) 'SHA256SUMS'
    $expected = (Get-Content -LiteralPath $sums -Raw).Trim()
    if ($expected -notmatch '^([0-9a-fA-F]{64})\s+\*?Nexo-Media-debug\.apk$') { throw 'SHA256SUMS invalido.' }
    $hash = $Matches[1]
    if ((Get-FileHash -Algorithm SHA256 -LiteralPath $Apk).Hash -ne $hash) { throw 'O APK diverge do SHA256SUMS.' }
}
Write-Host 'Se a TV pedir, autorize somente este computador.'
& $Adb connect $serial
if ($LASTEXITCODE -ne 0) { throw 'Nao conectou. Confira o IP e a depuracao ADB.' }
try {
    $ready = $false
    for ($i=0; $i -lt 30; $i++) {
        $state = & $Adb devices | Where-Object { $_ -match ('^' + [regex]::Escape($serial) + '\s+device$') }
        if ($state) { $ready = $true; break }
        Start-Sleep -Seconds 2
    }
    if (-not $ready) { throw 'A TV nao confirmou a conexao em 60 segundos. Confira rede e depuracao ADB.' }
    $device = Invoke-FireTvAdb shell getprop ro.product.model
    $api = Invoke-FireTvAdb shell getprop ro.build.version.sdk
    $build = Invoke-FireTvAdb shell getprop ro.build.display.id
    Write-Host "Modelo $device | API $api | Build $build"
    if ($SomenteVerificar) { return }
    if ($device -ne 'AFTKRT' -or $api -ne '30') { throw 'Este instalador espera Fire TV Stick 4K Max 2a geracao, API 30. Nenhum APK enviado.' }
    $result = Invoke-FireTvAdb install -r $Apk
    if ($result -notmatch 'Success') { throw "Instalacao nao confirmada. $result" }
    $launch = Invoke-FireTvAdb shell am start -W -n br.nexo.media/.MainActivity
    Write-Output $launch
    if ($launch -notmatch 'Status:\s*ok') { throw 'Instalacao efetuada, mas o inicio do aplicativo nao foi confirmado.' }
    Write-Host 'Nexo Media instalado e aberto. Teste agora com o controle da TV.'
} finally {
    & $Adb disconnect $serial
}
