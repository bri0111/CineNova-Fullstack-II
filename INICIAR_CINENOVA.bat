
@echo off
setlocal
cd /d "%~dp0"

title CineNova - Fullstack II

echo ==========================================
echo          CINENOVA - FULLSTACK II
echo ==========================================

where mvn >nul 2>nul
if errorlevel 1 (
    echo ERROR: Maven no esta disponible en PATH.
    echo Puedes iniciar el backend desde VS Code o IntelliJ.
    pause
    exit /b 1
)

where node >nul 2>nul
if errorlevel 1 (
    echo ERROR: Node.js no esta disponible en PATH.
    pause
    exit /b 1
)

if not exist node_modules\vite (
    echo Instalando dependencias de React...
    call npm ci
    if errorlevel 1 (
        echo ERROR instalando dependencias.
        pause
        exit /b 1
    )
)

echo Iniciando CineNova API en puerto 8080...
start "CineNova API - Spring Boot" cmd /k "cd /d ""%~dp0backend"" && mvn spring-boot:run"

timeout /t 8 /nobreak >nul

echo Iniciando CineNova React...
start "CineNova Frontend - React" cmd /k "cd /d ""%~dp0"" && npm run dev"

echo.
echo ==========================================
echo          DIRECCIONES CINENOVA
echo ==========================================
echo API:      http://localhost:8080/api/health
echo Swagger:  http://localhost:8080/swagger-ui/index.html
echo Frontend: http://localhost:5173
echo H2:       http://localhost:8080/h2-console
echo.
echo Los pagos son simulados.
echo ==========================================

pause
