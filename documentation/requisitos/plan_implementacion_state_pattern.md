# Plan de Implementación: Gestión de Estados de Asistencia

## Información del Documento

- **Versión**: 1.0
- **Fecha**: 2024
- **Estado**: En Desarrollo
- **Propósito**: Este documento describe las funcionalidades pendientes para completar la gestión de estados de asistencia en el sistema.

---

## 1. Resumen Ejecutivo

Este documento describe el plan para completar la funcionalidad de gestión de estados de asistencia. El sistema actualmente tiene la estructura base para manejar estados (Presente, Ausente, Tarde, Justificado), pero falta integrar completamente esta funcionalidad en los flujos de usuario.

### 1.1 Objetivo

Completar la gestión de estados de asistencia para que:
- El sistema determine automáticamente si un estudiante está "Presente" o "Tarde" según la hora de registro
- Los estados se muestren consistentemente en toda la aplicación
- Los estudiantes que no registran asistencia queden automáticamente como "Ausente"
- Los usuarios puedan justificar asistencias seleccionando la lista correspondiente
- Los docentes puedan visualizar las justificaciones de los estudiantes

### 1.2 Estado Actual vs. Estado Objetivo

| Funcionalidad | Estado Actual | Estado Objetivo |
|---------------|---------------|-----------------|
| Estructura de estados | ✅ Implementada | ✅ Implementada |
| Determinación automática Presente/Tarde | ❌ No funciona | ✅ Funciona automáticamente |
| Creación automática de Ausente | ❌ No se crea | ✅ Se crea automáticamente |
| Visualización de estados | ⚠️ Parcial | ✅ Completa y consistente |
| Justificación de asistencia | ⚠️ Parcial | ✅ Completa con selección de lista |
| Visualización de justificaciones | ⚠️ Parcial | ✅ Completa para docentes |

---

## 2. Análisis del Estado Actual

### 2.1 Lo que YA está Funcionando ✅

#### Gestión de Estados
- ✅ El sistema reconoce cuatro estados: Presente, Ausente, Tarde, Justificado
- ✅ Los estados tienen colores definidos para visualización
- ✅ Los estados tienen descripciones legibles
- ✅ La base de datos almacena correctamente los estados

#### Justificación de Asistencia
- ✅ Los estudiantes pueden acceder a la pantalla de justificación
- ✅ Los estudiantes pueden tomar o seleccionar una foto
- ✅ Los estudiantes pueden escribir una descripción del motivo
- ✅ El sistema valida que la foto y descripción sean obligatorias
- ✅ El sistema guarda las justificaciones en la base de datos
- ✅ El sistema actualiza el estado a "Justificado" cuando se envía una justificación

#### Visualización para Docentes
- ✅ Los docentes pueden ver la lista de estudiantes con sus estados
- ✅ Existe un diálogo para visualizar justificaciones
- ✅ Los estudiantes con estado "Justificado" son identificables visualmente

### 2.2 Lo que FALTA por Implementar ❌

#### Determinación Automática de Estado
- ❌ Cuando un estudiante registra asistencia, el sistema siempre marca como "Presente"
- ❌ No se evalúa automáticamente si el estudiante llegó a tiempo o tarde
- ❌ No se considera el margen de tolerancia (15 minutos) para determinar el estado
- ❌ Los mensajes de confirmación no indican si el estudiante está "Presente" o "Tarde"

#### Creación Automática de Ausente
- ❌ Cuando un docente crea una lista de asistencia, no se crean registros automáticos para los estudiantes
- ❌ Los estudiantes que no registran asistencia no aparecen en la lista
- ❌ No hay un registro inicial con estado "Ausente" para cada estudiante del grupo

#### Selección de Lista para Justificación
- ❌ Los estudiantes no pueden seleccionar qué lista de asistencia quieren justificar
- ❌ No se muestra una lista de las listas de asistencia en progreso disponibles
- ❌ El estudiante no puede elegir a cuál lista aplicar su justificación

#### Visualización Completa de Justificaciones
- ❌ El diálogo de justificaciones no carga los datos reales de la base de datos
- ❌ No se muestra la foto de la justificación desde el servidor
- ❌ No se muestra la descripción real de la justificación
- ❌ No se muestra la información completa del estudiante que justificó

