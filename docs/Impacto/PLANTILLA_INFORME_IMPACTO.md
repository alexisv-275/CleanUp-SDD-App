# Plantilla — Informe de Impacto por Tarea

> Pega esto al FINAL de cada mensaje de tarea que envíes al chat de Android Studio,
> después del bloque Rol/Archivos/Tarea/Restricciones/Criterios:
>
> "Al terminar, genera un informe de impacto siguiendo exactamente esta estructura:"

---

## Informe de Impacto — [ID de la tarea, ej. W1-04]

**1. Archivos tocados**
- Lista cada archivo creado o modificado, indicando si fue creación nueva o edición.
- Señala explícitamente si tocaste algún archivo **fuera** de los autorizados en "Archivos a tocar". (Si aparece algo aquí, es motivo de rechazo antes de aceptar.)

**2. Resumen del cambio**
- 2-4 líneas explicando qué hace el código nuevo, sin repetir el código.

**3. Cumplimiento de restricciones**
- Por cada restricción de la tarea, indicar explícitamente: cumplida / no aplica / no cumplida (y por qué).

**4. Cumplimiento de criterios de verificación**
- Por cada criterio de verificación de la tarea, indicar: cumplido / requiere prueba manual / no cumplido.

**5. Dependencias asumidas**
- Qué tipos, interfaces o archivos de tareas anteriores asumió que ya existían (útil para detectar si se adelantó a construir algo que no le tocaba).

**6. Riesgos o deuda técnica introducida**
- Cualquier TODO, simplificación o supuesto que debería revisarse en una tarea posterior.

**7. Siguiente paso sugerido**
- Qué tarea del checklist tiene sentido ejecutar a continuación, según lo que acaba de construirse.

---

### Cómo usarlo en la práctica

1. **No es un archivo separado que el agente rellena "solo" con el diff de código.** Pídelo como parte de la misma respuesta donde genera el código, usando la nota de arriba.
2. Después de revisarlo y aceptar el código, **copia el informe** (o su resumen) dentro de una carpeta `docs/sdd/impacto/`, un archivo por tarea (ej. `W1-04-impacto.md`). Esto te deja un historial auditable de qué se construyó y por qué, sin depender de que el chat "recuerde" nada.
3. Si el punto 1 (Archivos tocados) revela que se modificó algo no autorizado, o el punto 4 marca un criterio como "no cumplido", **no marques la tarea en `PROGRESO.md`** — pide la corrección puntual en el mismo hilo antes de seguir.
