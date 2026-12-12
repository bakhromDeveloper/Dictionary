package uz.bakhrom.dictionary

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import uz.bakhrom.dictionary.databinding.ActivityInfoBinding
import uz.bakhrom.dictionary.model.local.room.DictionaryDatabase
import java.text.NumberFormat

class InfoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInfoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.apply {
            tvVersion.text = getString(R.string.version, packageManager.getPackageInfo(packageName, 0).versionName)
            val words = DictionaryDatabase.getInstance().wordDao().count()
            tvAbout.text = getString(R.string.about_text, NumberFormat.getIntegerInstance().format(words))

            btnBack.setOnClickListener { finish() }
            btnShare.setOnClickListener { share() }
            btnMyTelegram.setOnClickListener { open("https://t.me/bakhrom_primqulov") }
            btnMyGithub.setOnClickListener { open("https://github.com/bakhromDeveloper") }
            btnGitaTelegram.setOnClickListener { open("https://t.me/gitauz") }
            btnGitaInstagram.setOnClickListener { open("https://www.instagram.com/gita.uzofficial") }
            btnGitaYoutube.setOnClickListener { open("https://www.youtube.com/channel/UCjegZuzSYR4Ew5NDirQk_mg") }
        }
    }

    private fun share() {
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, "https://github.com/bakhromDeveloper/Dictionary")
        startActivity(Intent.createChooser(send, null))
    }

    private fun open(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            // No browser or matching app installed: nothing to open.
        }
    }
}
