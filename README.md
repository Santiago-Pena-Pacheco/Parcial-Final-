# LabLibre

- **Estudiante:** _(Santiago Peña Pacheco)_
- **Materia:** Programación 1, Universidad Libre (docente Andrés Castaño)
- **Variante:** 2, Préstamos de laboratorio LabLibre (patrón Strategy)
- **Base de datos:** MySQL (JDBC)

## Cómo ejecutar

1. Ejecuta `labLibre.sql` en MySQL (crea la base `lablibre` y la tabla `prestamo`).
2. Si tu usuario o clave de MySQL no son `root` / vacía, cámbialos en
   `persistencia/Conexion.java` o define las variables de entorno
   `LAB_DB_URL`, `LAB_DB_USER` y `LAB_DB_PASS`.
3. Abre la carpeta como proyecto Maven en NetBeans (File > Open Project) y ejecuta
   `Main`, o por consola: `mvn compile exec:java`.

Requiere Java 17 o superior.

## Estructura

- `modelo`: clase abstracta `PrestamoMaterial`, `Libro`, `Portatil`, `KitElectronica`, interface `Asegurable`.
- `excepciones`: excepciones propias de cada validación.
- `patron`: Strategy de la política de multa y `PrestamoFactory`.
- `persistencia`: `Conexion`, `PrestamoDAO` y `PrestamoDAOJdbc`.
- `vista`: ventana Swing.
