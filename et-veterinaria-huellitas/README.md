# Huellitas del Valle — Sistema de Gestión Veterinaria

Aplicación de escritorio desarrollada en **Java** y **JavaFX** bajo el patrón arquitectónico **MVC + DAO** con persistencia en **MySQL**, orientada a la administración de mascotas y el registro polimórfico de atenciones veterinarias.

## Funcionalidades Principales
- **Gestión de Mascotas:** Registro, edición, búsqueda y validación de datos de pacientes y responsables.
- **Atenciones Veterinarias (Polimorfismo):** Registro diferenciado entre **Consulta** (motivo y duración) y **Vacunación** (nombre de vacuna y dosis en ml), con cálculo automático de costos.
- **Control de Flujo:** Generación automática de códigos correlativos y actualización de estados (`AGENDADA`, `EN ATENCION`, `FINALIZADA`, `CANCELADA`).

## Tecnologías Utilizadas
- **Lenguaje:** Java 17+
- **Interfaz Gráfica:** JavaFX + FXML + CSS
- **Base de Datos:** MySQL (JDBC / `PreparedStatement`)
- **Gestor de Dependencias:** Maven

## Estado del Proyecto
- Validaciones de entrada, estilos de interfaz y pruebas funcionales verificadas sobre MySQL.