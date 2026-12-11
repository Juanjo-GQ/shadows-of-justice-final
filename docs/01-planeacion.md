# Fase 1 – Planeación del Proyecto

## 1. Identificación del proyecto
- **Nombre del proyecto:** Shadows of Justice (Edición Infinita)
- **Lenguaje y entorno:** Java puro (OpenJDK 21 LTS) desarrollado en Visual Studio Code.
- **Modalidad:** Proyecto grupal – Examen Final (Segundo Semestre).

## 2. Planteamiento del problema
En la industria de videojuegos casuales y en los proyectos académicos de programación inicial, muchos prototipos de combate por turnos se limitan a peleas aisladas sin progresión, sin guardado de estado ni registro de resultados. Al analizar nuestra versión base de *Shadows of Justice*, se identificaron las siguientes limitaciones concretas:
1. Solo existían dos combates fijos y el jugador debía controlar manualmente tanto al héroe como al villano.
2. No existía progresión por niveles infinitos, rangos ni sistema de mejoras que premiaran al jugador.
3. No se registraba el tiempo de partida ni existía persistencia local para guardar partidas en curso o consultar un tablero de récords.
4. Toda la lógica de entrada, validación y control de flujo estaba concentrada en `Main`, además de cerrar el programa bruscamente con `System.exit(0)` dentro de las clases del modelo.

## 3. Usuarios del sistema
- **Jugador principal:** Usuario que inicia o reanuda partidas, elige su superhéroe, toma decisiones tácticas por turnos (golpes, defensa, esquivo, curas y habilidades), selecciona mejoras al subir de nivel y consulta el tablero local de récords.
- **Evaluador / Administrador local:** Persona que ejecuta el prototipo, verifica las validaciones, revisa el código multicapa y comprueba los resultados mediante el plan de pruebas y las evidencias.

## 4. Objetivo general
Analizar, diseñar, implementar, probar y documentar una aplicación de consola en Java orientada a objetos bajo arquitectura multicapa que evolucione el prototipo *Shadows of Justice* hacia un sistema de combate por turnos de niveles infinitos con dificultad progresiva, rangos, mejoras, habilidades tácticas, cronómetro de partida, guardado local y tabla de récords, aplicando las fases del SDLC.

## 5. Alcance del proyecto
### Dentro del alcance (versión entregada)
- Selección de superhéroe a partir de un catálogo predefinido (Spiderman, Thor, Iron Man y Black Panther) con nombre de jugador validado.
- Combate por turnos por consola con interacción completa: golpe básico, golpe potenciado (sobrecarga), ataque especial con enfriamiento, defensa, postura de esquivo y curación básica.
- Tres habilidades tácticas con usos limitados: **Curación Avanzada**, **Aumento de Fuerza** y **Aumento de Suerte**.
- Comportamiento automático de villanos basado en **condicionales por contexto y azar (`Random`)**, sin uso de inteligencia artificial compleja.
- Sistema de **niveles infinitos** con escalado progresivo de atributos enemigos y aparición de un **Jefe Villano** cada 5 niveles.
- Sistema de **rangos** (*Bronce, Plata, Oro, Platino, Diamante y Leyenda*) con ascensos automáticos y bonificaciones.
- Menú de **mejoras permanentes** al superar cada nivel.
- **Cronómetro de partida** que mide el tiempo total jugado incluso tras pausar, guardar y reanudar.
- **Persistencia local en archivos** (`.txt` para partida guardada y `.csv` para tabla ordenada de récords locales con búsqueda por jugador).
- Arquitectura multicapa (`app`, `view`, `service`, `repository`, `model`), manejo de excepciones y suite de pruebas verificables.

### Fuera de alcance (no incluido en esta versión)
- Interfaz gráfica de escritorio (Swing/JavaFX) o versión web/móvil.
- Modo multijugador en línea o servidores remotos.
- Base de datos relacional (MySQL/PostgreSQL).
- Inteligencia artificial avanzada o aprendizaje automático para los enemigos.
- Múltiples ranuras simultáneas de guardado (esta versión administra una partida activa guardada y múltiples registros en el historial de récords).

## 6. Integrantes y distribución de responsabilidades
Todos los integrantes participan en programación, documentación, pruebas y sustentación. Para organizar el trabajo se definieron las siguientes responsabilidades principales:

