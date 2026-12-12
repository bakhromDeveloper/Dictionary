package uz.bakhrom.dictionary.app

import android.app.Application
import uz.bakhrom.dictionary.model.local.room.DictionaryDatabase

class App:Application() {
    override fun onCreate() {
        super.onCreate()
        DictionaryDatabase.init(this)
    }
}