---

## 3. Historias de Usuario

### Historia de Usuario 1: Justificar Asistencia Seleccionando Lista

**Como** estudiante  
**Quiero** poder justificar mi asistencia en una lista de asistencia específica  
**Para** que mi justificación se asocie correctamente a la clase que falté

#### Descripción Detallada

El estudiante debe poder:
1. Acceder a la funcionalidad de justificación desde el menú principal
2. Ver una lista de todas las listas de asistencia en progreso a las que pertenece
3. Seleccionar la lista de asistencia específica que desea justificar
4. Completar el proceso de justificación (foto + descripción) para esa lista seleccionada
5. Confirmar que la justificación se envió correctamente

#### Flujo de Usuario

1. El estudiante abre la aplicación
2. El estudiante selecciona "Justificar Asistencia"
3. El sistema muestra una lista de listas de asistencia en progreso
4. El estudiante selecciona la lista de asistencia que desea justificar
5. El sistema muestra la pantalla de justificación con la lista seleccionada
6. El estudiante toma o selecciona una foto
7. El estudiante escribe el motivo de la justificación (mínimo 10 caracteres)
8. El estudiante presiona "Enviar Justificación"
9. El sistema valida los datos
10. El sistema guarda la justificación asociada a la lista seleccionada
11. El sistema actualiza el estado de asistencia a "Justificado" para esa lista
12. El sistema muestra confirmación de éxito

#### Criterios de Aceptación

- [ ] El estudiante puede ver todas sus listas de asistencia en progreso
- [ ] El estudiante puede seleccionar una lista específica para justificar
- [ ] Solo se muestran listas en estado "En Progreso"
- [ ] Solo se muestran listas del grupo al que pertenece el estudiante
- [ ] La justificación se asocia correctamente a la lista seleccionada
- [ ] El estado de asistencia se actualiza a "Justificado" para esa lista
- [ ] Se muestra un mensaje de confirmación claro
- [ ] Si el estudiante ya justificó esa lista, se muestra un mensaje apropiado

#### Escenarios de Prueba

**Escenario 1: Justificación exitosa**
- Dado que el estudiante tiene listas de asistencia en progreso
- Cuando el estudiante selecciona una lista y completa la justificación
- Entonces la justificación se guarda correctamente
- Y el estado se actualiza a "Justificado"

**Escenario 2: Sin listas disponibles**
- Dado que el estudiante no tiene listas de asistencia en progreso
- Cuando el estudiante intenta justificar
- Entonces se muestra un mensaje indicando que no hay listas disponibles

**Escenario 3: Justificación duplicada**
- Dado que el estudiante ya justificó una lista
- Cuando el estudiante intenta justificar la misma lista nuevamente
- Entonces se muestra un mensaje indicando que ya existe una justificación

---

### Historia de Usuario 2: Visualizar Justificaciones como Docente

**Como** docente  
**Quiero** poder visualizar las justificaciones de los estudiantes con estado "Justificado"  
**Para** revisar el motivo y la evidencia de la justificación

#### Descripción Detallada

El docente debe poder:
1. Ver en la lista de asistencia qué estudiantes tienen estado "Justificado"
2. Hacer clic en un estudiante con estado "Justificado"
3. Ver en un diálogo la información completa de la justificación:
   - Nombre del estudiante
   - Fecha de la justificación
   - Foto de la justificación (cargada desde el servidor)
   - Descripción del motivo
4. Cerrar el diálogo cuando termine de revisar

#### Flujo de Usuario

1. El docente abre el detalle de una lista de asistencia
2. El docente ve la lista de estudiantes con sus estados
3. Los estudiantes con estado "Justificado" son visualmente identificables (clickeables)
4. El docente hace clic en un estudiante con estado "Justificado"
5. Se abre un diálogo modal mostrando:
   - Título: "Justificación de Asistencia"
   - Nombre del estudiante
   - Fecha en que se envió la justificación
   - Foto de la justificación (visible y cargada correctamente)
   - Descripción del motivo (scrollable si es larga)
6. El docente revisa la información
7. El docente presiona "Cerrar" para cerrar el diálogo

#### Criterios de Aceptación

