package se.stadius.app.features.record

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import kotlinx.coroutines.*
import se.stadius.app.R
import se.stadius.app.service.StadiusServices

class RecordBookActivity : AppCompatActivity() {

    @OptIn(DelicateCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_record_book)
        titleTextField = findViewById(R.id.titleTextField)
        descriptionTextField = findViewById(R.id.descriptionTextField)
        uploadTextFileButton = findViewById(R.id.uploadTextFileButton)
        submitButton = findViewById(R.id.submitButton)
        submitButton!!.setOnClickListener {
            GlobalScope.launch {
                requestAudioBookGeneration()
            }
        }
    }
    private var titleTextField : EditText? = null
    private var descriptionTextField : EditText? = null
    private var uploadTextFileButton : Button? = null
    private var submitButton : Button? = null

    private suspend fun requestAudioBookGeneration(
    ) {
        val stadiusService = StadiusServices.show(this)

        val audiobook = stadiusService.generateAudiobook(
            name = titleTextField!!.text.toString(),
            description = descriptionTextField!!.text.toString(),
            text = "",
            language = "sv"
        )

    }
}
