# Proyecto Final - Backend E-commerce

## Autor

Isaías Nahuel Sagradin
Talento Tech 2026

## Descripción

API REST para la gestión de un comercio electrónico,
desarrollada aplicando los contenidos trabajados
durante la capacitación de Java y Spring Boot.

## Tecnologías utilizadas

- Java 17
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- Git y GitHub
- Insomnia

## Arquitectura

El proyecto utiliza una arquitectura en capas:

- Controller: endpoints REST.
- Service: lógica de negocio.
- Repository: acceso a datos.
- Model: entidades y relaciones.
- DTO: transferencia de datos.
- Exception: manejo de excepciones.

## Funcionalidades implementadas

- CRUD de productos.
- Búsqueda de productos por nombre.
- Registro y consulta de categorías.
- Registro y consulta de usuarios.
- Creación y consulta de pedidos.
- Validación y actualización de stock.
- Cálculo de subtotales y totales.
- Conservación del precio histórico de compra.
- Manejo global de excepciones.

## Configuración de la base de datos

Crear una base de datos en MySQL:

```sql
CREATE DATABASE ecommerce;
```

La aplicación utiliza la variable de entorno
DB_PASSWORD para la contraseña de MySQL.

## Ejecución en Windows

Desde PowerShell, ubicado en la raíz del proyecto:

```powershell
$env:DB_PASSWORD = "contraseña_mysql"
.\mvnw.cmd spring-boot:run
```

El servidor se ejecutará en:

http://localhost:8080

## Endpoints principales

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/productos | Listar productos |
| GET | /api/productos/{id} | Consultar producto |
| POST | /api/productos | Crear producto |
| PUT | /api/productos/{id} | Actualizar producto |
| DELETE | /api/productos/{id} | Eliminar producto |
| GET | /api/categorias | Listar categorías |
| POST | /api/categorias | Crear categoría |
| GET | /api/usuarios | Listar usuarios |
| POST | /api/usuarios | Crear usuario |
| GET | /api/pedidos | Listar pedidos |
| GET | /api/pedidos/{id} | Consultar pedido |
| POST | /api/pedidos | Crear pedido |

## Pruebas

Los endpoints se prueban mediante Insomnia,
verificando las respuestas HTTP, las validaciones
y la persistencia de datos en MySQL.