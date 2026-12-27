# HOT-MAN · Sistema de gestión hotelera

Aplicación de escritorio hecha con **Java 17 (Swing)** y **MySQL 8** para administrar la operación diaria de un hotel: habitaciones, reservaciones, huéspedes, usuarios con roles, historial y reportes con exportación a CSV.

> Proyecto escolar del grupo `4IV9_E1_HOTMAN` (versión 2.0 en Java).

**Sitio del proyecto:** https://deadpooy.github.io/HOTEL_MANAGER/

![Panel principal de HOT-MAN](docs/capturas/dashboard.png)

## Capturas

| Reservaciones | Habitaciones |
| --- | --- |
| ![Reservaciones activas](docs/capturas/reservaciones.png) | ![Habitaciones](docs/capturas/habitaciones.png) |
| **Huéspedes** | **Reportes e historial** |
| ![Huéspedes](docs/capturas/huespedes.png) | ![Reportes](docs/capturas/reportes.png) |

¿Prefieres probarlo sin instalar? La [demo interactiva](https://deadpooy.github.io/HOTEL_MANAGER/#demo) simula la app directamente en el navegador: reserva, cancela y cambia estados de habitaciones.

## Funcionalidades

- **Inicio de sesión con roles**: Administrador, Recepcionista y Analista. Las contraseñas se guardan con hash SHA-256 y el primer ingreso obliga a cambiarla.
- **Panel principal**: resumen de habitaciones totales, disponibles y ocupadas, reservas activas, dona de ocupación y lista de reservas en curso.
- **Reservaciones**: alta con cálculo del total en tiempo real, cancelación segura y cierre automático de reservas vencidas (la habitación pasa a *Limpieza*).
- **Habitaciones**: tarjetas por estado (Disponible, Ocupada, Limpieza y Mantenimiento), búsqueda por número y filtros por piso y estado.
- **Huéspedes**: directorio con búsqueda por nombre o celular, alta, edición y eliminación.
- **Personal y usuarios** (solo Administrador): alta de colaboradores con rol y contraseña temporal, cambio de rol y revocación de acceso.
- **Reportes e historial**: ingresos brutos, conteo de reservas por estado, historial completo y descarga en CSV.
- **Interfaz propia**: helper visual `vista/Estilo.java` con paleta azul marino (`#0F1B2D`) y dorado (`#C9A044`), tipografía Inter, componentes redondeados, iconos vectoriales y tablas con píldoras.

## Stack y arquitectura

- **Lenguaje / UI:** Java 17 + Swing (Look & Feel nativo del sistema al arrancar).
- **Base de datos:** MySQL 8 vía JDBC (`mysql-connector-j 8.3.0`), patrón Singleton en `conexion/Conexion.java`.
- **Acceso a datos:** patrón DAO (`dao/`), modelos POJO (`modelo/`) y vistas (`vista/`).
- **Construcción:** Maven (`HOTEL_MANAGER2.2/pom.xml`).

```
HOTEL_MANAGER/
├── HOTEL_MANAGER2.2/
│   ├── pom.xml
│   └── src/main/java/
│       ├── conexion/Conexion.java      # Conexión Singleton a MySQL
│       ├── dao/                        # UsuarioDAO, ClienteDAO, HabitacionDAO, ReservacionDAO, RegistroDAO
│       ├── modelo/                     # Usuario, Cliente, Habitacion, Reservacion, Registro
│       ├── vista/                      # Pantallas, paneles, diálogos y Estilo.java
│       └── iv9_e1_hotman/hotel_manager2/Main.java
├── hotel_manager.sql                   # Esquema de la base de datos
├── datos_demo.sql                      # Datos de demostración (24 habitaciones, 12 huéspedes, 19 reservas)
└── docs/                               # Landing publicada en GitHub Pages
```

## Cómo ejecutarlo

Requisitos: **JDK 17 o superior**, **MySQL 8** y **Maven** (o abrir `HOTEL_MANAGER2.2` en NetBeans / IntelliJ como proyecto Maven).

```bash
# 1. Clona el repositorio
git clone https://github.com/DEADPOOY/HOTEL_MANAGER.git
cd HOTEL_MANAGER

# 2. Crea la base de datos y carga el esquema
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS hotel_manager CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql -u root -p hotel_manager < hotel_manager.sql

# 3. (Opcional) Carga los datos de demostración
mysql -u root -p hotel_manager < datos_demo.sql

# 4. Ajusta URL, USUARIO y PASS en:
#    HOTEL_MANAGER2.2/src/main/java/conexion/Conexion.java

# 5. Compila y ejecuta
mvn -f HOTEL_MANAGER2.2/pom.xml compile exec:java
```

> Si editas el `pom.xml` o usas otra versión del plugin exec, puedes indicar la clase principal de forma explícita:
> `mvn -f HOTEL_MANAGER2.2/pom.xml compile exec:java -Dexec.mainClass=iv9_e1_hotman.hotel_manager2.Main`

### Credenciales de demostración

Si cargaste `datos_demo.sql`:

| Rol | Usuario | Contraseña |
| --- | --- | --- |
| Administrador | `admin` | `holamundito` |
| Recepcionista | `recepcion` | `recepcion123` |
| Analista | `analista` | `analista123` |
| Administrador | `sofia` | `sofia123` |

Sin `datos_demo.sql` solo existe `admin` / `holamundito`, con cambio de contraseña obligatorio en el primer ingreso.

## Notas

- Las reservas activas se cierran automáticamente al consultar reservaciones o el historial cuando su `fecha_fin` ya pasó; la habitación se libera y pasa a estado *Limpieza*.
- Los estados de habitación son *Disponible*, *Ocupada*, *Limpieza* y *Mantenimiento* (columna `VARCHAR(50)` en el esquema actual).
- La carpeta `docs/` contiene la landing (HTML/CSS/JS autocontenidos, fuentes locales, la captura del hero y una **demo interactiva** que simula la app en el navegador) que se publica en la rama `gh-pages`.
