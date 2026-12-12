package uz.bakhrom.dictionary

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import uz.bakhrom.dictionary.databinding.ActivityWordBinding
import uz.bakhrom.dictionary.model.local.room.DictionaryDatabase
import uz.bakhrom.dictionary.model.local.room.entity.WordEntity
import uz.bakhrom.dictionary.presenter.adapter.WordAdapter
import uz.bakhrom.dictionary.utils.Speaker
import uz.bakhrom.dictionary.utils.countabilityLabel

/** One word: translation, transcription, pronunciation and similar words. */
class WordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWordBinding
    private val wordDao by lazy { DictionaryDatabase.getInstance().wordDao() }
    private lateinit var speaker: Speaker
    private lateinit var word: WordEntity

    private val adapter = WordAdapter(
        onClick = { startActivity(intent(this, it.id)) },
        onSpeak = { speaker.speak(it) },
        onFavorite = { item, position ->
            val updated = item.toggled()
            wordDao.updateFav(updated.id, updated.isFavourite ?: 0)
            similar().replace(position, updated)
        },
    )

    private fun similar(): WordAdapter = adapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val loaded = wordDao.getWord(intent.getIntExtra(EXTRA_ID, -1))
        if (loaded == null) {
            finish()
            return
        }
        word = loaded
        binding = ActivityWordBinding.inflate(layoutInflater)
        setContentView(binding.root)
        speaker = Speaker(this)

        val english = word.english.orEmpty()
        binding.txtWord.text = english
        binding.txtTranscript.text = word.transcript.orEmpty()
        binding.txtUzbek.text = word.uzbek.orEmpty()
        binding.txtType.text = word.type.orEmpty()
        binding.txtType.isVisible = !word.type.isNullOrBlank()
        binding.txtCountable.text = word.countable.orEmpty().countabilityLabel()
        binding.txtCountable.isVisible = !word.countable.isNullOrBlank()

        binding.recycler.adapter = adapter
        binding.btnBack.setOnClickListener { finish() }
        binding.btnAudio.setOnClickListener { speaker.speak(english) }
        binding.btnFavorite.setOnClickListener {
            word = word.toggled()
            wordDao.updateFav(word.id, word.isFavourite ?: 0)
            showFavorite()
        }
        showFavorite()
    }

    override fun onResume() {
        super.onResume()
        if (!::binding.isInitialized) return
        val items = wordDao.similar(word.english.orEmpty(), word.id)
        adapter.submit(items)
        binding.tvSimilar.isVisible = items.isNotEmpty()
    }

    private fun showFavorite() {
        val button = binding.btnFavorite as MaterialButton
        button.setIconResource(if (word.favorite) R.drawable.ic_star else R.drawable.ic_star_outline)
        button.iconTint = ColorStateList.valueOf(
            ContextCompat.getColor(this, if (word.favorite) R.color.star else R.color.text_secondary)
        )
        button.contentDescription = getString(if (word.favorite) R.string.remove_favorite else R.string.add_favorite)
    }

    override fun onDestroy() {
        if (::speaker.isInitialized) speaker.shutdown()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_ID = "word_id"

        fun intent(context: Context, wordId: Int): Intent =
            Intent(context, WordActivity::class.java).putExtra(EXTRA_ID, wordId)
    }
}
