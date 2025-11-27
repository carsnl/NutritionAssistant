package com.fit2081.lai_32238436_nutritrack.utils

import android.content.Context
import android.util.Log
import com.fit2081.lai_32238436_nutritrack.entities.Patient
import java.io.BufferedReader
import java.io.InputStreamReader

// Helper function to parse CSV when app first loads
fun getAllUsers(context: Context): List<Patient> {
    val assets = context.assets
    val allPatients = mutableListOf<Patient>()

    try {
        val inputStream = assets.open("data.csv")
        val reader = BufferedReader(InputStreamReader(inputStream))
        reader.useLines { users ->
            users.drop(1).forEach { user ->
                val attributes = user.split(",")
                val sex = attributes[2]
                val userFiltered = selectAttributesBySex(sex, attributes)
                if (userFiltered != null) {
                    allPatients.add(userFiltered)
                }
            }
        }
    } catch (e: Exception) {
        Log.e("Read data", "Cannot read data")
    }
    return allPatients
}

// Helper function to select only relevant columns based on patient sex
fun selectAttributesBySex(sex: String, attributes: List<String>): Patient? {
    if (sex == "Male") {
        return Patient(
            name = null,
            phoneNumber = attributes[0],
            userId = attributes[1],
            sex = sex,
            heifaTotalScore = attributes[3],
            discretionaryHeifaScore = attributes[5],
            discretionaryServeSize = attributes[7],
            vegetablesHeifaScore = attributes[8],
            vegetablesWithLegumesAllocatedServeSize = attributes[10],
            legumesAllocatedVegetables = attributes[11],
            vegetablesVariationScore = attributes[12],
            vegetablesCruciferous = attributes[13],
            vegetablesTuberAndBulb = attributes[14],
            vegetablesOther = attributes[15],
            legumes = attributes[16],
            vegetablesGreen = attributes[17],
            vegetablesRedAndOrange = attributes[18],
            fruitHeifaScore = attributes[19],
            fruitServeSize = attributes[21],
            fruitVariationScore = attributes[22],
            fruitPome = attributes[23],
            fruitTropicalAndSubtropical = attributes[24],
            fruitBerry = attributes[25],
            fruitStone = attributes[26],
            fruitCitrus = attributes[27],
            fruitOther = attributes[28],
            grainsAndCerealsHeifaScore = attributes[29],
            grainsAndCerealsServeSize = attributes[31],
            grainsAndCerealsNonWholeGrains = attributes[32],
            wholeGrainsHeifaScore = attributes[33],
            wholeGrainsServeSize = attributes[35],
            meatAndAlternativesHeifaScore = attributes[36],
            meatAndAlternativesWithLegumesAllocatedServeSize = attributes[38],
            legumesAllocatedMeatAndAlternatives = attributes[39],
            dairyAndAlternativesHeifaScore = attributes[40],
            dairyAndAlternativesServeSize = attributes[42],
            sodiumHeifaScore = attributes[43],
            sodiumMgMilligrams = attributes[45],
            alcoholHeifaScore = attributes[46],
            alcoholStandardDrinks = attributes[48],
            waterHeifaScore = attributes[49],
            water = attributes[51],
            waterTotalMl = attributes[52],
            beverageTotalMl = attributes[53],
            sugarHeifaScore = attributes[54],
            sugar = attributes[56],
            saturatedFatHeifaScore = attributes[57],
            saturatedFat = attributes[59],
            unsaturatedFatHeifaScore = attributes[60],
            unsaturatedFatServeSize = attributes[62],
            password = null
        )
    } else if (sex == "Female") {
        return Patient(
            name = null,
            phoneNumber = attributes[0],
            userId = attributes[1],
            sex = sex,
            heifaTotalScore = attributes[4],
            discretionaryHeifaScore = attributes[6],
            discretionaryServeSize = attributes[7],
            vegetablesHeifaScore = attributes[9],
            vegetablesWithLegumesAllocatedServeSize = attributes[10],
            legumesAllocatedVegetables = attributes[11],
            vegetablesVariationScore = attributes[12],
            vegetablesCruciferous = attributes[13],
            vegetablesTuberAndBulb = attributes[14],
            vegetablesOther = attributes[15],
            legumes = attributes[16],
            vegetablesGreen = attributes[17],
            vegetablesRedAndOrange = attributes[18],
            fruitHeifaScore = attributes[20],
            fruitServeSize = attributes[21],
            fruitVariationScore = attributes[22],
            fruitPome = attributes[23],
            fruitTropicalAndSubtropical = attributes[24],
            fruitBerry = attributes[25],
            fruitStone = attributes[26],
            fruitCitrus = attributes[27],
            fruitOther = attributes[28],
            grainsAndCerealsHeifaScore = attributes[30],
            grainsAndCerealsServeSize = attributes[31],
            grainsAndCerealsNonWholeGrains = attributes[32],
            wholeGrainsHeifaScore = attributes[34],
            wholeGrainsServeSize = attributes[35],
            meatAndAlternativesHeifaScore = attributes[37],
            meatAndAlternativesWithLegumesAllocatedServeSize = attributes[38],
            legumesAllocatedMeatAndAlternatives = attributes[39],
            dairyAndAlternativesHeifaScore = attributes[41],
            dairyAndAlternativesServeSize = attributes[42],
            sodiumHeifaScore = attributes[44],
            sodiumMgMilligrams = attributes[45],
            alcoholHeifaScore = attributes[47],
            alcoholStandardDrinks = attributes[48],
            waterHeifaScore = attributes[50],
            water = attributes[51],
            waterTotalMl = attributes[52],
            beverageTotalMl = attributes[53],
            sugarHeifaScore = attributes[55],
            sugar = attributes[56],
            saturatedFatHeifaScore = attributes[58],
            saturatedFat = attributes[59],
            unsaturatedFatHeifaScore = attributes[61],
            unsaturatedFatServeSize = attributes[62],
            password = null
        )
    }
    return null
}