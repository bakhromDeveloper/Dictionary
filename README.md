# Dictionary

An offline English–Uzbek dictionary for Android with 14,906 words, transcription and pronunciation. The words ship inside the app as a prepackaged SQLite database, so it works without any network connection.

- **Package:** `uz.bakhrom.dictionary`
- **Min SDK:** 24 (Android 7.0) · **Target SDK:** 34

## Screenshots

| Words | Search | Word | Search in Uzbek | Favorites | Dark theme |
| --- | --- | --- | --- | --- | --- |
| ![Word list](screenshots/words.png) | ![Search](screenshots/search.png) | ![Word page](screenshots/word.png) | ![Search in Uzbek](screenshots/search-uzbek.png) | ![Favorites](screenshots/favorites.png) | ![Dark theme](screenshots/words-dark.png) |

## Features

**Word list**
- Every row shows the English word, its part of speech, transcription and the Uzbek translation
- Listen to the pronunciation and star a word right from the list

**Search**
- Works in both directions: type the beginning of an English word *or* of an Uzbek translation
- English matches come first; the matching part is highlighted
- "Nothing found" state and a button to clear the query

**Word page**
- The word in large type with transcription and a pronunciation button (system text-to-speech, US English)
- Part of speech and countability shown as readable labels (`[ C or U ]` → "countable or uncountable")
- Uzbek translation, selectable for copying
- Similar words: other meanings of the same word and the words that start with it

**Favorites**
- Starred words in alphabetical order with a counter; un-starring removes the word from the list
- The star is stored in the database, so favorites survive restarts

**Look**
- Material 3 with a custom palette
- Light and dark themes that follow the system setting

**About screen**
- App version, number of words, the author's Telegram and GitHub, links to GITA Academy, share button

## Tech stack

- Kotlin, View Binding, XML layouts
- Room with a prepackaged database (`createFromAsset`)
- RecyclerView
- `TextToSpeech` for pronunciation
- Material Components (Material 3)

## Project structure

```
uz.bakhrom.dictionary
├── MainActivity          Word list and search
├── WordActivity          One word: translation, pronunciation, similar words
├── FavoritesActivity     Starred words
├── InfoActivity          About screen
├── app/                  Application class (opens the database)
├── model/local/room/     DictionaryDatabase, WordDao, WordEntity
├── presenter/adapter/    WordAdapter
└── utils/                Speaker (text-to-speech), text helpers
assets/dictionary.db      The dictionary itself
```

## Build and run

Requirements: Android Studio, JDK 17, Android SDK 34.

```bash
git clone https://github.com/bakhromDeveloper/Dictionary.git
cd Dictionary
./gradlew installDebug
```

## Known limitations

- English → Uzbek word list only; there is no separate Uzbek → English dictionary (search by Uzbek looks through the translations).
- The database is queried on the main thread (`allowMainThreadQueries`).
- Pronunciation depends on the text-to-speech engine installed on the device.

## Author

Bakhrom Primqulov — [bakhromdeveloper.github.io](https://bakhromdeveloper.github.io)
