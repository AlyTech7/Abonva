# Camino perfecto DAM — Abonva
**Alumno:** Aly El Bachir Yara · Proyecto Intermodular 2.º DAM  
**Principio:** profundidad académica + producto defendible + alcance realista.

---

## Regla de oro (para no morir en la exposición)

Abonva **no** es un banco ni un procesador de pagos.  
Abonva es la **torre de control** del gasto recurrente:

> Revolut te dice qué te cobraron.  
> Abonva te dice qué te van a cobrar… y qué hacer.

Todo lo que meta open banking, pagos reales o cancelación automática en Netflix queda en **visión futura**, no en el núcleo evaluable.

---

## Posicionamiento que debes defender siempre

| Pregunta del tribunal | Respuesta corta |
|-----------------------|-----------------|
| ¿Por qué no Revolut? | Revolut informa a posteriori; Abonva decide a priori. |
| ¿Por qué no Excel? | Sin alertas, sin UX, sin móvil+web sincronizados. |
| ¿Por qué API propia? | Misma lógica para Android y web; control total del negocio. |
| ¿Por qué no pagar desde Abonva? | Regulación/PCI/PSD2; fuera de alcance DAM. |
| ¿Qué aporta la IA? | Apoyo a la decisión (recortes/chat); con fallback local. |

---

## Calendario oficial → qué entregar (nivel “no simple”)

### Entrega 1 — Idea y análisis (AHORA)
**Contenido obligatorio:** título, justificación, estudio del arte, objetivos.  
**Nivel exigido:** análisis profundo (no 2 párrafos).  
**Documento:** `Entrega1_Abonva_Idea_y_analisis_inicial.pdf`

Checklist calidad:
- [ ] Problema + consecuencias + usuarios
- [ ] Comparativa de mercado con tabla + conclusión
- [ ] Diferenciación clara vs bancos / Fintonic / Rocket Money
- [ ] Objetivos medibles + criterios de alcance
- [ ] Fuentes/webgrafía reales
- [ ] Alcance móvil / web / API

### Entrega 2 — Requisitos y tecnologías (16 oct)
**Contenido:** RF formales (RF-01…), stack, entornos.  
**Stack a declarar (el real del repo):**
- API: Java 21 + Spring Boot + JWT + JPA + PostgreSQL
- Web: React + TypeScript + Vite
- Android: Kotlin + ViewBinding + Material 3 + Retrofit

Checklist:
- [ ] Cada objetivo de Entrega 1 → al menos 1 requisito
- [ ] RF en tabla (ID, descripción, actor, plataforma)
- [ ] Separar móvil / web / API
- [ ] Coherencia: nada de Firebase/Angular si no lo usas

### Entrega 3 — Diseño técnico (30 oct)
**Contenido:** arquitectura, clases, ER.  
Checklist:
- [ ] Diagrama: Android + Web → API → BD
- [ ] ER con users, preferences, subscriptions, charges, spaces, ai_interactions…
- [ ] Diagrama de clases de dominio principal
- [ ] Relacionar entidades con RF

### Entrega 4 — Interfaz y recursos (13 nov)
**Contenido:** software, hardware, prototipos móvil + web.  
Checklist:
- [ ] Figma (o capturas reales) de: Login, Radar, Suscripciones, Inteligencia, Hogar, Ajustes
- [ ] Flujo de alerta accionable (el “wow” vs Revolut)
- [ ] Software/hardware con explicación breve

### Entrega 5 — Anteproyecto completo (20 nov)
Checklist:
- [ ] Unificar las 4 entregas en un solo PDF
- [ ] Corregir feedback del tutor
- [ ] Índice definitivo + bibliografía + ortografía
- [ ] Coherencia objetivos → RF → diseño → UI

---

## Alcance del producto (lo que SÍ defiendes en la demo)

### Núcleo (obligatorio / nota)
1. Auth (registro/login JWT)
2. CRUD suscripciones + estados (active/pause/cancel/trial)
3. Dashboard: gasto mes/año, presupuesto, health score
4. Timeline / calendario de cobros
5. Alertas antes del cobro
6. Móvil + web contra la misma API

### Diferenciación (sube nota / mata objeción Revolut)
7. Anomalías (duplicados, trials, sobrecoste)
8. Watchlist / recomendaciones de recorte
9. Modo crisis (plan de choque)
10. Espacios hogar + liquidación (si da tiempo en la demo)
11. IA con Gemini **o** fallback local (imprescindible para que la demo no falle)

### Fuera de alcance (dilo tú antes de que te lo pregunten)
- Open banking / pagar suscripciones desde Abonva  
- Cancelar Netflix/Spotify automáticamente  
- OCR avanzado de facturas en imagen  
- iOS  

---

## Camino de desarrollo (orden práctico)

```
1. API estable (auth + subscriptions + dashboard)
2. Web panel usable (Radar + Subs + Ajustes)
3. Android espejo (mismas 3 pestañas mínimas)
4. Alertas + anomalías + crisis  ← momento “lo necesito”
5. Hogar / IA / extras  ← si sobra tiempo
6. Pulir demo 3 minutos
```

No empieces por IA ni por diseño bonito si el CRUD falla.

---

## Guion de exposición (3–4 min)

1. **Problema (20 s):** fatiga de suscripciones / cobros sorpresa.  
2. **Por qué no basta Revolut (20 s):** informa tarde; no decide.  
3. **Qué es Abonva (20 s):** Android + web + API; torre de control.  
4. **Demo (2 min):** login → Radar → alerta/crisis → recorte simulado.  
5. **Cierre (20 s):** alcance realista + visión futura (pagos/open banking).

Credenciales demo: `demo@abonva.app` / `abonva1234`

---

## Qué NO hacer (errores típicos DAM)

- Prometer pagos reales “porque mola”  
- Meter 40 features en la defensa  
- Entrega 1 de media página  
- Cambiar de stack a mitad de curso  
- Depender de Gemini sin fallback  

---

## Criterio de éxito final

Un tribunal debe poder decir:

> “Entiendo el problema, veo la diferencia con el banco, el alcance es realista y la demo funciona.”

Eso es una nota alta. No hace falta reinventar Stripe.
