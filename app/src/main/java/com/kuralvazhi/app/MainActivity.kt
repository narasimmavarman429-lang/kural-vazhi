package com.kuralvazhi.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

// ---------- Colours (poster: deep navy + temple gold) ----------
private val Navy = Color(0xFF0A1628)
private val Panel = Color(0xFF12233D)
private val Gold = Color(0xFFF5A623)
private val Cream = Color(0xFFFFF3D6)
private val Muted = Color(0xFF9FB3C8)
private val ListenRed = Color(0xFFE53935)

// ---------- Place data: 5 places only, answers in Tamil ----------
private data class Place(
    val nameTa: String,
    val keywords: List<String>,
    val timing: String,
    val ticket: String,
    val reach: String,
    val foodStay: String,
    val story: String,
    val overview: String
)

private val places = listOf(
    Place(
        nameTa = "மதுரை",
        keywords = listOf("madurai", "meenakshi", "மதுரை", "மீனாட்சி"),
        timing = "மதுரை மீனாட்சி அம்மன் கோவில் காலை 5 மணி முதல் மதியம் 12:30 மணி வரை, மாலை 4 மணி முதல் இரவு 10 மணி வரை திறந்திருக்கும்.",
        ticket = "தரிசனம் இலவசம். சிறப்பு தரிசன டிக்கெட் 100 ரூபாய்.",
        reach = "மதுரை ஜங்ஷன் ரயில் நிலையத்திலிருந்து 2 கிலோமீட்டர் தூரம். மதுரை விமான நிலையம் 12 கிலோமீட்டர். டவுன் பஸ் மற்றும் ஆட்டோ எளிதில் கிடைக்கும்.",
        foodStay = "கோவில் அருகில் முருகன் இட்லி கடை, அம்மா மெஸ் போன்ற சாப்பாட்டு கடைகள் உள்ளன. தங்குவதற்கு கோவில் அருகில் பல லாட்ஜுகள் மற்றும் ஹோட்டல்கள் உள்ளன.",
        story = "மீனாட்சி கோவில் 2500 ஆண்டுகள் பழமையானது. இங்கு 14 கோபுரங்கள் உள்ளன. மீனாட்சி அம்மனும் சுந்தரேஸ்வரரும் இங்கு அருள்பாலிக்கிறார்கள்.",
        overview = "மதுரை மீனாட்சி அம்மன் கோவில் காலை 5 மணி முதல் மதியம் 12:30 மணி வரை, மாலை 4 மணி முதல் இரவு 10 மணி வரை திறந்திருக்கும். தரிசனம் இலவசம். ரயில் நிலையத்திலிருந்து 2 கிலோமீட்டர் தூரம். கோவில் அருகில் சாப்பாடு, தங்கும் வசதிகள் உள்ளன."
    ),
    Place(
        nameTa = "ராமேஸ்வரம்",
        keywords = listOf("rameswaram", "rameshwaram", "ராமேஸ்வரம்", "ராமேஸ்வரம்"),
        timing = "ராமேஸ்வரம் ராமநாதசுவாமி கோவில் காலை 5 மணி முதல் மதியம் 1 மணி வரை, மாலை 3 மணி முதல் இரவு 9 மணி வரை திறந்திருக்கும்.",
        ticket = "தரிசனம் இலவசம். சிறப்பு தரிசனம் 50 ரூபாய் முதல் கிடைக்கும்.",
        reach = "ராமேஸ்வரம் ரயில் நிலையம் ஊருக்குள் உள்ளது. பாம்பன் பாலம் வழியாக ரயில், பஸ் வரும். மதுரையிலிருந்து 170 கிலோமீட்டர்.",
        foodStay = "கோவில் அருகில் சைவ சாப்பாடு கடைகள் உள்ளன. தங்குவதற்கு டிடிசி ஹோட்டல், தனியார் லாட்ஜுகள் உள்ளன.",
        story = "ராமேஸ்வரம் இந்தியாவின் முக்கிய புனித தலங்களில் ஒன்று. இங்கு ராமர் சிவனை வழிபட்டதாக நம்பப்படுகிறது. கோவிலின் நீண்ட தாழ்வாரம் உலகப் புகழ் பெற்றது.",
        overview = "ராமேஸ்வரம் ராமநாதசுவாமி கோவில் காலை 5 மணி முதல் மதியம் 1 மணி வரை, மாலை 3 மணி முதல் இரவு 9 மணி வரை திறந்திருக்கும். தரிசனம் இலவசம். பாம்பன் பாலம் வழியாக ரயில், பஸ் வரும்."
    ),
    Place(
        nameTa = "தஞ்சாவூர்",
        keywords = listOf("thanjavur", "தஞ்சாவூர்", "பெரிய கோவில்", "periya kovil", "brihadeeswara"),
        timing = "தஞ்சாவூர் பெரிய கோவில் காலை 6 மணி முதல் மதியம் 12 மணி வரை, மாலை 4 மணி முதல் இரவு 8:30 மணி வரை திறந்திருக்கும்.",
        ticket = "நுழைவு இலவசம். கோவிலைச் சுற்றிப் பார்க்க கட்டணம் இல்லை.",
        reach = "தஞ்சாவூர் ரயில் நிலையத்திலிருந்து 2 கிலோமீட்டர். திருச்சியிலிருந்து 55 கிலோமீட்டர். பஸ், ஆட்டோ எளிதில் கிடைக்கும்.",
        foodStay = "கோவில் அருகில் சாப்பாட்டு கடைகள் உள்ளன. தங்குவதற்கு தஞ்சாவூர் நகரில் ஹோட்டல்கள் உள்ளன.",
        story = "பெரிய கோவிலை ராஜராஜ சோழன் கி.பி. 1010-ல் கட்டினார். இது யுனெஸ்கோ உலக பாரம்பரிய தளம். கோவிலின் கோபுரம் 66 மீட்டர் உயரம்.",
        overview = "தஞ்சாவூர் பெரிய கோவில் காலை 6 மணி முதல் மதியம் 12 மணி வரை, மாலை 4 மணி முதல் இரவு 8:30 மணி வரை திறந்திருக்கும். நுழைவு இலவசம். ராஜராஜ சோழன் கட்டிய யுனெஸ்கோ உலக பாரம்பரிய தளம் இது."
    ),
    Place(
        nameTa = "காஞ்சிபுரம்",
        keywords = listOf("kanchipuram", "காஞ்சிபுரம்", "kanchi", "காஞ்சி", "kamakshi", "காமாட்சி"),
        timing = "காஞ்சிபுரம் காமாட்சி அம்மன் கோவில் காலை 5:30 மணி முதல் மதியம் 12 மணி வரை, மாலை 4 மணி முதல் இரவு 8:30 மணி வரை திறந்திருக்கும்.",
        ticket = "தரிசனம் இலவசம்.",
        reach = "சென்னையிலிருந்து 75 கிலோமீட்டர். பஸ், ரயில் வசதி உள்ளது. காஞ்சிபுரம் ரயில் நிலையத்திலிருந்து கோவில் 2 கிலோமீட்டர்.",
        foodStay = "கோவில் அருகில் சாப்பாட்டு கடைகள் உள்ளன. பட்டு சேலை வாங்க காஞ்சிபுரம் புகழ் பெற்றது. தங்குவதற்கு லாட்ஜுகள் உள்ளன.",
        story = "காஞ்சிபுரம் ஆயிரம் கோவில்களின் நகரம். காமாட்சி அம்மன், ஏகாம்பரேஸ்வரர் கோவில்கள் புகழ் பெற்றவை. காஞ்சி பட்டு சேலை உலகப் புகழ் பெற்றது.",
        overview = "காஞ்சிபுரம் காமாட்சி அம்மன் கோவில் காலை 5:30 மணி முதல் மதியம் 12 மணி வரை, மாலை 4 மணி முதல் இரவு 8:30 மணி வரை திறந்திருக்கும். தரிசனம் இலவசம். சென்னையிலிருந்து 75 கிலோமீட்டர்."
    ),
    Place(
        nameTa = "ஊட்டி",
        keywords = listOf("ooty", "ஊட்டி", "ootacamund", "உதகமண்டலம்"),
        timing = "ஊட்டியைப் பார்க்க சிறந்த நேரம் அக்டோபர் முதல் ஜூன் வரை. தாவரவியல் பூங்கா காலை 7 மணி முதல் மாலை 6:30 மணி வரை திறந்திருக்கும்.",
        ticket = "தாவரவியல் பூங்கா நுழைவு கட்டணம் 50 ரூபாய். ஊட்டி ஏரி படகு சவாரி 200 ரூபாய் முதல்.",
        reach = "மேட்டுப்பாளையத்திலிருந்து மலை ரயில் (டாய் டிரெயின்) ஊட்டிக்கு வரும். கோயம்புத்தூரிலிருந்து பஸ் 3 மணி நேரம்.",
        foodStay = "ஊட்டியில் சாப்பாட்டு கடைகள், ஹோட்டல்கள் நிறைய உள்ளன. தங்குவதற்கு ஹோட்டல், ரிசார்ட், ஹோம்ஸ்டே வசதிகள் உள்ளன.",
        story = "ஊட்டி நீலகிரி மலையில் உள்ள குளிர் பிரதேசம். ஆங்கிலேயர் காலத்தில் உருவான ஊர். தேயிலைத் தோட்டங்கள், ஊட்டி ஏரி, தாவரவியல் பூங்கா புகழ் பெற்றவை.",
        overview = "ஊட்டி நீலகிரி மலையில் உள்ள குளிர் பிரதேசம். பார்க்க சிறந்த நேரம் அக்டோபர் முதல் ஜூன் வரை. மேட்டுப்பாளையத்திலிருந்து மலை ரயிலில் வரலாம். தாவரவியல் பூங்கா, ஊட்டி ஏரி புகழ் பெற்றவை."
    )
)

