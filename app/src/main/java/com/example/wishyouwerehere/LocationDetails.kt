package com.example.wishyouwerehere

import android.os.Bundle
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.EditText
import android.app.DatePickerDialog
import java.text.SimpleDateFormat
import android.widget.Toast
import android.content.Intent
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.example.wishyouwerehere.models.Location
import java.util.Calendar
import java.util.Locale

class LocationDetailActivity : AppCompatActivity() {

    var location: Location? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // get the location data
        location = intent.getParcelableExtra("location_data")

        location?.let {
            // set UI components with the location data
            val imageView: ImageView = findViewById(R.id.locationImage)
            val nameTextView: EditText = findViewById(R.id.locationName)
            val cityTextView: EditText = findViewById(R.id.locationCity)
            val dateTextView: EditText = findViewById(R.id.locationDate)
            val ratingBar: RatingBar = findViewById(R.id.locationRating)

            // set the image and data
            imageView.setImageResource(it.imageResId)
            nameTextView.setText(it.name)
            cityTextView.setText(it.cityStateCountry)
            dateTextView.setText(it.lastVisitDate)
            ratingBar.rating = it.rating

            // create date picker when date field is clicked
            dateTextView.setOnClickListener {
                val cal = Calendar.getInstance()
                val parts = dateTextView.text.toString().split("-")
                if (parts.size == 3) {
                    cal.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
                }
                DatePickerDialog(this, { _, year, month, dayOfMonth ->
                    val dateStr = "%04d-%02d-%02d".format(year, month + 1, dayOfMonth)
                    dateTextView.setText(dateStr)
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
            }
        }
        // handle pressing of back button
        onBackPressedDispatcher.addCallback(this, object: OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                // Save updated details and pass back to MainActivity
                val nameEditText: EditText = findViewById(R.id.locationName)
                val cityEditText: EditText = findViewById(R.id.locationCity)
                val dateEditText: EditText = findViewById(R.id.locationDate)
                val ratingBar: RatingBar = findViewById(R.id.locationRating)

                // input validation
                val name = nameEditText.text.toString().trim()
                val city = cityEditText.text.toString().trim()
                val date = dateEditText.text.toString().trim()

                if (name.isEmpty() || name.length < 6) {
                    Toast.makeText(this@LocationDetailActivity, "Name must be at least 6 characters.", Toast.LENGTH_SHORT).show()
                    return
                }
                if (city.isEmpty() || city.length < 6) {
                    Toast.makeText(this@LocationDetailActivity, "Location must be at least 6 characters.", Toast.LENGTH_SHORT).show()
                    return
                }
                if (!isValidDate(date)) {
                    Toast.makeText(
                        this@LocationDetailActivity,
                        "Date must be in yyyy-MM-dd format and valid.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val updatedLocation = location?.copy(
                    name = nameEditText.text.toString(),
                    cityStateCountry = cityEditText.text.toString(),
                    lastVisitDate = dateEditText.text.toString(),
                    rating = ratingBar.rating
                )

                val resultIntent = Intent()
                resultIntent.putExtra("updated_location", updatedLocation)
                setResult(RESULT_OK, resultIntent)
                finish()
            }
        })
    }

    // use for validating the date
    private fun isValidDate(dateStr: String): Boolean {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.isLenient = false
        return try {
            sdf.parse(dateStr)
            true
        } catch (e: Exception) {
            false
        }
    }
}
