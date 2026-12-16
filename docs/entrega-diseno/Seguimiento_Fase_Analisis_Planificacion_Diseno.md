# Seguimiento del Proyecto — Fase de Análisis, Planificación y Diseño

**Proyecto:** Abonva  
**Título descriptivo:** Plataforma multiplataforma de control de suscripciones y previsión de cobros  
**Alumno:** Aly El Bachir Yara  
**Ciclo:** CFGS Desarrollo de Aplicaciones Multiplataforma (DAM)  
**Centro:** IES Francisco Rodríguez Marín  
**Curso:** 2025 / 2026  
**Tutor/a:** Angélica Prados Montaño  
**Fecha de entrega:** diciembre 2026  
**Repositorio:** https://github.com/AlyTech7/Abonva  

> **Nota de nomenclatura.** El anteproyecto se redactó bajo el nombre de trabajo **Valo**. El producto implementado y el repositorio oficiales se denominan **Abonva**. El alcance, objetivos y requisitos son los mismos; solo cambia la marca.

---

## 1. Introducción y objeto de este documento

Este documento cubre la **Fase de Análisis, Planificación y Diseño** del proyecto integrador, conforme a la guía del módulo de Proyecto (apartados 6.1, 6.2 y 6.3). No incluye aún la memoria completa de desarrollo, pruebas ni despliegue (fases posteriores).

**Objetivo de la entrega:** demostrar que el proyecto está **analizado, planificado y diseñado** con rigor suficiente para abordar la implementación con criterio técnico, económico y temporal.

---

## 2. Fase de análisis (6.1)

### 2.1. Contexto y problema

Las suscripciones digitales (streaming, software, móvil, gym, cloud…) se acumulan de forma opaca. El usuario suele descubrir el gasto **después** del cobro, no antes. Las hojas de cálculo o apps genéricas de finanzas no priorizan:

1. la **fecha del próximo cobro**,  
2. la **decisión accionable** (pausar, cancelar, marcar pagado),  
3. el **hogar compartido** (piso, pareja),  
4. una **capa de inteligencia** sin obligar a conectar el banco.

**Abonva** responde a ese hueco: torre de control de suscripciones (Android + Web + API), con radar de cobros, inteligencia y espacios compartidos.

### 2.2. Objetivos del proyecto

| Tipo | Objetivo |
|------|----------|
| General | Diseñar e implementar una solución multiplataforma que permita anticipar, entender y decidir sobre el gasto en suscripciones. |
| Específico 1 | API REST segura (JWT) con persistencia PostgreSQL y migraciones Flyway. |
| Específico 2 | Cliente web PWA (React + Vite) usable en escritorio y móvil. |
| Específico 3 | Cliente Android nativo (Kotlin, Material 3) con recordatorios locales. |
| Específico 4 | Módulos Radar, Suscripciones, Inteligencia y Hogar. |
| Específico 5 | Cumplir mínimos RGPD: exportación y borrado de cuenta; IA solo con consentimiento. |
| Académico | Documentar análisis, planificación, diseño, desarrollo y pruebas según rúbrica IES. |

### 2.3. Alcance

**Incluye**

- Autenticación registro/login JWT.  
- CRUD de suscripciones y cobros; importación CSV y plantillas.  
- Radar (próximos cobros, presupuesto, alertas, “próxima decisión”).  
- Inteligencia (anomalías, plan de choque, simulación de corte, chat IA con fallback local).  
- Espacios / Hogar (invitar, liquidar).  
- Exportación de datos y borrado de cuenta.  
- Despliegue local con Docker (PostgreSQL) y perfiles Spring.

**No incluye (fuera de alcance v1)**

- Open banking / PSD2 obligatorio.  
- OCR de facturas en producción (solo parser asistido / futuro).  
- Pagos reales ni pasarela de cobro.  
- Multi-tenant empresarial.

### 2.4. Stakeholders y actores

| Actor | Descripción |
|-------|-------------|
| Usuario titular | Persona que registra cuenta y gestiona suscripciones propias. |
| Miembro de espacio | Usuario invitado a un hogar/piso; ve liquidación compartida. |
| Sistema | Procesos locales (WorkManager / recordatorios) y jobs de API. |
| Tutor / evaluador | Valida entregas académicas y demo. |

### 2.5. Requisitos funcionales (RF)