// ---------- Answer matching: place + question type ----------
private fun findPlace(question: String): Place? {
    val q = question.lowercase(Locale.ROOT)
    return places.firstOrNull { place ->
        place.keywords.any { k -> q.contains(k.lowercase(Locale.ROOT)) }
    }
}

private fun answerFor(question: String): String {
    val place = findPlace(question)
        ?: return "அந்த இடம் பற்றி எனக்கு தெரியாது. மதுரை, ராமேஸ்வரம், தஞ்சாவூர், காஞ்சிபுரம், ஊட்டி — இந்த ஐந்து இடங்களைப் பற்றி கேளுங்கள்."
    val q = question.lowercase(Locale.ROOT)
    return when {
        listOf("timing", "நேரம்", "தரிசனம்", "darshan", "எத்தனை மணி", "எப்போ", "திறந்து", "open")
            .any { q.contains(it) } -> place.timing
        listOf("ticket", "டிக்கெட்", "price", "விலை", "கட்டணம்", "எவ்வளவு", "entry")
            .any { q.contains(it) } -> place.ticket
        listOf("reach", "போக", "bus", "பஸ்", "train", "ரயில்", "எப்படி", "வழி", "route", "பயணம்")
            .any { q.contains(it) } -> place.reach
        listOf("food", "சாப்பாடு", "சாப்பிட", "stay", "room", "ரூம்", "தங்க", "hotel", "ஹோட்டல்", "lodge")
            .any { q.contains(it) } -> place.foodStay
        listOf("story", "கதை", "history", "வரலாறு", "பழமை", "பத்தி", "about")
            .any { q.contains(it) } -> place.story
        else -> place.overview
    }
}

