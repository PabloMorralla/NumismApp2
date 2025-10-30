data class Moneda (
    val id: Int?, // puede ser null para IDs autonuméricos
    val nombre: String,
    val pais: String,
    val anyo: Int,
    val denominacion: Double,
    val stock: Int,
    val precio: Double
)
