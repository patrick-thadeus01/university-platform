param(
    [string]$Base = "http://localhost:8085",
    [Parameter(Mandatory = $true)][string]$InternalKey,
    [Parameter(Mandatory = $true)][string]$DemoPassword
)

$script:ok = 0
$script:ko = 0

function Call($method, $path, $body = $null, $token = $null, $extra = @{}) {
    $h = @{} + $extra
    if ($token) { $h["Authorization"] = "Bearer $token" }
    $p = @{ Uri = "$Base$path"; Method = $method; Headers = $h; UseBasicParsing = $true }
    if ($null -ne $body) {
        $p.Body = ($body | ConvertTo-Json)
        $p.ContentType = "application/json"
    }
    try {
        $r = Invoke-WebRequest @p
        return @{ Status = [int]$r.StatusCode; Body = $r.Content }
    } catch {
        $resp = $_.Exception.Response
        if ($null -eq $resp) { return @{ Status = 0; Body = $_.Exception.Message } }
        $text = ""
        try {
            $reader = New-Object System.IO.StreamReader($resp.GetResponseStream())
            $text = $reader.ReadToEnd()
        } catch {}
        return @{ Status = [int]$resp.StatusCode; Body = $text }
    }
}

function Check($name, $actual, $expected) {
    if ("$actual" -eq "$expected") {
        Write-Host "[OK] $name ($actual)" -ForegroundColor Green
        $script:ok++
    } else {
        Write-Host "[KO] $name : attendu $expected, obtenu $actual" -ForegroundColor Red
        $script:ko++
    }
}

function Json($r) { try { return $r.Body | ConvertFrom-Json } catch { return $null } }

$pwd1 = "Motdepasse123"
$suffix = [guid]::NewGuid().ToString().Substring(0, 8)
$emailA = "alice.$suffix@univ.test"
$emailB = "bob.$suffix@univ.test"
$regA = @{ email = $emailA; password = $pwd1; firstName = "Alice"; lastName = "Test"; dateOfBirth = "2002-05-14"; phone = "690123456" }
$regB = @{ email = $emailB; password = $pwd1; firstName = "Bob"; lastName = "Test"; dateOfBirth = "2001-03-20"; phone = "690654321" }

Write-Host "`n=== 1. Inscription ===" -ForegroundColor Cyan
$r = Call POST "/api/auth/register" $regA
Check "Inscription d'Alice" $r.Status 201
$idA = (Json $r).studentId
$r = Call POST "/api/auth/register" $regA
Check "Email deja utilise" $r.Status 409
$bad = $regA.Clone(); $bad.email = "pas-un-email"
$r = Call POST "/api/auth/register" $bad
Check "Donnees invalides (email)" $r.Status 400
$bad = $regA.Clone(); $bad.email = "autre.$suffix@univ.test"; $bad.phone = "12"
$r = Call POST "/api/auth/register" $bad
Check "Donnees invalides (telephone)" $r.Status 400
$r = Call POST "/api/auth/register" $regB
Check "Inscription de Bob" $r.Status 201
$idB = (Json $r).studentId

Write-Host "`n=== 2. Connexion et jeton ===" -ForegroundColor Cyan
$r = Call POST "/api/auth/login" @{ email = $emailA; password = $pwd1 }
Check "Connexion d'Alice" $r.Status 200
$tokenA = (Json $r).accessToken
$r = Call POST "/api/auth/login" @{ email = $emailA; password = "mauvais-mot-de-passe" }
Check "Mauvais mot de passe" $r.Status 401
$r = Call POST "/api/auth/login" @{ email = "inconnu.$suffix@univ.test"; password = $pwd1 }
Check "Email inconnu" $r.Status 401
$r = Call POST "/api/auth/login" @{ email = $emailB; password = $pwd1 }
$tokenB = (Json $r).accessToken

$payload = $tokenA.Split(".")[1].Replace("-", "+").Replace("_", "/")
while ($payload.Length % 4) { $payload += "=" }
$claims = [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($payload)) | ConvertFrom-Json
Check "Claim role" $claims.role "STUDENT"
Check "Claim email" $claims.email $emailA
Check "Claim studentId" $claims.studentId $idA
Check "Claim sub present" ([bool]$claims.sub) $true

