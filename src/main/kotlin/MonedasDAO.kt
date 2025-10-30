object MonedasDAO {

    fun listarMonedas(): List<Moneda> {
        val lista = mutableListOf<Moneda>()
        getConnection()?.use { conn ->
            conn.createStatement().use { stmt ->
                val rs = stmt.executeQuery("SELECT * FROM Monedas")
                while (rs.next()) {
                    lista.add(
                        Moneda (
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("pais"),
                            rs.getInt("anyo"),
                            rs.getDouble("denominacion"),
                            rs.getInt("stock"),
                            rs.getDouble("precio")
                        )
                    )
                }
            }
        } ?: println("No se puedo establecer la conexión")
        return lista
    }

    fun consultar(id: Int): Moneda? {
        var moneda: Moneda? = null
        getConnection()?.use { conn ->
            conn.prepareStatement("SELECT * FROM Monedas WHERE id = ?").use { pstmt ->
                pstmt.setInt(1, id)
                val rs = pstmt.executeQuery()
                if (rs.next()) {
                    moneda = Moneda(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("pais"),
                        rs.getInt("anyo"),
                        rs.getDouble("denominacion"),
                        rs.getInt("stock"),
                        rs.getDouble("precio")
                    )
                }
                else {
                    println("No se ha econtrado una Moneda con la ID $id")
                }
            }
        } ?: println("No se pudo establecer la conexión.")
        return moneda
    }

    fun insertar(moneda: Moneda) {
        getConnection()?.use { conn ->
            conn.prepareStatement(
                "INSERT INTO Monedas(nombre, pais, anyo, denominacion, stock, precio) VALUES (?, ?, ?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, moneda.nombre)
                pstmt.setString(2, moneda.pais)
                pstmt.setInt(3, moneda.anyo)
                pstmt.setDouble(4, moneda.denominacion)
                pstmt.setInt(5, moneda.stock)
                pstmt.setDouble(6, moneda.precio)
                pstmt.executeUpdate()
                println("Moneda '${moneda.nombre}' insertada con éxito.")
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    fun actualizar(moneda: Moneda) {
        if (moneda.id == null) {
            println("No se puede actualizar una moneda sin id.")
            return
        }
        getConnection()?.use { conn ->
            conn.prepareStatement(
                "UPDATE Monedas SET nombre = ?, pais = ?, anyo = ?, denominacion = ?, stock = ?, precio = ? WHERE id = ?"
            ).use { pstmt ->
                pstmt.setString(1, moneda.nombre)
                pstmt.setString(2, moneda.pais)
                pstmt.setInt(3, moneda.anyo)
                pstmt.setDouble(4, moneda.denominacion)
                pstmt.setInt(5, moneda.stock)
                pstmt.setDouble(6, moneda.precio)
                pstmt.setInt(7, moneda.id)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Moneda con id=${moneda.id} actualizada con éxito.")
                } else {
                    println("No se encontró ninguna moneda con id=${moneda.id}.")
                }
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    fun eliminar(id: Int) {
        getConnection()?.use { conn ->
            conn.prepareStatement("DELETE FROM Monedas WHERE id = ?").use { pstmt ->
                pstmt.setInt(1, id)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Moneda con id=$id eliminada correctamente.")
                } else {
                    println("No se encontró ninguna moneda con id=$id.")
                }
            }
        } ?: println("No se pudo establecer la conexión.")
    }

}