| Integrante | Código | Responsabilidades principales |
| --- | --- | --- |
| **Juan José Guevara Quintero** | `0192792` | Coordinación general, estructura multicapa (`app/Main.java`), lógica de negocio principal (`service/JuegoService.java`), generación progresiva de niveles infinitos, rangos y mejoras, documentación de Planeación y Diseño. |
| **Cristian Samuel Garcia Pineda** | `0192784` | Levantamiento de requisitos y análisis, diseño de jerarquía POO (`model/Personaje.java`, `Superheroe.java`, `Villano.java`, `Rango.java`, `Habilidad.java`), lógica de combate con contexto y azar (`service/CombateService.java`), elaboración del diagrama UML. |
| **Juan Sebastián de León Duarte** | `0192791` | Persistencia local en archivos (`repository/PartidaRepository.java`, `RecordRepository.java`), modelos `Partida.java`, `RegistroRecord.java` y `DatosInvalidosException.java`, interfaz y validaciones de consola (`view/ConsolaView.java`), ejecución de pruebas y retrospectiva. |

## 7. Cronograma de trabajo (10 días: 30 nov – 9 dic 2026)

| Día / Fecha | Hito / Fase SDLC | Actividad principal | Responsable(s) | Estado |
| --- | --- | --- | --- | --- |
| Día 1 (2026-11-30) | Hito 1 – Planeación | Revisión del código base, definición del problema, alcance, roles y estructura del repositorio. | Todo el equipo | Completado |
| Día 2 (2026-12-01) | Hito 1 – Requisitos | Redacción de requisitos funcionales (RF-01 a RF-07), no funcionales, análisis e historias de usuario. | Juan Sebastián, Juan José | Completado |
| Día 3 (2026-12-02) | Hito 2 – Diseño | Definición de arquitectura multicapa (`app`, `view`, `service`, `repository`, `model`) y borrador UML. | Juan José, Juan Sebastián | Completado |
| Día 4 (2026-12-03) | Hito 2 – Diseño | Refinamiento del diagrama UML de clases, definición de formato de archivos `.txt` y `.csv`. | Juan Sebastián, Cristian Samuel | Completado |
| Día 5 (2026-12-04) | Hito 3 – Implementación | Implementación de la capa `model` (herencia, sobrecarga, rangos, habilidades, partida y excepciones). | Juan Sebastián, Cristian Samuel | Completado |
| Día 6 (2026-12-05) | Hito 3 – Implementación | Implementación de la capa `repository` (guardado/carga de partida y gestión CSV de récords). | Cristian Samuel | Completado |
| Día 7 (2026-12-06) | Hito 3 – Implementación | Implementación de `CombateService` y `JuegoService` (niveles infinitos, jefes, mejoras y azar/contexto). | Juan José, Juan Sebastián | Completado |
| Día 8 (2026-12-07) | Hito 3 – Integración | Implementación de `ConsolaView` y `Main`, integración completa y corrección de validaciones de entrada. | Cristian Samuel, Juan José | Completado |
| Día 9 (2026-12-08) | Pruebas y ajustes | Diseño y ejecución de los 8 casos de prueba automatizados (`PruebasSistema.java`), corrección de hallazgos y actualización del UML final. | Todo el equipo | Completado |
| Día 10 (2026-12-09) | Entrega final | Generación de evidencias de ejecución, documentación final SDLC, `README.md` y ensayo de sustentación de 5 minutos. | Todo el equipo | Completado |

## 8. Gestión de riesgos principales

| Riesgo | Probabilidad | Impacto | Acción preventiva |
| --- | --- | --- | --- |
| Integrar el código de los 3 integrantes únicamente al final del plazo | Alta | Alto | Definir firmas de métodos y paquetes desde el Día 3 e integrar avances diarios mediante commits pequeños. |
| Romper el equilibrio de dificultad en niveles infinitos altos | Media | Medio | Probar fórmulas de escalado lineal controlado para villanos y compensarlas con mejoras por nivel y bonos por rango. |
| Caídas del programa por entradas inválidas del usuario en consola | Alta | Alto | Centralizar la lectura en métodos con `try/catch` (`leerEnteroEnRango`, `leerTextoNoVacio`) y usar `DatosInvalidosException`. |
| Pérdida o corrupción del archivo de guardado local o récords CSV | Media | Medio | Validar todos los campos al cargar, omitir líneas dañadas de forma segura e informar errores claros sin cerrar la aplicación. |
| Desfase entre el diagrama UML y el código fuente final | Media | Alto | Actualizar y exportar el diagrama UML (`.puml`, `.drawio` y `.png`) después de cerrar los cambios de código en el Día 9. |
