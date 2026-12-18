# Requiere email Atlassian + API token
# Token: https://id.atlassian.com/manage-profile/security/api-tokens
# Uso (PowerShell):
#   $env:JIRA_EMAIL="tu-email-atlassian"
#   $env:JIRA_TOKEN="TOKEN"
#   .\docs\sprint-1\jira-sprint1-setup.ps1

$ErrorActionPreference = "Stop"
$email = $env:JIRA_EMAIL
$token = $env:JIRA_TOKEN
$base = "https://alyelbachir.atlassian.net"
$projectKey = "KAN"

if (-not $email -or -not $token) {
  Write-Error "Define JIRA_EMAIL y JIRA_TOKEN en el entorno."
}

$pair = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("${email}:${token}"))
$headers = @{
  Authorization  = "Basic $pair"
  Accept         = "application/json"
  "Content-Type" = "application/json"
}

function New-Adf([string]$text) {
  return @{
    type    = "doc"
    version = 1
    content = @(
      @{
        type    = "paragraph"
        content = @(@{ type = "text"; text = $text })
      }
    )
  }
}

function New-Issue([string]$summary, [string]$desc) {
  $payload = @{
    fields = @{
      project     = @{ key = $projectKey }
      summary     = $summary
      description = (New-Adf $desc)
      issuetype   = @{ name = "Task" }
    }
  }
  $body = $payload | ConvertTo-Json -Depth 12 -Compress
  $r = Invoke-RestMethod -Method Post -Uri "$base/rest/api/3/issue" -Headers $headers -Body $body
  Write-Host "Created $($r.key): $summary"
  return $r.key
}

function Transition-Issue([string]$key, [string]$toStatus) {
  $trans = Invoke-RestMethod -Method Get -Uri "$base/rest/api/3/issue/$key/transitions" -Headers $headers
  $t = $trans.transitions | Where-Object { $_.to.name -eq $toStatus } | Select-Object -First 1
  if (-not $t) {
    Write-Warning "No transition to '$toStatus' for $key. Available: $(($trans.transitions | ForEach-Object { $_.to.name }) -join ', ')"
    return
  }
  $body = (@{ transition = @{ id = $t.id } } | ConvertTo-Json -Compress)
  Invoke-RestMethod -Method Post -Uri "$base/rest/api/3/issue/$key/transitions" -Headers $headers -Body $body | Out-Null
  Write-Host "Moved $key -> $toStatus"
}

# Smoke auth
$me = Invoke-RestMethod -Method Get -Uri "$base/rest/api/3/myself" -Headers $headers
Write-Host "Auth OK as $($me.displayName) <$($me.emailAddress)>"

$issues = @(
  @{ s = "[Android] Login / registro / logout"; d = "Sprint 1. Funcionalidad basica de autenticacion."; done = $true }
  @{ s = "[Android] Home / Radar (timeline y CTAs)"; d = "Sprint 1. Pantalla principal del producto."; done = $true }
  @{ s = "[Android] Extra: Suscripciones (CRUD / pausa)"; d = "Sprint 1. Extra funcional."; done = $true }
  @{ s = "[Android] Extra: Inteligencia / crisis"; d = "Sprint 1. Extra funcional."; done = $true }
  @{ s = "[Android] Extra: Hogar / espacios"; d = "Sprint 1. Extra funcional."; done = $true }
  @{ s = "[Android] Validacion y mensajes de error"; d = "Sprint 1. Gestion de errores UX."; done = $true }
  @{ s = "[Android] UI Material 3 usable"; d = "Sprint 1. Interfaz amigable."; done = $true }
  @{ s = "[GitHub] Ramas main/develop/feature + tag sprint-1"; d = "Sprint 1. Control de versiones segun rubrica."; done = $true }
  @{ s = "[Entrega] Generar APK Sprint 1"; d = "Sprint 1. Artefacto Moodle."; done = $true }
  @{ s = "[Web] Despliegue publico (Render/Netlify) - backlog"; d = "Pendiente confirmar React vs Angular con profesora."; done = $false }
)

foreach ($i in $issues) {
  $key = New-Issue $i.s $i.d
  if ($i.done) {
    Transition-Issue $key "In Progress"
    Transition-Issue $key "In Review"
    Transition-Issue $key "Done"
  }
}

Write-Host "Board: $base/jira/software/projects/$projectKey/boards/2"