| ID | Requisito | Prioridad |
|----|-----------|-----------|
| RF01 | Registro de usuario con email y contraseña. | Alta |
| RF02 | Login con emisión de JWT y logout/invalidación en cliente. | Alta |
| RF03 | CRUD completo de suscripciones (alta, edición, pausa, cancelación). | Alta |
| RF04 | Generación y consulta de cobros asociados a cada suscripción. | Alta |
| RF05 | Marcar el próximo cobro pendiente como pagado (`mark-next-paid`). | Alta |
| RF06 | Importación de movimientos vía CSV y alta rápida por plantillas. | Alta |
| RF07 | Vista Radar: timeline de cobros, señal de presupuesto, CTAs. | Alta |
| RF08 | Centro de alertas con deep-link a la suscripción afectada. | Media |
| RF09 | Módulo Inteligencia: anomalías, watchlist, plan de choque. | Media |
| RF10 | Simulación de ahorro al pausar/cancelar un servicio. | Media |
| RF11 | Chat de ayuda con IA local; Gemini solo si `aiConsent=true`. | Media |
| RF12 | Espacios compartidos: crear, invitar, liquidar saldos. | Media |
| RF13 | Preferencias: presupuesto mensual, días de aviso, locale. | Alta |
| RF14 | Exportación CSV/informe y borrado de cuenta (RGPD). | Alta |
| RF15 | App Android con navegación principal y recordatorios locales. | Alta |
| RF16 | Web PWA con las mismas capacidades núcleo que Android. | Alta |

### 2.6. Requisitos no funcionales (RNF)

| ID | Categoría | Requisito |
|----|-----------|-----------|
| RNF01 | Seguridad | Contraseñas con hash (BCrypt); JWT firmado; rate limit en auth. |
| RNF02 | Privacidad | IA externa opt-in; datos en Postgres controlado por el usuario. |
| RNF03 | Usabilidad | Lenguaje orientado a decisión (“qué hacer ahora”), no jerga técnica. |
| RNF04 | Rendimiento | Respuestas API típicas < 500 ms en entorno local/demo. |
| RNF05 | Disponibilidad | Arranque reproducible con Docker Compose + perfiles Spring. |
| RNF06 | Mantenibilidad | Monorepo (`abonva-api`, `abonva-web`, `abonva-android`); Flyway. |
| RNF07 | Compatibilidad | Android API 26+; navegadores Chromium/Firefox/Safari recientes. |
| RNF08 | Portabilidad | API desplegable en PaaS; web en hosting estático; AAB Play. |
| RNF09 | Accesibilidad | Contraste Material 3; áreas táctiles suficientes; safe areas. |
| RNF10 | Legal | Cumplir principios RGPD aplicables a proyecto académico (minimización, borrado). |

### 2.7. Casos de uso (resumen)

Diagrama completo: `diagrams/02-casos-uso.puml`.

| ID | Caso de uso | Actor principal | Resultado esperado |
|----|-------------|-----------------|--------------------|
| UC01 | Registrar cuenta | Usuario | Cuenta creada; puede iniciar sesión. |
| UC02 | Iniciar sesión | Usuario | JWT válido; acceso al Radar. |
| UC03 | Gestionar preferencias | Usuario | Presupuesto, avisos e IA actualizados. |
| UC04 | CRUD suscripciones | Usuario | Catálogo coherente con cobros. |
| UC05 | Importar CSV / plantillas | Usuario | Suscripciones creadas en bloque. |
| UC06 | Consultar Radar | Usuario / miembro | Visión de próximos cobros y decisión. |
| UC07 | Marcar próximo cobro pagado | Usuario | Cobro PAID; fechas actualizadas. |
| UC08 | Consultar Inteligencia | Usuario | Insights y plan de choque. |
| UC09 | Simular corte | Usuario | Ahorro estimado visible. |
| UC10 | Chat IA | Usuario | Respuesta útil; Gemini solo con consentimiento. |
| UC11 | Crear / unirse a espacio | Usuario / miembro | Espacio activo. |
| UC12 | Liquidar gastos | Miembros | Saldos claros entre personas. |
| UC13 | Exportar datos | Usuario | Fichero descargable. |
| UC14 | Borrar cuenta | Usuario | Datos eliminados. |
| UC15 | Recibir recordatorio | Sistema → Usuario | Notificación local antes del cobro. |

### 2.8. Casos de uso detallados (selección crítica)

