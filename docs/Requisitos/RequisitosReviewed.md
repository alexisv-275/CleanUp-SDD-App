# Requisitos funcionales MVP

## Objetivo
Definir las actividades del usuario y las historias de usuario necesarias para construir un MVP de una aplicación tipo CleanUp, orientada a la limpieza de fotografías mediante clasificación rápida.

> **Convenciones de interfaz (UI):** Todos los textos visibles de la interfaz están en **inglés** (`CleanUp`, `Trash Bin`, `Open Trash`, `Move to Trash`, `Recover All`, `Review Trash`, `Review again`, `Open Settings`), bajo la identidad visual oscura **Obsidian Violet** definida en [DESIGN.md](../Disenio/DESIGN.md).

## Actividad 1. Exploración de la galería

### HU-1.1 Agrupación de fotos por mes
Como usuario, quiero ver mi galería organizada automáticamente por mes y año con la cantidad de fotos y espacio ocupado de cada periodo para decidir cuál limpiar.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-1.1-U1]:** El sistema debe agrupar las fotografías detectadas en el almacenamiento del dispositivo en bloques cronológicos descendentes por mes y año, del más reciente al más antiguo.

#### Dirigido por estado
- **[REQ-1.1-S1]:** Mientras la aplicación se encuentre en la pantalla principal de selección, el sistema debe mostrar cada tarjeta de mes con un recuadro a la izquierda que contenga la última fotografía de ese mes.
- **[REQ-1.1-S2]:** Mientras la aplicación se encuentre en la pantalla principal de selección, el sistema debe mostrar a la derecha de cada tarjeta el mes y el año, el contador de fotografías evaluadas, la cantidad de fotografías marcadas para eliminar, el espacio estimado ocupado y un indicador circular de progreso.
- **[REQ-1.1-S3]:** Mientras la aplicación se encuentre en la pantalla principal de selección, el sistema debe representar el estado de cada mes con un formato de referencia como "May, 2026 • 20/100 photos • 1.2 GB" y "20%".

#### Dirigido por evento
- **[REQ-1.1-E1]:** Cuando el usuario seleccione la tarjeta de un mes activo (o un mes con todas las fotos revisadas pero con al menos una fotografía pendiente en la papelera, `trashedCount > 0`), el sistema debe navegar directamente a la pantalla de clasificación/revisión de ese periodo sin marcarlo como completado.
- **[REQ-1.1-E2]:** Cuando el usuario seleccione un álbum completado (`reviewedCount >= totalPhotos && trashedCount == 0`), el sistema debe solicitar confirmación para reiniciar una nueva sesión de clasificación sobre las fotografías actualmente conservadas en ese periodo.

#### Comportamiento no deseado / excepción
- **[REQ-1.1-X1]:** Si la aplicación no cuenta con permiso para acceder a la galería multimedia del dispositivo, el sistema debe mostrar una vista de estado que explique la necesidad del permiso y proporcione acceso directo a la configuración nativa.



## Actividad 2. Clasificación de fotografías

### HU-2.1 Carga de pila de tarjetas
Como usuario, quiero ver las fotos del mes cargadas una a una en formato de tarjeta central a pantalla completa.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-2.1-U1]:** El sistema debe renderizar la fotografía activa en una tarjeta central a pantalla completa, manteniendo la relación de aspecto original de la imagen sin deformarla ni recortar áreas críticas.

#### Dirigido por estado
- **[REQ-2.1-S1]:** Mientras existan fotografías pendientes de clasificación en el álbum del mes seleccionado, el sistema debe mantener disponibles de forma anticipada al menos las dos imágenes siguientes a la actual para garantizar un cambio de tarjeta sin latencia visual.

#### Dirigido por evento
- **[REQ-2.1-E1]:** Cuando el usuario ingrese a la pantalla de clasificación de un álbum, el sistema debe posicionar en primer plano la primera fotografía pendiente de clasificación de ese periodo, ordenada en secuencia cronológica inversa desde la foto más reciente hasta la más antigua del mes.
- **[REQ-2.1-E2]:** Cuando el usuario toque la tarjeta de la fotografía activa, el sistema debe abrir un visor modal a pantalla completa (`Fullscreen Photo Preview`) sobre fondo oscuro puro (`#05040A`), mostrando la imagen sin recortar, su fecha/tamaño y un botón/gesto `"Tap anywhere to close"` sin filtrar controles de la pantalla inferior.

