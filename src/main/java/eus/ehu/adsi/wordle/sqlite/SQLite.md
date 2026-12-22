# Cómo usar SQLite

- Hay un ejemplo en código en [`ejemploSQL.java`](ejemploSQL.java).
- Documentación oficial de SQLite: <https://www.sqlite.org/docs.html>

> [!IMPORTANT]
> Cada vez que queramos usar la BD **NO** tenemos que crear las tablas de nuevo. Siempre que arranquemos la aplicación, tenemos que llamar a la función que crea las tablas:
>
>```java
>public static void main(String[] args) throws SQLException {
>    BaseDatos.inicializar();
>    // ... resto de la aplicación
>}
>```

## Driver con Maven para usar en Java

Esta es la dependencia de Java para usar SQLite:

```xml
<dependency>
  <groupId>org.xerial</groupId>
  <artifactId>sqlite-jdbc</artifactId>
  <version>3.53.2.1</version>
</dependency>
```

## Importar la librería SQL

```java
import java.sql.*;
```

## Conectar

```java
Connection con = DriverManager.getConnection("jdbc:sqlite:wordle.db"); // crea el fichero si no existe
try (Statement st = con.createStatement()) {
    st.execute("PRAGMA foreign_keys = ON"); // por defecto están desactivadas
}
```

## Crear tablas

> [!NOTE]
> **Ya está creado.** No hay que hacer esto: el código está en [`BaseDatos.java`](BaseDatos.java).

```java
try (Statement st = con.createStatement()) {
    st.execute("""
        CREATE TABLE IF NOT EXISTS reto (
            id              INTEGER PRIMARY KEY,
            creador         TEXT NOT NULL,
            destinatario    TEXT NOT NULL,
            palabra_cifrada TEXT NOT NULL,
            max_intentos    INTEGER NOT NULL,
            fecha_limite    TEXT NOT NULL,   -- 'AAAA-MM-DD'
            estado          TEXT NOT NULL DEFAULT 'PENDIENTE'
        )""");
}
```

## Consultar datos

```java
String sql = "SELECT id, creador, fecha_limite FROM reto "
           + "WHERE destinatario = ? AND estado = 'PENDIENTE' "
           + "AND fecha_limite >= date('now','localtime')";
try (PreparedStatement ps = con.prepareStatement(sql)) {
    ps.setString(1, "jon");
    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            System.out.println(rs.getInt("id") + " " + rs.getString("creador"));
        }
    }
}
```

## Guardar datos

```java
String sql = "INSERT INTO reto (creador, destinatario, palabra_cifrada, max_intentos, fecha_limite) "
           + "VALUES (?, ?, ?, ?, ?)";
try (PreparedStatement ps = con.prepareStatement(sql)) {
    ps.setString(1, "ana");
    ps.setString(2, "jon");
    ps.setString(3, palabraCifrada);
    ps.setInt(4, 6);
    ps.setString(5, "2026-12-31");
    ps.executeUpdate();
}
```

## Modificar datos

```java
try (PreparedStatement ps = con.prepareStatement("UPDATE reto SET estado = ? WHERE id = ?")) {
    ps.setString(1, "ACEPTADO");
    ps.setInt(2, idReto);
    ps.executeUpdate(); // devuelve el número de filas cambiadas
}
```

## Probar que funciona

1. Runear la aplicación.
2. En la carpeta que está siendo ejecutada, desde PowerShell, copiar el JAR del driver:

```xml
javac -encoding UTF-8 BaseDatos.java Demo.java
java -cp "sqlite-jdbc-3.53.2.1.jar;." Demo
```

> [!WARNING]
> Si sale un error que menciona `slf4j`, hace falta añadir también el JAR `slf4j-api`. Con Maven se descarga solo. Como ya tenemos Maven (deberíamos), debería ir todo bien.

Al ejecutar deberíamos ver nuestros datos (si es que estamos probando alguna consulta). En `ejemploSQL.java` deberíamos ver:

```text
1 de ana, 6 intentos, hasta 2026-12-31
filas guardadas: 1
Tabla: usuario
Tabla: reto
Reto 1: ana -> jon (FINALIZADO)
```