#### UC02 — Iniciar sesión (JWT)

| Campo | Contenido |
|-------|-----------|
| Precondiciones | Usuario registrado. |
| Disparador | Envía email y contraseña. |
| Flujo básico | Cliente → `POST /api/auth/login` → verificación BCrypt → JWT → persistencia segura → Radar. |
| Alternativas | 401 si credenciales inválidas; rate limit si abuso. |
| Postcondiciones | Sesión autenticada en cliente. |
| Diagrama | `diagrams/05-secuencia-login.puml` |

#### UC04 — CRUD suscripciones

| Campo | Contenido |
|-------|-----------|
| Precondiciones | Usuario autenticado. |
| Flujo básico | Alta con nombre, importe, ciclo, próxima fecha → API crea suscripción + cobros → UI lista/detalle. |
| Extensiones | Pausar / cancelar; asociar a espacio. |
| Postcondiciones | Estado consistente en BD y clientes. |

#### UC07 — Marcar próximo cobro pagado

| Campo | Contenido |
|-------|-----------|
| Precondiciones | Suscripción con cobro `PENDING`. |
| Flujo básico | `POST /api/subscriptions/{id}/mark-next-paid` → cobro `PAID` → recalcular próxima fecha. |
| Alternativas | 404/409 si no hay pendiente. |
| Diagrama | `diagrams/06-secuencia-mark-paid.puml` |

#### UC08 / UC09 — Inteligencia y simulación

| Campo | Contenido |
|-------|-----------|
| Precondiciones | Al menos una suscripción activa. |
| Flujo básico | Usuario abre Inteligencia → plan de choque ordenado → simula corte → ve ahorro → opcional pausar/cancelar → cierre de loop de ahorro. |

#### UC11 / UC12 — Hogar

| Campo | Contenido |
|-------|-----------|
| Precondiciones | Cuenta autenticada. |
| Flujo básico | Crear espacio → invitar por email/código → miembros ven liquidación → registrar/aceptar saldos. |

### 2.9. Historias de usuario (muestra)

> Como **usuario**, quiero **ver mis próximos cobros en un Radar**, para **decidir antes de que me cobren**.  
> Como **usuario**, quiero **marcar un cobro como pagado**, para **mantener la previsión al día**.  
> Como **compañero de piso**, quiero **un espacio compartido**, para **saber quién debe a quién**.  
> Como **usuario**, quiero **borrar mi cuenta**, para **ejercer mi derecho de supresión**.

Backlog completo: `backlog-github.md`.

---

## 3. Fase de planificación (6.2)

### 3.1. Metodología de trabajo

- Enfoque **iterativo incremental** (sprints cortos de 1–2 semanas).  
- Control de versiones **Git / GitHub** (rama principal protegida por revisiones personales; commits atómicos).  
- Seguimiento de trabajo con **Issues / Projects de GitHub** (equivalente funcional a Jira para este proyecto académico; ver §3.6).  
- Definición de “hecho”: funcionalidad usable en web y/o Android + API verde + documentada.

### 3.2. Recursos humanos

| Rol | Persona | Dedicación estimada |
|-----|---------|---------------------|
| Analista / diseñador / desarrollador full-stack | Aly El Bachir Yara | ~15–20 h/semana en periodo lectivo |
| Tutor académico | Tutor/a del módulo | Revisiones puntuales |
| Usuarios de prueba | Compañeros / entorno demo | Sesiones cortas de feedback |

### 3.3. Recursos materiales y software

| Recurso | Uso | Coste |
|---------|-----|-------|
| PC Windows + Android Studio / JDK 21 | Desarrollo | Ya disponible (0 € marginal) |
| Emulador Android / dispositivo | Pruebas móviles | 0 € |
| Docker Desktop + PostgreSQL | BD local | 0 € (Community) |
| IntelliJ / VS Code / Cursor | IDE | 0 € (licencias estudiante / free) |
| GitHub | Repo + Issues | 0 € |
| Node.js + npm | Cliente web | 0 € |
| Cuenta Gemini (opcional) | IA cloud | Free tier / no obligatorio |
| Hosting demo (Render/Neon/Netlify) | Publicación opcional | Free tier |

### 3.4. Estimación de costes (horizonte académico)

Supuestos: 1 desarrollador; 4 meses efectivos de proyecto (~320 h); coste oportunidad formativo valorado a **8 €/h** (referencia interna para viabilidad, no nómina real).

