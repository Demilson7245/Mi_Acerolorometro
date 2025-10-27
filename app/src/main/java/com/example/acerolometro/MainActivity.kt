package com.example.acerolometro

import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var acelerometro: Sensor? = null

    private lateinit var lineChart: LineChart
    private lateinit var tvX: TextView
    private lateinit var tvY: TextView
    private lateinit var tvZ: TextView

    private lateinit var dataSetX: LineDataSet
    private lateinit var dataSetY: LineDataSet
    private lateinit var dataSetZ: LineDataSet

    private var startTime: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Vistas
        lineChart = findViewById(R.id.lineChart)
        tvX = findViewById(R.id.tvX)
        tvY = findViewById(R.id.tvY)
        tvZ = findViewById(R.id.tvZ)

        // Configurar sensores
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (acelerometro == null) {
            tvX.text = "Sin sensor"
            tvY.text = "-"
            tvZ.text = "-"
            return
        }

        // Crear datasets
        dataSetX = crearDataSet("Eje X", Color.RED)
        dataSetY = crearDataSet("Eje Y", Color.GREEN)
        dataSetZ = crearDataSet("Eje Z", Color.BLUE)

        lineChart.data = LineData(dataSetX, dataSetY, dataSetZ)
        configurarGrafico()
    }

    private fun crearDataSet(label: String, color: Int): LineDataSet {
        return LineDataSet(mutableListOf(), label).apply {
            this.color = color
            setDrawCircles(false)
            lineWidth = 2f
            mode = LineDataSet.Mode.CUBIC_BEZIER
        }
    }

    private fun configurarGrafico() {
        lineChart.setTouchEnabled(false)
        lineChart.description.isEnabled = false
        lineChart.axisRight.isEnabled = false

        val xAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.textColor = Color.DKGRAY

        lineChart.axisLeft.textColor = Color.DKGRAY

        val legend = lineChart.legend
        legend.verticalAlignment = Legend.LegendVerticalAlignment.TOP
        legend.horizontalAlignment = Legend.LegendHorizontalAlignment.CENTER
        legend.textColor = Color.DKGRAY
    }

    override fun onResume() {
        super.onResume()
        startTime = System.currentTimeMillis()
        acelerometro?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            tvX.text = "X: %.2f".format(x)
            tvY.text = "Y: %.2f".format(y)
            tvZ.text = "Z: %.2f".format(z)

            val currentTime = (System.currentTimeMillis() - startTime) / 1000f

            dataSetX.addEntry(Entry(currentTime, x))
            dataSetY.addEntry(Entry(currentTime, y))
            dataSetZ.addEntry(Entry(currentTime, z))

            // Limitar la cantidad de puntos visibles
            if (dataSetX.entryCount > 100) {
                dataSetX.removeFirst()
                dataSetY.removeFirst()
                dataSetZ.removeFirst()
            }

            lineChart.data.notifyDataChanged()
            lineChart.notifyDataSetChanged()
            lineChart.setVisibleXRangeMaximum(10f)
            lineChart.moveViewToX(currentTime)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}