# Fase 7 – Mantenimiento y Retrospectiva

## 1. Limitaciones conocidas de la versión entregada
1. **Ranura única de guardado de partida:** El archivo `data/partida_guardada.txt` almacena una sola partida activa a la vez; si el jugador guarda una nueva partida, sobrescribe la partida pausada anterior (aunque el historial de récords en `data/records.csv` sí conserva todas las partidas finalizadas).
2. **Interfaz basada únicamente en consola:** Aunque la presentación incluye barras visuales de vida y menús claros, no cuenta con animaciones ni interfaz gráfica de escritorio.
3. **Persistencia en archivos planos locales:** Los datos de guardado y récords se almacenan en archivos `.txt` y `.csv` dentro del equipo local, sin sincronización en la nube ni cifrado contra edición manual.
4. **Catálogo fijo de 4 superhéroes jugables:** El jugador elige entre Spiderman, Thor, Iron Man y Black Panther; aún no se permite crear un superhéroe personalizado desde cero.

## 2. Errores menores pendientes
- No quedan errores críticos ni bloqueantes pendientes tras la ejecución de los 8 casos de prueba (`8/8 aprobados`).
- Como detalle menor de entorno, en algunas consolas antiguas de Windows que no usan UTF-8 por defecto puede ser necesario ejecutar Java con la bandera `"-Dfile.encoding=UTF-8"` (documentado en el `README.md`).

## 3. Propuestas de mejoras y funcionalidades futuras
1. **Múltiples ranuras de guardado (Slots 1, 2 y 3):** Permitir que distintos jugadores en el mismo equipo guarden varias partidas simultáneas seleccionando ranura por nombre o número.
2. **Sistema de objetos y tienda entre niveles:** Incorporar monedas ganadas al vencer villanos para comprar pociones, escudos temporales o reliquias antes de enfrentar jefes cada 5 niveles.
3. **Interfaz gráfica en JavaFX o Swing:** Reemplazar únicamente la capa `view` (`ConsolaView`) por una ventana gráfica, reutilizando intactas las capas `model`, `service` y `repository` gracias a la arquitectura multicapa.
4. **Creador de superhéroes y logros desbloqueables:** Permitir distribuir puntos iniciales de fuerza, velocidad, vida y suerte, y otorgar medallas por hitos (ej. *"Vencer 3 jefes seguidos"* o *"Esquivar 3 golpes en un mismo combate"*).
5. **Exportación de reportes y estadísticas agregadas:** Generar un reporte estadístico por héroe (tasa de victorias, nivel promedio alcanzado y mejor tiempo) a partir de `records.csv`.

## 4. Cambios importantes respecto al prototipo inicial
| Aspecto | Prototipo base original | Versión final entregada |
| --- | --- | --- |
| **Estructura** | 4 archivos en paquete por defecto sin capas | 13 clases/enums en 5 capas (`app`, `view`, `service`, `repository`, `model`) |
| **Control del villano** | Manual por el usuario en consola | Automático por contexto (vida actual) y azar (`Random`), sin IA |
| **Finalización del juego** | `System.exit(0)` abrupto dentro de `Superhero` y `Villano` | Control limpio de ciclo de vida en `ConsolaView` y `JuegoService`, con resumen y registro de récord |
| **Progresión** | Solo 2 peleas fijas sin niveles ni puntaje | Niveles infinitos con dificultad progresiva, jefes cada 5 niveles, 6 rangos y 5 mejoras por nivel |
| **Combate y habilidades** | Ataque, defensa y cura fija de +10 HP | Golpe básico, golpe potenciado (sobrecarga), especial con enfriamiento, defensa, esquivo, críticos por suerte y 3 habilidades tácticas |
| **Persistencia y tiempo** | Sin guardado ni tiempo de partida | Cronómetro acumulado (`mm:ss`), guardado/carga en `.txt` y tabla ordenada de récords en `.csv` |

## 5. Lecciones aprendidas por el equipo
- **Separar responsabilidades facilita trabajar en equipo:** Dividir el sistema en `model`, `repository`, `service` y `view` permitió que los tres integrantes programaran en paralelo sin pisar el código del otro.
- **Evitar `System.exit(0)` y `Scanner` en los modelos:** Mantener la lógica independiente de la consola hizo posible escribir pruebas automatizadas rápidas y confiables (`PruebasSistema.java`).
- **Validar siempre los datos del usuario y los archivos:** Usar métodos centralizados con `try/catch` y una excepción personalizada (`DatosInvalidosException`) eliminó caídas inesperadas por entradas erróneas.
- **Actualizar el UML al finalizar el desarrollo:** Mantener sincronizados el código, las pruebas y el diagrama UML garantiza coherencia total para la sustentación.

## 6. Decisiones que facilitan continuar el desarrollo
- **Inyección de dependencias por constructor:** `JuegoService` recibe `PartidaRepository`, `RecordRepository` y `CombateService`, y `CombateService` acepta un `Random` configurable, lo que facilita cambiar la persistencia o agregar más pruebas sin modificar la lógica interna.
- **Constantes nombradas en lugar de números mágicos:** Los multiplicadores, bonos de mejoras y parámetros de escalado están centralizados como constantes `static final`, permitiendo ajustar el balance del juego desde un solo lugar.
- **Separación estricta de la capa `view`:** Migrar el juego a una interfaz gráfica futura requerirá crear una nueva clase vista sin reescribir las reglas de combate ni los archivos de guardado.
