package com.example.ternaku.ui.navigation

/** Rute navigasi aplikasi. */
sealed class Screen(val route: String) {

    data object Login : Screen("login")

    data object HewanList : Screen("hewan_list")

    /** Tambah: createRoute(). Edit: createRoute(id). Mode tambah memakai NEW_ID (-1). */
    data object HewanForm : Screen("hewan_form?hewanId={hewanId}") {
        const val ARG_HEWAN_ID = "hewanId"
        const val NEW_ID = -1

        fun createRoute(hewanId: Int? = null): String = "hewan_form?$ARG_HEWAN_ID=${hewanId ?: NEW_ID}"
    }

    data object HewanDetail : Screen("hewan_detail/{hewanId}") {
        const val ARG_HEWAN_ID = "hewanId"

        fun createRoute(hewanId: Int): String = "hewan_detail/$hewanId"
    }
}
