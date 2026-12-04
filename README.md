# Sistema de organigrama, colaboradores y solicitudes de RRHH

Aplicación de escritorio hecha en Java 21 con Java Swing, FlatLaf y base de datos MariaDB portable (`mariaDB4j`), organizada como proyecto Apache Maven para Apache NetBeans. Permite administrar la jerarquía de áreas de una empresa, el registro y búsqueda de colaboradores, el historial de movimientos internos y la atención por prioridad de solicitudes de Recursos Humanos usando estructuras de datos implementadas manualmente.

## Requisitos

Para ejecutar el proyecto solo necesitas descargar o clonar este repositorio y abrirlo en Apache NetBeans. No hace falta instalar ni configurar un servidor de base de datos por separado.

- JDK 21 o superior.
- Apache NetBeans con soporte Maven integrado (o Apache Maven 3.9 o superior si ejecutas por consola).
- Conexión a internet en el primer arranque para que Maven descargue automáticamente las dependencias de `pom.xml` (`FlatLaf`, `mariadb-java-client`, `mariaDB4j`, `Apache POI`, `OpenPDF` y `JUnit 5`).

## Cómo descargar y abrir el proyecto

1. Descarga el repositorio como ZIP (o clónalo con `git clone`) y descomprímelo en tu equipo.
2. Abre Apache NetBeans y entra a **File > Open Project**.
3. Selecciona la carpeta `ProyectoAlgoritmos` (contiene `pom.xml` y `nbactions.xml`) y haz clic en **Open Project**.
4. Espera unos segundos mientras Maven resuelve las dependencias de `pom.xml`.
5. Presiona **F6** (Run Project). El sistema inicia MariaDB portable en la carpeta local `datos/mariadb`, crea las tablas necesarias y abre la ventana principal (`proyectoalgoritmos.ProyectoAlgoritmos`).

Para editar cualquier ventana en el diseñador visual de NetBeans, abre los archivos dentro de `src/main/java/vista` y selecciona la pestaña **Design**. Cada pantalla cuenta con su archivo `.java` y su formulario `.form`.

## Ejecución y pruebas por consola

Si prefieres compilar o correr las pruebas desde la terminal en la carpeta raíz del proyecto:

```powershell
mvn test
mvn compile exec:java
```

## Estructura del proyecto y patrones de diseño

El código se organiza por paquetes Maven y usa interfaces Java para desacoplar las capas del sistema:

| Paquete | Responsabilidad |
| --- | --- |
| `proyectoalgoritmos` | Clase principal `ProyectoAlgoritmos`, inicialización de FlatLaf y apertura de `JFramePrincipal`. |
| `modelo` | Entidades del dominio `AreaOrganizacional`, `Colaborador`, `Movimiento`, `SolicitudRRHH` y el árbol general `Organigrama`. |
| `estructuras` | Implementaciones manuales de `AVLColaboradores`, `ListaDoble`, `ColaPrioridad` y `Pila`. |
| `persistencia` | Interfaces (`IConexionBD`, `IUnitOfWork`, repositorios por entidad) y acceso JDBC a MariaDB portable (`ConexionBD`, `JdbcUnitOfWork` y repositorios `Jdbc*`). |
| `patrones` | Interfaz `ISistemaRRHH`, fachada `SistemaRRHHFacade` y fábrica `EntidadFactory`. |
| `servicios` | Servicios modulares por responsabilidad (`ContextoRRHH`, `DatosInicialesService`, `AreaService`, `ColaboradorService`, `MovimientoService` y `SolicitudService`). |
| `reportes` | Patrón Strategy para exportación (`IExportadorFormato`, `ExportadorExcel`, `ExportadorPdf`, `ConstructorReportes` y `TablaReporte`). |
| `util` | Catálogos en arreglos (`Catalogos`), configuración visual Swing con FlatLaf (`Interfaz`) y fachada `ExportadorReportes`. |
| `vista` | Ocho ventanas `JFrame` con sus formularios `.form` nativos de Apache NetBeans. |

