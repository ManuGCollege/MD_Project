package com.example.md_project

import android.graphics.Bitmap

// Light categories from darkest to brightest.
// Saved as number so they can be compared
const val SHADE = 0
const val PARTIAL_SHADE = 1
const val BRIGHT_INDIRECT = 2
const val FULL_SUN = 3

//Names of the light categories, in the same order as the numbers above
val lightCategories = listOf("Shade", "Partial shade", "Bright indirect", "Full sun")

// Turns the measured lux value into a light category, the limits are estimates
fun luxToCategory(lux: Float): Int {
    if (lux < 500) {
        return SHADE
    } else if (lux < 2000) {
        return PARTIAL_SHADE
    } else if (lux < 10000) {
        return BRIGHT_INDIRECT
    } else {
        return FULL_SUN
    }
}

// A plant species from the built-in catalogue
class Species(
    val name: String,
    val light: Int,          // light category the plant needs (Shade ... full_sun)
    val waterEveryDays: Int  // default watering interval in days
)

// A plant that belongs to the user
class Plant(
    val name: String,
    val species: Species,
    val photo: Bitmap? = null
)

// Built-in plant catalogue, sorted by name.
// This list was AI generated using following prompt:
// "Erstelle eine Kotlin-Liste mit 50 häufigen Zimmerpflanzen auf englisch. die lichtwerte sollen
// folgendermaßen aussehen Lichtwerte: FULL_SUN, BRIGHT_INDIRECT, PARTIAL_SHADE, SHADE
// Lichtbedarf und Gießintervall in Tagen sollen zur jeweiligen Pflanze passen, sortiere alphabetisch.
// das ist die vorlage:
// val speciesList = listOf(
//    Species("name", lichtwert, gießintervall),
//..."
val speciesList = listOf(
    Species("African Violet", BRIGHT_INDIRECT, 5),
    Species("Alocasia", BRIGHT_INDIRECT, 5),
    Species("Aloe Vera", FULL_SUN, 14),
    Species("Anthurium", BRIGHT_INDIRECT, 7),
    Species("Areca Palm", BRIGHT_INDIRECT, 7),
    Species("Arrowhead Plant", PARTIAL_SHADE, 7),
    Species("Bird of Paradise", FULL_SUN, 7),
    Species("Bird's Nest Fern", PARTIAL_SHADE, 5),
    Species("Boston Fern", PARTIAL_SHADE, 3),
    Species("Bromeliad", BRIGHT_INDIRECT, 10),
    Species("Burro's Tail", FULL_SUN, 14),
    Species("Calathea", PARTIAL_SHADE, 5),
    Species("Cast Iron Plant", SHADE, 14),
    Species("Chinese Evergreen", SHADE, 10),
    Species("Chinese Money Plant", BRIGHT_INDIRECT, 7),
    Species("Christmas Cactus", BRIGHT_INDIRECT, 10),
    Species("Croton", FULL_SUN, 7),
    Species("Dieffenbachia", PARTIAL_SHADE, 7),
    Species("Dracaena", PARTIAL_SHADE, 10),
    Species("Echeveria", FULL_SUN, 14),
    Species("English Ivy", PARTIAL_SHADE, 5),
    Species("Fiddle Leaf Fig", BRIGHT_INDIRECT, 7),
    Species("Golden Barrel Cactus", FULL_SUN, 21),
    Species("Haworthia", BRIGHT_INDIRECT, 14),
    Species("Heartleaf Philodendron", PARTIAL_SHADE, 7),
    Species("Hoya", BRIGHT_INDIRECT, 10),
    Species("Jade Plant", FULL_SUN, 14),
    Species("Kentia Palm", PARTIAL_SHADE, 10),
    Species("Maidenhair Fern", PARTIAL_SHADE, 3),
    Species("Money Tree", BRIGHT_INDIRECT, 10),
    Species("Monstera", BRIGHT_INDIRECT, 7),
    Species("Moth Orchid", BRIGHT_INDIRECT, 7),
    Species("Parlor Palm", SHADE, 10),
    Species("Peace Lily", SHADE, 7),
    Species("Peperomia", BRIGHT_INDIRECT, 10),
    Species("Ponytail Palm", FULL_SUN, 21),
    Species("Pothos", PARTIAL_SHADE, 7),
    Species("Prayer Plant", PARTIAL_SHADE, 5),
    Species("Prickly Pear", FULL_SUN, 21),
    Species("Rubber Plant", BRIGHT_INDIRECT, 10),
    Species("Snake Plant", SHADE, 14),
    Species("Spider Plant", BRIGHT_INDIRECT, 7),
    Species("Staghorn Fern", BRIGHT_INDIRECT, 7),
    Species("String of Hearts", BRIGHT_INDIRECT, 14),
    Species("String of Pearls", BRIGHT_INDIRECT, 14),
    Species("Swiss Cheese Vine", BRIGHT_INDIRECT, 7),
    Species("Weeping Fig", BRIGHT_INDIRECT, 7),
    Species("Yucca", FULL_SUN, 14),
    Species("ZZ Plant", SHADE, 21)
)

// Looks up a species by its name (falls back to the first species if the name is unknown)
fun findSpecies(name: String): Species {
    for (species in speciesList) {
        if (species.name == name) {
            return species
        }
    }
    return speciesList[0]
}

// Example plants shown when the app starts
//TODO remove when i have the database
val samplePlants = listOf(
    Plant("Monty", findSpecies("Monstera")),
    Plant("Fern", findSpecies("Boston Fern"))
)