@echo off
setlocal

set "BACKEND_DIR=%~dp0..\..\ProjetoDTOTrain-main\ProjetoDTOTrain-main\projeto_grupo\projetinho"
if not exist "%BACKEND_DIR%\pom.xml" (
  echo Backend Spring Boot nao encontrado em:
  echo "%BACKEND_DIR%"
  exit /b 1
)

pushd "%BACKEND_DIR%" || exit /b 1
call mvnw.cmd spring-boot:run
set "EXIT_CODE=%ERRORLEVEL%"
popd
exit /b %EXIT_CODE%