| Concepto | Cálculo | Importe |
|----------|---------|---------|
| Análisis y planificación | 40 h × 8 € | 320 € |
| Diseño (UX, modelo datos, diagramas) | 35 h × 8 € | 280 € |
| Desarrollo API | 80 h × 8 € | 640 € |
| Desarrollo Web | 60 h × 8 € | 480 € |
| Desarrollo Android | 70 h × 8 € | 560 € |
| Pruebas e integración | 25 h × 8 € | 200 € |
| Documentación y memoria | 30 h × 8 € | 240 € |
| Infraestructura cloud (free tiers) | — | 0 € |
| Contingencia (10 %) | — | 272 € |
| **Total estimado** | | **2.992 €** |

En un escenario comercial mínimo (hosting + dominio + mantenimiento 12 meses) el coste recurrente estimado sería **< 15 €/mes** en free/hobby tiers, viable para MVP.

### 3.5. Diagrama de Gantt (planificación)

```mermaid
gantt
  title Planificación Abonva — Análisis / Diseño / Implementación
  dateFormat  YYYY-MM-DD
  axisFormat  %b %Y

  section Análisis
  Contexto y RF/RNF           :a1, 2025-10-01, 2025-10-20
  Casos de uso y alcance      :a2, 2025-10-15, 2025-10-31

  section Planificación
  Gantt, costes, riesgos      :p1, 2025-10-25, 2025-11-10
  Backlog y definición MVP    :p2, 2025-11-01, 2025-11-15

  section Diseño
  Arquitectura y E-R          :d1, 2025-11-05, 2025-11-25
  UI/UX flujos Radar/Hogar    :d2, 2025-11-15, 2025-12-05
  Entrega Moodle análisis     :milestone, m1, 2026-12-23, 0d

  section Desarrollo (vista)
  API auth + suscripciones    :dev1, 2025-11-20, 2026-01-15
  Web Radar + Intel           :dev2, 2025-12-10, 2026-02-15
  Android + notificaciones    :dev3, 2026-01-10, 2026-03-15
  Hogar + pulido UX           :dev4, 2026-02-15, 2026-04-15
  Pruebas y memoria final     :dev5, 2026-04-01, 2026-05-31
```

**Hitos clave**

1. Cierre de requisitos y casos de uso.  
2. Diseño aprobado (arquitectura + UI).  
3. **Entrega Moodle — esta fase (23/12/2026).**  
4. MVP autenticado (API + Web).  
5. Feature-complete (Android + Hogar + Intel).  
6. Defensa / memoria final.

### 3.6. Herramientas de seguimiento (Jira vs GitHub)

La guía del centro menciona **Jira** como ejemplo de herramienta de seguimiento en la fase de **desarrollo**. Para **esta entrega** (análisis / planificación / diseño):

- El backlog, épicas e historias están definidos en `backlog-github.md` y son trazables en el repositorio GitHub.  
- **No es obligatorio** un tablero Jira para aprobar esta fase.  
- Si el tutor exige enlace Jira en una entrega posterior, se puede crear el proyecto en minutos importando las mismas historias AB-xx.

### 3.7. Análisis de viabilidad

#### Viabilidad técnica

| Aspecto | Evaluación |
|---------|------------|
| Stack conocido en DAM | Java/Spring, SQL, Android, JS/TS — **viable** |
| Complejidad IA | Mitigada con motor local + Gemini opt-in |
| Multiplataforma | API única + dos clientes — patrón estándar |
| Riesgo principal | Integraciones bancarias — **fuera de alcance** |

**Conclusión técnica:** viable con el stack elegido.

#### Viabilidad económica

Coste de desarrollo académico ~3.000 € valorados; coste operativo MVP ~0–15 €/mes. No requiere inversión inicial externa. **Viable económicamente** como proyecto formativo y como base de startup bootstrapped.

#### Viabilidad legal

- Datos de cuenta y suscripciones: responsabilidad del alumno en entorno académico.  
- Hash de contraseñas, JWT, borrado y exportación.  
- IA cloud solo con consentimiento explícito.  
- No se almacenan credenciales bancarias.  
**Viable legalmente** dentro del alcance definido.

#### Viabilidad operativa / temporal