Write-Host "`n=== 3. Dossier de l'etudiant ===" -ForegroundColor Cyan
$r = Call GET "/api/students/me"
Check "Sans jeton" $r.Status 401
$r = Call GET "/api/students/me" $null "abc.def.ghi"
Check "Jeton falsifie" $r.Status 401
$r = Call GET "/api/students/me" $null $tokenA
Check "GET /me" $r.Status 200
Check "Dossier INCOMPLETE au depart" (Json $r).dossierStatus "INCOMPLETE"
$r = Call PUT "/api/students/me" @{ firstName = "Alice"; lastName = "Modifiee"; dateOfBirth = "2002-05-14"; phone = "690111222" } $tokenA
Check "PUT /me (si 400 : adapte les champs a ton UpdateStudentRequest)" $r.Status 200
$r = Call GET "/api/students/me" $null $tokenA
Check "Modification visible (cache invalide)" (Json $r).lastName "Modifiee"
$r = Call POST "/api/students/me/dossier/submit" $null $tokenA
Check "Soumission du dossier" $r.Status 200
$r = Call POST "/api/students/me/dossier/submit" $null $tokenA
Check "Soumission en double" $r.Status 409
$r = Call GET "/api/students/me" $null $tokenA
Check "Dossier SUBMITTED" (Json $r).dossierStatus "SUBMITTED"

Write-Host "`n=== 4. Droits d'acces (scenario S4) ===" -ForegroundColor Cyan
$r = Call GET "/api/students/$idA" $null $tokenA
Check "Alice lit son propre dossier" $r.Status 200
$r = Call GET "/api/students/$idB" $null $tokenA
Check "Alice lit le dossier de Bob" $r.Status 403
$r = Call GET "/api/students/$([guid]::NewGuid())" $null $tokenA
Check "Alice lit un id inexistant (403 avant 404)" $r.Status 403
$r = Call GET "/api/students/pas-un-uuid" $null $tokenA
Check "Identifiant au mauvais format" $r.Status 400
$r = Call PATCH "/api/students/$idA/dossier-status" @{ status = "VALIDATED"; comment = "x" } $tokenA
Check "Un etudiant ne peut pas valider" $r.Status 403

Write-Host "`n=== 5. Agent de scolarite ===" -ForegroundColor Cyan
$r = Call POST "/api/auth/login" @{ email = "registrar@univ.test"; password = $DemoPassword }
Check "Connexion de l'agent (compte demo)" $r.Status 200
$tokenR = (Json $r).accessToken
$r = Call GET "/api/students/$idA" $null $tokenR
Check "L'agent lit un dossier" $r.Status 200
$r = Call GET "/api/students/$([guid]::NewGuid())" $null $tokenR
Check "L'agent lit un id inexistant" $r.Status 404
$r = Call PATCH "/api/students/$idA/dossier-status" @{ status = "N_IMPORTE_QUOI"; comment = "x" } $tokenR
Check "Statut invalide" $r.Status 400
$r = Call PATCH "/api/students/$idA/dossier-status" @{ status = "VALIDATED"; comment = "Dossier conforme" } $tokenR
Check "Validation du dossier" $r.Status 200
$r = Call GET "/api/students/me" $null $tokenA
Check "Alice voit VALIDATED (cache invalide)" (Json $r).dossierStatus "VALIDATED"

Write-Host "`n=== 6. Route interne (eligibilite) ===" -ForegroundColor Cyan
$r = Call GET "/internal/students/$idA/eligibility"
Check "Sans cle interne" $r.Status 401
$r = Call GET "/internal/students/$idA/eligibility" $null $null @{ "X-Internal-Key" = "mauvaise-cle" }
Check "Mauvaise cle interne" $r.Status 401
$r = Call GET "/internal/students/$idA/eligibility" $null $null @{ "X-Internal-Key" = $InternalKey }
Check "Eligibilite d'Alice (dossier valide)" $r.Status 200
Check "  eligible = True" (Json $r).eligible "True"
$r = Call GET "/internal/students/$idB/eligibility" $null $null @{ "X-Internal-Key" = $InternalKey }
Check "Eligibilite de Bob (dossier incomplet)" $r.Status 200
Check "  eligible = False" (Json $r).eligible "False"
$r = Call GET "/internal/students/$([guid]::NewGuid())/eligibility" $null $null @{ "X-Internal-Key" = $InternalKey }
Check "Etudiant inconnu" $r.Status 404

Write-Host ""
$color = "Green"; if ($script:ko -gt 0) { $color = "Red" }
Write-Host "RESULTAT : $($script:ok) controles reussis, $($script:ko) echec(s)" -ForegroundColor $color
