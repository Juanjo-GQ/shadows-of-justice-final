# Shadows of Justice – Edición Infinita

Videojuego de consola por turnos en **Java puro (POO + Arquitectura Multicapa)** donde un superhéroe enfrenta oleadas infinitas de villanos y jefes cada vez más fuertes, combinando combate táctico, habilidades, mejoras por nivel, ascensos de rango, cronómetro de partida, guardado local y tablero de récords.

---

## 1. Problema identificado
El prototipo inicial de *Shadows of Justice* contaba únicamente con dos combates estáticos, exigía que el usuario controlara manualmente tanto al héroe como al villano, concentraba toda la lógica de flujo en `Main`, cerraba el programa abruptamente mediante `System.exit(0)` y carecía de progresión, tiempo de partida, validaciones y persistencia local.

## 2. Solución propuesta
Se rediseñó y evolucionó el sistema aplicando las fases del **SDLC** y una **arquitectura multicapa**, transformándolo en un prototipo funcional completo con:
- Niveles infinitos con escalado progresivo de dificultad y aparición de un **Jefe Villano** cada 5 niveles.
- Sistema de **6 rangos** (*Bronce, Plata, Oro, Platino, Diamante y Leyenda*) con bonificaciones automáticas.
- Interacciones tácticas de combate: golpe básico, golpe potenciado (sobrecarga), ataque especial con enfriamiento, defensa, esquivo y curación.
- **3 habilidades tácticas:** Curación Avanzada, Aumento de Fuerza y Aumento de Suerte.
- Decisiones del villano basadas en **contexto (porcentaje de vida) y azar (`Random`)**, sin inteligencia artificial.
- Mejoras permanentes elegibles al superar cada nivel.
- Medición del **tiempo de la partida**, **guardado/carga local** y **tabla local de récords** con búsqueda por jugador.

---

## 3. Integrantes y responsabilidades

| Integrante | Código | Responsabilidades principales |
| --- | --- | --- |
| **Juan José Guevara Quintero** | `0192792` | Coordinación, punto de entrada (`app.Main`), lógica de progresión infinita, rangos y mejoras (`service.JuegoService`), planeación y diseño. |
| **Juan Sebastián de León Duarte** | `0192791` | Requisitos y análisis, jerarquía POO (`model.Personaje`, `Superheroe`, `Villano`, `Rango`, `Habilidad`), combate por contexto/azar (`service.CombateService`) y diagrama UML. |
| **Cristian Samuel Garcia Pineda** | `0192784` | Persistencia local (`repository.PartidaRepository`, `RecordRepository`), modelos `Partida`, `RegistroRecord` y `DatosInvalidosException`, vista de consola (`view.ConsolaView`), pruebas y retrospectiva. |

---

## 4. Funcionalidades principales
- **Selección de superhéroe:** Spiderman, Thor, Iron Man y Black Panther con estadísticas diferenciadas.
- **Combate por turnos:** Golpe básico, golpe potenciado (`x2`), ataque especial, defensa (`-50%` daño), postura de esquivo y curación básica.
- **Habilidades tácticas:** Curación Avanzada (`+40% HP máx`), Aumento de Fuerza (`x2` por 3 turnos) y Aumento de Suerte (`+30%` críticos y esquivo por 3 turnos).
- **Niveles infinitos y jefes:** Dificultad creciente sin límite y jefes especiales en los niveles 5, 10, 15, etc.
- **Rangos y mejoras:** Ascenso automático de rango + selección entre 5 mejoras permanentes al superar cada nivel.
- **Tiempo de partida y guardado:** Cronómetro acumulado persistido en `data/partida_guardada.txt` para pausar y reanudar.
- **Récords locales:** Almacenamiento en `data/records.csv`, consulta del Top ordenado por puntaje y búsqueda por nombre de jugador.

---

## 5. Arquitectura utilizada
El proyecto implementa una **arquitectura multicapa** con separación real de responsabilidades:
- **`app`:** Inicialización y conexión de capas (`Main`).
- **`view`:** Interfaz de consola y validación de entradas (`ConsolaView`).
- **`service`:** Reglas de negocio y motor de combate (`JuegoService`, `CombateService`).
- **`repository`:** Persistencia en archivos planos UTF-8 (`PartidaRepository`, `RecordRepository`).
- **`model`:** Entidades del dominio, herencia (`Personaje` ← `Superheroe`, `Villano`), enumeraciones (`Rango`, `Habilidad`) y excepción personalizada (`DatosInvalidosException`).

---

## 6. Tecnologías y versión de Java
- **Lenguaje:** Java puro (sin librerías externas).
- **Versión utilizada:** OpenJDK 21 LTS (`21.0.12.1`).
- **Editor / IDE:** Visual Studio Code.
- **Persistencia:** Archivos locales UTF-8 (`.txt` y `.csv`).
- **Control de versiones:** Git y GitHub.

---

## 7. Estructura del proyecto

