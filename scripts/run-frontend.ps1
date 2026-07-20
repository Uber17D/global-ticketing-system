param(
    [int]$Port = 5173
)

$ErrorActionPreference = "Stop"
. "$PSScriptRoot\_common.ps1"

Push-Location (Resolve-Path "$PSScriptRoot\..\frontend")
try {
    Assert-Command "node"
    Assert-Command "npm"

    Write-Step "Running frontend console on port $Port"
    $env:PORT = "$Port"
    npm start
} finally {
    Pop-Location
}
