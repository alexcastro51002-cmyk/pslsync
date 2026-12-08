# AGENTS.md

## Comandos
- Pruebas: `cd pslsync && ./mvnw test`
- Verificación completa: `cd pslsync && ./mvnw verify`
- Ejecutar aplicación: `cd pslsync && ./mvnw spring-boot:run`

## Arquitectura
- Proyecto Maven (Spring Boot 4.2.0 / Java 25) en `pslsync/`.
- Monolito modular: 3 módulos independientes (`customers`, `billing`, `payments`) + `talleres`.
- 0 imports cruzados entre módulos.
- Controladores solo delegan a su servicio (sin repositorios).
- Nunca recibir, almacenar ni loguear PAN ni CVV.

## Reglas
- Aplicar TDD (`Red -> Green`).
- Nunca modificar pruebas existentes para hacerlas pasar.
- Ejecutar `cd pslsync && ./mvnw verify` antes de terminar.
- Preguntar antes de agregar dependencias en `pom.xml`.
- Escribir JavaDoc en español en tipos públicos.

## Ramas
- `main` (producción) y `develop` (integración): prohibido trabajar o commitear directo.
- Desde `develop` nacen `feature/*`, `bugfix/*`, `chore/*` y `refactor/*`; regresan a `develop` por PR.
- Desde `main` nace `hotfix/*`; regresa por PR a `main` y `develop`.
- Validar siempre con `cd pslsync && ./mvnw verify` antes de terminar.
