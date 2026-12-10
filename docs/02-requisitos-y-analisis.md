# Fase 2 – Requisitos y Análisis del Sistema

## 1. Requisitos Funcionales (RF)

El proyecto integra **7 requisitos funcionales principales**, alineados con las reglas del negocio de *Shadows of Justice*:

| Código | Requisito | Descripción | Prioridad | Criterio de aceptación |
| --- | --- | --- | --- | --- |
| **RF-01** | Iniciar partida y seleccionar superhéroe | El sistema debe permitir ingresar un nombre de jugador validado (2 a 25 caracteres) y elegir un superhéroe del catálogo inicial (Spiderman, Thor, Iron Man o Black Panther). | Alta | La partida inicia en Nivel 1 con rango Bronce, cronómetro activo y rechaza nombres vacíos u opciones fuera de rango. |
| **RF-02** | Combate por turnos con interacciones | El jugador puede ejecutar golpe básico, golpe potenciado (x2), ataque especial (con enfriamiento), defensa (reduce 50% el próximo daño), esquivo (aumenta probabilidad de evadir) y curación básica (+15 HP). El villano responde automáticamente usando reglas por contexto y azar (`Random`). | Alta | Cada acción actualiza correctamente la vida, estados de defensa/esquivo y muestra un relato claro del turno; la vida nunca baja de 0 ni supera la vida máxima. |
| **RF-03** | Usar habilidades tácticas | El superhéroe dispone de tres habilidades con usos limitados: **Curación Avanzada** (+40% HP máx), **Aumento de Fuerza** (x2 fuerza por 3 turnos) y **Aumento de Suerte** (+30% suerte por 3 turnos). | Alta | Cada habilidad descuenta un uso, aplica su efecto durante los turnos indicados y lanza un aviso controlado si el jugador intenta usarla sin cargas disponibles. |
| **RF-04** | Niveles infinitos, dificultad progresiva, rangos y cronómetro | Al derrotar a un villano, el juego avanza al siguiente nivel sin tope superior, escalando los atributos del nuevo enemigo y generando un **Jefe Villano** cada 5 niveles. Al alcanzar ciertos niveles el héroe asciende de rango (*Bronce → Plata → Oro → Platino → Diamante → Leyenda*) y se registra en todo momento el tiempo de la partida. | Alta | Cada nuevo nivel presenta un enemigo más fuerte que el anterior, el nivel 5/10/15 genera un `[JEFE]`, el rango asciende automáticamente en el nivel correspondiente y el cronómetro refleja el tiempo acumulado en formato `mm:ss`. |
| **RF-05** | Aplicar mejoras al subir de nivel o rango | Al vencer un nivel, el jugador puede elegir 1 de 5 mejoras permanentes (+Vida Máxima, +Fuerza, +Velocidad, +Suerte o +1 uso a todas las habilidades). Al ascender de rango recibe además bonificaciones automáticas de rango. | Alta | Las estadísticas del superhéroe reflejan inmediatamente la mejora elegida y los bonos de rango antes de iniciar el siguiente combate. |
| **RF-06** | Guardar y cargar partida localmente | El jugador puede pausar y guardar su partida en un archivo local (`data/partida_guardada.txt`), conservando jugador, héroe, nivel, rango, estadísticas, mejoras, usos de habilidades, puntaje y tiempo acumulado, y retomarla desde el menú principal. | Alta | Al cargar la partida guardada se restauran todos los valores exactamente como se guardaron; si no existe archivo guardado, el sistema informa el aviso sin fallar. |
| **RF-07** | Registrar, consultar, buscar y reportar récords locales | Al finalizar una partida (por derrota o retiro), el sistema genera un resumen final y almacena el récord en `data/records.csv`. Permite consultar el Top ordenado descendentemente por puntaje y buscar récords por nombre de jugador. | Alta | El récord queda persistido en disco, aparece ordenado en el Top y la búsqueda por un jugador inexistente devuelve un mensaje informativo sin error. |

---

## 2. Requisitos No Funcionales (RNF)

| Código | Categoría | Descripción |
| --- | --- | --- |
| **RNF-01** | Usabilidad y claridad | Los menús de consola deben mostrar opciones numeradas, barras visuales de vida (`[########----]`), tiempo transcurrido y mensajes de error comprensibles en español. |
| **RNF-02** | Arquitectura y mantenibilidad | El código debe organizarse en cinco capas diferenciadas (`app`, `view`, `service`, `repository`, `model`) sin mezclar lógica de consola ni `System.exit(0)` dentro de los modelos. |
| **RNF-03** | Portabilidad y compatibilidad | La aplicación debe compilar y ejecutarse con **Java puro (OpenJDK 21 LTS)** sin librerías externas, directamente desde la terminal o Visual Studio Code. |
| **RNF-04** | Robustez y tolerancia a fallos | Todas las entradas por consola y operaciones de lectura/escritura de archivos deben estar protegidas con `try/catch` y validaciones explícitas. |
| **RNF-05** | Tiempo de respuesta | Cada turno de combate, guardado de partida o consulta de récords debe responder de forma inmediata (inferior a 1 segundo). |

---

## 3. Análisis del Sistema por Proceso Principal

