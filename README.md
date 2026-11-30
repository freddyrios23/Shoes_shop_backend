# 👟 Shoes Shop – Backend

API REST desarrollada con **Java y Spring Boot** para gestionar las funcionalidades del sistema de comercio electrónico Shoes Shop, una tienda online de zapatillas.

El backend proporciona servicios para la gestión de usuarios, autenticación, productos, catálogo y procesamiento de compras, conectándose a una base de datos PostgreSQL.

## 📌 Descripción del proyecto

Shoes Shop es un sistema de comercio electrónico desarrollado como proyecto académico. Su backend se encarga de administrar la lógica de negocio, gestionar la información almacenada y permitir la comunicación con el frontend mediante una API REST.

La aplicación implementa autenticación mediante JWT, persistencia de datos con Spring Data JPA y documentación de endpoints mediante Swagger/OpenAPI.

## 🚀 Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot | Framework para desarrollar la API |
| Spring Web | Creación de endpoints REST |
| Spring Data JPA | Persistencia y acceso a datos |
| Spring Security | Seguridad y control de acceso |
| JWT | Autenticación mediante tokens |
| PostgreSQL | Sistema de gestión de base de datos |
| Neon | Base de datos PostgreSQL en la nube |
| Maven | Gestión de dependencias y construcción |
| Hibernate | ORM |
| Swagger / OpenAPI | Documentación y pruebas de la API |
| Git y GitHub | Control de versiones |

## ✨ Funcionalidades principales

### 🔐 Autenticación y usuarios
- Registro de nuevos usuarios.
- Inicio de sesión mediante correo electrónico y contraseña.
- Generación de tokens JWT.
- Validación de autenticación.
- Control de acceso mediante Spring Security.
- Gestión de roles y permisos.

### 👟 Gestión de productos
- Consulta del catálogo de zapatillas.
- Obtención del detalle de un producto.
- Gestión de información de zapatillas.
- Consulta de disponibilidad y stock.

### 🛒 Gestión de compras
- Recepción de solicitudes de compra.
- Validación de información del cliente.
- Procesamiento de productos y cantidades.
- Cálculo y registro de compras.
- Generación de información de boletas.

### 🗄️ Base
