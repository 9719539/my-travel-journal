package com.example.wishyouwerehere

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.wishyouwerehere.models.Location

class MainActivity : AppCompatActivity() {

    private lateinit var locationList: List<Location>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // initialise data for all of our locations. Date in yyyy-mm-dd
        locationList = listOf(
            Location(name = getString(R.string.loc1_name),
                cityStateCountry = getString(R.string.loc1_cityStateCountry),
                lastVisitDate = getString(R.string.loc1_lastVisitDate),
                rating = getString(R.string.loc1_rating).toFloat(),
                R.drawable.princesbridge),
            Location(name = getString(R.string.loc2_name),
                cityStateCountry = getString(R.string.loc2_cityStateCountry),
                lastVisitDate = getString(R.string.loc2_lastVisitDate),
                rating = getString(R.string.loc2_rating).toFloat(),
                R.drawable.rmit),
            Location(name = getString(R.string.loc3_name),
                cityStateCountry = getString(R.string.loc3_cityStateCountry),
                lastVisitDate = getString(R.string.loc3_lastVisitDate),
                rating = getString(R.string.loc3_rating).toFloat(),
                R.drawable.flinders),
            Location(name = getString(R.string.loc4_name),
                cityStateCountry = getString(R.string.loc4_cityStateCountry),
                lastVisitDate = getString(R.string.loc4_lastVisitDate),
                rating = getString(R.string.loc4_rating).toFloat(),
                R.drawable.hosier),
        )

        val gridLayout: GridLayout = findViewById(R.id.gridLayout)
        gridLayout.columnCount = 2

        updateGrid()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK && data != null) {
            val updatedLocation = data.getParcelableExtra<Location>("updated_location")
            if (updatedLocation != null && requestCode in locationList.indices) {
                locationList = locationList.toMutableList().apply {
                    set(requestCode, updatedLocation)
                }
                updateGrid()
                // Show toast popup with details
                Toast.makeText(
                    this,
                    "Updated: ${updatedLocation.name}, ${updatedLocation.cityStateCountry}. Last visited: ${updatedLocation.lastVisitDate}, Rating: ${updatedLocation.rating}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // refresh grid to handle updated location data
    private fun updateGrid() {
        val gridLayout: GridLayout = findViewById(R.id.gridLayout)
        gridLayout.removeAllViews()
        locationList.forEachIndexed{index, location ->
            val cardView = LayoutInflater.from(this).inflate(R.layout.card, null)
            val imageView = cardView.findViewById<ImageView>(R.id.locationImage)
            val textView = cardView.findViewById<TextView>(R.id.locationTitle)
            val ratingView = cardView.findViewById<TextView>(R.id.locationRating)
            imageView.setImageResource(location.imageResId)
            textView.text = location.name
            ratingView.text = location.rating.toString()
            cardView.setOnClickListener {
                val intent = Intent(this@MainActivity, LocationDetailActivity::class.java)
                intent.putExtra("location_data", location)
                startActivityForResult(intent, index)
            }
            val layoutParams = GridLayout.LayoutParams()
            layoutParams.rowSpec = GridLayout.spec(index / 2)
            layoutParams.columnSpec = GridLayout.spec(index % 2)
            cardView.layoutParams = layoutParams
            gridLayout.addView(cardView)
        }
    }
}