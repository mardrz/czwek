package ml.adamsprogs.bimba.departures

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import ml.adamsprogs.bimba.databinding.ActivityDeparturesBinding

class DeparturesActivity : AppCompatActivity() {
	private var _binding: ActivityDeparturesBinding? = null

	private val binding get() = _binding!!
	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		_binding = ActivityDeparturesBinding.inflate(layoutInflater)
		setContentView(binding.root)

//		setSupportActionBar(binding.departuresAppBar)
//		supportActionBar?.title = "Półwiejska"
		binding.collapsingLayout.title = "Very long stop name that should span over multpile lines" // intent?.extras?.getString("name")
	}
}