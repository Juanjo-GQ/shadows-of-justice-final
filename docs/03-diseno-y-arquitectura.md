# Fase 3 – Diseño y Arquitectura del Sistema

## 1. Arquitectura Multicapa
Para superar la limitación del prototipo original (donde `BatallaSuperhero` concentraba lectura, combate y cierre del programa), se diseñó una arquitectura limpia de **5 capas**, separando responsabilidades reales en paquetes Java independientes:

| Paquete / Capa | Clases incluidas | Responsabilidad concreta |
| --- | --- | --- |
| **`app`** | `Main` | Punto de entrada único. Instancia repositorios, servicios y vista, los conecta e inicia la aplicación. |
| **`view`** | `ConsolaView` | Toda la interacción con el usuario por consola (`Scanner`, `System.out`), validaciones de entrada con `try/catch`, barras de vida, menús y formateo de tablas. |
| **`service`** | `JuegoService`, `CombateService` | Reglas del negocio: inicio/carga de partidas, generación infinita y escalado de villanos/jefes, cálculo de puntajes, mejoras, resolución de turnos, críticos, esquivo, habilidades y decisiones por contexto/azar del villano. |
| **`repository`** | `PartidaRepository`, `RecordRepository` | Persistencia local en disco mediante archivos UTF-8: guardado/carga clave-valor en `data/partida_guardada.txt` y gestión de récords en `data/records.csv`. |
| **`model`** | `Personaje`, `Superheroe`, `Villano`, `Rango`, `Habilidad`, `Partida`, `RegistroRecord`, `DatosInvalidosException` | Entidades del dominio, jerarquía de herencia, encapsulamiento de datos, enumeraciones de reglas y excepción personalizada de negocio. |

### Flujo de dependencias entre capas
```mermaid
flowchart LR
    A[app.Main] --> V[view.ConsolaView]
    V --> JS[service.JuegoService]
    JS --> CS[service.CombateService]
    JS --> PR[repository.PartidaRepository]
    JS --> RR[repository.RecordRepository]
    JS --> M[model.*]
    CS --> M
    PR --> M
    RR --> M
```

---

## 2. Decisiones de Programación Orientada a Objetos (POO)
1. **Clase abstracta y herencia con sentido de negocio:** `Personaje` agrupa atributos y comportamientos comunes de cualquier combatiente (`nombre`, `fuerza`, `velocidad`, `vidaActual`, `vidaMaxima`, `suerte`, `defender`, `esquivar`, `recibirDanio`, `recuperarVida`). De ella heredan `Superheroe` y `Villano`.
2. **Sobrescritura (`@Override`):** `Superheroe` y `Villano` implementan de manera diferente `atacar(...)`, `ataqueEspecial(...)` y `obtenerTipo()` (el héroe aplica críticos por suerte y buffs temporales; el villano puede hacer trampa sumando daño aleatorio y duplica fuerza en su especial).
3. **Sobrecarga de métodos:** Tanto `Superheroe` como `Villano` conservan la sobrecarga `atacar(Personaje, Random)` y `atacar(Personaje, int multiplicadorPoder, Random)` para golpes potenciados.
4. **Encapsulamiento y manejo de excepciones:** Atributos protegidos/privados con getters y setters validados, más la excepción `DatosInvalidosException` para evitar estados inválidos o reglas infringidas.
5. **Comportamiento enemigo por contexto y azar (sin IA):** `Villano.decidirAccionPorContexto(Random)` evalúa si su porcentaje de vida es `<= 35%` para priorizar curación o defensa mediante probabilidades aleatorias, o atacar/potenciar/hacer trampa cuando tiene vida saludable.

---

## 3. Diagrama UML de Clases (Obligatorio)

El diagrama UML de clases refleja exactamente la versión final implementada y se entrega en formato editable e imagen:
- **Imagen PNG:** [diagrama-clases.png](uml/diagrama-clases.png)
- **Editable PlantUML:** [diagrama-clases.puml](uml/diagrama-clases.puml)
- **Editable draw.io:** [diagrama-clases.drawio](uml/diagrama-clases.drawio)

![Diagrama UML de Clases - Shadows of Justice](uml/diagrama-clases.png)

---

## 4. Diagrama Complementario de Casos de Uso

```mermaid
flowchart LR
    Jugador((Jugador))
    Jugador --- UC1([Iniciar nueva partida y elegir héroe])
    Jugador --- UC2([Combatir por turnos: golpe, defensa, esquivo, cura])
    Jugador --- UC3([Usar habilidades: curación, fuerza, suerte])
    Jugador --- UC4([Superar niveles infinitos y elegir mejoras])
    Jugador --- UC5([Guardar y reanudar partida local])
    Jugador --- UC6([Consultar Top y buscar récords locales])
    Jugador --- UC7([Ver guía de rangos y habilidades])
```

---

## 5. Matriz de Trazabilidad (Requisitos ↔ Código ↔ Pruebas)

| Requisito | Clases principales relacionadas | Casos de prueba asociados |
| --- | --- | --- |
| **RF-01** Iniciar partida y elegir héroe | `ConsolaView`, `JuegoService`, `Superheroe`, `Partida`, `DatosInvalidosException` | `CP-01`, `CP-02` |
| **RF-02** Combate por turnos (golpes, defensa, esquivo, curas, azar) | `ConsolaView`, `CombateService`, `Personaje`, `Superheroe`, `Villano` | `CP-01`, `CP-03`, `CP-08` |
| **RF-03** Habilidades tácticas (curación, fuerza, suerte) | `ConsolaView`, `CombateService`, `Superheroe`, `Habilidad`, `DatosInvalidosException` | `CP-04`, `CP-08` |
| **RF-04** Niveles infinitos, dificultad progresiva, rangos y tiempo | `JuegoService`, `Villano`, `Superheroe`, `Rango`, `Partida` | `CP-03`, `CP-06` |
| **RF-05** Mejoras al subir de nivel o rango | `ConsolaView`, `JuegoService`, `Superheroe`, `Rango` | `CP-01`, `CP-03`, `CP-06` |
| **RF-06** Guardar y cargar partida localmente | `ConsolaView`, `JuegoService`, `PartidaRepository`, `Partida` | `CP-04`, `CP-06` |
| **RF-07** Récords locales, búsqueda y resumen final | `ConsolaView`, `JuegoService`, `RecordRepository`, `RegistroRecord` | `CP-05`, `CP-07` |
