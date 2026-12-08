# Diagrama de arquitectura y componentes

Diagramas PlantUML generados a partir de la estructura y dependencias del proyecto de inventario. El primero muestra la arquitectura general; el segundo detalla las dependencias entre componentes principales.

## Arquitectura de la aplicación

```plantuml
@startuml
title Arquitectura de la aplicación - Inventario Pietro Santino
left to right direction
skinparam componentStyle rectangle

actor "Usuario" as user
component "Navegador web" as browser

package "Aplicación Spring Boot" {
  component "Spring Security\nAutenticación y autorización" as security
  component "Controladores Spring MVC" as controllers
  component "Vistas Thymeleaf" as views
  component "Servicios de negocio" as services
  component "Spring Data JPA\nHibernate" as persistence
  component "Generación de Excel\nApache POI" as excel
}

database "MySQL\npietro_santino" as db

user --> browser
browser --> security : solicitudes HTTP
security --> controllers : solicitudes autorizadas
controllers --> services : casos de uso
controllers --> views : datos del modelo
views --> browser : HTML renderizado
services --> persistence : consultas y transacciones
persistence --> db : SQL
controllers --> excel : exportación XLSX

@enduml
```

### Resumen del stack

| Capa | Tecnología | Versión declarada | Propósito |
|---|---|---:|---|
| Lenguaje | Java | 21 | Implementación de la aplicación |
| Framework | Spring Boot | 4.1.2 | Configuración y ejecución |
| Web | Spring MVC y Thymeleaf | Gestionadas por Spring Boot | Controladores y vistas HTML del servidor |
| Seguridad | Spring Security | Gestionada por Spring Boot | Inicio de sesión, sesión web y autorización por roles |
| Persistencia | Spring Data JPA y Hibernate | Gestionadas por Spring Boot | Acceso ORM y transacciones |
| Base de datos | MySQL | No especificada | Persistencia de usuarios, catálogo, existencias y movimientos |
| Reportes | Apache POI | 6.0.0 | Exportación de reportes XLSX |

### Persistencia y servicios externos

La aplicación utiliza MySQL como persistencia relacional mediante Spring Data JPA/Hibernate. Los reportes se pueden exportar como archivos XLSX con Apache POI. No se identificaron integraciones con APIs externas, colas de mensajes ni cachés en la configuración revisada.

### Decisiones arquitectónicas observadas

- Separa la presentación MVC, la lógica de negocio en servicios y el acceso a datos mediante repositorios Spring Data JPA.
- Protege las rutas y acciones por roles con Spring Security; la autenticación consulta usuarios almacenados en la base de datos.
- Registra movimientos y actualizaciones de existencias dentro de transacciones de negocio.

## Relaciones entre componentes

```plantuml
@startuml
title Componentes principales - Inventario Pietro Santino
left to right direction
skinparam componentStyle rectangle

actor "Usuario" as user
component "Navegador web" as browser

package "Presentación" {
  component "Controladores de catálogo\nProducto y administración" as catalogControllers
  component "MovimientoController" as movementController
  component "Controladores de stock\nInicio y consulta" as stockControllers
  component "ReporteController" as reportController
  component "Controladores de cuenta\ny usuarios" as userControllers
  component "Vistas Thymeleaf" as templates
}

package "Seguridad" {
  component "SecurityConfig\nCadena de filtros" as securityFilter
  component "UsuarioDetallesService" as userDetails
  component "PasswordEncoder\nBCrypt" as passwordEncoder
}

package "Lógica de negocio" {
  component "CatalogoService" as catalogService
  component "AdministracionCatalogoService" as adminCatalogService
  component "MovimientoService" as movementService
  component "ConsultaStockService" as stockService
  component "ReporteService" as reportService
  component "ExcelReporteService" as excelService
  component "UsuarioService" as userService
  component "UsuarioActual" as currentUser
}

package "Acceso a datos" {
  component "Repositorios Spring Data JPA" as repositories
  component "Entidades JPA" as entities
  database "MySQL" as database
}

user --> browser
browser --> securityFilter : HTTP
securityFilter ..> catalogControllers : autoriza
securityFilter ..> movementController : autoriza
securityFilter ..> stockControllers : autoriza
securityFilter ..> reportController : autoriza
securityFilter ..> userControllers : autoriza

catalogControllers --> catalogService : catálogo de productos
catalogControllers --> adminCatalogService : categorías y tiendas
movementController --> movementService : entradas, salidas e historial
movementController --> currentUser : usuario autenticado
stockControllers --> stockService : existencias y alertas
reportController --> reportService : consultas de reportes
reportController --> excelService : exporta XLSX
reportController --> currentUser : nombre del usuario
userControllers --> userService : gestión de cuentas
userControllers --> currentUser : identidad de sesión
catalogControllers --> templates : renderiza páginas
movementController --> templates : renderiza páginas
stockControllers --> templates : renderiza páginas
reportController --> templates : renderiza páginas
userControllers --> templates : renderiza páginas
templates --> browser : HTML

catalogService --> repositories
adminCatalogService --> repositories
movementService --> repositories
stockService --> repositories
reportService --> repositories
userService --> repositories
userDetails --> repositories : busca por correo
securityFilter --> userDetails : autentica
userService --> passwordEncoder : BCrypt
repositories --> entities : lee y persiste
entities --> database : mapeo ORM

@enduml
```

### Inventario de componentes

| Componente | Capa | Tipo | Responsabilidad |
|---|---|---|---|
| Controladores de catálogo | Presentación | Controladores MVC | Productos, categorías y tiendas |
| MovimientoController | Presentación | Controlador MVC | Entradas, salidas e historial de movimientos |
| Controladores de stock | Presentación | Controladores MVC | Consulta de existencias y alertas |
| ReporteController | Presentación | Controlador MVC | Consulta y descarga de reportes |
| Controladores de cuenta y usuarios | Presentación | Controladores MVC | Inicio de sesión, cuentas y usuarios |
| Vistas Thymeleaf | Presentación | Plantillas | Renderizado de páginas HTML |
| SecurityConfig | Seguridad | Configuración y filtros | Reglas de acceso y flujo de autenticación |
| UsuarioDetallesService | Seguridad | Servicio de autenticación | Carga la identidad de usuario desde persistencia |
| CatalogoService | Negocio | Servicio | Productos, variaciones y categorías |
| AdministracionCatalogoService | Negocio | Servicio | Administración de categorías y tiendas |
| MovimientoService | Negocio | Servicio transaccional | Registro de movimientos y actualización del stock |
| ConsultaStockService | Negocio | Servicio | Consulta de stock y variantes bajo el mínimo |
| ReporteService | Negocio | Servicio | Preparación de reportes de movimientos y existencias |
| ExcelReporteService | Negocio | Servicio | Generación de archivos XLSX con Apache POI |
| UsuarioService | Negocio | Servicio | Administración de usuarios y contraseñas |
| UsuarioActual | Negocio | Servicio auxiliar | Resolución del usuario de la sesión |
| Repositorios Spring Data JPA | Acceso a datos | Repositorios | Consultas y persistencia de entidades |
| Entidades JPA | Dominio | Modelo persistente | Mapeo de usuarios, productos, variaciones, tiendas y movimientos |
| MySQL | Persistencia | Base de datos | Almacenamiento relacional de la aplicación |
