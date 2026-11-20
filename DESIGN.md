# Abonva Design System — Nocturne Volt (híbrido)

## Concepto

Landing = radar nocturno. Producto = torre de control diurna.  
Rail oscuro + escenario claro = el contraste que hace decir *wow*.

**Tagline:** Ve el gasto antes de que cobren.

## Arquitectura de tema (decisión)

| Superficie | Tema | Por qué |
|------------|------|---------|
| Landing / Auth | **Night** | Drama, marca, scope radar |
| Panel `.side` | **Night rail** | Identidad permanente Abonva |
| Panel `.dash-main` | **Day stage** | Legibilidad, confianza fintech |
| Android | Paper + nav oscura | Misma lógica híbrida |

Oscuro-only fatiga y huele a demo. Claro-only mata el radar. **Híbrido gana.**

## Tokens night (`:root`)

| Token | Abonvar |
|-------|--------|
| bg-0 | `#050810` |
| signal | `#6BFF8C` |
| champagne | `#F3E6C0` |
| cyan | `#5EB8FF` |

## Tokens day (`.dash-main`)

| Token | Abonvar |
|-------|--------|
| paper | `#E8EEF6` → `#F3F6FB` |
| surface | `#FFFFFF` |
| text / money | `#0B1220` / `#0F1B2D` |
| signal-hot | `#059669` |
| cyan | `#0B7EC8` |

CTA mint `#6BFF8C` + ink oscuro funciona en ambos mundos.

## Tipografía

Syne · Manrope · JetBrains Mono

## Prohibido

Morado SaaS, cream terracotta `#F4F1EA`, broadsheet, dark-only por defecto, lima gamer como canvas.