El Gantt reparte análisis–diseño antes de la entrega Moodle de diciembre y deja desarrollo/pruebas para el resto del curso. Buffer de contingencia del 10 % en costes/horas. **Viable en plazo** si se respeta el MVP (sin open banking).

### 3.8. Riesgos y mitigaciones

| Riesgo | Prob. | Impacto | Mitigación |
|--------|-------|---------|------------|
| Sobreambición de alcance | Media | Alto | Congelar fuera de alcance; MVP primero |
| Problemas emulador / red Android | Media | Medio | `10.0.2.2`, Docker 5433, guía DEMO.md |
| Dependencia de Gemini | Baja | Medio | Fallback IA local + flag consentimiento |
| Pérdida de datos demo | Baja | Medio | Seed `demo` + Flyway reproducible |
| Confusión Valo / Abonva | Baja | Bajo | Nota explícita en documentación |

---

## 4. Fase de diseño (6.3)

### 4.1. Arquitectura del sistema

Estilo **cliente–servidor** con API REST como único backend de negocio.

| Capa | Tecnología | Responsabilidad |
|------|------------|-----------------|
| Presentación móvil | Android Kotlin, ViewBinding, Material 3 | UX, notificaciones locales, widget |
| Presentación web | React + Vite + TypeScript (PWA) | UX escritorio/móvil navegador |
| Negocio | Spring Boot 3, Java 21 | Reglas, JWT, import CSV, insights |
| Datos | PostgreSQL + Flyway | Persistencia y versión de esquema |
| Externa opcional | Google Gemini | Respuestas IA enriquecidas |

Diagrama PlantUML: `diagrams/01-arquitectura.puml`.  
Documento técnico de apoyo: `docs/ARCHITECTURE.md`.

**Decisiones de diseño**

1. **API first:** web y Android consumen los mismos contratos.  
2. **JWT stateless:** escalable y simple para demos.  
3. **Flyway:** esquema reproducible entre entornos.  
4. **PWA + Android nativo:** cobertura multiplataforma real del ciclo DAM.  
5. **Sin banco obligatorio:** reduce fricción legal y técnica.

### 4.2. Modelo de datos (E-R)

Entidades principales: `users`, `user_preferences`, `subscriptions`, `charges`, `spaces`, `space_members`, `settlements`, `alerts`.

Diagrama: `diagrams/03-modelo-er.puml`.

Relaciones clave:

- Un usuario tiene muchas suscripciones y una preferencia.  
- Una suscripción genera muchos cobros.  
- Un espacio tiene muchos miembros y puede agrupar suscripciones compartidas.  
- Las liquidaciones relacionan dos usuarios dentro de un espacio.

### 4.3. Diagrama de clases (dominio)

Clases de dominio alineadas con el E-R y enums de ciclo/estado.  
Diagrama: `diagrams/04-clases-dominio.puml`.

En la capa de aplicación (no dibujada al completo por legibilidad) existen servicios (`AuthService`, `SubscriptionService`, `ChargeService`, `SpaceService`, `InsightService`) y controladores REST equivalentes.

### 4.4. Diseño de la interfaz de usuario

#### Principios UX

1. **Una decisión por pantalla principal** (Radar = “qué hacer ahora”).  
2. Lenguaje de cliente, no de desarrollador.  
3. CTAs ejecutables (pausar, marcar pagado, unirse a espacio).  
4. Safe areas y navegación inferior estable en Android.  
5. First-run checklist post-registro.

#### Mapa de pantallas (Web y Android)

| Pantalla | Propósito | Elementos clave |
|----------|-----------|-----------------|
| Landing / Login | Entrada y registro | Marca Abonva, CTA, demo |
| Radar | Torre de control | Timeline, presupuesto, próxima decisión, alertas |
| Suscripciones | Catálogo | Lista / Añadir, pausar, CSV, plantillas |
| Inteligencia | Insights | Hoy / Explorar, plan de choque, simulación, chat |
| Hogar | Espacios | Wizard, invitación, liquidación |
| Ajustes | Preferencias y cuenta | Presupuesto, IA, exportar, borrar |

#### Flujos principales (transiciones)

1. **Onboarding:** Registro → checklist → primera suscripción (plantilla/CSV) → Radar.  
2. **Cobro inminente:** Alerta → detalle suscripción → marcar pagado / pausar.  
3. **Crisis de gasto:** Radar señal presupuesto → Inteligencia plan de choque → simular → pausar → confirmación de ahorro.  
4. **Hogar:** Crear espacio → invitar → miembro acepta → liquidar.

