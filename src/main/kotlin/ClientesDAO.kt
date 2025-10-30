object ClientesDAO {

    fun listar(): List<Cliente> {
        val lista = mutableListOf<Cliente>()
        getConnection()?.use { conn ->
            conn.createStatement().use { stmt ->
                val rs = stmt.executeQuery("SELECT * FROM Clientes")
                while (rs.next()) {
                    lista.add(
                        Cliente (
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("email"),
                            rs.getInt("puntos")
                        )
                    )
                }
            }
        } ?: println("No se puedo establecer la conexión")
        return lista
    }

    fun consultar(id: Int): Cliente? {
        var cliente: Cliente? = null
        getConnection()?.use { conn ->
            conn.prepareStatement("SELECT * FROM Clientes WHERE id = ?").use { pstmt ->
                pstmt.setInt(1, id)
                val rs = pstmt.executeQuery()
                if (rs.next()) {
                    cliente = Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("email"),
                        rs.getInt("puntos")
                    )
                }
            }
        } ?: println("No se pudo establecer la conexión.")
        return cliente
    }

    fun insertar(cliente: Cliente) {
        getConnection()?.use { conn ->
            conn.prepareStatement(
                "INSERT INTO Clientes(nombre, telefono, email, puntos) VALUES (?, ?, ?, ?)"
            ).use { pstmt ->
                pstmt.setString(1, cliente.nombre)
                pstmt.setString(2, cliente.telefono)
                pstmt.setString(3, cliente.email)
                pstmt.setInt(4, cliente.puntos)
                pstmt.executeUpdate()
                println("Cliente '${cliente.nombre}' insertado con éxito.")
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    fun actualizar(cliente: Cliente) {
        if (cliente.id == null) {
            println("No se puede actualizar una planta sin id.")
            return
        }
        getConnection()?.use { conn ->
            conn.prepareStatement(
                "UPDATE Clientes SET nombre = ?, telefono = ?, email = ?, puntos = ? WHERE id = ?"
            ).use { pstmt ->
                pstmt.setString(1, cliente.nombre)
                pstmt.setString(2, cliente.telefono)
                pstmt.setString(3, cliente.email)
                pstmt.setInt(4, cliente.puntos)
                pstmt.setInt(5, cliente.id)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Cliente con id=${cliente.id} actualizado con éxito.")
                } else {
                    println("No se encontró ningún cliente con id=${cliente.id}.")
                }
            }
        } ?: println("No se pudo establecer la conexión.")
    }

    fun eliminar(id: Int) {
        getConnection()?.use { conn ->
            conn.prepareStatement("DELETE FROM Clientes WHERE id = ?").use { pstmt ->
                pstmt.setInt(1, id)
                val filas = pstmt.executeUpdate()
                if (filas > 0) {
                    println("Cliente con id=$id eliminado correctamente.")
                } else {
                    println("No se encontró ningún cliente con id=$id.")
                }
            }
        } ?: println("No se pudo establecer la conexión.")
    }

}