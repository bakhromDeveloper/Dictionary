package uz.bakhrom.dictionary

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import uz.bakhrom.dictionary.databinding.ActivityMainBinding
import uz.bakhrom.dictionary.model.local.room.DictionaryDatabase
import uz.bakhrom.dictionary.presenter.adapter.WordAdapter
import uz.bakhrom.dictionary.utils.Speaker
import java.text.NumberFormat

/** The whole dictionary with search in both languages. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val wordDao by lazy { DictionaryDatabase.getInstance().wordDao() }
    private lateinit var speaker: Speaker

    private val adapter = WordAdapter(
        onClick = { startActivity(WordActivity.intent(this, it.id)) },
        onSpeak = { speaker.speak(it) },
        onFavorite = { word, position ->
            val updated = word.toggled()
            wordDao.updateFav(updated.id, updated.isFavourite ?: 0)
            adapter().replace(position, updated)
        },
    )

    // The adapter refers to itself in onFavorite; a getter keeps that legal during initialisation.
    private fun adapter(): WordAdapter = adapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        speaker = Speaker(this)

        binding.list.adapter = adapter
        binding.tvSubtitle.text = getString(R.string.subtitle, NumberFormat.getIntegerInstance().format(wordDao.count()))

        binding.edtSearch.doAfterTextChanged {
            load()
            binding.list.scrollToPosition(0)
        }
        binding.btnClear.setOnClickListener { binding.edtSearch.text.clear() }
        binding.btnFavorite.setOnClickListener { startActivity(Intent(this, FavoritesActivity::class.java)) }
        binding.btnInfo.setOnClickListener { startActivity(Intent(this, InfoActivity::class.java)) }
    }

    override fun onResume() {
        super.onResume()
        // Favorites may have changed on another screen.
        load()
    }

    private fun load() {
        val query = binding.edtSearch.text.toString().trim()
        val words = if (query.isEmpty()) wordDao.getAllWords() else wordDao.search(query)
        adapter.submit(words, query)
        binding.btnClear.isVisible = query.isNotEmpty()
        binding.emptyState.isVisible = words.isEmpty()
        binding.tvEmptyText.text = getString(R.string.nothing_found_text, query)
    }

    override fun onDestroy() {
        speaker.shutdown()
        super.onDestroy()
    }
}