#### Comportamiento no deseado / excepción
- **[REQ-2.1-X1]:** Si el archivo de una fotografía local está dañado, no se encuentra o no puede decodificarse desde el almacenamiento, el sistema debe omitir esa imagen automáticamente de la pila, registrar la incidencia sin cerrar la aplicación y cargar la siguiente fotografía disponible.

### HU-2.2 Clasificación por gestos (Swipe)
Como usuario, quiero deslizar la foto a la izquierda para marcarla para borrar y a la derecha para conservar.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-2.2-U1]:** El sistema debe interpretar la distancia del desplazamiento horizontal del gesto táctil aplicado sobre la tarjeta activa en pantalla.

#### Dirigido por estado
- **[REQ-2.2-S1]:** Mientras la tarjeta activa esté siendo arrastrada por el usuario, el sistema debe aplicar una rotación sutil y renderizar un indicador visual progresivo proporcional a la distancia del arrastre, mostrando "DELETE" en color rojo al desplazar a la izquierda y "KEEP" en color verde al desplazar a la derecha.

#### Dirigido por evento
- **[REQ-2.2-E1]:** Cuando el usuario libere la tarjeta después de superar el umbral de activación, definido como un desplazamiento mayor al 30% del ancho de la pantalla, el sistema debe realizar la animación de salida de la tarjeta, registrar la decisión tomada y desplazar la siguiente foto al primer plano.

#### Comportamiento no deseado / excepción
- **[REQ-2.2-X1]:** Si el usuario libera la tarjeta sin haber alcanzado el umbral del 30% del ancho de la pantalla, el sistema debe retornar la tarjeta a la posición central mediante una animación de rebote y no alterar el estado de clasificación de la imagen.



### HU-2.3 Botones de acción alternativa
Como usuario, quiero disponer de botones visibles ("Borrar" / "Conservar") para clasificar sin necesidad de usar gestos táctiles.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-2.3-U1]:** El sistema debe mostrar de forma fija y accesible dos botones de acción claramente diferenciados por color e iconografía en la parte inferior de la pantalla de clasificación: un botón "Borrar" con icono de papelera o X y color de acento rojo, y un botón "Conservar" con icono de verificación o corazón y color de acento verde.

#### Dirigido por estado
- **[REQ-2.3-S1]:** Mientras la tarjeta de la fotografía activa esté ejecutando su animación de transición o salida, el sistema debe deshabilitar temporalmente la interacción táctil con los botones de acción para evitar ejecuciones accidentales múltiples.

#### Dirigido por evento
- **[REQ-2.3-E1]:** Cuando el usuario presione el botón "Borrar", el sistema debe simular la animación de salida hacia la izquierda de la tarjeta actual, registrar la imagen en la lista de eliminación del mes y presentar la siguiente fotografía.
- **[REQ-2.3-E2]:** Cuando el usuario presione el botón "Conservar", el sistema debe simular la animación de salida hacia la derecha de la tarjeta actual, registrar la imagen en la lista de conservación del mes y presentar la siguiente fotografía.

#### Comportamiento no deseado / excepción
- **[REQ-2.3-X1]:** Si el usuario presiona repetida o velozmente alguno de los botones de acción, el sistema debe ignorar los toques adicionales durante la transición para procesar exactamente una sola fotografía por evento de pulsación válido.


### HU-2.4 Deshacer última acción (Undo)
Como usuario, quiero un botón de "Deshacer" para revertir inmediatamente la clasificación de la foto anterior en caso de equivocarme.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-2.4-U1]:** El sistema debe mantener una pila de historial de acciones en memoria para registrar la secuencia de decisiones, clasificadas para borrar o conservar, tomadas durante la sesión activa.

#### Dirigido por estado
- **[REQ-2.4-S1]:** Mientras no existan acciones previas registradas en el historial de la sesión actual, por ejemplo al inicio de la clasificación, el sistema debe mostrar el botón "Deshacer" en estado deshabilitado e inactivo visualmente.
- **[REQ-2.4-S2]:** Mientras exista al menos una acción registrada en el historial de la sesión actual, el sistema debe mantener habilitado e interactivo el botón "Deshacer".

#### Dirigido por evento
- **[REQ-2.4-E1]:** Cuando el usuario presione el botón "Deshacer", el sistema debe extraer la última foto procesada de la lista de eliminación o conservación, removerla del registro y volver a posicionar su tarjeta en el primer plano central de la pantalla.

