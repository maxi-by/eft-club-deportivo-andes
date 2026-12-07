# Ficha de Propuesta: ClubDeportivoAndes

- **Integrantes:** Máximo Morales
- **Asignatura:** DSY1102 - Programación Orientada a Objetos

## Nombre del negocio y descripción
ClubDeportivoAndes. Recinto deportivo que administra reservas de canchas y salas de entrenamiento para sus socios. Actualmente lleva el registro en cuadernos, lo que genera errores de cobro, duplicidades y falta de control en el estado de cada reserva. La aplicación de escritorio permitirá registrar reservas, gestionar su estado, calcular el costo correspondiente y almacenar los datos en una base de datos relacional.

## Elemento principal, datos comunes y tipos (C1)
- **Elemento principal:** Reserva
- **Datos comunes:** Código único, Socio asociado, Duración en horas (1 a 8) y Estado
- **Tipo Cancha:** Superficie (Pasto, Arcilla, Sintética) y requiere iluminación
- **Tipo Sala:** Disciplina (Yoga, Spinning, Funcional) y aforo máximo (5 a 40)

## Valor calculado y regla de cálculo de cada tipo (C2)
- **Valor calculado:** Costo de la reserva
- **Cancha:** Tarifa por hora según superficie (Pasto $22.000, Arcilla $18.000, Sintética $15.000), más $5.000 por hora si tiene iluminación, multiplicado por las horas
- **Sala:** Tarifa por hora según disciplina (Spinning $20.000, Yoga $14.000, Funcional $16.000), más $500 por hora si el aforo supera 20 personas, multiplicado por las horas

## Comportamiento común y tipos que lo comparten (C3)
- **Comportamiento común:** Generar resumen de cobro
- **Tipos que lo comparten:** Cancha y Sala

## Entidad relacionada y sus datos (C4)
- **Entidad relacionada:** Socio
- **Datos:** RUT, nombre completo y teléfono de 9 dígitos (un socio puede tener varias reservas)

## Identificador único (C5)
- **Formato:** `RES-` seguido de 4 dígitos
- **Ejemplos válidos:** `RES-0001`, `RES-0142`

## Valores del estado, en orden (C6)
1. Pendiente
2. Confirmada
3. Completada
4. Cancelada

## Variantes (R2 y R3)
- **Límite por entidad relacionada (R2):** Máximo 3 reservas por socio
- **Capacidad máxima por tipo (R3):** Máximo 8 Canchas y 8 Salas no canceladas
```[cite: 14]

2. Haz clic en la línea 1 del editor vacío de `PROPUESTA_CASO.md` (a la derecha) y pega con **Ctrl + V**[cite: 15].

### 2. Eliminar `DSY1102_EFT_Caso_de_negocio.odt`
1. En el panel izquierdo **Project**, haz **clic derecho** sobre `DSY1102_EFT_Caso_de_negocio.odt`[cite: 15].
2. Haz clic en **Delete...** y confirma en la ventana que se abra.

### 3. Subir todo a GitHub (`Commit and Push`)
1. En la barra vertical de la izquierda, haz clic en el ícono de **Commit** (el círculo con la línea diagonal, o presiona **Alt + 0**)[cite: 15].
2. Asegúrate de que estén marcados tanto `PROPUESTA_CASO.md` como la eliminación de `DSY1102_EFT_Caso_de_negocio.odt`[cite: 15].
3. Abajo, en el cuadro del mensaje de commit, escribe:
   `docs: agregar propuesta de caso en markdown y eliminar odt`
4. Haz clic en **Commit and Push...** y luego en **Push** en la ventana siguiente.

*Verificación:* Entra a tu repositorio en el navegador (`[https://github.com/maxi-by/eft-club-deportivo-andes](https://github.com/maxi-by/eft-club-deportivo-andes)`), recarga con **F5** y comprueba que aparece `PROPUESTA_CASO.md` y ya no está el `.odt`[cite: 2, 15].

¿Ya pegaste el texto y borraste el `.odt`? Si quieres, mándame captura cuando estés en el panel de **Commit** y lo revisamos antes de hacer el Push.