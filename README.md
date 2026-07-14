# Aplicación de Recordatorio de Horarios V1.0.1 — Guía de uso

Este documento describe, desde la perspectiva del usuario final, el comportamiento de la aplicación. Se enfatiza la experiencia de uso, el flujo de tareas y el enfoque "offline-first" implementado.

## Propósito de la aplicación

Recordatorio de Horarios permite gestionar horarios y eventos asociados (creación, edición, eliminación y consulta) de manera intuitiva y confiable. La aplicación prioriza la disponibilidad de los datos en el dispositivo y la consistencia entre múltiples puntos de acceso mediante sincronización cuando existe conectividad.

## Arquitectura MVVM (explicación breve y orientada al usuario)

La aplicación está organizada bajo el patrón MVVM para garantizar separación de responsabilidades y una experiencia de usuario más estable. Brevemente:

- `Model`: contiene los datos esenciales (las entradas de horario y sus atributos). Para el usuario, es el repositorio de la información que consulta y modifica.
- `View`: son las pantallas de la aplicación — listados, formularios y tarjetas de información — con las que interactúa el usuario.
- `ViewModel`: actúa como intermediario que mantiene las vistas sincronizadas con los datos y gestiona las operaciones de guardado y recuperación.

Desde la perspectiva del evaluador, MVVM facilita interfaces ágilmente actualizables y reduce la probabilidad de errores de sincronización entre la interfaz y los datos.

## Enfoque "offline-first" — implicaciones para el usuario

El diseño "offline-first" prioriza la operatividad local y la integridad de los cambios efectuados por el usuario. Aspectos relevantes:

- La aplicación mantiene una copia local de los horarios que es inmediatamente accesible sin necesidad de conexión.
- Todas las modificaciones realizadas sin conexión se almacenan localmente y quedan marcadas como pendientes de sincronización.
- En caso de conexión se sincronizará con un API fácilmente configurable desde el menú "Configuración".

Estas medidas aseguran que el usuario pueda trabajar de manera continua y con confianza en la preservación de sus datos.

## Flujo de uso — escenarios típicos

1. Consulta rápida: el usuario abre la aplicación y visualiza el listado principal de horarios.
2. Visualización de detalle: al seleccionar una tarjeta, se muestra la información completa del horario seleccionado.
3. Creación de un horario: el usuario completa un formulario y guarda; el registro queda disponible de inmediato en el dispositivo.
4. Edición de un horario: el usuario modifica campos y guarda; el sistema indica si el cambio quedó pendiente o fue sincronizado.
5. Eliminación: el usuario puede borrar entradas; la operación se registra localmente y se sincroniza cuando hay conexión.
6. Del mismo modo que horario, puede realizar las mismas operaciones CRUD para horas. 

## Imágenes de demostración (archivos en `pictures/`)

A continuación se incluyen imágenes que ilustran los puntos anteriores. Los archivos ya se encuentran en la carpeta `pictures` del proyecto; los enlaces apuntan a esos ficheros.

- Menú principal: 
![Menú Principal](pictures/Men%C3%BA%20Principal.png)
- Tarjeta de horario (vista detalle):
 ![Tarjeta Horario](pictures/Tarjeta%20Horario.png)
- Crear horario (formulario):
 ![Crear Horario](pictures/Crear%20Horario.png)
- Editar horario (formulario):
 ![Editar Horario](pictures/Editar%20Horario.png)
- Crear hora (acción dentro de un horario):
 ![Crear Hora](pictures/Crear%20Hora.png)
- Editar hora (acción dentro de un horario):
 ![Editar Hora](pictures/Editar%20Hora.png)
- Tarjeta de hora editada (estado/ejemplo de sincronización):
 ![Tarjeta Hora Editada](pictures/Tarjeta%20Hora%20Editada.png)
- Borrar horario (confirmación de eliminación):
 ![Borrar Horario](pictures/Borrar%20Horario.png)
- Eliminar hora (confirmación de eliminación):
 ![Eliminar Hora](pictures/Eliminar%20Hora.png)
