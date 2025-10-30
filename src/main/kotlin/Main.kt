import java.nio.file.Files
import java.sql.Connection
import java.sql.DriverManager
import java.sql.SQLException
import kotlin.io.path.Path



/*
TODO:
    - Hacer que, cuando se elimine una moneda o cliente, se eliminen también las facturas asociadas
    - Poner constraints en la base de datos para la denominacion, stock, precio, puntos y cantidad
*/




// Ruta al archivo de base de datos SQLite
const val URL_BD = "jdbc:sqlite:src/main/resources/monedas.sqlite"
const val pathToBD = "src/main/resources/monedas.sqlite"



// Main
fun main() {
    if (comprobarArchivo()) {
        menuPrincipal()
    }
    println("Saliendo...")
}



// Obtener conexión
fun getConnection(): Connection? {
    return try {
        DriverManager.getConnection(URL_BD)
    } catch (e: SQLException) {
        e.printStackTrace()
        null
    }
}



// Input del usuario
fun input(prompt: String): String {
    print("$prompt> ")
    return readln()
}

fun askString(prompt: String, regex: Regex, errorMessage: String): String {
    while (true) {
        val input = input(prompt)

        if (input.matches(regex)) return input
        else println(errorMessage)

        println()
    }
}

fun askInt(prompt: String, min: Int, max: Int, errorMessage: String): Int {
    while (true) {
        val input = input(prompt).toIntOrNull()

        if (input == null) println(errorMessage)
        else if (input >= min && input <= max) return input
        else println(errorMessage)

        println()
    }
}

fun askDouble(prompt: String, min: Double, max: Double, errorMessage: String): Double {
    while (true) {
        val input = input(prompt).toDoubleOrNull()

        if (input == null) println(errorMessage)
        else if (input >= min && input <= max) return input
        else println(errorMessage)

        println()
    }
}

fun askID(prompt: String): Int {
    return askInt(prompt, 1, Int.MAX_VALUE, "La ID debe ser un número positivo mayor a 0.")
}

fun askNombre(prompt: String): String {
    return askString(prompt, Regex(".+"), "El nombre debe tener uno o más caracteres.")
}

fun askPais(prompt: String): String {
    return askString(prompt, Regex(".+"), "El país debe tener uno o más caracteres.")
}

fun askAnyo(prompt: String): Int {
    return askInt(prompt, Int.MIN_VALUE, Int.MAX_VALUE, "El anyo debe ser un número entero. Usa números negativos para años A.C.")
}

fun askDenominacion(prompt: String): Double {
    return askDouble(prompt, Double.MIN_VALUE, Double.MAX_VALUE, "La denominación debe ser un número decimal. Representa el valor impreso de la moneda.")
}

fun askStock(prompt: String): Int {
    return askInt(prompt, 0, Int.MAX_VALUE, "El stock debe ser un número entero mayor o igual a 0.")
}

fun askPrecio(prompt: String): Double {
    return askDouble(prompt, 0.01, Double.MAX_VALUE, "El precio debe ser un número decimal mayor a 0.")
}

fun askTelefono(prompt: String): String {
    return askString(prompt, Regex("[0-9]{9}"), "El número de teléfono son 9 dígitos sin espacios.")
}

fun askEmail(prompt: String): String {
    return askString(prompt, Regex("\\w+@\\w+\\.\\w+"), "El email debe cumplir la forma 'nombre@mail.com'.")
}

fun askPuntos(prompt: String): Int {
    return askInt(prompt, 0, Int.MAX_VALUE, "Los puntos deben ser un número entero mayor o igual a cero.")
}

fun askCantidad(prompt: String): Int {
    return askInt(prompt, 1, Int.MAX_VALUE, "La cantidad debe ser un número entero mayor a cero.")
}


// Mostrar datos
fun mostrar(moneda: Moneda) {
    println("- ID: ${moneda.id}, Nombre: ${moneda.nombre}, País: ${moneda.pais}, Año: ${moneda.anyo}, Denominación: ${moneda.denominacion}, Stock: ${moneda.stock}, Precio: ${moneda.precio}")
}

fun mostrar(cliente: Cliente) {
    println("- ID: ${cliente.id}, Nombre: ${cliente.nombre}, Teléfono: ${cliente.telefono}, Email: ${cliente.email}, Puntos: ${cliente.puntos}")
}

fun mostrar(factura: Factura) {
    println("- ID: ${factura.id}, ID de la Moneda: ${factura.idMoneda}, ID del Cliente: ${factura.idCliente}, Cantidad: ${factura.cantidad}")
}