#### Comportamiento no deseado / excepción
- **[REQ-2.4-X1]:** Si el usuario intenta ejecutar la acción de deshacer cuando la pila de historial está vacía, el sistema debe ignorar la interacción y no realizar ningún cambio en la tarjeta ni en las listas de clasificación.


### HU-2.5 Contador y acceso arrastrable a la papelera de revisión
Como usuario, quiero ver una barra inferior con el número de fotos marcadas para borrar y poder arrastrarla hacia arriba o pulsar `"Open Trash"`, para desplegar la hoja de revisión sin perder el contexto de la pantalla de clasificación.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-2.5-U1]:** El sistema debe mostrar en la parte inferior de la pantalla de clasificación una barra/pill informativa con un indicador visual de arrastre (handle), un contador no interactivo con la cantidad de imágenes marcadas (`Items in Trash`) y un botón de acción `"Open Trash"`.

#### Dirigido por estado
- **[REQ-2.5-S1]:** Mientras la cantidad de fotografías marcadas para eliminar sea igual a cero, el sistema debe mantener deshabilitado e inactivo el botón `"Open Trash"` y el gesto de arrastre hacia arriba.
- **[REQ-2.5-S2]:** Mientras exista al menos una fotografía marcada para eliminar, el sistema debe activar y mantener interactivos tanto el botón `"Open Trash"` como el gesto de arrastrar la barra hacia arriba.
- **[REQ-2.5-S3]:** El indicador numérico del contador debe mantenerse estrictamente no interactivo durante todo el ciclo de vida de la pantalla.

#### Dirigido por evento
- **[REQ-2.5-E1]:** Cuando el usuario clasifique una fotografía para eliminar, ya sea por swipe o por botón, el sistema debe incrementar en uno el valor del contador numérico.
- **[REQ-2.5-E2]:** Cuando el usuario ejecute la acción de "Deshacer" sobre una foto previamente enviada a la lista de eliminación, el sistema debe decrementar en uno el valor del contador numérico.
- **[REQ-2.5-E3]:** Cuando el usuario presione `"Open Trash"` o arrastre la barra hacia arriba estando habilitada, el sistema debe desplegar la hoja inferior modal (`Trash Bin`) que presente la cuadrícula de resumen de las fotos marcadas para eliminación.

#### Comportamiento no deseado / excepción
- **[REQ-2.5-X1]:** Si el usuario desplaza hacia abajo o descarta la hoja inferior de la papelera sin confirmar la eliminación, el sistema debe ocultar el panel flotante y reanudar la sesión de clasificación en la tarjeta donde se encontraba el usuario.



## Actividad 3. Confirmación de eliminación

### HU-3.1 Resumen al finalizar el álbum
Como usuario, quiero ver una pantalla de resumen con la cuadrícula de fotos marcadas para eliminar y el total de espacio liberado antes de proceder.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-3.1-U1]:** El sistema debe mostrar en el encabezado de la vista de resumen el título `"Trash Bin"`, acompañado del conteo total de fotografías seleccionadas (con pluralización correcta: `"1 photo"` / `"6 photos"`) y la estimación global de almacenamiento a liberar, por ejemplo `"6 photos • 4.5 MB"`.

#### Dirigido por estado
- **[REQ-3.1-S1]:** Mientras la vista de resumen se encuentre desplegada, el sistema debe presentar las fotografías marcadas para eliminación dispuestas en una cuadrícula de miniaturas visibles.
- **[REQ-3.1-S2]:** Cuando todas las fotografías del mes hayan sido revisadas (`Review Complete`), el sistema debe ocultar los botones de clasificación (`Undo` / `Delete` / `Keep`) y la barra inferior duplicada, mostrando una vista limpia con el resumen (`"244 kept • 6 in trash • 4.5 MB"`), el botón principal `"Review Trash (N • X MB)"` (si hay fotos en papelera) y la acción secundaria `"Review again"`.

#### Dirigido por evento
- **[REQ-3.1-E1]:** Cuando el usuario complete la clasificación de la última tarjeta disponible en el álbum del mes, el sistema debe desplegar automáticamente la hoja inferior de resumen.

#### Comportamiento no deseado / excepción
- **[REQ-3.1-X1]:** Si el usuario llega al final de la clasificación del álbum sin haber marcado ninguna fotografía para eliminar, el sistema debe omitir el despliegue de la vista de resumen y mostrar un mensaje de finalización indicando que el álbum quedó limpio.

#### Opcional
- **[REQ-3.1-O1]:** Cuando la cantidad de imágenes marcadas para eliminar exceda la capacidad visible de la cuadrícula, el sistema debe habilitar el desplazamiento vertical dentro del panel para explorar la totalidad de los elementos.



