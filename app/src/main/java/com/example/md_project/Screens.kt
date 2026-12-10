package com.example.md_project

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

// Screen 1: Overview of all plants
@Composable
fun DashboardScreen(
    navController: NavController,
    plants: List<Plant>,
    onPlantClick: (Plant) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("My Home", fontSize = 28.sp)

        // each plant has its own card
        for (plant in plants) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onPlantClick(plant)
                        navController.navigate("plant")
                    }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // small photo, only if the user picked one
                    plant.photo?.let { btm ->
                        Image(
                            bitmap = btm.asImageBitmap(),
                            contentDescription = "Photo of ${plant.name}",
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column {
                        Text(plant.name, fontSize = 20.sp)
                        Text(plant.species.name)
                        //Text("Needs: ${lightCategories[plant.species.light]}", fontSize = 12.sp)
                    }
                }
            }
        }

        Button(onClick = { navController.navigate("add") }) {
            Text("Add plant")
        }
    }
}

// Screen 2: add plants (implicit intent)
@Composable
fun AddPlantScreen(
    navController: NavController,
    onSave: (Plant) -> Unit
) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var species by remember { mutableStateOf<Species?>(null) }
    var speciesMenuOpen by remember { mutableStateOf(false) }

    // open gallery and select picture
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            photo = if (Build.VERSION.SDK_INT < 28) {
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            } else {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Add plant", fontSize = 28.sp)

        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") }
        )

        // species dropdown with the built-in catalogue (Box + DropdownMenu)
        Box {
            Button(onClick = { speciesMenuOpen = true }) {
                Text(species?.name ?: "Choose species")
            }
            DropdownMenu(
                expanded = speciesMenuOpen,
                onDismissRequest = { speciesMenuOpen = false }
            ) {
                for (option in speciesList) {
                    DropdownMenuItem(
                        text = { Text(option.name) },
                        onClick = {
                            species = option
                            speciesMenuOpen = false
                        }
                    )
                }
            }
        }

        // show the care values of the chosen species
        species?.let { chosen ->
            Text("Light: ${lightCategories[chosen.light]}")
            Text("Water every ${chosen.waterEveryDays} days")
        }

        Button(onClick = { launcher.launch("image/*") }) {
            Text("Pick photo")
        }

        // only show picture if selected
        photo?.let { btm ->
            Image(
                bitmap = btm.asImageBitmap(),
                contentDescription = "Plant photo",
                modifier = Modifier.size(200.dp)
            )
        }

        Button(onClick = {
            // local copy, so Kotlin knows it cannot change while we check it
            val chosen = species
            // only save when a name and a species are given
            if (name.isNotBlank() && chosen != null) {
                onSave(Plant(name.trim(), chosen, photo))
                navController.popBackStack()
            }
        }) {
            Text("Save")
        }
    }
}

// Screen 3: Plant details
@Composable
fun PlantScreen(plant: Plant?) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (plant == null) {
            Text("No plant selected")
        } else {
            Text(plant.name, fontSize = 28.sp)

            plant.photo?.let { btm ->
                Image(
                    bitmap = btm.asImageBitmap(),
                    contentDescription = "Photo of ${plant.name}",
                    modifier = Modifier.size(200.dp)
                )
            }

            Text("Species: ${plant.species.name}")
            Text("Light needed: ${lightCategories[plant.species.light]}")
            Text("Water every ${plant.species.waterEveryDays} days")
            Text("Light not measured yet")

            Button(onClick = {
                // Explicit Intent with data: plant name and the light category it needs
                val intent = Intent(context, LightMeterActivity::class.java)
                intent.putExtra("plantName", plant.name)
                intent.putExtra("lightNeed", plant.species.light)
                context.startActivity(intent)
            }) {
                Text("Measure light")
            }
        }
    }
}