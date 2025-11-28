# Load environment variables from .env file
Get-Content config\.env | ForEach-Object {
    if ($_ -match '^([^#][^=]+)=(.*)$') {
        [Environment]::SetEnvironmentVariable($matches[1], $matches[2], 'Process')
    }
}

# Run the application
.\mvnw.cmd spring-boot:run -pl app