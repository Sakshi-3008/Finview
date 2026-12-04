$ServiceDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$VenvSitePackages = Join-Path $ServiceDir ".venv\Lib\site-packages"
$VenvPython = Join-Path $ServiceDir ".venv\Scripts\python.exe"

Write-Host "Starting FinView HiGHS Optimization Service on http://127.0.0.1:8000..." -ForegroundColor Cyan

if (Test-Path $VenvSitePackages) {
    $env:PYTHONPATH = if ($env:PYTHONPATH) { "$VenvSitePackages;$env:PYTHONPATH" } else { $VenvSitePackages }
}

Set-Location $ServiceDir
if (Test-Path $VenvPython) {
    try {
        & $VenvPython -c "import uvicorn" 2>$null
        if ($LASTEXITCODE -eq 0) {
            & $VenvPython -m uvicorn main:app --host 127.0.0.1 --port 8000
            exit $LASTEXITCODE
        }
    } catch {}
}

$PyLauncher = Get-Command py -ErrorAction SilentlyContinue
if ($PyLauncher) {
    & $PyLauncher.Source -3 -m uvicorn main:app --host 127.0.0.1 --port 8000
    exit $LASTEXITCODE
}

& python -m uvicorn main:app --host 127.0.0.1 --port 8000

