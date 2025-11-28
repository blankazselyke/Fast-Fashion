###############################################################################
# Spring Boot Application Initialization Script (PowerShell)
# This script generates SSL certificates, JWT secrets, and environment variables
###############################################################################

# Requires PowerShell 5.1 or higher
#Requires -Version 5.1

# Configuration
$AppName = "fastfashion"
$BaseDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$ConfigDir = Join-Path $BaseDir "config"
$KeysDir = Join-Path $ConfigDir "keys"
$EnvFile = Join-Path $ConfigDir ".env"
$SslDir = Join-Path $ConfigDir "ssl"

# SSL Configuration
$SslKeystore = Join-Path $SslDir "keystore.p12"
$SslKeystorePassword = ""
$SslKeyAlias = "$AppName-ssl"
$SslValidityDays = 365

# JWT Configuration
$JwtSecret = ""
$JwtSecretFile = Join-Path $KeysDir "jwt-secret.key"  # THIS WAS MISSING!

###############################################################################
# Helper Functions
###############################################################################

function Write-InfoLog {
    param([string]$Message)
    Write-Host "[INFO] $Message" -ForegroundColor Green
}

function Write-WarnLog {
    param([string]$Message)
    Write-Host "[WARN] $Message" -ForegroundColor Yellow
}

function Write-ErrorLog {
    param([string]$Message)
    Write-Host "[ERROR] $Message" -ForegroundColor Red
}

# Generate a secure random string
function New-SecureSecret {
    param([int]$Length = 64)

    $bytes = New-Object byte[] ($Length)
    $rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
    $rng.GetBytes($bytes)
    $secret = [Convert]::ToBase64String($bytes) -replace '[+/=]', ''
    return $secret.Substring(0, [Math]::Min($Length, $secret.Length))
}

###############################################################################
# Directory Setup
###############################################################################

function Initialize-Directories {
    Write-InfoLog "Setting up directories..."

    # Create directories if they don't exist
    @($KeysDir, $SslDir) | ForEach-Object {
        if (-not (Test-Path $_)) {
            New-Item -ItemType Directory -Path $_ -Force | Out-Null
        }
    }

    # Set permissions (restrict access on Windows)
    $acl = Get-Acl $KeysDir
    $acl.SetAccessRuleProtection($true, $false)
    $rule = New-Object System.Security.AccessControl.FileSystemAccessRule(
        [System.Security.Principal.WindowsIdentity]::GetCurrent().Name,
        "FullControl",
        "ContainerInherit,ObjectInherit",
        "None",
        "Allow"
    )
    $acl.AddAccessRule($rule)
    Set-Acl $KeysDir $acl

    Write-InfoLog "Directories created successfully"
}

###############################################################################
# SSL Certificate Generation
###############################################################################

function New-SslCertificate {
    Write-InfoLog "Generating SSL certificates..."

    # Check if keytool is available (comes with JDK)
    $keytool = Get-Command keytool -ErrorAction SilentlyContinue
    if (-not $keytool) {
        Write-ErrorLog "keytool not found. Please ensure JDK is installed and in PATH"
        Write-ErrorLog "Download JDK from: https://adoptium.net/"
        return
    }

    if (Test-Path $SslKeystore) {
        Write-WarnLog "SSL keystore already exists at $SslKeystore"
        $response = Read-Host "Do you want to regenerate? (y/N)"
        if ($response -ne 'y' -and $response -ne 'Y') {
            Write-InfoLog "Skipping SSL certificate generation"
            return
        }
    }

    # Generate keystore password if not set
    if ([string]::IsNullOrEmpty($script:SslKeystorePassword)) {
        $script:SslKeystorePassword = New-SecureSecret -Length 32
        Write-InfoLog "Generated SSL keystore password"
    }

    # Generate self-signed certificate
    $keytoolArgs = @(
        "-genkeypair",
        "-alias", $SslKeyAlias,
        "-keyalg", "RSA",
        "-keysize", "2048",
        "-storetype", "PKCS12",
        "-keystore", $SslKeystore,
        "-storepass", $script:SslKeystorePassword,
        "-validity", $SslValidityDays,
        "-dname", "CN=$AppName, OU=Development, O=MyCompany, L=City, ST=State, C=US",
        "-ext", "SAN=dns:localhost,ip:127.0.0.1"
    )

    & keytool $keytoolArgs 2>&1 | Out-Null

    if ($LASTEXITCODE -eq 0) {
        Write-InfoLog "SSL certificate generated successfully"
        Write-WarnLog "For production, use certificates from a trusted CA"
    } else {
        Write-ErrorLog "Failed to generate SSL certificate"
    }
}

