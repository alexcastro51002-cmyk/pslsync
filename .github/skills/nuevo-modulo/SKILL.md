---
name: nuevo-modulo
description: Create a new business module in PSLSync under com.pslsync.<module> with strict module boundaries, Spanish JavaDoc contracts, and TDD.
---

# Nuevo módulo de negocio en PSLSync

Sigue estos pasos en orden estricto al crear un módulo `<modulo>`:

1. **Crear paquete y `package-info.java`**: crea `pslsync/src/main/java/com/pslsync/<modulo>/package-info.java` declarando `package com.pslsync.<modulo>;` con JavaDoc en español que resuma su responsabilidad.
2. **Definir el contrato público**: crea una interfaz pública con JavaDoc en español como único punto de entrada para otros módulos. Mantén entidades JPA, repositorios e implementaciones internos (nunca los expongas ni importes clases internas de otros módulos).
3. **TDD Red (prueba fallida primero)**: antes de escribir la implementación, agrega una prueba en `pslsync/src/test/java/com/pslsync/<modulo>/` que cubra el comportamiento esperado y verifica que falle.
4. **TDD Green y verificación**: implementa el código mínimo necesario para hacer pasar la prueba (controladores solo delegan al servicio, sin repositorios) y valida el proyecto completo con:

```bash
cd pslsync && ./mvnw verify
```

## Reglas obligatorias
- Cero imports cruzados hacia tipos internos de otros módulos.
- JavaDoc en español en todos los tipos públicos.
- Nunca modificar pruebas existentes para hacerlas pasar.
