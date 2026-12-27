param([ValidateSet('api','worker','web','test')][string]$Mode='test')
$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
Set-Location -LiteralPath $root
$config = @{}
foreach ($line in Get-Content -LiteralPath '.env.local-demo' -Encoding UTF8) {
    if ($line -match '^(SEED_DEMO_PASSWORD|AUTH_TOKEN_ENCRYPTION_KEY|CSRF_SECRET|SESSION_SECRET)=(.+)$') {
        $config[$Matches[1]] = $Matches[2].Trim().Trim('"')
    }
}
if ($config.Count -ne 4) { throw 'Missing local QA settings in .env.local-demo' }
$db = docker inspect rms-a-java-roles | ConvertFrom-Json
if (!$db.State.Running -or !(($db.NetworkSettings.Ports.'5432/tcp') | Where-Object {
    $_.HostIp -eq '127.0.0.1' -and $_.HostPort -eq '55435'
})) { throw 'Start rms-a-java-roles on 127.0.0.1:55435 first.' }
$dbPass = ($db.Config.Env | Where-Object { $_ -like 'POSTGRES_PASSWORD=*' }) -replace '^POSTGRES_PASSWORD=', ''
if (!$dbPass) { throw 'Missing local QA database password' }
foreach ($key in $config.Keys) { [Environment]::SetEnvironmentVariable($key,$config[$key],'Process') }
$env:DATABASE_URL = 'postgresql://rms:' + [Uri]::EscapeDataString($dbPass) + '@127.0.0.1:55435/recruitment_demo'
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://127.0.0.1:55435/recruitment_demo'
$env:SPRING_DATASOURCE_USERNAME = 'rms'
$env:SPRING_DATASOURCE_PASSWORD = $dbPass
$env:RMS_FLYWAY_ENABLED = 'true'
$env:PORT = '3000'
$env:WEB_ORIGIN = 'http://127.0.0.1:5173'
$env:E2E_BASE_URL = $env:WEB_ORIGIN
$env:VITE_API_PROXY_TARGET = 'http://127.0.0.1:3000'
$env:VITE_ENABLE_DEMO_MOCKS = 'false'
$env:SMTP_HOST = '127.0.0.1'
$env:SMTP_PORT = '1025'
$env:WORKER_POLL_INTERVAL = '1s'
switch ($Mode) {
    'api' { java -Xmx350m -jar backend/api/target/rms-api-1.0.0-SNAPSHOT.jar --server.address=127.0.0.1 }
    'worker' { java -Xmx320m -jar backend/worker/target/rms-worker-1.0.0-SNAPSHOT.jar }
    'web' { npm.cmd run dev --workspace @rms/web -- --host 127.0.0.1 }
    'test' { Write-Host 'QA ready in this terminal: recruitment_demo on 127.0.0.1:55435' }
}
