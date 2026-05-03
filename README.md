# StockFlow — Sistema de Monitoreo de Inventario

Proyecto fullstack para gestión y monitoreo de inventario. El backend está hecho con Spring Boot y el frontend con Angular.

## Requisitos 

Instalaciones

- Java 17 o superior
- Maven
- Node.js y npm
- Angular CLI (`npm install -g @angular/cli`)

## Estructura del proyecto

```
stockflow/
├── inventory-service/   → Backend (Spring Boot)
└── inventory-app/       → Frontend (Angular)
```

## Cómo ejecutar

### 1. Backend

```bash
cd inventory-service
mvn spring-boot:run
```

El servidor queda corriendo en `http://localhost:8080`.

Recursos útiles una vez levantado:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Consola H2 (base de datos): `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:stockflowdb`
  - Usuario: `sa` / Sin contraseña

> Los datos iniciales se carga al iniciar.

### 2. Frontend

Primero cargar el backend

```bash
cd inventory-app
npm install
ng serve
```

Ruta `http://localhost:4200`.

## Notas

- El backend expone una API REST documentada en Swagger.

