# 🎬 CineNova — Desarrollo Fullstack II

**Sistema web de gestión cinematográfica y reserva de entradas**

CineNova es una aplicación fullstack desarrollada como proyecto académico para el examen de **Desarrollo Fullstack II**.

Permite explorar una cartelera de películas, consultar funciones disponibles, seleccionar butacas, realizar reservas y simular pagos. También incluye un panel administrativo para gestionar las ocho entidades principales del sistema.

## Tecnologías utilizadas

### Frontend
- React
- JavaScript y JSX
- Vite
- React Router
- Bootstrap
- CSS personalizado
- Lucide React

### Backend
- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- API REST
- JWT para autenticación
- Maven

### Base de datos
- H2 Database
- Persistencia local mediante Spring Data JPA

## Funcionalidades principales

### 🎞️ Cartelera de películas

- Visualización de películas y afiches.
- Búsqueda por título.
- Filtrado por género.
- Ordenamiento por precio.
- Información detallada de cada película.
- Consulta de funciones y horarios disponibles.

La cartelera incluye películas de acción, ciencia ficción y anime, como *Avengers: Endgame*, *Suzume* y *Jujutsu Kaisen 0*.

### 🎟️ Reserva de entradas

- Selección de una función.
- Visualización de la sala y las butacas.
- Identificación de asientos disponibles y ocupados.
- Selección interactiva de asientos.
- Creación de reservas vinculadas al usuario.
- Validaciones de disponibilidad en el backend.

### 💳 Pago simulado

- Selección de un método de pago de demostración.
- Registro del pago en la base de datos.
- Actualización del estado de la reserva.
- Generación de un comprobante con los datos de la compra.
- Opción de imprimir el comprobante.

**CineNova no procesa pagos reales ni solicita información bancaria.**

## Panel de administración

La aplicación cuenta con un panel administrativo que permite gestionar ocho entidades mediante operaciones CRUD.

| Entidad | Operaciones |
|---|---|
| Películas | Crear, listar, editar y eliminar |
| Salas | Crear, listar, editar y eliminar |
| Funciones | Crear, listar, editar y eliminar |
| Asientos | Crear, listar, editar y eliminar |
| Reservas | Crear, listar, editar y eliminar |
| Entradas | Crear, listar, editar y eliminar |
| Pagos | Crear, listar, editar y eliminar |
| Usuarios | Crear, listar, editar y eliminar |

Los CRUD están disponibles desde React y se comunican con los controladores REST de Spring Boot.

## Arquitectura del proyecto

```text
CineNova-Fullstack-II/
│
├── backend/
│   ├── src/main/java/
│   │   └── cl/nexostore/api/
│   │       ├── cine/
│   │       ├── security/
│   │       ├── auth/
│   │       └── ...
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── store-seed.json
│   └── pom.xml
│
├── src/
│   ├── components/
│   ├── pages/
│   ├── context/
│   ├── data/
│   └── utils/
│
├── public/
│   └── art/
│
├── tests/
├── package.json
├── vite.config.js
└── README.md
```

El backend utiliza una arquitectura organizada en:

**Entidad → Repositorio → Servicio → Controlador REST**

El frontend consume los endpoints de Spring Boot para consultar y modificar los datos.

## Requisitos de ejecución

- Java y JDK compatibles con el `pom.xml`.
- Maven.
- Node.js y npm.
- Un navegador web moderno.

## Cómo ejecutar CineNova

### 1. Clonar el repositorio

```bash
git clone https://github.com/bri0111/CineNova-Fullstack-II.git
cd CineNova-Fullstack-II
```

### 2. Ejecutar el backend

Abrir la carpeta `backend` como proyecto Java/Spring Boot en un IDE compatible.

Ejecutar la clase principal:

`NexoStoreApplication.java`

También puede iniciarse mediante Maven desde `backend`:

```bash
mvn spring-boot:run
```

El servidor utiliza el puerto `8080`.

### 3. Ejecutar el frontend

Desde la carpeta raíz del proyecto:

```bash
npm install
npm run dev
```

Abrir:

http://localhost:5173

## Base de datos H2

CineNova utiliza H2 con persistencia en archivos locales.

Configuración del proyecto:

```properties
spring.datasource.url=jdbc:h2:file:./data/cinenova
spring.datasource.username=sa
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
```

La ubicación física de la base de datos depende del directorio desde el cual se ejecute Spring Boot.

### Consola H2

http://localhost:8080/h2-console

Datos de conexión:

```text
Driver: org.h2.Driver
JDBC URL: jdbc:h2:file:./data/cinenova
Usuario: sa
Contraseña: vacía
```

El proyecto dispone de datos iniciales de catálogo mediante `store-seed.json`.

**Nota:** La base de datos utilizada durante el desarrollo no se incluye en GitHub. Los registros de funciones, salas, asientos, reservas y pagos creados durante las pruebas no se reproducen automáticamente a partir del catálogo inicial. Para evaluar el flujo completo desde una instalación nueva, es necesario registrar los datos relacionados.

## API REST

### Endpoints principales

| Recurso | Endpoint |
|---|---|
| Películas | `/api/peliculas` |
| Salas | `/api/salas` |
| Funciones | `/api/funciones` |
| Asientos | `/api/asientos` |
| Reservas | `/api/reservas` |
| Entradas | `/api/entradas` |
| Pagos | `/api/pagos` |
| Usuarios administrativos | `/api/admin/users` |
| Catálogo público | `/api/catalog` |
| Disponibilidad de butacas | `/api/disponibilidad/{funcionId}` |
| Reserva de butacas | `/api/reservas-butacas` |
| Pago simulado | `/api/pago-simulado` |

### Documentación Swagger

http://localhost:8080/swagger-ui/index.html

## Autenticación y seguridad

El sistema incorpora:

- Inicio de sesión y registro de usuarios.
- Roles Administrador y Cliente.
- Autenticación mediante JWT.
- Contraseñas protegidas mediante BCrypt.
- Restricción de operaciones administrativas.
- Validaciones de datos en el backend.
- Autorización para reservar y pagar utilizando la cuenta autentic