# Backlog Abonva (equivalente a tablero Jira)

Repositorio: `https://github.com/AlyTech7/Abonva`

## Épicas

| Épica | Objetivo |
|-------|----------|
| E1 Autenticación y cuenta | Registro, login JWT, preferencias, borrado RGPD |
| E2 Suscripciones y cobros | CRUD, CSV, plantillas, mark-next-paid |
| E3 Radar | Timeline, presupuesto, próxima decisión, alertas |
| E4 Inteligencia | Anomalías, plan de choque, simulación, IA |
| E5 Hogar / Espacios | Invitaciones, liquidación, gastos compartidos |
| E6 Clientes multiplataforma | Web PWA + Android Material 3 |
| E7 Calidad y despliegue | Tests, Docker, CI, publicación |

## Historias (muestra priorizada)

| ID | Historia | Épica | Prioridad |
|----|----------|-------|-----------|
| AB-01 | Como usuario quiero registrarme e iniciar sesión con JWT | E1 | Alta |
| AB-02 | Como usuario quiero añadir/editar/pausar/cancelar suscripciones | E2 | Alta |
| AB-03 | Como usuario quiero importar un CSV de movimientos | E2 | Alta |
| AB-04 | Como usuario quiero ver próximos cobros en el Radar | E3 | Alta |
| AB-05 | Como usuario quiero marcar el próximo cobro como pagado | E2 | Alta |
| AB-06 | Como usuario quiero un plan de choque ordenado por ahorro | E4 | Media |
| AB-07 | Como usuario quiero simular el ahorro al cortar un servicio | E4 | Media |
| AB-08 | Como usuario quiero un espacio compartido e invitar con email/código | E5 | Media |
| AB-09 | Como usuario quiero recibir recordatorios locales antes del cobro | E6 | Media |
| AB-10 | Como usuario quiero exportar mis datos y borrar la cuenta | E1 | Alta (RGPD) |

## Hitos de planificación (alineados al Gantt del documento)

1. Análisis y requisitos cerrados  
2. Diseño UI/UX + modelo de datos  
3. MVP API + Web autenticados  
4. Radar + Inteligencia  
5. Android + Hogar  
6. Pulido, pruebas y memoria final  
