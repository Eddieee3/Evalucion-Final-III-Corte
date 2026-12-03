# Gestión de órdenes de servicio técnico

JavaFX 21 · Maven · JDBC (PostgreSQL) · JasperReports 6.21.3

## Estructura

```
ServicioTecnico/
├── pom.xml
├── db.properties.example        ← plantilla de credenciales (db.properties está en .gitignore)
├── sql/bdservicio_tecnico.sql   ← BD, schema, tablas, restricciones, datos y verificación
└── src/main/
    ├── java/com/serviciotecnico/
    │   ├── Launcher.java / App.java
    │   ├── controllers/ReportesServicioController.java
    │   ├── models/Cliente.java, OrdenServicio.java
    │   ├── dao/ConexionBD.java, ClienteDAO.java, OrdenServicioDAO.java
    │   └── reports/ReporteService.java
    └── resources/
        ├── com/serviciotecnico/views/reportes-servicio.fxml, estilos.css
        └── reports/reporte_general_ordenes.jrxml, reporte_ordenes_cliente.jrxml
```

## 1. Base de datos

```
psql -U postgres -f sql/bdservicio_tecnico.sql
```

El script crea `bdservicio_tecnico`, el schema `servicios`, las dos tablas
(PK identity, FK, UNIQUE, CHECK, DEFAULT CURRENT_DATE), 6 clientes (el ID 6 sin
órdenes) y 16 órdenes. Al final prueba cada restricción (deben aparecer los
avisos `OK ...`) y muestra un resumen por cliente.

## 2. Credenciales

Copiar `db.properties.example` como `db.properties` en la raíz del proyecto y
poner la contraseña, o definir las variables de entorno `DB_URL`, `DB_USER`,
`DB_PASSWORD` (tienen prioridad). Ninguna credencial está en el código.

## 3. Ejecutar

- **IntelliJ IDEA:** abrir la carpeta como proyecto Maven y ejecutar
  `com.serviciotecnico.Launcher` (working directory = raíz del proyecto, para
  que encuentre `db.properties`).
- **Maven:** `mvn javafx:run`

Cada botón genera el PDF en `%TEMP%\reportes-servicio-tecnico\` y lo abre con
el visor predeterminado.

## Reportes

| Reporte | JRXML | Parámetro | Totales |
|---|---|---|---|
| General | `reporte_general_ordenes.jrxml` | — | cantidad de órdenes, suma de costos |
| Por cliente | `reporte_ordenes_cliente.jrxml` | `P_ID_CLIENTE` (`java.lang.Integer`) | cantidad de órdenes, suma de costos |

El reporte por cliente filtra con `WHERE c.id_cliente = $P{P_ID_CLIENTE}`:
JasperReports lo envía como parámetro del `PreparedStatement`, nunca se
concatena. Los JRXML usan el formato clásico (JasperReports 6), que abre
Jaspersoft Studio 6.x.

## Casos de prueba (evidencias)

| Entrada en "ID del cliente" | Botón | Resultado esperado |
|---|---|---|
| (cualquiera / vacío) | Generar reporte general | PDF con 16 órdenes, total $880.15 |
| `1` | Generar reporte por cliente | PDF: María José López, 5 órdenes, $295.50 |
| `2` | Generar reporte por cliente | PDF: Carlos Andrés Ruiz, 4 órdenes, $140.75 |
| `6` | Generar reporte por cliente | Alert: el cliente no tiene órdenes |
| (vacío) | Generar reporte por cliente | Alert: dato requerido |
| `abc`, `1.5` | Generar reporte por cliente | Alert: debe ser un número entero |
| `0`, `-3` | Generar reporte por cliente | Alert: debe ser entero positivo |
| `99` | Generar reporte por cliente | Alert: cliente no encontrado |
| PostgreSQL detenido o contraseña errónea | cualquiera | Alert: error de conexión |
