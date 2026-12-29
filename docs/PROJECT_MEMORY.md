# Gym Cat — Memoria del proyecto

> Registro detallado de cómo se planeó, construyó y corrigió Gym Cat: qué se decidió y por qué, cómo está hecha la app, qué errores aparecieron y cómo se resolvieron, y qué falta.
> Última actualización: 28 de diciembre de 2026 · Versión del código: **1.4.0** (versionCode 12) · Rama `main`.

---

## Índice

1. [Qué es Gym Cat](#1-qué-es-gym-cat)
2. [Línea de tiempo](#2-línea-de-tiempo)
3. [Cómo se tomaron las decisiones](#3-cómo-se-tomaron-las-decisiones)
4. [Funciones de la app](#4-funciones-de-la-app)
5. [Tecnología y versiones](#5-tecnología-y-versiones)
6. [Arquitectura](#6-arquitectura)
7. [Datos: tablas, unidades y respaldos](#7-datos-tablas-unidades-y-respaldos)
8. [Fórmulas](#8-fórmulas)
9. [Privacidad y permisos](#9-privacidad-y-permisos)
10. [Idiomas](#10-idiomas)
11. [Imágenes de los gatos](#11-imágenes-de-los-gatos)
12. [Herramientas de revisión](#12-herramientas-de-revisión)
13. [Historial de versiones](#13-historial-de-versiones)
14. [Errores del primer build y sus causas](#14-errores-del-primer-build-y-sus-causas)
15. [Lecciones aprendidas](#15-lecciones-aprendidas)
16. [Pendientes](#16-pendientes)
17. [Cómo seguir trabajando en el proyecto](#17-cómo-seguir-trabajando-en-el-proyecto)

---

## 1. Qué es Gym Cat

Gym Cat es una app Android para registrar entrenamientos (pesas, calistenia, cardio, estiramientos, clases y deportes). Es la **app hermana de Gym & Ñam**, la app de calorías del mismo autor (repo `StormCatRider/gym-nam`). Las dos apps:

- usan la misma tecnología y las mismas versiones de librerías;
- guardan pesos en **libras** y medidas en **pulgadas/millas**;
- comparten datos solo a través de **Health Connect** (opcional, apagado por defecto) y del formato de respaldo CSV;
- no usan internet.

La mascota es un gato azul con delineado azul marino que aparece en pantallas clave y en los ejercicios más populares.

**Repositorio:** `StormCatRider/gym-cat` (público). **Paquete:** `com.gymcat.app`. **Teléfonos:** Android 10 o más nuevo.

---

## 2. Línea de tiempo

| Fecha (2026) | Qué pasó |
|---|---|
| 5 nov | Se recibió el documento de traspaso de Gym & Ñam (`gym-app-handoff.md`). Rondas de preguntas de opción múltiple para definir la app. Prompts para generar los gatos en ChatGPT (con fondo transparente). |
| 5–6 nov | Construcción completa en **una sola sesión** (el usuario lo autorizó en lugar de hacerlo por etapas). Se agregó español completo. **v1.0.0.** |
| 6 nov | Revisión de derechos de autor y doble revisión del código → **v1.0.1**. Tres pasadas más de revisión → **v1.0.2**. |
| 6–7 nov | Llegaron las imágenes de los gatos (archivo RAR + 9 imágenes sueltas). Se revisaron, se procesaron e instalaron las 39 → **v1.0.3**. |
| 7 nov | Se creó el repo público en GitHub y se subió el código. |
| 7 nov | Primer build en Android Studio: errores de versión → **v1.0.4**; errores de compilación → **v1.0.5**. |
| 7 nov | Primera prueba en el teléfono: textos ilegibles en el primer arranque; se agregó selector de idioma y unidades → **v1.0.6**. Se permitió escribir números en todos los controles − / + → **v1.0.7**. |
| 12 dic | Esta memoria. |
| 28 dic | La v1.0.7 ya compila y funciona en el teléfono. Se agregan los **24 planes de 12 semanas** y los **dibujos de Everkinetic** → **v1.1.0**. |
| 28 dic | Más imágenes (293 de 304), 12 planes especiales, 14 rutinas rápidas y 39 textos de ejercicios corregidos → **v1.2.0**. |
| 28 dic | Mapa muscular nuevo (dibujo libre, licencia MIT) y línea de tiempo privada con frase y foto → **v1.3.0**. |
| 28 dic | Registro más rápido: el peso se escribe una vez, un toque por serie y dibujos grandes → **v1.4.0**. Se aprobó con un boceto antes de programar. |

---

## 3. Cómo se tomaron las decisiones

El usuario pidió que las preguntas fueran **seleccionables** (opción múltiple). Se hicieron unas seis rondas. Las respuestas clave:

**Nombre e identidad**
- Nombre: **Gym Cat**. Ícono: gato azul sentado dentro de un disco de pesas (opción A, vector).
- Paleta "más intensa" (pasteles saturados), **4 paletas** cambiables en Ajustes: azul (por defecto), morado, verde y naranja. Modo oscuro a elección del usuario.
- La mascota aparece en "toques pequeños" y en los ejercicios más populares, no en todos.

**Para quién**
- El usuario y sus amigos; todos los tipos de entrenamiento.

**Entrenamiento**
- Registro libre + rutinas + **programas completos**.
- Programas incluidos: principiante cuerpo completo, mancuernas en casa, calistenia y cardio + estiramiento.
- Si se salta un día del programa, la app **pregunta** ("¿hacerlo ahora o saltarlo?").
- Siguiente peso sugerido: "la última vez" + sugerencia por **RPE objetivo**.
- Descarga (deload): la app **sugiere**, el usuario confirma.
- Todos los detalles por serie: peso × repeticiones, tipo de serie, RPE, nota y superseries.
- Mancuernas: se registra el peso de **una** mancuerna.
- Descanso: automático + manual, con tiempos por tipo de ejercicio.
- Calculadora de discos en lb, "y en ajustes agrega kilos".
- Se muestran **ambas** fórmulas de 1RM (Epley y Brzycki).

**Biblioteca**
- Biblioteca grande "**pero también agrega ejercicios de calistenia**" → 304 ejercicios con textos originales en inglés y español.
- Organizada de todas las formas (músculo, equipo, tipo) + mapa corporal frontal/trasero.

**Planes de 12 semanas (v1.1.0)**
- Planes totalmente distintos por sexo. Mujer: glúteo, femoral y abdomen. Hombre: pecho, hombro, espalda y brazos.
- 24 planes (sexo × 4 objetivos × 3 equipos); el nivel solo ajusta días y series.
- 3 bloques de 4 semanas; sesiones de 30 a 45 min.
- La app muestra avance, plan completo, filtros con recomendación y resumen final.
- Dibujos: Everkinetic donde coincide el movimiento; los gatos se conservan; sin imagen queda el emoji y el texto.
- El avance se guarda como "qué sesión sigue" en `program_state`, sin cambiar la base de datos. El nivel va en el id del plan (`w12_f_muscle_gym_1`), así que ese formato no se debe cambiar.

**Récords y motivación**
- Racha semanal "de 3 pero con 1 congelador por semana" → se implementó como **congeladores ganados** (máximo 2). Las semanas empiezan en **lunes**.
- Récords personales de fuerza y de cardio, insignias (todas las propuestas).
- Escaleras de habilidades de calistenia (las 7): la app sugiere subir de nivel y el usuario confirma.

**Health Connect**
- Escribe **solo calorías** activas. Lee **peso** y **proteína** del día.
- Calorías de pesas divididas en **tiempo de serie + tiempo de descanso**.
- Doble conteo con Gym & Ñam: "nada" (el usuario lo maneja).

**Otros**
- Cardio: todos los modos (manual, cronómetro, intervalos, GPS con línea de ruta sin mapas en línea).
- Estiramiento guiado.
- Cuerpo: medidas, % de grasa (método Navy) y fotos privadas.
- Compartir rutinas por archivo y QR; tarjeta de imagen al terminar.
- Widgets pequeño y mediano. Wear OS después.
- Respaldo con fotos + automático semanal + CSV.
- Recordatorios: días de entrenamiento y día mensual de medidas.
- Bloqueo opcional con PIN/huella.
- Cambio completo a kg/km (solo de visualización).
- Retroalimentación: pitidos, vibración, voz y **maullidos** (en una serie al azar y en rachas/insignias).
- Pestañas: Inicio · Rutinas · + · Progreso · Cuerpo.
- Inicio: próximo entrenamiento, último logro, esta semana.

---

## 4. Funciones de la app

| Área | Qué hace |
|---|---|
| **Inicio** | Próximo entrenamiento del programa, último logro, puntos de la semana, racha. |
| **Entrenar** | Un solo ejercicio abierto, con sus dibujos de inicio y final; peso y repeticiones se escriben una vez para todas las series; una carita de gato por serie (tocar = hecha, dejar presionado = cambiar solo esa); una pregunta de RPE por ejercicio; temporizador de descanso con pitidos y vibración, calentamientos automáticos (50/70/85 %), calculadora de discos, superseries, notas. Cambios sobre la marcha (agregar, quitar, reordenar ejercicios). |
| **Terminar** | Calificación, notas, guardar cambios en la rutina, calorías, récords nuevos, insignias, tarjeta de imagen para compartir. |
| **Rutinas** | Crear, copiar, editar (series, rango de repeticiones, descanso por ejercicio), compartir por archivo o QR. |
| **Planes de 12 semanas** | 24 planes con bloques, semanas ligeras, pausa, resumen e insignia. Detalle en `docs/PLANS_12_WEEKS.md`. |
| **Programas** | 4 programas sencillos incluidos con progresión, días saltados y sugerencia de descarga. |
| **Calistenia** | 7 escaleras: lagartija, dominada, sentadilla → pistol, abdomen, parada de manos, fondos y muscle-up. |
| **Biblioteca** | 304 ejercicios EN/ES, filtros, mapa muscular, ejercicios propios, descanso propio por ejercicio, historial por ejercicio. |
| **Cardio** | Manual, cronómetro, intervalos y GPS (distancia, ritmo, parciales por milla, línea de ruta). |
| **Estiramiento** | Rutina guiada con tiempos por estiramiento. |
| **Progreso** | Gráficas, récords, 1RM estimado, series por músculo de la semana, insignias, racha. |
| **Cuerpo** | Medidas, % de grasa Navy, fotos privadas. |
| **Ajustes** | Idioma, unidades, paleta, modo oscuro, perfil, meta semanal, descansos, sonidos/voz/vibración, recordatorios, Health Connect, respaldo, bloqueo. |
| **Widgets** | Racha (pequeño) y próximo entrenamiento (mediano). |

---

## 5. Tecnología y versiones

| Pieza | Versión | Para qué |
|---|---|---|
| Kotlin | 2.1.0 | Lenguaje |
| Android Gradle Plugin (AGP) | **8.9.1** | Construye la app (antes 8.7.3; ver §14) |
| Gradle | 8.11.1 | Sistema de build |
| KSP | 2.1.0-1.0.29 | Genera el código de Room |
| Compose BOM | 2024.12.01 | Pantallas (Material 3) |
| Room | 2.6.1 | Base de datos en el teléfono |
| DataStore | 1.1.1 | Ajustes |
| Navigation Compose | 2.8.5 | Navegación entre pantallas |
| CameraX | 1.4.1 | Lector de QR |
| ZXing core | 3.5.3 | Crear y leer códigos QR |
| Guava | 33.3.1-android | Necesario para CameraX y Glance (ver §14) |
| Glance | 1.1.1 | Widgets |
| WorkManager | 2.10.0 | Recordatorios y respaldo semanal |
| Biometric | 1.1.0 | Bloqueo con huella |
| Health Connect | 1.1.0 | Calorías, peso y proteína |
| SDK | min 29 · target 35 · compile **36** | Android 10+; compile 36 lo exige Health Connect |
| Java | 17 | |

Inyección de dependencias **manual** (sin Hilt), un solo `MainViewModel`, 7,573 líneas de Kotlin en 37 archivos, 117 archivos en el repo.

---

## 6. Arquitectura

```
┌──────────────────────────────────────────────┐
│ PANTALLAS  ui/screens/*.kt (Compose)          │  lo que se toca
├──────────────────────────────────────────────┤
│ VIEWMODEL  ui/MainViewModel.kt                │  listas vivas, números derivados
├──────────────────────────────────────────────┤
│ REPOSITORIO  data/Repository.kt               │  iniciar/terminar entrenamientos,
│ + HealthConnect, Backup, ShareCodec           │  calorías, récords, insignias
├──────────────────────────────────────────────┤
│ CORE  core/…  (Kotlin puro, sin Android)      │  TODAS las fórmulas y programas
├──────────────────────────────────────────────┤
│ BASE DE DATOS  data/db (Room) + SettingsStore │  tablas en el teléfono
└──────────────────────────────────────────────┘
SERVICIO  service/: notificación del entrenamiento, pitidos, GPS, recordatorios
WIDGETS   widget/Widgets.kt
```

Decisiones de arquitectura:
- **`core/` no depende de Android.** Así las fórmulas se pueden probar fuera del teléfono y, más adelante, reutilizarse en iOS con Kotlin Multiplatform.
- **`GymCatApp`** crea una sola vez la base de datos, el repositorio, el respaldo y la retroalimentación (inyección manual).
- **Fechas** guardadas como `epochDay` (número de día), igual que Gym & Ñam.
- Cada archivo Kotlin empieza con un recuadro **"PLAIN-ENGLISH GUIDE"** que explica qué hace, pensado para alguien que está aprendiendo a programar. La guía general está en `docs/CODE_GUIDE.md`.

---

## 7. Datos: tablas, unidades y respaldos

**Tablas (Room, versión 2; la 2 agregó `posts` con una migración):** `posts`, `workouts`, `sets`, `routines`, `routine_items`, `custom_exercises`, `exercise_prefs`, `body_measurements`, `photos`, `program_state`, `badges`, `ladders`.

**Unidades:** siempre se guarda en **lb, pulgadas y millas**. El interruptor kg/cm/km solo cambia lo que se muestra y lo que se escribe; al guardar se convierte de vuelta. Esto mantiene compatibles los respaldos con Gym & Ñam.

**Respaldo (zip):**
- `workouts.csv` empieza con las columnas de `exercise.csv` de Gym & Ñam (`id,date,name,emoji,minutes,kcal,source,created`, con `source = gymcat`) y luego las columnas propias de Gym Cat.
- Además: `sets.csv`, `exercises.csv`, `exercise_prefs.csv`, `routines.csv`, `routine_items.csv`, `body_measurements.csv`, `photos.csv` y `posts.csv` + carpeta `photos/`, `programs.csv`, `badges.csv`, `ladders.csv`.
- UTF-8 con BOM, fin de línea `\r\n`, fechas `AAAA-MM-DD`.
- Respaldo semanal automático (apagado por defecto).

**Compartir rutinas:** código de texto que empieza con `GYMCAT1:`, enviado como archivo o como QR.

---

## 8. Fórmulas

Todas viven en `core/calc/` y cada una tiene un ejemplo verificado en `tools/tests/mirror_tests.py`.

| Fórmula | Letras | Ejemplo |
|---|---|---|
| **Epley:** 1RM = w × (1 + r/30) | w = peso levantado, r = repeticiones | 185 lb × 5 → 215.8 lb |
| **Brzycki:** 1RM = w × 36 / (37 − r) | igual | 185 lb × 5 → 208.1 lb |
| **Carga con peso corporal:** L = BW × p + añadido − asistencia | BW = peso corporal, p = fracción que se mueve | Dominada 180 lb, p = 1.0, +25 → 205 lb |
| **Volumen:** V = carga × repeticiones | | 3 × 135 × 10 → 4,050 lb |
| **Sugerencia por RPE:** e1RM = w(1 + (r + RIR)/30); siguiente = e1RM / (1 + (r* + RIR*)/30) | RIR = 10 − RPE (repeticiones en reserva); * = objetivo | 185×5 @7 → 190 lb × 5 @8 |
| **Calentamientos:** 50 % × 8, 70 % × 5, 85 % × 3 | | 225 → 115, 160, 190 |
| **Descarga:** 90 % del peso, mitad de series | | 4×5 @200 → 2×5 @180 |
| **Discos por lado:** (objetivo − barra) ÷ 2 | barra 45 lb (o 20 kg) | 190 lb → 45 + 25 + 2.5 |
| **Calorías MET:** kcal = MET × kg × horas | MET = gasto relativo al reposo (Compendium 2011) | correr 30 min, 180 lb → 400 kcal |
| **Calorías de pesas:** kcal = (5.0 × h activas + 1.5 × h descanso) × kg | 3 s por repetición | 60 min, 20 series × 10 → 170 kcal |
| **% grasa Navy (hombre):** 86.010·log₁₀(cintura − cuello) − 70.041·log₁₀(estatura) + 36.76 | medidas en pulgadas | estatura 70, cuello 15, cintura 34 → 17.5 % |
| **% grasa Navy (mujer):** 163.205·log₁₀(cintura + cadera − cuello) − 97.684·log₁₀(estatura) − 78.387 | medidas en pulgadas | |
| **Distancia GPS (Haversine)** | radio terrestre 3,958.8 mi | 0.01° de latitud ≈ 0.691 mi |
| **Ritmo:** tiempo ÷ distancia | | 30 min / 3.1 mi → 9:41 /mi |
| **Series por músculo:** primario +1, secundario +0.5 | | 3 series de press → pecho 3, tríceps 1.5 |

**Porcentajes de peso corporal en lagartijas** (Ebben 2011): normal 0.64, rodillas 0.49, manos elevadas 0.55, declinada 0.70.

**Racha:** una semana cuenta si se cumple la meta de días. Cada semana cumplida gana un congelador (máximo 2); una semana fallada gasta uno si hay, o la racha se reinicia.

---

## 9. Privacidad y permisos

- **Sin permiso de internet.** Nada sale del teléfono salvo lo que el usuario comparte a mano.
- Health Connect apagado por defecto. Solo borra registros que la propia app escribió (guarda sus ids).
- Fotos del cuerpo privadas, solo dentro de la app y del respaldo.

Permisos: cámara (QR), ubicación precisa/aproximada (GPS de cardio), notificaciones, servicio en primer plano (`specialUse` y `location`), vibración, biometría, y en Health Connect: escribir calorías activas, leer peso y nutrición.

---

## 10. Idiomas

- Inglés y español completos (378 textos + 15 listas), generados por `tools/strings/build_strings.py`. Nunca se editan a mano los `strings.xml`.
- Los 304 ejercicios tienen nombre e instrucciones en ambos idiomas.
- **Desde la v1.0.6** el idioma se elige dentro de la app (Idioma del teléfono / English / Español), en el primer arranque y en Ajustes (`ui/AppLanguage.kt`):
  - Android 13+: usa el idioma por app del sistema (también aparece en los ajustes de Android, gracias a `res/xml/locales_config.xml`).
  - Android 10–12: guarda la elección y "envuelve" la app con ese idioma al abrir.
- En español se acepta la coma decimal al escribir números.

---

## 11. Imágenes de los gatos

**Origen:** generadas por el usuario en ChatGPT con prompts originales (personaje propio "Gym Cat"), con fondo transparente. Se revisaron a ojo para descartar parecido con personajes, logos o textos existentes.

**Proceso:**
1. Primer lote en un RAR (34 imágenes). Se usaron 30; sobraron el ícono, el ícono monocromático, una hoja con dos gatos y una sentadilla duplicada. El press de banca de ese lote estaba mal y se pidió de nuevo.
2. Se rehicieron los prompts de las que faltaban y llegaron 9 más (descanso, remo, hip thrust, curl, extensión de tríceps, zancada, plancha, press de banca y press militar).
3. `tools/images/prepare_cats.py` las prepara: recorta el borde vacío, centra en un cuadrado con 6 % de margen, reduce a 512 × 512 y guarda una versión de 256 colores **solo si se ve igual** (diferencia promedio ≤ 1/255). Cuatro se quedaron en calidad completa (congelador, vacío, prensa de piernas, jalón al pecho).
4. Resultado: **39 imágenes**, 1.42 MB en total, en `app/src/main/res/drawable-nodpi/`.

**Ajustes de diseño que provocaron:**
- En modo oscuro el delineado azul marino desaparecía → los gatos van sobre un **recuadro claro redondeado** (`CatArt`), también en la tarjeta para compartir.
- El marco de insignia tapaba el emoji → `BadgeIcon` dibuja el emoji encima del marco.

**Sonidos:** los maullidos (`meow_1` … `meow_9` en `res/raw/`) **todavía no se agregan**; la app funciona sin ellos.

---

## 12. Herramientas de revisión

Como no hay Android Studio en las sesiones de Claude, se construyeron revisiones propias en Python:

| Herramienta | Qué revisa |
|---|---|
| `tools/check_project.py` | Textos usados vs. definidos, imports, llaves y paréntesis balanceados, ids |
| `tools/deep_check.py` | Parámetros de funciones, SQL contra tablas, patrones que suelen crashear, marcadores de texto, manifiesto |
| `tools/tests/mirror_tests.py` | 60 pruebas: cada fórmula reescrita en Python contra su ejemplo |
| `tools/check_assets.py` | Que existan las 39 imágenes con su nombre exacto |
| `tools/exercises/build_exercises.py` | Genera `exercises.json` (304 ejercicios) |
| `tools/strings/build_strings.py` | Genera los `strings.xml` EN/ES |
| `tools/images/prepare_cats.py` | Prepara las imágenes de los gatos |

Comando para revisar todo:
```
python3 tools/check_project.py && python3 tools/deep_check.py && python3 tools/tests/mirror_tests.py
```

**Límite importante:** estas herramientas no son el compilador de Kotlin. Los errores de la §14 pasaron sus revisiones; el compilador real es la prueba definitiva.

---

## 13. Historial de versiones

| Versión | Contenido |
|---|---|
| **1.0.0** | App completa. Datos verificados: lagartijas según Ebben 2011, METs del Compendium 2011 (artes marciales 7.8), coeficientes Navy. |
| **1.0.1** | Revisión de derechos: "Spin / Spinning" → "Indoor cycling" (marca registrada de Mad Dogg). Correcciones: carrera entre terminar y guardar en la rutina, entrenamientos vacíos guardados, parpadeo y capa del bloqueo, reinicio de notificación, redondeo de kg, guardar como rutina. Botón de biblioteca. |
| **1.0.2** | Tres pasadas más: nuevo `deep_check.py`; día saltado que no se limpiaba, "Ahora no" en la descarga, fuga del servicio GPS, respaldo y fotos fuera del hilo principal, parpadeo del editor de rutinas, filas de botones con desplazamiento, coma decimal en español, rotación que volvía a bloquear, bloqueo inmediato al activarlo, guardar en una rutina borrada. Revisión de marcas en 2,598 textos: limpia. |
| **1.0.3** | 39 imágenes de gatos, `prepare_cats.py`, recuadro claro en modo oscuro, `BadgeIcon`. Primer commit en GitHub. |
| **1.0.4** | AGP 8.9.1 y compileSdk 36 para Health Connect 1.1.0. |
| **1.0.5** | Guava para CameraX; nombres de músculos fuera de `joinToString`; anotación fuera de `by lazy`. |
| **1.0.6** | Fondo propio en todas las pantallas (texto ilegible en modo oscuro), margen de barras del sistema, textos centrados, selector de idioma y de unidades en el primer arranque y en Ajustes. |
| **1.0.7** | Todos los controles − / + permiten tocar el número y escribirlo; tiempos como `1:30` o segundos; recordatorio como `18:30`. |
| **1.1.0** | 24 planes de 12 semanas, dibujos animados de Everkinetic (CC BY-SA 4.0), peso recalculado al cambiar de bloque, regreso al peso normal después de una semana ligera, 4 textos de ejercicios corregidos. |
| **1.2.0** | Imágenes para 293 ejercicios de 4 fuentes abiertas, 12 planes especiales, 14 rutinas rápidas, 39 textos corregidos, minutos de cardio según el plan. |
| **1.3.0** | Mapa muscular de hombre y mujer (react-native-body-highlighter, MIT), línea de tiempo privada (frase y foto por entrenamiento), tarjeta de motivación en Inicio, fotos de cámara derechas. Base de datos versión 2 (tabla `posts`). |
| **1.4.0** | Pantalla de entrenamiento nueva (`WorkoutScreen.kt`, `WorkoutParts.kt`, reglas en `core/calc/SetFlow.kt`), iconos de la barra de estado según el modo de la app. La base de datos no cambió. |

Detalle completo en `CHANGELOG.md`.

---

## 14. Errores del primer build y sus causas

| Error | Causa | Solución |
|---|---|---|
| `connect-client 1.1.0 requires compileSdk 36` y `AGP 8.9.1 or higher` | La versión estable de Health Connect sube sus requisitos. El documento de traspaso decía AGP 8.7.3, pero Gym & Ñam ya había cambiado a 8.9.1. | Copiar la configuración real de Gym & Ñam: AGP 8.9.1, compileSdk 36 y `android.suppressUnsupportedCompileSdk=36`. minSdk y targetSdk no cambian. |
| `Cannot access class ListenableFuture` (QR) | CameraX devuelve un `ListenableFuture`, que vive en Guava y no viene incluido. | Agregar `guava 33.3.1-android`, igual que Gym & Ñam. |
| `@Composable invocations can only happen from the context of a @Composable function` (Biblioteca) | Se llamaba `muscleName()` (que lee un texto traducido) dentro de `joinToString { }`. Esa lambda no es "en línea", así que Compose no la acepta. | Usar `map { muscleName(it) }.joinToString()`; `map` sí es en línea. |
| `This annotation is not applicable to target 'member property with delegate'` | `@SuppressLint` estaba sobre un valor `by lazy`. | Mover la búsqueda de maullidos a una función con la anotación. |
| Texto casi invisible al primer arranque (en el teléfono) | Teléfono en modo oscuro → la app usó texto claro, pero las pantallas iniciales no tenían fondo propio y se veía el fondo claro de la ventana. | Fondo de la paleta detrás de todas las pantallas; margen de barras del sistema; textos centrados. |

---

## 15. Lecciones aprendidas

1. **Revisar el proyecto hermano antes que el documento.** Gym & Ñam ya había resuelto dos de los errores; el documento de traspaso estaba desactualizado.
2. **Las revisiones propias no sustituyen al compilador.** Detectan muchos errores, pero no reglas de Compose ni de anotaciones de Kotlin. Cada build real en Android Studio es parte del proceso.
3. **Probar en modo oscuro desde el principio.** El delineado oscuro de los gatos y las pantallas sin fondo propio solo fallaban en modo oscuro.
4. **Guardar en una sola unidad.** Guardar siempre en lb/in/mi y convertir solo al mostrar evitó problemas de redondeo y mantuvo compatibles los respaldos.
5. **Comprimir con control de calidad.** Comprimir imágenes a 256 colores ahorró espacio, pero se necesitó una comparación automática para no dañar las que tienen degradados.

---

## 16. Pendientes

**Para el siguiente build**
- Construir la v1.4.0 en Android Studio y probar la pantalla de entrenamiento nueva (también en modo oscuro, con superseries y con letra grande), el mapa muscular y la línea de tiempo. Instalarla **encima** de la versión anterior (sin desinstalar) para probar que los datos se conservan en el teléfono (la v1.0.7 ya compila y funciona).
- El repo no incluye `gradle-wrapper.jar`; Android Studio lo genera.

**Contenido**
- Agregar los maullidos `meow_1` … `meow_9` en `app/src/main/res/raw/`.
- Opcional: usar el ícono de ChatGPT (#09) en lugar del vector.

- Imagen para los 11 ejercicios que faltan (lista en `docs/PLANS_12_WEEKS.md`).

**Calidad**
- Pasada de comentarios (hay menos que en Gym & Ñam).
- Un diálogo abierto cuando la app se bloquea puede verse encima de la pantalla de bloqueo (menor).
- En Android 10–12, los widgets y notificaciones toman el idioma nuevo hasta reiniciar la app.

**Antes de publicar**
- Agregar archivo `LICENSE` (sin licencia, un repo público queda "todos los derechos reservados").
- Pantalla de licencias de código abierto (Apache 2.0 pide mostrar el texto).
- Justificar el servicio en primer plano `specialUse` ante Google Play.
- Búsqueda en USPTO de la marca "Gym Cat".

**Más adelante**
- Wear OS, versión iOS (el `core/` ya está listo para Kotlin Multiplatform).

---

## 17. Cómo seguir trabajando en el proyecto

1. **Abrir:** Android Studio → *File → New → Project from Version Control* → `https://github.com/StormCatRider/gym-cat`.
2. **Actualizar:** *Git → Pull* antes de cada build.
3. **Construir:** *Build → Assemble* o correr en el teléfono. Si falla, copiar el log completo de *Build* y pasárselo a Claude.
4. **Cambiar textos:** editar `tools/strings/build_strings.py` y correrlo.
5. **Cambiar o agregar un gato:** nombrar el PNG (ej. `cat_19_bench.png`) y correr `python3 tools/images/prepare_cats.py <carpeta>`.
6. **Revisar todo:** el comando de la §12.
7. **Documentación:** `docs/CODE_GUIDE.md` (mapa del código y "¿cómo hago…?"), `docs/ASSETS_GUIDE.md` (imágenes y sonidos), `CHANGELOG.md` (cambios por versión) y este archivo (historia y decisiones).