### Proceso 1: Inicio de partida (RF-01)
- **Actor:** Jugador.
- **Entradas:** Nombre del jugador, número de superhéroe elegido (1 a 4).
- **Proceso:** Validar longitud del nombre, instanciar el superhéroe seleccionado, crear el objeto `Partida` en Nivel 1 con rango Bronce e iniciar el cronómetro.
- **Salidas:** Confirmación de inicio y presentación del primer enemigo del Nivel 1.
- **Validaciones y reglas:** Nombre no vacío entre 2 y 25 caracteres; índice dentro del catálogo.
- **Posibles errores:** Nombre vacío, entrada alfabética al elegir héroe (`NumberFormatException`), opción fuera de rango (`DatosInvalidosException`).

### Proceso 2: Turno de combate y habilidades (RF-02, RF-03)
- **Actor:** Jugador (y respuesta automática del Villano).
- **Entradas:** Opción de acción (1 a 9) y, si elige habilidades, opción de habilidad (1 a 3).
- **Proceso:** Validar disponibilidad (enfriamiento de especial, usos de habilidad, vida no llena para curar), calcular esquivo, críticos según suerte efectiva, reducción por defensa y trampa aleatoria del villano. Luego ejecutar la respuesta del villano según porcentaje de vida y `Random`, y descontar turnos de efectos temporales.
- **Salidas:** Relato textual de la acción del héroe, relato de la acción del villano y tablero actualizado de estadísticas.
- **Validaciones y reglas:** No permitir curación con vida llena, no permitir habilidades con 0 usos, no permitir ataque especial en enfriamiento.
- **Posibles errores:** Entrada no numérica, intento de usar habilidad agotada o especial en enfriamiento.

### Proceso 3: Progresión infinita, rango y mejoras (RF-04, RF-05)
- **Actor:** Jugador / Sistema (`JuegoService`).
- **Entradas:** Victoria sobre el villano actual y selección de mejora (1 a 5).
- **Proceso:** Calcular puntaje (`nivel * 100 + bonoJefe + vidaRestante`), incrementar nivel, evaluar ascenso de `Rango` aplicando bonos automáticos si corresponde, aplicar la mejora elegida y generar un nuevo villano más fuerte para el siguiente nivel.
- **Salidas:** Mensaje de victoria, notificación de ascenso de rango (si aplica), detalle de la mejora aplicada y aparición del siguiente enemigo.
- **Validaciones y reglas:** Opción de mejora entre 1 y 5; cada nivel múltiplo de 5 genera un `[JEFE]`.
- **Posibles errores:** Opción de mejora fuera de rango.

### Proceso 4: Guardado, carga y gestión de récords locales (RF-06, RF-07)
- **Actor:** Jugador.
- **Entradas:** Solicitud de guardar/cargar partida, o solicitud de ver Top / buscar jugador por nombre.
- **Proceso:** Actualizar el tiempo acumulado, serializar o deserializar los atributos en `data/partida_guardada.txt` (clave=valor) o `data/records.csv` (separado por `;`), ordenar récords con `Comparable` y filtrar coincidencias por nombre.
- **Salidas:** Confirmación de guardado/carga, tabla formateada de récords o resumen final de partida.
- **Validaciones y reglas:** Criterio de búsqueda no vacío; manejo seguro si no existe archivo guardado o si no hay coincidencias.
- **Posibles errores:** `IOException` por permisos de archivo, archivo corrupto o inexistente (`DatosInvalidosException`).

---

## 4. Historias de Usuario

- **HU-01:** Como jugador, quiero elegir mi superhéroe e ingresar mi nombre, para iniciar una partida personalizada en *Shadows of Justice*.
  - *Criterio de aceptación:* Si ingreso un nombre válido y elijo la opción 1 (Spiderman), la partida arranca en Nivel 1 con las estadísticas base de Spiderman.
- **HU-02:** Como jugador, quiero contar con golpes, defensa, esquivo y curación frente a villanos que reaccionen según su estado y el azar, para vivir combates tácticos sin tener que controlar al enemigo.
  - *Criterio de aceptación:* Al elegir defender, el siguiente golpe enemigo reduce su daño a la mitad; al elegir esquivar, aumenta mi probabilidad de evitar completamente el daño.
- **HU-03:** Como jugador, quiero activar habilidades de curación avanzada, aumento de fuerza y aumento de suerte, para remontar combates difíciles contra jefes.
  - *Criterio de aceptación:* Al usar Aumento de Fuerza mi daño se duplica durante 3 turnos y se descuenta 1 uso de la habilidad.
- **HU-04:** Como jugador, quiero enfrentar niveles infinitos cada vez más difíciles y ver mi tiempo de partida y rango, para poner a prueba hasta dónde puedo llegar.
  - *Criterio de aceptación:* Al llegar al Nivel 3 asciendo automáticamente a rango Plata y al llegar al Nivel 5 aparece un `[JEFE]` con mayor vida y fuerza.
- **HU-05:** Como jugador, quiero elegir mejoras permanentes al superar cada nivel, para fortalecer mi estrategia según mi estilo de juego.
  - *Criterio de aceptación:* Tras derrotar a un villano puedo elegir entre 5 mejoras y verificar inmediatamente el aumento en mi ficha de estado.
- **HU-06:** Como jugador, quiero guardar mi partida y reanudarla después, para no perder mi nivel, rango ni el tiempo acumulado.
  - *Criterio de aceptación:* Al pausar y volver a cargar desde el menú principal, continúo en el mismo nivel con las mismas estadísticas y el cronómetro acumulado.
- **HU-07:** Como jugador, quiero que mi puntaje se guarde en un tablero local de récords y poder buscar jugadores, para comparar mis mejores marcas.
  - *Criterio de aceptación:* Al finalizar una partida mi registro aparece en el Top ordenado de mayor a menor puntaje y puede encontrarse con la opción de búsqueda.
