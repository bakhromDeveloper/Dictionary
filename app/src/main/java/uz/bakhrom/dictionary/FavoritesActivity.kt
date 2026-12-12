package uz.bakhrom.dictionary

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import uz.bakhrom.dictionary.databinding.ActivityFavoritesBinding
import uz.bakhrom.dictionary.model.local.room.DictionaryDatabase
import uz.bakhrom.dictionary.presenter.adapter.WordAdapter
import uz.bakhrom.dictionary.utils.Speaker

/** Words marked with a star. */
class FavoritesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFavoritesBinding
    private val wordDao by lazy { DictionaryDatabase.getInstance().wordDao() }
    private lateinit var speaker: Speaker

    private val adapter = WordAdapter(
        onClick = { startActivity(WordActivity.intent(this, it.id)) },
        onSpeak = { speaker.speak(it) },
        onFavorite = { word, position ->
            wordDao.updateFav(word.id, 0)
            removed(position)
        },
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        speaker = Speaker(this)

        binding.list.adapter = adapter
        binding.btnBack.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        adapter.submit(wordDao.favorites())
        showCount()
    }

    private fun removed(position: Int) {
        adapter.removeAt(position)
        showCount()
    }

    private fun showCount() {
        val count = adapter.itemCount
        binding.tvCount.text = resources.getQuantityString(R.plurals.word_count, count, count)
        binding.tvCount.isVisible = count > 0
        binding.emptyState.isVisible = count == 0
    }

    override fun onDestroy() {
        speaker.shutdown()
        super.onDestroy()
    }
}