###############################################################################
# JWT Secret Generation
###############################################################################

function New-JwtSecret {
    Write-InfoLog "Generating JWT secret..."

    if (Test-Path $JwtSecretFile) {
        Write-WarnLog "JWT secret already exists at $JwtSecretFile"
        $response = Read-Host "Do you want to regenerate? (y/N)"
        if ($response -ne 'y' -and $response -ne 'Y') {
            $script:JwtSecret = Get-Content $JwtSecretFile -Raw
            Write-InfoLog "Using existing JWT secret"
            return
        }
    }

    # Generate a strong JWT secret (64 characters)
    $script:JwtSecret = New-SecureSecret -Length 64

    # Save to file
    $script:JwtSecret | Out-File -FilePath $JwtSecretFile -Encoding UTF8 -NoNewline

    Write-InfoLog "JWT secret generated and saved to $JwtSecretFile"
}

###############################################################################
# Environment Variables Setup
###############################################################################

function Initialize-EnvironmentVariables {
    Write-InfoLog "Setting up environment variables..."

    # Database configuration
    $DbHost = if ($env:DB_HOST) { $env:DB_HOST } else { "localhost" }
    $DbPort = if ($env:DB_PORT) { $env:DB_PORT } else { "5432" }
    $DbName = if ($env:DB_NAME) { $env:DB_NAME } else { $AppName }
    $DbUsername = if ($env:DB_USERNAME) { $env:DB_USERNAME } else { "postgres" }
    $DbPassword = if ($env:DB_PASSWORD) { $env:DB_PASSWORD } else { "Korte2025" }


    # Create .env file
    $envContent = @"

# Database Configuration
DB_HOST=$DbHost
DB_PORT=$DbPort
DB_NAME=$DbName
DB_USERNAME=$DbUsername
DB_PASSWORD=$DbPassword

# SSL Configuration
SERVER_PORT=$AppPort
SERVER_SSL_ENABLED=true
SSL_KEYSTORE_PATH=$($SslKeystore -replace '\\', '/')
SSL_KEYSTORE_PASSWORD=$($script:SslKeystorePassword)
SSL_KEY_ALIAS=$SslKeyAlias


# JWT Configuration
JWT_SECRET=$($script:JwtSecret)
JWT_EXPIRATION=86400000


"@

    $envContent | Out-File -FilePath $EnvFile -Encoding UTF8

    Write-InfoLog "Environment variables saved to $EnvFile"
}

###############################################################################
# Generate application.properties
###############################################################################



###############################################################################
# Summary
###############################################################################

function Show-Summary {
    Write-Host ""
    Write-Host "=======================================================================" -ForegroundColor Cyan
    Write-InfoLog "Initialization Complete!"
    Write-Host "=======================================================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Generated files:"
    Write-Host "  - SSL Keystore: $SslKeystore"
    Write-Host "  - Environment: $EnvFile"
    Write-Host ""
    Write-Host "To run your application with these settings:"
    Write-Host "  1. Load the environment variables:"
    Write-Host "     Get-Content $EnvFile | ForEach-Object { if (`$_ -match '^([^=]+)=(.*)$') { [Environment]::SetEnvironmentVariable(`$matches[1], `$matches[2], 'Process') } }"
    Write-Host ""
    Write-Host "  2. Run your Spring Boot application:"
    Write-Host "     .\mvnw.cmd spring-boot:run"
    Write-Host ""
    Write-Host "  Or with Gradle:"
    Write-Host "     .\gradlew.bat bootRun"
    Write-Host ""
    Write-WarnLog "IMPORTANT: Keep the $ConfigDir directory secure!"
    Write-WarnLog "Add $ConfigDir to your .gitignore file"
    Write-Host "=======================================================================" -ForegroundColor Cyan
}

###############################################################################
# Main Execution
###############################################################################

function Main {
    Write-InfoLog "Starting Spring Boot application initialization..."
    Write-Host ""

    try {
        Initialize-Directories
        New-SslCertificate
        New-JwtSecret
        Initialize-EnvironmentVariables
        Show-Summary
    }
    catch {
        Write-ErrorLog "An error occurred: $_"
        exit 1
    }
}

# Run main function
Main