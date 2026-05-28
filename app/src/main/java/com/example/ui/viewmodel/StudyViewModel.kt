package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.Flashcard
import com.example.data.api.QuizQuestion
import com.example.data.model.PlannerTask
import com.example.data.model.SavedNote
import com.example.data.model.UserVaultItem
import com.example.data.repository.StudyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class StudyViewModel(
    application: Application,
    private val repository: StudyRepository
) : AndroidViewModel(application) {

    private val sharedPrefs = application.getSharedPreferences("studyaipro_prefs", Context.MODE_PRIVATE)

    // Persistent statistics
    val notesGeneratedCount = MutableStateFlow(sharedPrefs.getInt("notes_generated_count", 0))
    val filesScannedCount = MutableStateFlow(sharedPrefs.getInt("files_scanned_count", 0))

    // Local DB Observables
    val savedNotes: StateFlow<List<SavedNote>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val plannerTasks: StateFlow<List<PlannerTask>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val vaultItems: StateFlow<List<UserVaultItem>> = repository.allVaultItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // App Navigation State
    val currentScreen = MutableStateFlow("splash")

    // --- Notes Maker States ---
    val inputText = MutableStateFlow("")
    val currentLanguage = MutableStateFlow("hi") // hi, en, hinglish
    val currentMode = MutableStateFlow("text") // text, image, pdf

    // Image/Photo Selection States
    val imgB64 = MutableStateFlow<String?>(null)
    val imgMimeType = MutableStateFlow<String?>(null)
    val imgName = MutableStateFlow<String?>(null)
    val imgSize = MutableStateFlow<String?>(null)
    val imgExtractedText = MutableStateFlow<String?>(null)
    val isOcrLoading = MutableStateFlow(false)

    // PDF Selection States
    val pdfB64 = MutableStateFlow<String?>(null)
    val pdfName = MutableStateFlow<String?>(null)
    val pdfSize = MutableStateFlow<String?>(null)
    val pdfExtractedText = MutableStateFlow<String?>(null)
    val isPdfLoading = MutableStateFlow(false)

    // Generated Output States
    val isGenerating = MutableStateFlow(false)
    val generatedNotes = MutableStateFlow<List<String>>(emptyList())
    val generatedSummary = MutableStateFlow("")
    val showingOutput = MutableStateFlow(false)

    // --- Quiz States ---
    val numQuizQuestions = MutableStateFlow(5)
    val quizSource = MutableStateFlow("current") // current, saved, custom
    val quizCustomText = MutableStateFlow("")
    val isQuizGenerating = MutableStateFlow(false)
    val quizQuestions = MutableStateFlow<List<QuizQuestion>>(emptyList())
    val currentQuizIndex = MutableStateFlow(0)
    val quizScore = MutableStateFlow(0)
    val selectedOption = MutableStateFlow<Int?>(null)
    val isQuizAnswered = MutableStateFlow(false)
    val showQuizResult = MutableStateFlow(false)

    // --- Flashcard States ---
    val flashcardSource = MutableStateFlow("current") // current, saved
    val isFlashcardsGenerating = MutableStateFlow(false)
    val flashcards = MutableStateFlow<List<Flashcard>>(emptyList())
    val currentFlashcardIndex = MutableStateFlow(0)

    // --- Translation States ---
    val targetLanguage = MutableStateFlow("Hindi")
    val isTranslating = MutableStateFlow(false)
    val translatedText = MutableStateFlow("")
    val showTranslationOutput = MutableStateFlow(false)

    // --- Study Planner States ---
    val selectedCalendarMonth = MutableStateFlow(Calendar.getInstance())
    val selectedDateString = MutableStateFlow(SimpleDateFormat("EEE MMM dd yyyy", Locale.US).format(Date()))

    // Toast and Banner Alert State
    val toastMessage = MutableStateFlow<String?>(null)

    // --- Actions ---

    fun showToast(message: String) {
        toastMessage.value = message
    }

    fun clearToast() {
        toastMessage.value = null
    }

    fun updateGeneratedCount(incrementGen: Int = 0, incrementFiles: Int = 0) {
        if (incrementGen > 0) {
            val newCount = notesGeneratedCount.value + incrementGen
            notesGeneratedCount.value = newCount
            sharedPrefs.edit().putInt("notes_generated_count", newCount).apply()
        }
        if (incrementFiles > 0) {
            val newCount = filesScannedCount.value + incrementFiles
            filesScannedCount.value = newCount
            sharedPrefs.edit().putInt("files_scanned_count", newCount).apply()
        }
    }

    // --- Database Operations ---

    fun saveCurrentNotes(customTitle: String? = null) {
        val notes = generatedNotes.value
        val summary = generatedSummary.value
        if (notes.isEmpty()) {
            showToast("कोई notes नहीं है सहेजने के लिए!")
            return
        }
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
            val titleText = customTitle ?: when (currentMode.value) {
                "text" -> inputText.value.trim().split('\n').firstOrNull()?.take(50) ?: "Text Notes"
                "image" -> imgName.value ?: "Photo Notes"
                else -> pdfName.value ?: "PDF Notes"
            }
            val note = SavedNote(
                title = titleText,
                notes = notes,
                summary = summary,
                date = dateStr,
                lang = currentLanguage.value,
                source = currentMode.value
            )
            repository.saveNote(note)
            showToast("💾 Notes सहेज लिए गए!")
        }
    }

    fun deleteSavedNote(note: SavedNote) {
        viewModelScope.launch {
            repository.deleteNote(note)
            showToast("🗑️ Notes हटा दिए गए!")
        }
    }

    fun clearAllSavedNotes() {
        viewModelScope.launch {
            repository.deleteAllNotes()
            showToast("🗑️ सभी Notes हटा दिए गए!")
        }
    }

    // --- Vault Operations ---

    fun saveVaultText(title: String, text: String) {
        if (title.trim().isEmpty() || text.trim().isEmpty()) {
            showToast("कृपया शीर्षक और संदेश दोनों दर्ज करें!")
            return
        }
        viewModelScope.launch {
            val item = UserVaultItem(
                title = title.trim(),
                type = "text",
                textContent = text.trim()
            )
            repository.saveVaultItem(item)
            showToast("💾 टेक्स्ट नोट तिजोरी में सहेजा गया!")
        }
    }

    fun saveVaultMedia(title: String, base64: String, mimeType: String, fileName: String, fileSize: String) {
        viewModelScope.launch {
            val typeStr = if (mimeType.startsWith("image/")) "image" else "file"
            val item = UserVaultItem(
                title = if (title.trim().isNotEmpty()) title.trim() else fileName,
                type = typeStr,
                fileBase64 = base64,
                fileName = fileName,
                mimeType = mimeType,
                fileSize = fileSize
            )
            repository.saveVaultItem(item)
            showToast("💾 ${if (typeStr == "image") "फोटो" else "फ़ाइल"} तिजोरी में सहेजा गया!")
        }
    }

    fun deleteVaultItem(item: UserVaultItem) {
        viewModelScope.launch {
            repository.deleteVaultItem(item)
            showToast("🗑️ आइटम तिजोरी से हटा दिया गया!")
        }
    }

    fun clearAllVaultItems() {
        viewModelScope.launch {
            repository.deleteAllVaultItems()
            showToast("🗑️ तिजोरी के सभी आइटम हटा दिए गए!")
        }
    }

    // --- Core AI Operations ---

    fun triggerGenerateNotes() {
        viewModelScope.launch {
            val mode = currentMode.value
            val lang = currentLanguage.value

            val langInstruction = when (lang) {
                "hi" -> "सभी notes और summary ONLY Hindi में।"
                "en" -> "ONLY in English."
                else -> "Hinglish — Hindi+English mix।"
            }

            val prompt = """
                You are a smart study assistant. Analyze the content and:
                1. Extract 5-8 KEY NOTES. Each: 1-2 sentences max.
                2. Write SHORT SUMMARY (3-4 sentences).
                $langInstruction
                
                Respond ONLY in structured JSON (no markdown):
                {
                  "notes": ["note1", "note2", ...],
                  "summary": "summary"
                }
            """.trimIndent()

            isGenerating.value = true
            showingOutput.value = false

            try {
                val res = when (mode) {
                    "text" -> {
                        val txt = inputText.value.trim()
                        if (txt.length < 10) {
                            showToast("कृपया कम से कम 10 शब्द डालें!")
                            isGenerating.value = false
                            return@launch
                        }
                        repository.generateNotes(prompt + "\n\nTEXT:\n\"\"\"" + txt + "\"\"\"", null, null)
                    }
                    "image" -> {
                        val base64 = imgB64.value
                        val mime = imgMimeType.value
                        if (base64.isNullOrEmpty() || mime.isNullOrEmpty()) {
                            showToast("कृपया एक फोटो अपलोड करें!")
                            isGenerating.value = false
                            return@launch
                        }
                        repository.generateNotes(prompt + "\n\nAnalyze all content in this image.", base64, mime)
                    }
                    else -> {
                        val base64 = pdfB64.value
                        val pdfTxt = pdfExtractedText.value
                        if (base64.isNullOrEmpty()) {
                            showToast("कृपया एक PDF फ़ाइल अपलोड करें!")
                            isGenerating.value = false
                            return@launch
                        }
                        if (!pdfTxt.isNullOrEmpty()) {
                            repository.generateNotes(prompt + "\n\nPDF content:\n\"\"\"" + pdfTxt + "\"\"\"", null, null)
                        } else {
                            repository.generateNotes(prompt + "\n\nAnalyze all content in this PDF.", base64, "application/pdf")
                        }
                    }
                }

                generatedNotes.value = res.notes
                generatedSummary.value = res.summary
                showingOutput.value = true
                updateGeneratedCount(incrementGen = 1, incrementFiles = if (mode != "text") 1 else 0)
                showToast("✨ Notes तैयार हैं!")
            } catch (e: Exception) {
                showToast("त्रुटि: ${e.localizedMessage ?: "Network Error"}")
                e.printStackTrace()
            } finally {
                isGenerating.value = false
            }
        }
    }

    fun triggerGenerateQuiz() {
        viewModelScope.launch {
            val source = quizSource.value
            val content = when (source) {
                "current" -> generatedNotes.value.joinToString("\n")
                "saved" -> savedNotes.value.firstOrNull()?.notes?.joinToString("\n") ?: ""
                else -> quizCustomText.value.trim()
            }

            if (content.isEmpty()) {
                showToast("क्विज़ बनाने के लिए कोई सामग्री उपलब्ध नहीं है!")
                return@launch
            }

            isQuizGenerating.value = true
            showQuizResult.value = false
            quizQuestions.value = emptyList()

            try {
                val res = repository.generateQuiz(content, numQuizQuestions.value)
                quizQuestions.value = res.questions
                currentQuizIndex.value = 0
                quizScore.value = 0
                selectedOption.value = null
                isQuizAnswered.value = false
                showQuizResult.value = false
            } catch (e: Exception) {
                showToast("क्विज़ लोड करने में विफलता: ${e.localizedMessage}")
                e.printStackTrace()
            } finally {
                isQuizGenerating.value = false
            }
        }
    }

    fun answerQuizQuestion(selectedIdx: Int, correctIdx: Int) {
        if (isQuizAnswered.value) return
        selectedOption.value = selectedIdx
        isQuizAnswered.value = true
        if (selectedIdx == correctIdx) {
            quizScore.value += 1
        }
    }

    fun nextQuizQuestion() {
        val nextIdx = currentQuizIndex.value + 1
        if (nextIdx >= quizQuestions.value.size) {
            showQuizResult.value = true
        } else {
            currentQuizIndex.value = nextIdx
            selectedOption.value = null
            isQuizAnswered.value = false
        }
    }

    fun triggerGenerateFlashcards() {
        viewModelScope.launch {
            val source = flashcardSource.value
            val notesContent = when (source) {
                "current" -> generatedNotes.value.joinToString("\n")
                else -> savedNotes.value.firstOrNull()?.notes?.joinToString("\n") ?: ""
            }

            if (notesContent.isEmpty()) {
                showToast("Flashcards बनाने के लिए कोई सामग्री उपलब्ध नहीं है!")
                return@launch
            }

            isFlashcardsGenerating.value = true
            flashcards.value = emptyList()
            currentFlashcardIndex.value = 0

            try {
                val res = repository.generateFlashcards(notesContent)
                flashcards.value = res.cards
                currentFlashcardIndex.value = 0
            } catch (e: Exception) {
                showToast("Flashcards बनाने में विफलता: ${e.localizedMessage}")
                e.printStackTrace()
            } finally {
                isFlashcardsGenerating.value = false
            }
        }
    }

    fun triggerTranslateNotes() {
        viewModelScope.launch {
            val notesContent = generatedNotes.value.joinToString("\n")
            val summary = generatedSummary.value
            val contentToTranslate = "NOTES:\n$notesContent\n\nSUMMARY:\n$summary"

            if (notesContent.isEmpty()) {
                showToast("पहले कोई पाठ तैयार करें!")
                return@launch
            }

            isTranslating.value = true
            translatedText.value = ""
            showTranslationOutput.value = false

            try {
                val res = repository.translateNotes(contentToTranslate, targetLanguage.value)
                translatedText.value = res
                showTranslationOutput.value = true
                showToast("🌐 अनुवाद पूरा हुआ!")
            } catch (e: Exception) {
                showToast("अनुवाद विफलता: ${e.localizedMessage}")
                e.printStackTrace()
            } finally {
                isTranslating.value = false
            }
        }
    }

    // --- Study Planner Operations ---

    fun savePlannerTask(text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch {
            val task = PlannerTask(
                dateString = selectedDateString.value,
                text = text.trim()
            )
            repository.saveTask(task)
            showToast("📅 टास्क सहेजा गया!")
        }
    }

    fun togglePlannerTask(task: PlannerTask) {
        viewModelScope.launch {
            val updatedTask = task.copy(isCompleted = !task.isCompleted)
            repository.updateTask(updatedTask)
        }
    }

    fun deletePlannerTask(task: PlannerTask) {
        viewModelScope.launch {
            repository.deleteTask(task)
            showToast("📅 टास्क हटा दिया गया!")
        }
    }
}

class StudyViewModelFactory(
    private val application: Application,
    private val repository: StudyRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudyViewModel::class.java)) {
            return StudyViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
