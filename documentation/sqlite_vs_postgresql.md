# SQLite vs PostgreSQL para la Aplicación de Control de Asistencia

## Razones para usar SQLite en lugar de PostgreSQL

### 1. Integración Nativa con Android
SQLite viene integrado en Android y no requiere configuración adicional de servidores o servicios. Es parte del sistema operativo Android, lo que facilita su implementación inmediata.

### 2. Aplicación Local
Como la aplicación está diseñada para un solo docente, una base de datos local es suficiente para manejar la cantidad de datos esperada. SQLite es ideal para aplicaciones móviles con requisitos de almacenamiento moderados.

### 3. Funcionamiento Sin Conexión
SQLite permite que la aplicación funcione completamente offline, lo que es crucial para entornos académicos donde la conectividad puede ser limitada o inestable.

### 4. Simplicidad de Implementación
No requiere configuración de servidor, mantenimiento o administración externa. Esto simplifica significativamente el desarrollo y despliegue de la aplicación.

### 5. Rendimiento en Dispositivos Móviles
SQLite está optimizado para funcionar eficientemente en dispositivos móviles con recursos limitados, consumiendo menos batería y memoria que soluciones cliente-servidor.

### 6. Sin Dependencias Externas
Al no depender de un servidor externo, se elimina un punto potencial de fallo y se reduce la complejidad del sistema.

## Consideraciones para Implementaciones Futuras

Si la aplicación necesitara escalar en el futuro para múltiples docentes o instituciones, se podría considerar:

1. **Migración a PostgreSQL**: Para una solución centralizada con múltiples usuarios concurrentes.
2. **Sincronización**: Implementar un sistema de sincronización entre SQLite local y una base de datos remota PostgreSQL.
3. **API Backend**: Desarrollar una API REST que permita la comunicación entre clientes móviles y una base de datos centralizada.

## Implementación Recomendada

Para esta versión de la aplicación, se recomienda:

- Usar SQLite con la API nativa de Android
- Utilizar bibliotecas útiles como ZXing para QR y Google Maps API para geolocalización
- Crear una capa de abstracción de datos que facilite una posible migración futura
- Implementar un sistema de respaldo/exportación de datos para prevenir pérdidas

## Aclaración sobre Frameworks vs Bibliotecas

Es importante distinguir entre:

- **Frameworks**: Imponen una estructura y flujo de trabajo específico (como Room, Dagger, etc.)
- **Bibliotecas**: Proporcionan funcionalidades específicas sin imponer una arquitectura (como ZXing, Google Maps API)

Para esta aplicación, evitaremos frameworks que impongan arquitecturas específicas, pero utilizaremos bibliotecas útiles que faciliten tareas específicas como la generación de códigos QR o la geolocalización.