```text
shadows-of-justice/
├── README.md
├── .gitignore
├── data/
│   └── records.csv                     # Récords locales (se crea con datos de prueba si no existe)
├── docs/
│   ├── 01-planeacion.md                # Fase 1: Problema, alcance, roles, cronograma y riesgos
│   ├── 02-requisitos-y-analisis.md     # Fase 2: RF-01..RF-07, RNF, análisis e historias de usuario
│   ├── 03-diseno-y-arquitectura.md     # Fase 3: Capas, POO, UML y matriz de trazabilidad
│   ├── 04-pruebas.md                   # Fase 5: Plan y 8 casos de prueba documentados
│   ├── 05-mantenimiento.md             # Fase 7: Limitaciones, mejoras futuras y retrospectiva
│   ├── uml/
│   │   ├── diagrama-clases.puml        # UML editable (PlantUML)
│   │   ├── diagrama-clases.drawio      # UML editable (draw.io)
│   │   └── diagrama-clases.png         # UML exportado como imagen
│   └── evidencias/
│       ├── evidencia-pruebas.txt       # Salida verificable de las 8 pruebas automatizadas
│       └── evidencia-ejecucion.txt     # Registro de ejecución funcional en consola
├── src/
│   ├── app/
│   │   └── Main.java
│   ├── model/
│   │   ├── DatosInvalidosException.java
│   │   ├── Habilidad.java
│   │   ├── Partida.java
│   │   ├── Personaje.java
│   │   ├── Rango.java
│   │   ├── RegistroRecord.java
│   │   ├── Superheroe.java
│   │   └── Villano.java
│   ├── repository/
│   │   ├── PartidaRepository.java
│   │   └── RecordRepository.java
│   ├── service/
│   │   ├── CombateService.java
│   │   └── JuegoService.java
│   └── view/
│       └── ConsolaView.java
└── test/
    └── PruebasSistema.java             # Suite ejecutable de los 8 casos de prueba
```

---

## 8. Instrucciones para compilar y ejecutar

### Opción A: Terminal (PowerShell en VS Code)
1. Abrir la carpeta `shadows-of-justice` en Visual Studio Code.
2. Abrir una terminal en la raíz del proyecto y compilar:
   ```powershell
   mkdir bin -Force
   javac -encoding UTF-8 -d bin src/model/*.java src/repository/*.java src/service/*.java src/view/*.java src/app/*.java
   ```
3. Ejecutar la aplicación:
   ```powershell
   java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp bin app.Main
   ```
4. (Opcional) Compilar y ejecutar la suite de 8 pruebas automatizadas:
   ```powershell
   javac -encoding UTF-8 -cp bin -d bin test/PruebasSistema.java
   java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" -cp bin PruebasSistema
   ```

### Opción B: Botón Run de VS Code
Si tienes instalada la extensión *Extension Pack for Java*, abre `src/app/Main.java` y haz clic en **Run** encima del método `main`.

---

## 9. Ejemplo de uso
```text
========================================================
             SHADOWS OF JUSTICE - EDICIÓN INFINITA      
       Batalla de Superhéroes vs Villanos por Niveles   
========================================================
 1. Iniciar nueva partida (Niveles Infinitos)
 2. Continuar partida guardada [Sin guardado]
 3. Ver Top de récords locales
 4. Buscar récords por jugador
 5. Ver guía de rangos y habilidades
 6. Salir
```
1. Al iniciar por primera vez, el sistema carga 3 récords de prueba en `data/records.csv`.
2. Selecciona la opción **1**, ingresa tu nombre y elige tu superhéroe (por ejemplo, `1. Spiderman`).
3. En cada turno puedes atacar, potenciar golpes, defender, esquivar, usar habilidades tácticas (`7`) o guardar y pausar (`8`).
4. Al derrotar al enemigo del nivel, eliges una mejora permanente y avanzas al siguiente nivel infinito.

---

## 10. Diagrama UML de clases
- **Imagen PNG:** [docs/uml/diagrama-clases.png](docs/uml/diagrama-clases.png)
- **Editables:** [diagrama-clases.puml](docs/uml/diagrama-clases.puml) | [diagrama-clases.drawio](docs/uml/diagrama-clases.drawio)

![Diagrama UML de Clases](docs/uml/diagrama-clases.png)

---

## 11. Estado actual del proyecto
**Versión 1.0 – Estable y verificada.** Compila sin errores en Java 21, supera 8/8 casos de prueba automatizados y cuenta con documentación completa del SDLC y evidencias de ejecución.

## 12. Limitaciones y mejoras futuras
- **Limitaciones actuales:** Ranura única de partida guardada, interfaz exclusiva en consola y persistencia en archivos locales sin sincronización en red.
- **Mejoras futuras:** Múltiples ranuras de guardado, tienda de objetos entre niveles, migración de la capa `view` a JavaFX/Swing y sistema de logros. Más detalles en [docs/05-mantenimiento.md](docs/05-mantenimiento.md).

## 13. Fuentes y recursos consultados
- Documentación oficial de Java 21 SE (Oracle / OpenJDK): `java.io`, `java.time`, `java.util.Random`, `java.util.Collections`.
- Material de clase del curso de Programación Orientada a Objetos y Ciclo de Vida del Desarrollo de Software (SDLC).
- Prototipo base *Shadows of Justice* desarrollado previamente por el equipo.
