sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object ListBarang : Screen("list_barang")
    object ListKas : Screen("list_kas")
    object Kasir : Screen("kasir")   // ← tambah ini
}