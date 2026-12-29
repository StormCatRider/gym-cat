# Planes de 12 semanas: cómo están hechos y en qué se basan

> Código: `core/programs/Plans12.kt` (planes) y `core/programs/PlanMath.kt` (resumen).
> Todos los planes son originales. No copian programas de marca.

## Qué hay
24 planes = 2 (mujer, hombre) × 4 objetivos (fuerza, músculo, bajar grasa, condición) × 3 equipos (gimnasio, mancuernas, peso corporal).

| Nivel | Días por semana | Series del ejercicio principal |
|---|---|---|
| Principiante | 3 | 3 |
| Intermedio | 4 | 4 |
| Avanzado | 5 | 4 |

- **Mujer:** más trabajo de glúteo, femoral y abdomen. **Hombre:** más pecho, hombro, espalda y brazos.
- **Duración:** 30 a 45 minutos por día (estimación con la fórmula de abajo). Las semanas ligeras duran menos.
- **Bloques:** Base (1–4), Desarrollo (5–8), Intensidad (9–12). El esfuerzo sube 3 semanas y la cuarta es ligera: mitad de series y 90 % del peso.

## Fórmulas
**Duración del día**

`minutos = [180 + Σ series × (trabajo + 15 + descanso)] ÷ 60`

- 180 = segundos para entrar en calor; trabajo = repeticiones × 3.5 s (o los segundos sostenidos), al doble si se hace un lado a la vez; 15 = segundos para acomodarse; descanso = segundos entre series.
- En pares (⇄) solo se descansa después del segundo ejercicio.
- El primer ejercicio con barra suma 4 min de series de calentamiento.
- Ejemplo: 3 × 10 con 75 s → 3 × (35 + 15 + 75) = 375 s = 6.3 min.
- Los 3.5 s, 15 s y 180 s son supuestos propios, no salen de un estudio.

**Peso al cambiar de bloque** (cambian las repeticiones, así que el peso anterior ya no sirve)

`peso nuevo = w × [1 + (r + RIR) ÷ 30] ÷ [1 + (r₂ + RIR₂) ÷ 30]`

- w = último peso; r = repeticiones hechas; RIR = 10 − RPE (las que quedaban en reserva); r₂ y RIR₂ = las del nuevo bloque. Sale de la ecuación de Epley usada dos veces.
- Ejemplo: 100 lb × 12 a RPE 8 → ahora 8 a RPE 7.5 → 100 × 1.467 ÷ 1.35 = 108.6 → 110 lb. El cambio se limita a ±25 %.

## En qué se basa

| Decisión | Fuente |
|---|---|
| Cada grupo muscular grande al menos 2 veces por semana | ACSM 2026 [1] |
| Fuerza: cargas altas y el ejercicio principal al inicio | ACSM 2026 [1] |
| Músculo: sirven cargas de 30 a 100 % del máximo si hay esfuerzo, por eso también funcionan mancuernas y peso corporal | ACSM 2026 [1] |
| Mujer y hombre progresan de forma parecida en proporción: la diferencia de los planes es de **énfasis y gustos**, no de método | Roberts 2020 [2], Refalo 2025 [3] |

**Lo que hay que saber**
- ACSM no encontró que la periodización (dividir en bloques) sea claramente mejor que un plan sin bloques, si la carga va subiendo. Los bloques se usan para dar orden y variedad.
- ACSM habla de unas 10 series o más por músculo a la semana para crecer. Con 30–45 minutos, los planes de 3 días no llegan a eso en todos los músculos; por eso el volumen se pone donde está el énfasis.
- Los tiempos de descanso, la subida de RPE y la semana ligera son criterio práctico, no recomendaciones exactas de ACSM.
- Es una guía general. No sustituye a un médico ni a un entrenador.

1. American College of Sports Medicine (2026). *Resistance Training Prescription for Muscle Function, Hypertrophy, and Physical Performance in Healthy Adults: An Overview of Reviews.* Med Sci Sports Exerc 58(4):851–872. doi:10.1249/MSS.0000000000003897
2. Roberts BM, et al. (2020). *Sex Differences in Resistance Training: A Systematic Review and Meta-Analysis.* J Strength Cond Res 34(5):1448–1460.
3. Refalo et al. (2025). *Sex differences in absolute and relative changes in muscle size following resistance training in healthy adults.* PeerJ 13:e19042. doi:10.7717/peerj.19042

## Cómo cambiar algo
- **Un ejercicio:** busca su espacio (por ejemplo `"HT"`) en `gym`, `dumbbells` o `bodyweight` y cambia el id. Hay uno por bloque.
- **Series, repeticiones o descansos:** función `scheme`.
- **Qué lleva cada día:** función `dayLayouts`.
- Después corre `tools/tests/run_plans_check.sh`. Para ver un plan escrito: `tools/tests/run_plans_check.sh w12_f_muscle_gym_1`.

## Planes especiales (`core/programs/SpecialPlans.kt`)
12 planes de 12 semanas escritos a mano, con los mismos 3 bloques y semanas ligeras: glúteo (gimnasio y mancuernas), espalda ancha y hombro, pecho y brazos, abdomen y postura, primera dominada, corre 5K, 20 minutos, pesa rusa, ligas, movilidad, y empuje/jalón/pierna de 6 días.

- **Corre 5K** pasa de 8 × (1 min corriendo, 2 caminando) a 30 min seguidos en la semana 11. La progresión es criterio propio, no sale de un estudio.
- **Primera dominada** usa la escalera de dominada: la app sugiere subir de nivel y tú confirmas.
- **Abdomen y postura** fortalece; por sí solo no quita grasa de la panza.

## Rutinas rápidas (`core/programs/QuickRoutines.kt`)
14 rutinas de un solo día. Se empiezan al momento o se copian a "Mis rutinas" para cambiarlas.

## Imágenes de los ejercicios
293 de 304 ejercicios tienen imagen. 21 muestran un movimiento parecido y la app lo avisa. Fuentes y licencias: `docs/DRAWINGS_LICENSE.md`. Para cambiar una, edita `tools/images/prepare_drawings.py`.

Sin imagen todavía: press cubano, rotación de torso en máquina, mover la olla, empujar trineo, y los estiramientos de isquios con correa, sofá, rana, aductores, durmiente, dorsal en poste y bíceps en pared.