// Comprobar archivo
fun comprobarArchivo(): Boolean {
    val path = Path(pathToBD)

    if (Files.notExists(path)) {
        println("No se ha encontrado el archivo $pathToBD.")
        return false
    }

    if (!Files.isReadable(path)) {
        println("El archivo $pathToBD no se puede leer.")
        return false
    }

    if (!Files.isWritable(path)){
        println("El archivo $pathToBD no se puede editar.")
    }

    return true
}



// Menús
fun menuPrincipal() {
    var opcion: Int = -1
    while (opcion != 0) {
        print(  "1. Monedas\n" +
                "2. Clientes\n" +
                "3. Facturas\n" +
                "0. Salir\n")
        opcion = askInt("", 0, 3, "Opción no válida")
        println()

        when (opcion) {
            1 -> menuMonedas()
            2 -> menuClientes()
            3 -> menuFacturas()
        }

        println()
    }
}



// Menús de Monedas

fun menuMonedas(){
    var opcion: Int = -1
    while (opcion != 0) {
        print(  "1. Listar todas las monedas\n" +
                "2. Consultar una moneda\n" +
                "3. Añadir una moneda\n" +
                "4. Modificar una moneda\n" +
                "5. Eliminar una moneda\n" +
                "0. Salir\n")
        opcion = askInt("", 0, 5, "Opción no válida")
        println()

        when(opcion) {
            1 -> menuListarMonedas()
            2 -> menuConsultarMoneda()
            3 -> menuAnadirMoneda()
            4 -> menuModificarMoneda()
            5 -> menuEliminarMoneda()
        }

        println()
    }
}

fun menuListarMonedas() {
    for (moneda in MonedasDAO.listarMonedas()) mostrar(moneda)
}

fun menuConsultarMoneda() {
    val id: Int = askID("Introduzca la ID de la moneda a consultar")
    val moneda = MonedasDAO.consultar(id) ?: return
    mostrar(moneda)
}

fun menuAnadirMoneda() {
    val nombre = askNombre("Nombre")
    val pais = askPais("País")
    val anyo = askAnyo("Año")
    val denominacion = askDenominacion("Denominación")
    val stock = askStock("Stock")
    val precio = askPrecio("Precio")

    MonedasDAO.insertar(Moneda(null, nombre, pais, anyo, denominacion, stock, precio))
}

fun menuModificarMoneda() {
    val id = askID("ID de la moneda a modificar")
    val moneda = MonedasDAO.consultar(id) ?: return
    mostrar(moneda)

    println()

    print(  "Campo a modificar\n" +
            "1. Nombre\n" +
            "2. País\n" +
            "3. Año\n" +
            "4. Denominación\n" +
            "5. Stock\n" +
            "6. Precio\n" +
            "0. Abortar\n")
    val opcion = askInt("", 0, 6, "Opción inválida")

    when(opcion) {
        1 -> {
            val nuevoNombre = askNombre("Introduzca el nuevo nombre")
            MonedasDAO.actualizar(Moneda(id, nuevoNombre, moneda.pais, moneda.anyo, moneda.denominacion, moneda.stock, moneda.precio))
        }
        2 -> {
            val nuevoPais = askPais("Introduzca el nuevo pais")
            MonedasDAO.actualizar(Moneda(id, moneda.nombre, nuevoPais, moneda.anyo, moneda.denominacion, moneda.stock, moneda.precio))
        }
        3 -> {
            val nuevoAnyo = askAnyo("Introduzca el nuevo año")
            MonedasDAO.actualizar(Moneda(id, moneda.nombre, moneda.pais, nuevoAnyo, moneda.denominacion, moneda.stock, moneda.precio))
        }
        4 -> {
            val nuevaDenominacion = askDenominacion("Introduzca la nueva denominación")
            MonedasDAO.actualizar(Moneda(id, moneda.nombre, moneda.pais, moneda.anyo, nuevaDenominacion, moneda.stock, moneda.precio))
        }
        5 -> {
            val nuevoStock = askStock("Introduzca el nuevo stock")
            MonedasDAO.actualizar(Moneda(id, moneda.nombre, moneda.pais, moneda.anyo, moneda.denominacion, nuevoStock, moneda.precio))
        }
        6 -> {
            val nuevoPrecio = askPrecio("Introduzca el nuevo precio")
            MonedasDAO.actualizar(Moneda(id, moneda.nombre, moneda.pais, moneda.anyo, moneda.denominacion, moneda.stock, nuevoPrecio))
        }
    }
}

