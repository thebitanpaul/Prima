package com.example.kelineyt.data

sealed class Category(val category: String) {

    object EthnicWare: Category("EthnicWare")
    object TopWare: Category("TopWare")
    object Lower: Category("Lower")
    object HomeAccessories: Category("HomeAccessories")
    object Jewellery: Category("Jewellery")
}