> **Figma.** El diseño se materializa en la UI real del producto (fuente de verdad visual). Si el centro exige enlace Figma obligatorio, se puede publicar un frame espejo de estas pantallas sin cambiar el diseño ya validado en código.

### 4.5. Diseño de la API (vista de contratos)

Endpoints representativos:

| Método | Ruta | Uso |
|--------|------|-----|
| POST | `/api/auth/register` | Alta |
| POST | `/api/auth/login` | JWT |
| GET/POST/PUT | `/api/subscriptions` | CRUD |
| POST | `/api/subscriptions/{id}/mark-next-paid` | UC07 |
| GET | `/api/charges` / radar aggregates | Radar |
| GET | `/api/insights/...` | Inteligencia |
| CRUD | `/api/spaces...` | Hogar |
| GET/DELETE | `/api/account/...` | Export / borrado |

Documentación interactiva: Swagger UI del `abonva-api`.

### 4.6. Seguridad en diseño

- Transporte HTTPS en producción.  
- BCrypt para secretos.  
- JWT con expiración; almacenamiento seguro en clientes.  
- Rate limiting en autenticación.  
- Consentimiento explícito antes de llamar a Gemini.  
- Borrado de cuenta en cascada controlada.

### 4.7. Entorno de desarrollo diseñado

1. `docker compose up` → PostgreSQL en puerto host **5433**.  
2. API: `SPRING_PROFILES_ACTIVE=local,demo` + `bootRun`.  
3. Web: `npm run dev` → http://127.0.0.1:5173  
4. Android emulador → API `http://10.0.2.2:8080/`  
5. Credenciales demo: `demo@abonva.app` / `abonva1234`

Detalle operativo: `DEMO.md`.

---

## 5. Trazabilidad requisitos → diseño → implementación

| RF | Diseño | Evidencia en repo |
|----|--------|-------------------|
| RF01–02 | UC01–02, seq login | `abonva-api` Auth* ; clientes login |
| RF03–06 | UC04–05, E-R subs/charges | Subscription/Charge services |
| RF05 / UC07 | Seq mark-paid | `POST .../mark-next-paid` |
| RF07–08 | Pantalla Radar | Web Dashboard + Android Radar |
| RF09–11 | Intel + AI opt-in | Insight services + consent |
| RF12 | Hogar | Spaces API + UI |
| RF14 | Cuenta | Export / delete endpoints |
| RF15–16 | Arquitectura clientes | `abonva-android`, `abonva-web` |

---

## 6. Conclusiones de la fase

1. El problema está acotado y los RF/RNF priorizados.  
2. La planificación (Gantt, costes ~3.000 € valorados, riesgos) es **viable**.  
3. El diseño (arquitectura, E-R, clases, UI, secuencias) está alineado con un monorepo ya coherente.  
4. La entrega Moodle de esta fase queda cubierta por el presente documento y sus diagramas.  
5. Las fases siguientes (desarrollo detallado, pruebas, memoria final) se apoyarán en este baseline sin reabrir el alcance.

---

## 7. Anexos

### Anexo A — Índice de diagramas PlantUML

| Fichero | Contenido |
|---------|-----------|
| `diagrams/01-arquitectura.puml` | Arquitectura lógica |
| `diagrams/02-casos-uso.puml` | Casos de uso |
| `diagrams/03-modelo-er.puml` | Modelo E-R |
| `diagrams/04-clases-dominio.puml` | Clases de dominio |
| `diagrams/05-secuencia-login.puml` | Secuencia login |
| `diagrams/06-secuencia-mark-paid.puml` | Secuencia mark-next-paid |

### Anexo B — Referencias del proyecto

- Repositorio: https://github.com/AlyTech7/Abonva  
- Arquitectura: `docs/ARCHITECTURE.md`  
- Guion demo: `DEMO.md`  
- Backlog: `docs/entrega-diseno/backlog-github.md`  
- Anteproyecto (nombre Valo): PDF entregado al tutor  

### Anexo C — Declaración

El alumno declara que este documento refleja el análisis, la planificación y el diseño reales del proyecto **Abonva**, coherentes con el anteproyecto presentado (marca de trabajo Valo) y con el estado del repositorio en la fecha de entrega.

---

*Fin del documento — Fase Análisis, Planificación y Diseño.*