- [ ] Los estudiantes con estado "Justificado" son visualmente identificables
- [ ] Solo los estudiantes con estado "Justificado" son clickeables
- [ ] Al hacer clic, se abre el diálogo de justificación
- [ ] El diálogo muestra el nombre correcto del estudiante
- [ ] El diálogo muestra la fecha correcta de la justificación
- [ ] El diálogo carga y muestra la foto de la justificación desde el servidor
- [ ] El diálogo muestra la descripción completa del motivo
- [ ] La descripción es scrollable si es muy larga
- [ ] El botón "Cerrar" funciona correctamente
- [ ] Si no hay justificación, se muestra un mensaje apropiado

#### Escenarios de Prueba

**Escenario 1: Visualización exitosa**
- Dado que un estudiante tiene estado "Justificado" con justificación completa
- Cuando el docente hace clic en ese estudiante
- Entonces se abre el diálogo con toda la información
- Y la foto se carga correctamente desde el servidor

**Escenario 2: Sin justificación**
- Dado que un estudiante tiene estado "Justificado" pero no hay justificación en BD
- Cuando el docente hace clic en ese estudiante
- Entonces se muestra un mensaje indicando que no hay justificación disponible

**Escenario 3: Foto no disponible**
- Dado que una justificación existe pero la foto no se puede cargar
- Cuando el docente intenta visualizar la justificación
- Entonces se muestra un placeholder o mensaje indicando que la foto no está disponible
- Y la descripción se muestra correctamente

---

## 4. Funcionalidades Pendientes

### 4.1 Determinación Automática de Estado Presente/Tarde

#### Descripción
Cuando un estudiante registra su asistencia (mediante código manual o QR), el sistema debe determinar automáticamente si el estudiante está "Presente" o "Tarde" basándose en:
- La hora de inicio de la clase
- La hora en que se registra la asistencia
- El margen de tolerancia (15 minutos)

#### Comportamiento Esperado
- Si el estudiante registra dentro de los primeros 15 minutos después del inicio → Estado "Presente"
- Si el estudiante registra después de los 15 minutos → Estado "Tarde"
- El mensaje de confirmación debe indicar claramente el estado determinado

#### Criterios de Aceptación
- [ ] El sistema determina automáticamente Presente vs. Tarde
- [ ] Se considera el margen de tolerancia de 15 minutos
- [ ] Los mensajes de confirmación muestran el estado correcto
- [ ] El estado se guarda correctamente en la base de datos

---

### 4.2 Creación Automática de Registros con Estado Ausente

#### Descripción
Cuando un docente crea una nueva lista de asistencia, el sistema debe crear automáticamente un registro de asistencia con estado "Ausente" para cada estudiante del grupo. Esto permite que:
- Todos los estudiantes aparezcan en la lista desde el inicio
- Los estudiantes que no registran asistencia queden como "Ausente"
- Los estudiantes puedan justificar su ausencia

#### Comportamiento Esperado
1. El docente crea una lista de asistencia
2. El sistema identifica todos los estudiantes del grupo
3. El sistema crea un registro con estado "Ausente" para cada estudiante
4. Si el estudiante registra asistencia, se actualiza el registro existente (de Ausente a Presente/Tarde)
5. Si el estudiante justifica, se actualiza el registro existente (de Ausente a Justificado)
6. Si el estudiante no hace nada, el registro permanece como "Ausente"

#### Criterios de Aceptación
- [ ] Al crear una lista, se crean registros automáticos para todos los estudiantes
- [ ] Los registros iniciales tienen estado "Ausente"
- [ ] Los estudiantes aparecen en la lista desde el inicio
- [ ] Los registros se pueden actualizar cuando el estudiante registra o justifica

---

### 4.3 Selección de Lista para Justificación

#### Descripción
Los estudiantes deben poder seleccionar qué lista de asistencia quieren justificar antes de completar el proceso de justificación.

#### Comportamiento Esperado
1. El estudiante accede a "Justificar Asistencia"
2. El sistema muestra una lista de todas las listas de asistencia en progreso
3. El estudiante selecciona la lista que desea justificar
4. El sistema muestra la pantalla de justificación con la lista seleccionada
5. El estudiante completa la justificación (foto + descripción)
6. La justificación se asocia a la lista seleccionada

