param(
    [int]$Port = 8083,
    [switch]$SkipDockerStart
)

$ErrorActionPreference = "Stop"
. "$PSScriptRoot\_common.ps1"

Push-Location (Resolve-Path "$PSScriptRoot\..")
try {
    Assert-Command "java"
    Start-TicketingInfrastructure -SkipDockerStart:$SkipDockerStart
    Install-SharedCommon

    Write-Step "Running Payment Service on port $Port"
    $env:SERVER_PORT = "$Port"
    .\mvnw.cmd -pl payment-service spring-boot:run
} finally {
    Pop-Location
}