fun menuEliminarMoneda() {
    val id = askID("Introduzca el ID de la moneda a eliminar")
    MonedasDAO.eliminar(id)
}



// Menús de Clientes
fun menuClientes(){
    var opcion: Int = -1
    while (opcion != 0) {
        print(  "1. Listar todos los clientes\n" +
                "2. Consultar un cliente\n" +
                "3. Añadir un cliente\n" +
                "4. Modificar un cliente\n" +
                "5. Eliminar un cliente\n" +
                "0. Salir\n")
        opcion = askInt("", 0, 5, "Opción no válida")
        println()

        when(opcion) {
            1 -> menuListarClientes()
            2 -> menuConsultarCliente()
            3 -> menuAnadirCliente()
            4 -> menuModificarCliente()
            5 -> menuEliminarCliente()
        }

        println()
    }
}

fun menuListarClientes() {
    for (cliente in ClientesDAO.listar()) mostrar(cliente)
}

fun menuConsultarCliente() {
    val id: Int = askID("Introduzca la ID del cliente a consultar")
    val cliente = ClientesDAO.consultar(id) ?: return
    mostrar(cliente)
}

fun menuAnadirCliente() {
    val nombre = askNombre("Nombre")
    val telefono = askTelefono("Teléfono")
    val email = askEmail("Email")
    val puntos = askPuntos("Puntos")

    ClientesDAO.insertar(Cliente(null, nombre, telefono, email, puntos))
}

fun menuModificarCliente() {
    val id = askID("ID del cliente a modificar")
    val cliente = ClientesDAO.consultar(id) ?: return
    mostrar(cliente)

    println()

    print(  "Campo a modificar\n" +
            "1. Nombre\n" +
            "2. Teléfono\n" +
            "3. Email\n" +
            "4. Puntos\n")
    val opcion = askInt("", 0, 4, "Opción inválida.")

    when(opcion) {
        1 -> {
            val nuevoNombre = askNombre("Introduzca el nuevo nombre")
            ClientesDAO.actualizar(Cliente(id, nuevoNombre, cliente.telefono, cliente.email, cliente.puntos))
        }
        2 -> {
            val nuevoTelefono = askTelefono("Introduzca el nuevo teléfono")
            ClientesDAO.actualizar(Cliente(id, cliente.nombre, nuevoTelefono, cliente.email, cliente.puntos))
        }
        3 -> {
            val nuevoEmail = askEmail("Introduzca el nuevo email")
            ClientesDAO.actualizar(Cliente(id, cliente.nombre, cliente.telefono, nuevoEmail, cliente.puntos))
        }
        4 -> {
            val nuevosPuntos = askPuntos("Introduzca los nuevos puntos")
            ClientesDAO.actualizar(Cliente(id, cliente.nombre, cliente.telefono, cliente.email, nuevosPuntos))
        }
    }
}

fun menuEliminarCliente() {
    val id = askID("Introduzca el ID del cliente a eliminar")
    ClientesDAO.eliminar(id)
}



// Menús de Facturas
fun menuFacturas(){
    var opcion: Int = -1
    while (opcion != 0) {
        print(  "1. Listar todas las facturas\n" +
                "2. Consultar una factura\n" +
                "3. Crear una factura\n" +
                "4. Eliminar una factura\n" +
                "0. Salir\n")
        opcion = askInt("", 0, 5, "Opción no válida")
        println()

        when(opcion) {
            1 -> menuListarFacturas()
            2 -> menuConsultarFactura()
            3 -> menuCrearFactura()
            4 -> menuEliminarFactura()
        }

        println()
    }
}

fun menuListarFacturas() {
    for (factura in FacturasDAO.listarFacturas()) mostrar(factura)
}

fun menuConsultarFactura() {
    val id: Int = askID("Introduzca la ID de la factura a consultar")
    val factura = FacturasDAO.consultar(id) ?: return
    mostrar(factura)
}

fun menuCrearFactura() {
    val idMoneda = askID("Introduzca el ID de la moneda vendida")
    val idCliente = askID("Introduzca el ID del cliente comprador")
    val cantidad = askCantidad("Introduzca la cantidad de monedas vendidas")

    FacturasDAO.crear(idMoneda, idCliente, cantidad)
}

fun menuEliminarFactura() {
    val id = askID("Introduzca el ID de la factura a eliminar")
    FacturasDAO.eliminar(id)
}