### HU-3.2 Recuperación individual en el resumen
Como usuario, quiero poder desmarcar fotos específicas de la cuadrícula de borrado para devolverlas a mi galería guardada.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-3.2-U1]:** El sistema debe incluir en cada miniatura de la cuadrícula de la papelera un indicador interactivo de selección, por ejemplo una casilla o un icono de desmarque o recuperación.

#### Dirigido por estado
- **[REQ-3.2-S1]:** Mientras el usuario altere la selección de una o más fotografías en la cuadrícula, el sistema debe recalcular y actualizar en tiempo real el total de imágenes marcadas y la cantidad de megabytes a liberar reflejados en el encabezado.

#### Dirigido por evento
- **[REQ-3.2-E1]:** Cuando el usuario presione el indicador de recuperación sobre una miniatura, el sistema debe remover la fotografía correspondiente de la lista de eliminación, actualizar su estado a "foto conservada" y actualizar el estado visual de la miniatura dentro del panel.

#### Comportamiento no deseado / excepción
- **[REQ-3.2-X1]:** Si el usuario recupera la totalidad de las fotografías presentes en la papelera y llega a cero fotos marcadas, el sistema debe deshabilitar el botón de confirmación de borrado definitivo dentro de la hoja inferior.



### HU-3.3 Envío por lote a la papelera del sistema
Como usuario, quiero confirmar el envío a la papelera para que el sistema solicite el permiso nativo y mueva las fotos seleccionadas a la papelera del dispositivo (recuperables por 30 días) en una sola operación.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-3.3-U1]:** El sistema debe incluir en la parte inferior del panel de resumen un botón principal con el texto `"Move to Trash • X MB"` (mostrando el tamaño estimado a liberar).

#### Dirigido por estado
- **[REQ-3.3-S1]:** Mientras el proceso nativo por lote esté en ejecución, el sistema debe mostrar un indicador visual de carga y deshabilitar temporalmente la interacción con la interfaz para evitar solicitudes duplicadas.

#### Dirigido por evento
- **[REQ-3.3-E1]:** Cuando el usuario presione el botón `"Move to Trash • X MB"`, el sistema debe solicitar al usuario, mediante el mecanismo de confirmación nativo del dispositivo (`MediaStore.createTrashRequest` en Android 11+ / `PHAssetChangeRequest.deleteAssets` en iOS), la autorización para mover por lote las fotografías seleccionadas a la papelera del sistema (recuperables durante 30 días).
- **[REQ-3.3-E2]:** Cuando el usuario confirme la autorización solicitada y el sistema verifique que las imágenes fueron movidas a la papelera del dispositivo, el sistema debe vaciar el contador de la papelera a cero, cerrar la hoja inferior, descontar los archivos removidos del total del álbum, actualizar el indicador circular al 100% con icono de visto y mostrar un aviso flotante con el espacio liberado.

#### Comportamiento no deseado / excepción
- **[REQ-3.3-X1]:** Si el usuario rechaza o cancela la solicitud de confirmación, el sistema debe interrumpir el proceso sin mover ningún archivo y mantener la hoja inferior abierta con la lista intacta.
- **[REQ-3.3-X2]:** Si ocurre una falla en el almacenamiento y alguno de los archivos no puede moverse a la papelera, el sistema debe procesar las imágenes restantes y conservar en la papelera de la app únicamente los elementos que siguieron activos en el almacenamiento.



### HU-3.4 Recuperación masiva del lote (Recover All)
Como usuario, quiero disponer de un botón "Recover All" en la papelera de revisión, para restaurar todas las fotografías marcadas para eliminar de una sola vez sin tener que desmarcarlas individualmente.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-3.4-U1]:** El sistema debe incluir un botón secundario con el texto `"Recover All"` ubicado en la parte inferior del panel de resumen, posicionado directamente debajo del botón `"Move to Trash • X MB"`.

#### Dirigido por estado
- **[REQ-3.4-S1]:** Mientras la lista de eliminación contenga al menos una fotografía, el sistema debe mantener el botón "Recover All" activo e interactivo.
- **[REQ-3.4-S2]:** Mientras la papelera contenga cero fotografías o se esté ejecutando el proceso de borrado por lote, el sistema debe deshabilitar la interacción con el botón "Recover All".

