object FacturasDAO {

    fun listarFacturas(): List<Factura> {
        val lista = mutableListOf<Factura>()
        getConnection()?.use { conn ->
            conn.createStatement().use { stmt ->
                val rs = stmt.executeQuery("SELECT * FROM Facturas")
                while (rs.next()) {
                    lista.add(
                        Factura (
                            rs.getInt("id"),
                            rs.getInt("id_moneda"),
                            rs.getInt("id_cliente"),
                            rs.getInt("cantidad")
                        )
                    )
                }
            }
        } ?: println("No se puedo establecer la conexión")
        return lista
    }

    fun consultar(id: Int): Factura? {
        var factura: Factura? = null
        getConnection()?.use { conn ->
            conn.prepareStatement("SELECT * FROM Facturas WHERE id = ?").use { pstmt ->
                pstmt.setInt(1, id)
                val rs = pstmt.executeQuery()
                if (rs.next()) {
                    factura = Factura(
                        rs.getInt("id"),
                        rs.getInt("id_moneda"),
                        rs.getInt("id_cliente"),
                        rs.getInt("cantidad")
                    )
                }
            }
        } ?: println("No se pudo establecer la conexión.")
        return factura
    }

    fun crear(idMoneda: Int, idCliente: Int, cantidad: Int) {
        val moneda = MonedasDAO.consultar(idMoneda) ?: return
        val precio = moneda.precio

        getConnection()?.use { conn ->
            try {
                conn.autoCommit = false

                conn.prepareStatement("UPDATE Monedas SET stock = stock - $cantidad where id = ?").use { pstmt ->
                    pstmt.setInt(1, idMoneda)
                    pstmt.executeUpdate()
                }

                conn.prepareStatement("UPDATE Clientes SET puntos = puntos + ($cantidad * $precio) * 100 WHERE id = ?").use {pstmt ->
                    pstmt.setInt(1, idCliente)
                    pstmt.executeUpdate()
                }

                conn.prepareStatement(
                    "INSERT INTO Facturas(id_moneda, id_cliente, cantidad) VALUES (?, ?, ?)"
                ).use { pstmt ->
                    pstmt.setInt(1, idMoneda)
                    pstmt.setInt(2, idCliente)
                    pstmt.setInt(3, cantidad)
                    pstmt.executeUpdate()
                }

                conn.commit()
                println("Factura creada con éxito.")
                println("Stock de la moneda reducido en $cantidad.")
                println("Puntos del cliente aumentados en ${precio * cantidad * 100}")
            } catch (e: Exception) {
                conn.rollback()
                println("Ha habido un error creando la factura. Operación abortada.")
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    fun eliminar(id: Int) {
        getConnection()?.use { conn ->
            conn.prepareStatement("DELETE FROM Facturas WHERE id = ?").use { pstmt ->
                pstmt.setInt(1, id)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Factura con id=$id eliminada correctamente.")
                } else {
                    println("No se encontró ninguna factura con id=$id.")
                }
            }
        } ?: println("No se pudo establecer la conexión.")
    }

}