#### Criterios de Aceptación
- [ ] Se muestra una lista de listas de asistencia en progreso
- [ ] El estudiante puede seleccionar una lista
- [ ] Solo se muestran listas del grupo del estudiante
- [ ] Solo se muestran listas en estado "En Progreso"
- [ ] La justificación se asocia correctamente a la lista seleccionada

---

### 4.4 Carga de Datos Reales en Diálogo de Justificación

#### Descripción
El diálogo de justificación para docentes debe cargar y mostrar los datos reales de la justificación desde la base de datos, incluyendo la foto y la descripción.

#### Comportamiento Esperado
1. El docente hace clic en un estudiante con estado "Justificado"
2. El sistema carga la justificación desde la base de datos
3. El sistema muestra:
   - Nombre del estudiante (desde la base de datos)
   - Fecha de justificación (desde la base de datos)
   - Foto de la justificación (cargada desde el servidor/URI)
   - Descripción del motivo (desde la base de datos)
4. Si hay un error al cargar, se muestra un mensaje apropiado

#### Criterios de Aceptación
- [ ] Se cargan los datos reales desde la base de datos
- [ ] La foto se carga correctamente desde el URI almacenado
- [ ] Se muestra el nombre correcto del estudiante
- [ ] Se muestra la fecha correcta de la justificación
- [ ] Se muestra la descripción completa del motivo
- [ ] Se manejan errores de carga apropiadamente

---

## 5. Reglas de Negocio

### 5.1 Estados de Asistencia

#### Estados Disponibles
- **Presente**: El estudiante registró asistencia dentro del margen de tolerancia
- **Ausente**: El estudiante no registró asistencia ni justificó
- **Tarde**: El estudiante registró asistencia después del margen de tolerancia
- **Justificado**: El estudiante envió una justificación válida

#### Estados Finales
**IMPORTANTE**: Todos los estados son finales una vez que se asignan:
- Una vez en "Presente", no se puede cambiar
- Una vez en "Tarde", no se puede cambiar
- Una vez en "Justificado", no se puede cambiar
- Una vez en "Ausente" (y la lista finalizada), no se puede cambiar

#### Transiciones Permitidas
Solo se permiten transiciones desde "Ausente":
- Ausente → Presente (cuando el estudiante registra a tiempo)
- Ausente → Tarde (cuando el estudiante registra fuera de horario)
- Ausente → Justificado (cuando el estudiante envía justificación)

---

### 5.2 Determinación de Estado

#### Margen de Tolerancia
- El margen de tolerancia es de **15 minutos** después de la hora de inicio
- Si el registro es dentro de los 15 minutos → "Presente"
- Si el registro es después de los 15 minutos → "Tarde"

#### Ejemplos
- Clase inicia a las 8:00 AM
- Registro a las 8:10 AM → "Presente" (dentro del margen)
- Registro a las 8:15 AM → "Presente" (exactamente en el margen)
- Registro a las 8:16 AM → "Tarde" (fuera del margen)

---

### 5.3 Justificación de Asistencia

#### Requisitos para Justificar
- El estudiante debe tener un registro con estado "Ausente" en la lista
- La justificación debe incluir:
  - Una foto (obligatoria)
  - Una descripción con mínimo 10 caracteres (obligatoria)
- Solo se puede justificar una vez por lista de asistencia

#### Efecto de Justificar
- El estado cambia de "Ausente" a "Justificado"
- La justificación queda asociada al registro de asistencia
- El docente puede visualizar la justificación

---

## 6. Flujos de Usuario Completos

### 6.1 Flujo: Registro de Asistencia con Determinación Automática

1. Estudiante abre la aplicación
2. Estudiante selecciona "Registrar Asistencia"
3. Estudiante elige método (Código Manual o QR)
4. Estudiante ingresa código o escanea QR
5. Sistema valida código/QR
6. Sistema valida ubicación
7. **Sistema determina automáticamente el estado (Presente/Tarde)**
8. Sistema registra asistencia con el estado determinado
9. Sistema muestra mensaje: "Asistencia registrada - [Presente/Tarde]"
10. Estudiante ve confirmación

