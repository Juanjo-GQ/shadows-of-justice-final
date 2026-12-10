# Fase 5 – Plan y Evidencias de Pruebas

## 1. Estrategia de pruebas
Para validar la estabilidad y el cumplimiento de todos los requisitos funcionales y no funcionales de *Shadows of Justice*, se aplicaron dos niveles de verificación en **Java puro (OpenJDK 21)**:
1. **Pruebas automatizadas de lógica y persistencia (`test/PruebasSistema.java`):** 8 casos de prueba que ejercitan las capas `model`, `repository` y `service` usando archivos temporales aislados y una semilla controlada (`new Random(42)`) para reproducibilidad.
2. **Prueba integral por consola (`app.Main`):** Recorrido interactivo validando el manejo de entradas inválidas, menús, combate, habilidades, guardado/carga y récords locales.

---

## 2. Casos de Prueba Documentados (8 casos)

Los casos cubren obligatoriamente: flujo principal exitoso, entrada con formato inválido, valor en límite permitido, operación no permitida por regla de negocio, búsqueda de información inexistente y casos adicionales clave del juego.

| Código | Tipo de prueba | Funcionalidad | Datos de entrada | Resultado esperado | Resultado obtenido | Estado |
| --- | --- | --- | --- | --- | --- | --- |
| **CP-01** | Flujo principal exitoso | Iniciar partida, combatir, vencer nivel 1 y aplicar mejora | Jugador `"Juan Jose"`, héroe `0` (Spiderman), acción golpe básico, victoria nivel 1, mejora `2` (+6 Fuerza) | Nivel avanza a `2`, puntaje `> 0`, fuerza sube a `20` | Nivel actual=`2`, Puntaje=`210`, Mejora=`+6 Fuerza base (Fuerza actual: 20)` | **Aprobado** |
| **CP-02** | Entrada con formato inválido | Validación de nombre vacío, índice inválido y texto en consola | Nombre `"   "`, índice héroe `99`; en consola texto `"abc"` en menú principal | El sistema rechaza la entrada con `DatosInvalidosException` / aviso `[Formato inválido]` sin cerrarse | Excepción controlada: `"El nombre del jugador no puede estar vacío."`; en consola solicita reingreso sin fallar | **Aprobado** |
| **CP-03** | Valor en límite permitido | Tope de curación en `vidaMaxima` y ascenso exacto de rango en Nivel 3 | Thor con `vidaActual = vidaMaxima - 5`, curación básica (`+15` máx); subir de nivel 1 → 2 → 3 | Solo recupera exactamente `5 HP` (sin exceder `vidaMaxima`), en nivel 2 sigue Bronce y en nivel 3 asciende a **Plata** (`+20 Vida Máx`) | HP recuperado en límite=`5`, VidaMax tras Plata=`150`, Rango en nivel 3=`Plata` | **Aprobado** |
| **CP-04** | Operación no permitida por regla de negocio | Usar habilidad con `0` usos restantes y cargar partida cuando no existe guardado | `usosAumentoFuerza = 0` + activar `AUMENTO_FUERZA`; invocar `cargarPartidaGuardada()` sin archivo | Lanza `DatosInvalidosException` con mensaje comprensible en ambos casos | Regla aplicada: `"No te quedan usos de la habilidad Aumento de Fuerza."` y aviso de partida inexistente | **Aprobado** |
| **CP-05** | Búsqueda de información inexistente | Buscar récords de un jugador no registrado | Criterio de búsqueda `"JugadorFantasmaXYZ"` (y `"JugadorNoExiste"` en consola) | Retorna lista vacía y muestra mensaje informativo sin excepción | Resultados encontrados=`0` (en consola: `No se encontraron récords registrados...`) | **Aprobado** |
| **CP-06** | Caso adicional principal (Persistencia y Jefes) | Guardar/cargar partida conservando tiempo, nivel, rango y generar Jefe en Nivel 5 | Partida en Nivel `5`, puntaje `1250`, tiempo `185s`, rango `PLATA`; generar enemigo Nivel `5` | Al cargar se conservan todos los datos (`03:05`, Nv.5, Plata) y el Nivel 5 genera un `[JEFE]` más fuerte que el Nivel 1 | Cargado Nv.5 (`03:05`), Jefe Nv.5=`[JEFE] Thanos` con `HP=235` (superior al Nivel 1) | **Aprobado** |
| **CP-07** | Caso adicional (Récords locales) | Registrar récord local y verificar ordenamiento descendente | Jugador `"CampeonPrueba"`, Nivel `10`, Rango `Platino`, puntaje `4500`, tiempo `420s` | El récord se persiste en CSV y aparece en posición `#1` al ordenar de mayor a menor puntaje | Top `#1` = `CampeonPrueba` con `4500 pts` | **Aprobado** |
| **CP-08** | Caso adicional (Habilidades y Defensa) | Activar Fuerza x2, Suerte +30%, Defensa 50% y Curación Avanzada | Spiderman (`Fuerza=14`, `Suerte=20%`), activar habilidades, recibir `40` daño en defensa y usar Curación Avanzada | Fuerza efectiva=`28`, Suerte efectiva=`50%`, daño recibido=`20`, curación recupera `20 HP` hasta el tope `110` | `FuerzaEfectiva=28`, `SuerteEfectiva=50%`, `DañoConDefensa=20`, `Curado=20` | **Aprobado** |

---

## 3. Hallazgos detectados y corregidos durante las pruebas
Durante la primera ejecución de `PruebasSistema`:
- **Hallazgo en `CP-03`:** La verificación de límite comparaba `heroe.getVidaActual()` contra la `vidaMaxima` inicial *después* de ascender al rango `PLATA`, el cual incrementa legítimamente `vidaMaxima` en `+20`. Se ajustó el caso de prueba para validar el tope exacto antes del ascenso y además comprobar el incremento automático del bono de rango (`130 → 150 HP`).
- **Hallazgo de codificación UTF-8 en PowerShell:** Se validó la compilación con `-encoding UTF-8` y ejecución con `"-Dfile.encoding=UTF-8"` para mostrar tildes y signos de exclamación correctamente en Windows.

---

## 4. Cómo ejecutar la suite de pruebas
Desde la raíz del proyecto en la terminal de VS Code:

```powershell
javac -encoding UTF-8 -d bin src/model/*.java src/repository/*.java src/service/*.java src/view/*.java src/app/*.java
javac -encoding UTF-8 -cp bin -d bin test/PruebasSistema.java
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp bin PruebasSistema
```

---

## 5. Evidencias verificables
- **Registro completo de la ejecución de las 8 pruebas:** [evidencia-pruebas.txt](evidencias/evidencia-pruebas.txt)
- **Registro de ejecución interactiva en consola (menús, validaciones, combate, guardado y récords):** [evidencia-ejecucion.txt](evidencias/evidencia-ejecucion.txt)
