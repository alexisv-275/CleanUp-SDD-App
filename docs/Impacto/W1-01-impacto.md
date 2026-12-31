## Informe de Impacto — W1-01

**1. Archivos tocados**
- `shared/src/commonMain/kotlin/model/Photo.kt` (creación nueva)
- `shared/src/commonMain/kotlin/model/MonthGroup.kt` (creación nueva)
- Señala explícitamente si tocaste algún archivo **fuera** de los autorizados: Ninguno.

**2. Resumen del cambio**
- Se han definido los modelos de datos inmutables `Photo` y `MonthGroup` en el módulo `commonMain`. Estos sirven como base para la representación de las imágenes y su agrupación cronológica por meses dentro del dominio de la aplicación.

**3. Cumplimiento de restricciones**
- **No incluir lógica de negocio:** Cumplida.
- **No añadir anotaciones de persistencia ni serialización:** Cumplida.
- **No importar nada de android.* ni platform.*:** Cumplida.

**4. Cumplimiento de criterios de verificación**
- **El módulo commonMain compila sin advertencias:** Cumplido.
- **Photo y MonthGroup exponen exactamente los campos indicados:** Cumplido.
- **Ningún otro fichero del proyecto es modificado:** Cumplido.

**5. Dependencias asumidas**
- Se asumió el uso de tipos estándar de la `stdlib` de Kotlin (`String`, `Long`, `Int`, `List`).

**6. Riesgos o deuda técnica introducida**
- Ninguno identificado. Los modelos son puros y cumplen con las especificaciones de la tarea.

**7. Siguiente paso sugerido**
- Tarea W1-02: Definir la interfaz del repositorio `PhotoRepository` para gestionar el acceso a estos modelos.
