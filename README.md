# Tienda Café Boaba #
<p align="left">
<img src="https://img.shields.io/badge/STATUS-EN%20DESAROLLO-sienna">
<img src="https://img.shields.io/badge/Java-21-orange">
<img src="https://img.shields.io/badge/Spring%20Boot-4.1.2-6DB33F">
<img src="https://img.shields.io/badge/Auth-JWT-blue">
</p>

API REST de una tienda online de café y accesorios, desarrollada como proyecto optativo del ciclo de **Desarrollo de Aplicaciones Web (DAW)**. Permite a los clientes consultar el catálogo, gestionar su carrito y realizar pedidos, y a los administradores gestionar productos, categorías, usuarios y el estado de los pedidos.

> ⚠️ **Los datos se guardan en memoria** (no hay base de datos). Al reiniciar la aplicación se pierden usuarios, carritos y pedidos, y el catálogo vuelve a los datos de ejemplo.

---

## 📑 Índice

- [Características](#-características)
- [Tecnologías](#-tecnologías)
- [Requisitos previos](#-requisitos-previos)
- [Instalación y puesta en marcha](#-instalación-y-puesta-en-marcha)
- [Configuración](#-configuración)
- [Estructura del proyecto](#-estructura-del-proyecto)
- [Autenticación y roles](#-autenticación-y-roles)
- [Endpoints de la API](#-endpoints-de-la-api)
- [Reglas de negocio](#-reglas-de-negocio)
- [Datos de ejemplo](#-datos-de-ejemplo)
- [Códigos de error](#-códigos-de-error)
- [Autoría](#-autoría)

---

## ✨ Características

- Registro e inicio de sesión con **JWT** (token válido 1 hora).
- Catálogo de productos con **filtros, búsqueda y ordenación**.
- **Carrito** por usuario con control de stock y límite de unidades por producto.
- **Pedidos** con cálculo de envío, reposición de stock al cancelar y flujo de estados.
- Panel de **administración**: productos, categorías, stock, usuarios/roles y pedidos.
- Borrado lógico de productos (se retiran y se pueden reactivar).

## 🛠 Tecnologías

| Tecnología | Uso |
|---|---|
| Java 21 | Lenguaje |
| Spring Boot 4.1.2 | Framework (WebMVC) |
| Spring Security | Seguridad y control de acceso por roles |
| JJWT 0.12.6 | Generación y validación de tokens JWT |
| BCrypt | Cifrado de contraseñas |
| Maven (wrapper incluido) | Gestión de dependencias y build |

## 📋 Requisitos previos

- **JDK 21** o superior
- No hace falta instalar Maven: el proyecto incluye `mvnw` / `mvnw.cmd`

## 🚀 Instalación y puesta en marcha

```bash
# 1. Clonar el repositorio
git clone https://github.com/burlacualexandra/proyectoOptativaDAW.git
cd proyectoOptativaDAW/tiendaCafe

# 2. Crear el fichero de configuración local (ver sección Configuración)
cp src/main/resources/application-example.properties src/main/resources/application.properties

# 3. Arrancar la aplicación
./mvnw spring-boot:run          # Linux / macOS
mvnw.cmd spring-boot:run        # Windows
```

La API quedará disponible en `http://localhost:8080`.

Para ejecutar los tests:

```bash
./mvnw test
```

## ⚙️ Configuración

El fichero `src/main/resources/application.properties` **no se sube al repositorio** (está en `.gitignore`) porque contiene la clave secreta. Parte de `application-example.properties` y completa estas propiedades:

```properties
spring.application.name=tiendaCafe

# Clave secreta para firmar los JWT (en Base64, mínimo 256 bits)
jwt.secret=REEMPLAZAR_POR_CLAVE_BASE64

# Emails (separados por comas) que se registran automáticamente como ADMIN
tienda.admins=admin@tienda.com

# Máximo de unidades de un mismo producto en el carrito
tienda.carrito.max-unidades-por-producto=10

# Coste de envío y subtotal a partir del cual el envío es gratis
tienda.envio.coste=4.99
tienda.envio.gratis-desde=50
```

Para generar una clave segura:

```bash
openssl rand -base64 32
```

> 🔒 Nunca subas tu `application.properties` real ni compartas tu `jwt.secret`.

## 🗂 Estructura del proyecto

```
tiendaCafe/
├── pom.xml
└── src/main/java/proyectoOptativa/tiendaCafe/
    ├── TiendaCafeApplication.java
    ├── config/        # SecurityConfig (rutas públicas, roles, filtro JWT)
    ├── security/      # JwtService, JwtAuthenticationFilter
    ├── controller/    # Auth, Producto, Categoria, Carrito, Pedido, Usuario
    ├── service/       # Lógica de negocio y almacenamiento en memoria
    ├── model/         # Producto, Categoria, Usuario, Carrito, Pedido, enums...
    ├── dto/           # Objetos de entrada/salida de la API
    └── exception/     # Excepciones con su código HTTP
```

## 🔐 Autenticación y roles

1. Regístrate o inicia sesión para obtener un token.
2. Envíalo en cada petición protegida:

```
Authorization: Bearer <token>
```

| Rol | Acceso |
|---|---|
| Público | Registro, login, catálogo de productos y categorías |
| `CLIENTE` | Perfil, carrito y sus propios pedidos |
| `ADMIN` | Todo lo anterior + rutas `/api/admin/**` |

Los emails listados en `tienda.admins` obtienen el rol `ADMIN` al registrarse; el resto son `CLIENTE`. Un admin también puede cambiar el rol de otro usuario.

### Ejemplo rápido

```bash
# Registro
curl -X POST http://localhost:8080/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Ana","email":"ana@mail.com","password":"1234","direccionEnvio":"C/ Mayor 1, Jaén"}'

# Añadir producto al carrito
curl -X POST http://localhost:8080/api/carrito/lineas \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"productoId":1,"cantidad":2}'
```

## 📡 Endpoints de la API

### Autenticación
| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/auth/registro` | Crear cuenta (`nombre`, `email`, `password`, `direccionEnvio`) |
| POST | `/api/auth/login` | Iniciar sesión (`email`, `password`) |

### Productos (público)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/productos` | Listar productos activos con filtros |
| GET | `/api/productos/{id}` | Detalle de un producto |
| GET | `/api/productos/destacados` | Productos destacados |

**Filtros de `/api/productos`** (todos opcionales):

| Parámetro | Descripción |
|---|---|
| `categoriaId` | Filtra por categoría |
| `q` | Búsqueda en nombre y descripción |
| `precioMin` / `precioMax` | Rango de precio |
| `soloDisponibles` | `true` para excluir productos sin stock |
| `formato` | `molido`, `grano`, `capsulas`... |
| `orden` | `NOMBRE` (por defecto), `PRECIO` o `NOVEDAD` |
| `direccion` | `DESC` para orden descendente |

### Categorías
| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/categorias` | Público | Listar categorías |
| GET | `/api/categorias/{id}` | Público | Ver una categoría |
| GET | `/api/admin/categorias` | Admin | Listar (administración) |
| POST | `/api/admin/categorias` | Admin | Crear categoría |
| PUT | `/api/admin/categorias/{id}` | Admin | Modificar categoría |
| DELETE | `/api/admin/categorias/{id}` | Admin | Eliminar (solo si no tiene productos) |

### Carrito (autenticado)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/carrito` | Ver carrito con subtotal, envío, total y avisos |
| POST | `/api/carrito/lineas` | Añadir producto (`productoId`, `cantidad`) |
| PUT | `/api/carrito/lineas/{productoId}` | Cambiar cantidad (`cantidad`) |
| DELETE | `/api/carrito/lineas/{productoId}` | Quitar un producto |
| DELETE | `/api/carrito` | Vaciar el carrito |

### Pedidos
| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| POST | `/api/pedidos` | Cliente | Confirmar pedido desde el carrito (`direccionEnvio` opcional) |
| GET | `/api/pedidos?estado=` | Cliente | Mis pedidos (filtro por estado opcional) |
| GET | `/api/pedidos/{id}` | Cliente | Detalle de uno de mis pedidos |
| PUT | `/api/pedidos/{id}/cancelar` | Cliente | Cancelar un pedido |
| GET | `/api/admin/pedidos` | Admin | Listar con filtros `estado`, `desde`, `hasta` (AAAA-MM-DD), `email` |
| GET | `/api/admin/pedidos/{id}` | Admin | Detalle de cualquier pedido |
| PUT | `/api/admin/pedidos/{id}/estado` | Admin | Cambiar estado (`{"estado":"ENVIADO"}`) |

### Usuarios
| Método | Ruta | Acceso | Descripción |
|---|---|---|---|
| GET | `/api/usuarios/me` | Autenticado | Ver mi perfil |
| PUT | `/api/usuarios/me` | Autenticado | Actualizar mi perfil |
| GET | `/api/admin/usuarios` | Admin | Listar usuarios |
| PUT | `/api/admin/usuarios/{id}/rol` | Admin | Cambiar rol (`CLIENTE` / `ADMIN`) |

### Administración de productos
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/admin/productos` | Listar todos (incluidos los retirados) |
| POST | `/api/admin/productos` | Crear producto |
| PUT | `/api/admin/productos/{id}` | Modificar producto |
| DELETE | `/api/admin/productos/{id}` | Retirar producto (borrado lógico) |
| PUT | `/api/admin/productos/{id}/reactivar` | Reactivar un producto retirado |
| PUT | `/api/admin/productos/{id}/stock` | Sumar o restar stock (el cuerpo es un número, p. ej. `-5`) |

## 📏 Reglas de negocio

**Carrito**
- La cantidad debe ser mayor que 0.
- Máximo **10 unidades** por producto (configurable).
- No se puede añadir más cantidad que el stock disponible ni productos retirados.
- El carrito avisa si un producto deja de estar disponible o sin stock suficiente.

**Envío**
- Coste fijo de **4,99 €**, **gratis** a partir de **50 €** de subtotal (configurable).
- El carrito indica cuánto falta para conseguir el envío gratis.

**Pedidos**
- Al confirmar se comprueba el stock, se descuenta y se vacía el carrito.
- Si no se indica dirección, se usa la del perfil del usuario.
- Un usuario solo puede ver y cancelar sus propios pedidos.
- Al cancelar, el stock se repone automáticamente.

**Flujo de estados del pedido**

```
PENDIENTE ──► PAGADO ──► ENVIADO ──► ENTREGADO
    │            │
    └────────────┴──────► CANCELADO
```

Cualquier otro cambio de estado se rechaza con un error `409`.

**Catálogo**
- El precio de un producto debe ser mayor que 0.
- Una categoría no se puede eliminar si tiene productos.
- Los nombres de categoría no se pueden repetir.

## 🧪 Datos de ejemplo

Al arrancar se cargan automáticamente:

- **Categorías:** Café molido, Café en grano, Cápsulas y Accesorios.
- **12 cafés:** orígenes Brasil, Sumatra, Rwanda y Colombia, cada uno en formato molido (250 g), grano (500 g) y cápsulas (55 g).

## 🚦 Códigos de error

| Código | Cuándo ocurre |
|---|---|
| `400` | Solicitud inválida (cantidad incorrecta, carrito vacío, contraseña vacía…) |
| `401` | Sin token, token inválido o credenciales incorrectas |
| `403` | Sin permisos para el recurso |
| `404` | Recurso no encontrado |
| `409` | Conflicto (email repetido, sin stock, cambio de estado no permitido…) |

## 👩‍💻 Autoría

Proyecto desarrollado por **Alexandra Burlacu** y **Sara García** como proyecto optativo de DAW.

🔗 Repositorio: <https://github.com/burlacualexandra/proyectoOptativaDAW>
