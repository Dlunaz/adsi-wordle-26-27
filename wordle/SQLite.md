# COMO USAR SQLite 

- Hay un ejemplo en código en ejemploSQL.java
- Base de datos en SQLite: <https://www.sqlite.org/docs.html>

## ¡¡ IMPORTANTE !!!

Cada vez que queramos usal la BD NO tenemos que crear la tabla de nuevo, siempre que arranquemos la aplicacion tenemos que llamar a la función que crea la tabla:

```java
public static void main(String[] args) throws SQLException {
    BaseDatos.inicializar();
    // ... resto de la aplicación
}
```

## Driver con Maven para usar en Java

Esto es la dependencia de Java para usar SQLite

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

YA ESTA CREADA!!! No hay que hacer esto, esta en BaseDatos.java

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

1. Runear la aplicación
2. En la carpeta que esta siendo Runeada, desde la PowerShell, copiar el jar del driver:

```xml
javac -encoding UTF-8 BaseDatos.java Demo.java
java -cp "sqlite-jdbc-3.53.2.1.jar;." Demo
```

Si sale un error que menciona slf4j, hace falta añadir también el jar slf4j-api. Con Maven se descarga solo. Como ya tenemos Maven (deberiamos) deberia ir todo chachi pistachi.

Al ejecutar deberiamos ver nuestros datos (si es que estamos probando alguna consulta). En el ejemploSQL.java deberiamos ver:

```
1 de ana, 6 intentos, hasta 2026-12-31
filas guardadas: 1
Tabla: usuario
Tabla: reto
Reto 1: ana -> jon (FINALIZADO)
```