#### Dirigido por evento
- **[REQ-3.4-E1]:** Cuando el usuario presione el botón "Recover All", el sistema debe remover la totalidad de los elementos de la lista de eliminación, reasignarlos como fotografías conservadas, reiniciar el contador de la papelera a cero y cerrar la hoja inferior para reanudar la vista de clasificación.

#### Comportamiento no deseado / excepción
- **[REQ-3.4-X1]:** Si ocurre una interrupción o un error durante la reasignación masiva, el sistema debe cancelar la operación, mantener las imágenes en su estado previo en la papelera y mostrar un aviso notificando que no se pudo completar la recuperación.


### HU-3.5 Persistencia del progreso del álbum
Como usuario, quiero que si abandono la sesión a mitad de un mes, la app recuerde qué fotos ya clasifiqué al regresar.

**Criterios de aceptación**

#### Requisito ubicuo
- **[REQ-3.5-U1]:** El sistema debe almacenar localmente el estado de clasificación de cada fotografía, conservada o en papelera, correspondiente al álbum activo de forma inmediata tras cada interacción del usuario.

#### Dirigido por estado
- **[REQ-3.5-S1]:** Mientras la aplicación se ejecute en segundo plano o se cierre inesperadamente, el sistema debe conservar de forma persistente en el dispositivo la lista de fotografías procesadas y pendientes del mes en curso.

#### Dirigido por evento
- **[REQ-3.5-E1]:** Cuando el usuario reabra un álbum con una sesión pausada previa, es decir, con un porcentaje menor al 100%, el sistema debe cargar la pila de tarjetas posicionando en primer plano la primera fotografía no clasificada y restaurar la lista de la papelera acumulada hasta ese momento.

#### Comportamiento no deseado / excepción
- **[REQ-3.5-X1]:** Si alguna de las fotografías previamente clasificadas fue eliminada o movida fuera de la app desde otra herramienta mientras la sesión estaba pausada, el sistema debe actualizar la lista local en la siguiente apertura, omitir el archivo inexistente y recalcular la suma total de imágenes del mes.

---

## Actividad 4. Papelera global de la aplicación (Global Trash Bin)

### HU-4.1 Acceso al Global Trash Bin desde la galería principal
Como usuario, quiero un icono de papelera en el encabezado de la pantalla principal (a la derecha del botón de actualizar) con un indicador numérico de las fotos acumuladas entre todos los meses, para entrar directamente a revisar todo lo que marqué para eliminar.

**Criterios de aceptación**
- **[REQ-4.1-U1]:** El encabezado de `GalleryScreen` debe incluir un botón de icono de papelera ubicado a la derecha del botón de actualizar (`Refresh`).
- **[REQ-4.1-S1]:** Mientras existan fotografías marcadas para eliminar en uno o más meses (`totalTrashedCount > 0`), el icono debe mostrar un badge coral-red con el conteo global.
- **[REQ-4.1-E1]:** Cuando el usuario pulse el icono de papelera, el sistema debe navegar a la pantalla dedicada `GlobalTrashScreen`.

### HU-4.2 Revisión agrupada por mes y borrado definitivo global
Como usuario, quiero ver todas las fotografías acumuladas en la papelera de la app agrupadas por mes, poder abrirlas en pantalla completa, recuperarlas individualmente o todas, y ejecutar su borrado definitivo cuando esté seguro.

**Criterios de aceptación**
- **[REQ-4.2-U1]:** `GlobalTrashScreen` debe mostrar en el encabezado `"Trash Bin"` junto al conteo global y tamaño estimado (`"12 photos • 18.4 MB"`), y agrupar las miniaturas en cuadrícula de 3 columnas por mes/año descendente (`"Dec, 2026 • 6 photos"`).
- **[REQ-4.2-E1]:** Cuando el usuario toque una miniatura, debe abrirse el visor `FullscreenPhotoModal`; cuando toque el botón `↻` de una miniatura o `"Recover All"`, las fotos deben volver a estado `KEEP` y reflejarse inmediatamente en la galería.
- **[REQ-4.2-E2]:** Cuando el usuario pulse `"Delete Permanently • X MB"`, el sistema debe solicitar confirmación y ejecutar el borrado definitivo nativo por lote (`MediaStore.createDeleteRequest` en Android 11+ / `PHAssetChangeRequest.deleteAssets` en iOS), limpiando `photo_status` y mostrando el espacio liberado.
- **[REQ-4.2-X1]:** Si la papelera global está vacía, el sistema debe mostrar el estado vacío `"Trash is empty"` con botón `"Back to Gallery"`.