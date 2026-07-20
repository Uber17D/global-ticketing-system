$ErrorActionPreference = "Stop"

function Write-Step {
    param([string]$Message)
    Write-Host ""
    Write-Host "==> $Message" -ForegroundColor Cyan
}

function Assert-Command {
    param([string]$Name)
    if (-not (Get-Command $Name -ErrorAction SilentlyContinue)) {
        throw "$Name is not available on PATH. Install it or open a new PowerShell window after installation."
    }
}

function Wait-ForPort {
    param(
        [string]$Name,
        [string]$HostName,
        [int]$PortNumber,
        [int]$TimeoutSeconds = 120
    )

    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    while ((Get-Date) -lt $deadline) {
        $client = [System.Net.Sockets.TcpClient]::new()
        try {
            $connect = $client.BeginConnect($HostName, $PortNumber, $null, $null)
            if ($connect.AsyncWaitHandle.WaitOne(1000)) {
                $client.EndConnect($connect)
                Write-Host "$Name is reachable on $HostName`:$PortNumber" -ForegroundColor Green
                return
            }
        } catch {
        } finally {
            $client.Close()
        }
        Start-Sleep -Seconds 2
    }

    throw "$Name did not become reachable on $HostName`:$PortNumber within $TimeoutSeconds seconds."
}

function Start-TicketingInfrastructure {
    param([switch]$SkipDockerStart)

    Assert-Command "docker"

    if (-not $SkipDockerStart) {
        Write-Step "Starting Phase 2 infrastructure"
        docker compose up -d postgres redis zookeeper kafka kafka-init
    }

    Write-Step "Waiting for infrastructure ports"
    Wait-ForPort -Name "PostgreSQL" -HostName "127.0.0.1" -PortNumber 5432
    Wait-ForPort -Name "Redis" -HostName "127.0.0.1" -PortNumber 6379
    Wait-ForPort -Name "Kafka" -HostName "127.0.0.1" -PortNumber 29092
}

function Install-SharedCommon {
    Write-Step "Installing local shared-common dependency"
    .\mvnw.cmd -pl shared-common -am install -DskipTests
}
