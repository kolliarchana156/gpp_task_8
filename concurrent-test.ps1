param (
    [string]$Mode = "pessimistic",
    [int]$Requests = 20,
    [int]$Quantity = 1
)

$BaseUrl = "http://localhost:8080/api"

# 1. Reset the Database
Write-Host "--------------------------------------------------" -ForegroundColor Cyan
Write-Host "RESETTING DATABASE..." -ForegroundColor Cyan
try {
    Invoke-RestMethod -Uri "$BaseUrl/products/reset" -Method Post
    Write-Host "Database reset to stock: 20" -ForegroundColor Green
} catch {
    Write-Host "Error resetting database. Is the app running?" -ForegroundColor Red
    exit
}

# 2. Fire Concurrent Requests
Write-Host "--------------------------------------------------" -ForegroundColor Cyan
Write-Host "Starting $Requests concurrent requests in '$Mode' mode..." -ForegroundColor Cyan

$ScriptBlock = {
    param($Url, $Mode, $Q, $User)
    try {
        $Payload = @{
            productId = 1
            quantity = $Q
            userId = $User
        } | ConvertTo-Json -Compress
        
        # Send POST request
        Invoke-RestMethod -Uri "$Url/$Mode" -Method Post -Body $Payload -ContentType "application/json" -ErrorAction Stop
    } catch {
        # Capture errors (like 409 Conflict or 400 Bad Request)
        $_.Exception.Response
    }
}

# Launch jobs in background
$Jobs = @()
for ($i = 1; $i -le $Requests; $i++) {
    $Jobs += Start-Job -ScriptBlock $ScriptBlock -ArgumentList "$BaseUrl/orders", $Mode, $Quantity, $i
}

# 3. Wait for completion
Write-Host "Waiting for requests to finish..." -ForegroundColor Yellow
$Jobs | Wait-Job | Out-Null
$Jobs | Remove-Job

# 4. Fetch Stats
Write-Host "--------------------------------------------------" -ForegroundColor Cyan
Write-Host "FINAL STATISTICS:" -ForegroundColor Cyan
$Stats = Invoke-RestMethod -Uri "$BaseUrl/orders/stats" -Method Get
$Stats | Format-List
Write-Host "--------------------------------------------------" -ForegroundColor Cyan