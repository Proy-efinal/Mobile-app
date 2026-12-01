# Facturación (backend) — guía para explicar

## Las 3 clases en una frase
- **TipoFactura**: las 5 series de comprobante (B01, B02, B03, B04, B15). `ncf(n)` = serie + número de 8 dígitos → `B0100000001`.
- **Factura**: UNA factura. Guarda cliente, artículos, pagos, descuento e ITBIS, y calcula los totales.
- **RegistroFacturas**: el "gerente". Guarda todas las facturas por tipo y número, navega (anterior/siguiente/nueva), guarda en la base de datos, y maneja clientes, inventario y configuración.

## Cálculo de totales (memorízalo)
1. Subtotal = suma de (precio × unidades)
2. Descuento = subtotal × % descuento
3. ITBIS = (subtotal − descuento) × % ITBIS
4. Total = subtotal − descuento + ITBIS
5. Pendiente = total − pagos (nunca menos de 0)

Todo en `BigDecimal`, redondeado a 2 decimales (HALF_UP). Nunca `double` con dinero.
Estas fórmulas existen en **un solo lugar** (`Factura.calcularTotales`). `RegistroFacturas` guarda los resultados y `RegistroMySQL` los copia a la base de datos sin recalcular.

## Reglas de negocio
- Cada tipo tiene su propia numeración; no se saltan números.
- Para abrir una factura nueva hay que guardar la actual.
- Una factura guardada conserva su precio e ITBIS de ese día; cambiar el precio o el ITBIS solo afecta borradores.
- **Una factura ya guardada solo acepta pagos nuevos.** Si cambias artículos, cliente o descuento, o quitas un pago ya guardado, *Guardar* lo rechaza con un mensaje.
- **Al guardar una factura por primera vez se descuenta la existencia del inventario** (una sola vez). Si no alcanza, no se guarda: "No hay suficiente existencia de X (quedan N). Súbela en Inventario."
- Para guardar: al menos 1 artículo; B01 y B15 necesitan cliente.
- **Devuelta (cambio):** se puede pagar de más solo en **efectivo**; el sobrante es la devuelta (`Factura.cambio()`). Con tarjeta, transferencia o cheque no hay cambio, y se rechaza. En la base de datos `monto_pagado` guarda lo pagado sin la devuelta; `pago_factura` guarda lo que el cliente entregó.
- Los pagos ya guardados se quedan en la factura al reabrirla (son el comprobante de lo cobrado); solo se pueden agregar más.
- Se escribe primero en la base de datos y después en memoria: si falla, nada queda a medias.

## Criterios y checklist que usé
| # | Criterio | Pregunta |
|---|---|---|
| 1 | Compila | ¿Compila sin errores? |
| 2 | Cálculos | ¿Los totales dan lo correcto? |
| 3 | Validación | ¿Rechaza datos malos con un mensaje claro? |
| 4 | Sin choques | ¿Hay entradas que lo hagan caerse (null, índice -1)? |
| 5 | Persistencia | ¿Lo guardado se recupera igual al reabrir? |
| 6 | Reglas | ¿Se respetan numeración, historial, existencia y facturas guardadas? |
| 7 | Claridad | ¿Se puede explicar en una frase por método? |

Resultado: compila; **44 de 44 pruebas pasan contra MySQL** (19 de guardar y recuperar todo, 16 de existencia y facturas guardadas, 9 de reglas al guardar y devuelta).

## Los problemas que encontré y arreglé
| Archivo | Problema | Arreglo |
|---|---|---|
| Factura | Búsqueda vacía devolvía siempre el primer cliente | Texto vacío → `null` |
| Factura | Búsqueda por documento distinguía mayúsculas | Se pasa a minúsculas |
| Factura | Quitar fila sin seleccionar (-1) → crash | Se valida el índice |
| Factura | Descuento de -50% o 500% aceptado | Solo 0–100% |
| Factura | Pago sin método guardaba `null` y luego **crasheaba al guardar** | Método obligatorio |
| RegistroFacturas | Se guardaban facturas vacías (gastaba un NCF) | Mínimo 1 artículo |
| RegistroFacturas | Editar un artículo borrado lo "resucitaba" | Error si ya no existe |
| RegistroFacturas | Se guardaba B01/B15 sin cliente y pagos mayores al total | Se rechaza al guardar |
| RegistroFacturas | Una factura guardada se podía alterar por completo | Solo acepta pagos nuevos |
| RegistroFacturas | La existencia nunca bajaba al vender | Se descuenta al guardar por primera vez |
| RegistroMySQL | Repetía las fórmulas de totales (si una cambiaba, se desincronizaban) | Copia los totales que calcula `Factura` |

## Lo que NO hice (si te preguntan)
- No hay login ni usuarios (la tabla `usuario` existe pero la app no la usa).
- Los números de comprobante (NCF) no están autorizados por la DGII: son una numeración propia.
- `calcularTotales(descuento)` recibe el descuento aunque la factura ya lo guarda; unificarlo exige cambiar la ventana.
- La ventana todavía no muestra la línea "Cambio"; el backend ya la calcula con `cambio()`.
- La regla de "solo pagos" se revisa al pulsar *Guardar*, no al editar, porque la ventana (frontend) no atrapa errores al cambiar cliente o descuento. Para deshacer un cambio rechazado hay que devolver el valor anterior.
- Los artículos de ejemplo traen existencia 0: hay que subirla en **Inventario** antes de poder vender.
- La clave de MySQL sigue vacía y MySQL no arranca solo al reiniciar la PC.
- Respaldo: doble clic a `Respaldar base de datos.cmd` (copia en `base de datos\respaldos`).