private enum class ListenMode { QUESTION, CONFIRM, FOLLOWUP }

class MainActivity : ComponentActivity() {

    private var tts: TextToSpeech? = null
    private var recognizer: SpeechRecognizer? = null
    private var onTtsDone: (() -> Unit)? = null
    private val mainHandler = Handler(Looper.getMainLooper())

    // UI state
    private var statusText by mutableStateOf("தயார்")
    private var heardText by mutableStateOf("")
    private var answerText by mutableStateOf("")
    private var isListening by mutableStateOf(false)
    private var listenMode = ListenMode.QUESTION
    private var pendingQuestion = ""
    private var audioGranted by mutableStateOf(false)

    private val requestAudio = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        audioGranted = granted
        if (granted) {
            startListening(ListenMode.QUESTION)
        } else {
            Toast.makeText(
                this,
                "Mic permission தேவை. Settings-ல் அனுமதி கொடுங்கள்.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audioGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        // Text-to-Speech in Tamil
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val ta = Locale("ta", "IN")
                val result = tts?.setLanguage(ta)
                if (result == TextToSpeech.LANG_MISSING_DATA ||
                    result == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    mainHandler.post {
                        Toast.makeText(
                            this,
                            "Tamil voice இந்த phone-ல் இல்லை. Google TTS Tamil install செய்யுங்கள்.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    speak("வணக்கம்! நான் உங்க tourist guide. எதைப் பத்தி தெரியணும்?") {}
                }
            }
        }
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                mainHandler.post { onTtsDone?.invoke(); onTtsDone = null }
            }

            override fun onError(utteranceId: String?) {
                mainHandler.post { onTtsDone?.invoke(); onTtsDone = null }
            }
        })

        // Speech recognition (Tamil, ta-IN)
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this)
            recognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    isListening = false
                }

                override fun onError(error: Int) {
                    isListening = false
                    statusText = "கேட்கவில்லை. Mic-ஐ தட்டி மீண்டும் சொல்லுங்கள்."
                }

                override fun onResults(results: Bundle?) {
                    isListening = false
                    val heard = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull().orEmpty()
                    if (heard.isBlank()) {
                        statusText = "கேட்கவில்லை. Mic-ஐ தட்டி மீண்டும் சொல்லுங்கள்."
                        return
                    }
                    handleHeard(heard)
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        setContent { KuralVazhiScreen() }
    }

    private fun speak(text: String, onDone: () -> Unit) {
        val engine = tts
        if (engine == null) {
            onDone()
            return
        }
        onTtsDone = onDone
        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "kuralvazhi")
    }

    private fun startListening(mode: ListenMode) {
        if (!audioGranted) {
            requestAudio.launch(Manifest.permission.RECORD_AUDIO)
            return
        }
        val r = recognizer
        if (r == null) {
            Toast.makeText(
                this,
                "Speech recognition இந்த phone-ல் இல்லை.",
                Toast.LENGTH_LONG
            ).show()
            return
        }
        listenMode = mode
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ta-IN")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        tts?.stop()
        isListening = true
        statusText = when (mode) {
            ListenMode.QUESTION -> "கேட்கிறேன்... தமிழில் சொல்லுங்கள்"
            ListenMode.CONFIRM -> "கேட்கிறேன்... ஆமா / இல்லை சொல்லுங்கள்"
            ListenMode.FOLLOWUP -> "கேட்கிறேன்... வேறு கேள்வி உண்டா?"
        }
        r.cancel()
        try {
            r.startListening(intent)
        } catch (e: Exception) {
            isListening = false
            statusText = "Mic தொடங்கவில்லை. மீண்டும் தட்டுங்கள்."
        }
    }

    private fun handleHeard(heard: String) {
        heardText = heard
        when (listenMode) {
            ListenMode.QUESTION -> {
                pendingQuestion = heard
                statusText = "பதில் சொல்கிறேன்..."
                speak("நீங்க இதை கேட்டீங்களா? $heard") {
                    startListening(ListenMode.CONFIRM)
                }
            }
            ListenMode.CONFIRM -> {
                val h = heard.lowercase(Locale.ROOT)
                if (h.contains("ஆமா") || h.contains("ஆம்") || h.contains("yes") ||
                    h.contains("aama") || h.contains("சரி")
                ) {
                    val answer = answerFor(pendingQuestion)
                    answerText = answer
                    statusText = "பதில் சொல்கிறேன்..."
                    speak(answer) {
                        speak("வேற எதாச்சும் தெரியணுமா?") {
                            startListening(ListenMode.FOLLOWUP)
                        }
                    }
                } else {
                    statusText = "சரி, மீண்டும் கேளுங்கள்"
                    speak("சரி, மீண்டும் கேளுங்கள்") {
                        startListening(ListenMode.QUESTION)
                    }
                }
            }
            ListenMode.FOLLOWUP -> {
                val h = heard.lowercase(Locale.ROOT)
                if (h.contains("போதும்") || h.contains("podhum") ||
                    h.contains("வேண்டாம்") || h.contains("no") || h.contains("இல்லை")
                ) {
                    statusText = "நன்றி! நல்ல பயணம்!"
                    speak("நன்றி! நல்ல பயணம்!") { statusText = "தயார்" }
                } else {
                    pendingQuestion = heard
                    statusText = "பதில் சொல்கிறேன்..."
                    speak("நீங்க இதை கேட்டீங்களா? $heard") {
                        startListening(ListenMode.CONFIRM)
                    }
                }
            }
        }
    }

    private fun askAboutPlace(place: Place) {
        pendingQuestion = place.nameTa
        heardText = place.nameTa + " பற்றி சொல்லுங்கள்"
        val answer = place.overview
        answerText = answer
        statusText = "பதில் சொல்கிறேன்..."
        speak(answer) {
            speak("வேற எதாச்சும் தெரியணுமா?") {
                startListening(ListenMode.FOLLOWUP)
            }
        }
    }

    override fun onDestroy() {
        recognizer?.destroy()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    // ---------- UI ----------
    @Composable
    private fun KuralVazhiScreen() {
        val scrollState = rememberScrollState()
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Navy
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "குரல் வழி",
                    color = Gold,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Voice-First Tamil Tourist Guide",
                    color = Muted,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(20.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = statusText,
                        color = Cream,
                        fontSize = 20.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                if (heardText.isNotBlank()) {
                    Text("நீங்கள் கேட்டது:", color = Muted, fontSize = 15.sp)
                    Text(
                        heardText,
                        color = Cream,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Big mic button
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(
                            if (isListening) ListenRed else Gold,
                            shape = CircleShape
                        )
                        .clickable { startListening(ListenMode.QUESTION) },
                    contentAlignment = Alignment.Center
                ) {
                    MicIcon()
                }
                Text(
                    text = if (isListening) "கேட்கிறேன்..."
                    else "Mic-ஐ தட்டி, தமிழில் கேளுங்கள்",
                    color = Muted,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Spacer(modifier = Modifier.height(20.dp))

                if (answerText.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = answerText,
                            color = Cream,
                            fontSize = 22.sp,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }

                Text(
                    "இந்த இடங்களைப் பற்றி கேளுங்கள்:",
                    color = Muted,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    places.forEach { place ->
                        Button(
                            onClick = { askAboutPlace(place) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Panel,
                                contentColor = Gold
                            ),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(place.nameTa, fontSize = 16.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    @Composable
    private fun MicIcon() {
        Canvas(modifier = Modifier.size(64.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val stroke = w * 0.08f
            // Mic head
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(cx - w * 0.2f, h * 0.05f),
                size = Size(w * 0.4f, h * 0.55f),
                cornerRadius = CornerRadius(w * 0.2f, w * 0.2f)
            )
            // Holder arc (bottom half)
            drawArc(
                color = Color.White,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - w * 0.38f, h * 0.32f),
                size = Size(w * 0.76f, h * 0.5f),
                style = Stroke(width = stroke)
            )
            // Stand
            drawLine(
                color = Color.White,
                start = Offset(cx, h * 0.82f),
                end = Offset(cx, h * 0.9f),
                strokeWidth = stroke
            )
            // Base
            drawLine(
                color = Color.White,
                start = Offset(cx - w * 0.22f, h * 0.9f),
                end = Offset(cx + w * 0.22f, h * 0.9f),
                strokeWidth = stroke
            )
        }
    }
}
