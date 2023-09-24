package com.example.kelineyt.data

sealed class Category(val category: String) {

    object Saree: Category("Saree")
    object TopWare: Category("TopWare")
    object Lower: Category("Lower")
    object BedSheets: Category("BedSheets")
    object Jewellery: Category("Jewellery")
}