Patrones aplicados en el código:

- Singleton en `ConexionBD` y `SistemaRRHHFacade` para compartir la instancia de MariaDB portable y el estado del sistema entre las ocho ventanas.
- Facade en `SistemaRRHHFacade` (`ISistemaRRHH`) como único punto de coordinación para la interfaz gráfica.
- Unit of Work en `IUnitOfWork` y `JdbcUnitOfWork` para ejecutar operaciones con confirmación o reversión atómica en la base de datos.
- Repository en `IAreaRepository`, `IColaboradorRepository`, `IMovimientoRepository` e `ISolicitudRepository` para encapsular el SQL.
- Factory en `EntidadFactory` para centralizar la construcción y validación inicial de las entidades.
- Strategy en `IExportadorFormato` (`ExportadorExcel` y `ExportadorPdf`) y separación por responsabilidad única (SRP) en `servicios` para mantener cada clase de lógica por debajo de ~215 líneas.

## Estructuras de datos implementadas

El almacenamiento en memoria del dominio usa exclusivamente estructuras propias, sin colecciones estándar de `java.util`:

| Estructura | Aplicación | Complejidad principal |
| --- | --- | --- |
| Árbol general (`Organigrama`) | Jerarquía de empresa, gerencias, áreas y equipos | Búsqueda, BFS y preorden O(a); ruta hasta la raíz O(h) |
| Árbol AVL (`AVLColaboradores`) | Búsqueda, inserción y eliminación de colaboradores por código | Insertar, buscar y eliminar O(log n); inorden O(n) |
| Lista doblemente enlazada (`ListaDoble`) | Historial laboral navegable, lista de subáreas y cola auxiliar BFS | Inserción al final y navegación O(1); recorrido O(m) |
| Cola de prioridad (`ColaPrioridad`) | Atención de solicitudes (Urgente, Alta y Normal; empates FIFO) | Encolar O(s); ver y atender frente O(1) |
| Pila (`Pila`) | Registro LIFO de movimientos recientes y reversión | Apilar, ver cima y desapilar O(1) |
| Arreglos (`Catalogos`) | Catálogos de tipos de área, puestos, solicitudes, prioridades y estados | Acceso O(1) |

## Base de datos MariaDB portable

Al iniciar, `ConexionBD` arranca una instancia embebida de MariaDB 10.11 mediante `mariaDB4j` y ejecuta `src/main/resources/sql/schema.sql`, que crea las tablas `areas`, `colaboradores`, `movimientos` y `solicitudes_rrhh` con sus llaves foráneas. En el primer arranque con la base vacía se insertan datos iniciales de demostración; en las siguientes ejecuciones la base se reabre desde `datos/mariadb` conservando todos los cambios registrados.

## Pantallas disponibles

- `JFramePrincipal`: acceso a los módulos del sistema, métricas del árbol AVL, estado de MariaDB y botón para restablecer conexión.
- `JFrameArea`: creación de áreas con relación padre-hijo, cambio de estado y eliminación de áreas hoja sin dependencias.
- `JFrameOrganigrama`: vista de árbol (`JTree`), recorrido por niveles (BFS), recorrido en preorden y ruta desde `AREA-0000`.
- `JFrameColaborador`: registro, búsqueda por código en el AVL, listado inorden, eliminación permitida y esquema visual del AVL.
- `JFrameMovimientos`: cambios de área o puesto, bajas, reincorporaciones, consulta de la pila LIFO y reversión del último movimiento permitido.
- `JFrameSolicitudesRRHH`: registro de solicitudes con sustento mínimo de 20 caracteres y atención del frente de la cola.
- `JFrameReportesRRHH`: filtros por área y estado, conteo por área, recorridos e historial laboral con botones Anterior y Siguiente.
- `JFrameExportarReportes`: selección de reportes individuales o consolidados para exportar en Excel (`.xlsx`) y PDF (`.pdf`) usando el explorador nativo del sistema operativo.
 