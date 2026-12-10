package com.example.md_project

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.md_project.ui.theme.MD_ProjectTheme

// Own activity for the light meter
class LightMeterActivity : ComponentActivity() {

    private var sensorManager: SensorManager? = null
    private var lightSensor: Sensor? = null // stays null if the phone has no light sensor

    // latest measured light in lux, the screen updates when it changes
    private var lux by mutableStateOf(0f)

    private val sensorEventListener: SensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent?) {
            if (event?.sensor?.type == Sensor.TYPE_LIGHT) {
                // scalar
                lux = event.values[0]
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            // Not needed, we only use the light value
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        lightSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT)

        // Read data from explicit intent
        val plantName = intent.getStringExtra("plantName")

        val lightNeed = intent.getIntExtra("lightNeed", SHADE)

        setContent {
            MD_ProjectTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .padding(innerPadding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Light meter", fontSize = 28.sp)
                        Text("Plant: $plantName")
                        // my first emulator had no light sensor, so show a message instead of 0 lux
                        if (lightSensor == null) {
                            Text("This phone has no light sensor")
                        } else {
                            Text("${lux.toInt()} lux", fontSize = 40.sp)
                            val category = luxToCategory(lux)
                            Text("Measured: ${lightCategories[category]}")
                            Text("Needed: ${lightCategories[lightNeed]}")

                            // the categories are numbers from dark to bright, so they can be compared
                            if (category < lightNeed) {
                                Text("Too dark for $plantName")
                            } else if (category > lightNeed) {
                                Text("Too bright for $plantName")
                            } else {
                                Text("Perfect spot for $plantName")
                            }
                        }
                    }
                }
            }
        }
    }

    // start measuring when the screen is visible
    override fun onResume() {
        super.onResume()
            sensorManager?.registerListener(
                sensorEventListener,
                lightSensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
    }

    // stop measuring when the user leaves the screen, to save battery
    override fun onPause() {
        super.onPause()
        sensorManager?.unregisterListener(sensorEventListener)
    }
}