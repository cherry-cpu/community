param(
    [string]$BaseUrl = "http://localhost:8080/api"
)

$health = Invoke-WebRequest -Uri "$BaseUrl/actuator/health/readiness" -UseBasicParsing
if ($health.StatusCode -ne 200) {
    throw "Readiness check failed with HTTP $($health.StatusCode)"
}

$openApi = Invoke-WebRequest -Uri "$BaseUrl/v3/api-docs" -UseBasicParsing
if ($openApi.StatusCode -ne 200) {
    throw "OpenAPI check failed with HTTP $($openApi.StatusCode)"
}

Write-Output "Smoke checks passed: readiness and OpenAPI"
