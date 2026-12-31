## Informe de Impacto — W1-02

**1. Archivos tocados**
- `shared/src/commonMain/kotlin/model/ClassificationDecision.kt` (creación nueva)
- `shared/src/commonMain/kotlin/model/DeleteResult.kt` (creación nueva)
- Señala explícitamente si tocaste algún archivo **fuera** de los autorizados: Ninguno.

**2. Resumen del cambio**
- Se han creado dos modelos fundamentales para el flujo de limpieza: `ClassificationDecision` (un enum para decidir si mantener o borrar una foto) y `DeleteResult` (una clase sellada para representar los estados de salida del proceso de borrado físico, incluyendo éxitos parciales y cancelaciones).

**3. Cumplimiento de restricciones**
- **No incluir lógica de negocio ni funciones de mapeo:** Cumplida.
- **No depender de Photo ni MonthGroup:** Cumplida. Los modelos son independientes.
- **No importar nada de android.* ni platform.*:** Cumplida.

**4. Cumplimiento de criterios de verificación**
- **ClassificationDecision tiene exactamente KEEP y DELETE:** Cumplido.
- **DeleteResult cubre éxito total, parcial y cancelado:** Cumplido.
- **El módulo commonMain compila sin advertencias:** Cumplido. Se verificó con `./gradlew :shared:assemble`.

**5. Dependencias asumidas**
- Ninguna. Se utilizan exclusivamente tipos básicos de Kotlin y estructuras de lenguaje (sealed class, enum).

**6. Riesgos o deuda técnica introducida**
- Ninguno. La implementación es minimalista y cumple estrictamente con el modelado de dominio solicitado.

**7. Siguiente paso sugerido**
- Tarea W1-03: Definir la interfaz del repositorio `PhotoRepository` en `commonMain`.