---

### 6.2 Flujo: Justificación con Selección de Lista

1. Estudiante abre la aplicación
2. Estudiante selecciona "Justificar Asistencia"
3. **Sistema muestra lista de listas de asistencia en progreso**
4. **Estudiante selecciona la lista que desea justificar**
5. Sistema muestra pantalla de justificación
6. Estudiante toma o selecciona foto
7. Estudiante escribe descripción (mínimo 10 caracteres)
8. Estudiante presiona "Enviar Justificación"
9. Sistema valida datos
10. Sistema guarda justificación asociada a la lista seleccionada
11. Sistema actualiza estado a "Justificado"
12. Sistema muestra confirmación

---

### 6.3 Flujo: Visualización de Justificación por Docente

1. Docente abre detalle de lista de asistencia
2. Docente ve lista de estudiantes con estados
3. Docente identifica estudiantes con estado "Justificado"
4. Docente hace clic en estudiante con estado "Justificado"
5. **Sistema carga justificación desde base de datos**
6. **Sistema carga foto desde servidor/URI**
7. Sistema muestra diálogo con:
   - Nombre del estudiante
   - Fecha de justificación
   - Foto de la justificación
   - Descripción del motivo
8. Docente revisa información
9. Docente presiona "Cerrar"
10. Diálogo se cierra

---

## 7. Criterios de Aceptación Globales

### Funcionalidad
- [ ] El sistema determina automáticamente Presente vs. Tarde
- [ ] Los estados se muestran correctamente en toda la aplicación
- [ ] Se crean registros automáticos con estado "Ausente" al crear listas
- [ ] Los estudiantes pueden seleccionar la lista para justificar
- [ ] Los docentes pueden visualizar justificaciones completas
- [ ] Las fotos de justificación se cargan correctamente

### Experiencia de Usuario
- [ ] Los mensajes son claros y descriptivos
- [ ] Los estados se visualizan con colores consistentes
- [ ] La navegación es intuitiva
- [ ] Los errores se manejan apropiadamente
- [ ] Las confirmaciones son claras

### Integridad de Datos
- [ ] Los estados se guardan correctamente en la base de datos
- [ ] Las justificaciones se asocian correctamente a las listas
- [ ] No se pueden hacer transiciones de estado inválidas
- [ ] Los datos se cargan correctamente desde la base de datos

---

## 8. Consideraciones Importantes

### 8.1 Estados Finales
Todos los estados son finales una vez asignados. Esto garantiza:
- Integridad de los registros de asistencia
- No hay posibilidad de manipulación posterior
- Los datos históricos son confiables

### 8.2 Creación Automática de Ausente
La creación automática de registros con estado "Ausente" permite:
- Ver todos los estudiantes desde el inicio
- Identificar fácilmente quién no asistió
- Permitir justificaciones sin necesidad de registro previo

### 8.3 Selección de Lista
Permitir seleccionar la lista para justificar es importante porque:
- Un estudiante puede tener múltiples listas en progreso
- El estudiante debe poder elegir a cuál lista aplica su justificación
- Evita confusiones sobre qué lista se está justificando

### 8.4 Carga de Datos Reales
Cargar datos reales en el diálogo es esencial para:
- Que el docente pueda revisar justificaciones reales
- Verificar la validez de las justificaciones
- Tomar decisiones informadas sobre las asistencias

---

## 9. Próximos Pasos

Una vez completadas estas funcionalidades:

1. **Pruebas de usuario** con estudiantes y docentes reales
2. **Optimización** de carga de imágenes
3. **Mejoras de UI/UX** basadas en feedback
4. **Documentación** de usuario final
5. **Capacitación** para docentes y estudiantes

---

## 10. Referencias

- Documento de diseño: `documentation/patrones_diseño_state_strategy.md`
- Resumen de cambios: `documentation/resumen_cambios_justificacion_asistencia.md`
- Requisitos: `documentation/requisitos/requisitos_patrones_state_strategy.md`

---

## 11. Historial de Cambios

| Versión | Fecha | Autor | Cambios |
|---------|-------|-------|---------|
| 1.0 | 2024 | Sistema | Creación inicial del plan funcional |

---

**Fin del Documento**
