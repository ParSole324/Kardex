# 📦 Sistema de Control de Inventarios (Kardex)

Un sistema de escritorio robusto desarrollado en **Java** para la gestión profesional de inventarios y bodegas. Utiliza una arquitectura **DAO (Data Access Object)** y una interfaz moderna con **JavaFX**.

## ✨ Características Principales

- **Multi-Usuario**: Sistema de login y registro. Cada usuario cuenta con su propia base de datos independiente generada automáticamente.
- **Gestión de Productos**: CRUD completo de productos con categorías, marcas y costos unitarios.
- **Control de Bodegas**: Permite gestionar múltiples puntos de almacenamiento.
- **Movimientos de Inventario**: Registro de Entradas y Salidas con validación de stock en tiempo real.
- **Cálculo de Kardex**: Generación automática de tablas de saldos utilizando el método de **Costo Promedio Ponderado**.
- **Historial Detallado**: Filtros avanzados por fecha y tipo de movimiento.

## 🛠️ Stack Tecnológico

- **Lenguaje**: Java 17+
- **Interfaz Gráfica**: JavaFX 21 (con FXML y CSS personalizado).
- **Gestor de Dependencias**: Maven.
- **Base de Datos**: SQLite (Base de datos embebida, no requiere instalación externa).
- **Iconografía**: FontAwesomeFX.

## 🚀 Instalación y Ejecución

1. **Requisitos**: Tener instalado el [JDK 17](https://www.oracle.com/java/technologies/downloads/) o superior y [Maven](https://maven.apache.org/).
2. **Clonar el proyecto**:
   ```bash
   git clone https://github.com/ParSole324/Kardex.git

3. CMD
    mvn javafx:run