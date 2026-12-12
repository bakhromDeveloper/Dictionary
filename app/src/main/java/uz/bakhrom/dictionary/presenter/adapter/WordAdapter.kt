package uz.bakhrom.dictionary.presenter.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.RecyclerView
import uz.bakhrom.dictionary.R
import uz.bakhrom.dictionary.databinding.ItemWordBinding
import uz.bakhrom.dictionary.model.local.room.entity.WordEntity
import uz.bakhrom.dictionary.utils.highlighted

class WordAdapter(
    private val onClick: (WordEntity) -> Unit,
    private val onSpeak: (String) -> Unit,
    private val onFavorite: (WordEntity, Int) -> Unit,
) : RecyclerView.Adapter<WordAdapter.Holder>() {

    private var items: MutableList<WordEntity> = mutableListOf()
    private var query = ""

    /** Replaces the whole list; [query] is highlighted in the rows. */
    fun submit(newItems: List<WordEntity>, query: String = "") {
        items = newItems.toMutableList()
        this.query = query
        notifyDataSetChanged()
    }

    fun replace(position: Int, item: WordEntity) {
        items[position] = item
        notifyItemChanged(position)
    }

    fun removeAt(position: Int) {
        items.removeAt(position)
        notifyItemRemoved(position)
    }

    override fun getItemCount() = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(ItemWordBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    inner class Holder(private val binding: ItemWordBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            binding.root.setOnClickListener { current()?.let(onClick) }
            binding.btnAudio.setOnClickListener { current()?.english?.let(onSpeak) }
            binding.btnFavorite.setOnClickListener { current()?.let { onFavorite(it, adapterPosition) } }
        }

        private fun current(): WordEntity? = items.getOrNull(adapterPosition)

        fun bind(item: WordEntity) = with(binding) {
            val context = root.context
            txtEng.text = item.english.orEmpty().highlighted(query, context)
            val meta = listOfNotNull(item.type, item.transcript).filter { it.isNotBlank() }.joinToString("  ·  ")
            txtMeta.text = meta
            txtMeta.isVisible = meta.isNotEmpty()
            txtUz.text = item.uzbek.orEmpty().highlighted(query, context)

            btnFavorite.setImageResource(if (item.favorite) R.drawable.ic_star else R.drawable.ic_star_outline)
            ImageViewCompat.setImageTintList(
                btnFavorite,
                ColorStateList.valueOf(
                    ContextCompat.getColor(context, if (item.favorite) R.color.star else R.color.text_secondary)
                ),
            )
            btnFavorite.contentDescription =
                context.getString(if (item.favorite) R.string.remove_favorite else R.string.add_favorite)
        }
    }
}
