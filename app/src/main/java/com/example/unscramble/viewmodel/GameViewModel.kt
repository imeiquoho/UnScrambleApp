package com.example.unscramble.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.unscramble.data.allWords
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val SCORE_INCREASE = 10
private const val MAX_NO_OF_WORDS = 10


class GameViewModel: ViewModel() {


    // UI State
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()


    private lateinit var currentWord: String
    private var usedWords: MutableSet<String> = mutableSetOf()
    //private val allWords = listOf("android", "compose", "kotlin", "viewmodel")
// sample word list

    private fun pickRandomWordAndShuffle(): String {
        currentWord = allWords.random()
        if (usedWords.contains(currentWord)) return pickRandomWordAndShuffle()
        usedWords.add(currentWord)
        return shuffleCurrentWord(currentWord)
    }

    private fun shuffleCurrentWord(word: String): String {
        val tempWord = word.toCharArray()
        tempWord.shuffle()
        while (String(tempWord) == word) tempWord.shuffle()
        return String(tempWord)
    }

    fun resetGame() {
        usedWords.clear()
        _uiState.value = GameUiState(currentScrambledWord = pickRandomWordAndShuffle())
    }

    init { resetGame() }



    var userGuess by mutableStateOf("")
        private set

    fun updateUserGuess(guessedWord: String) { userGuess = guessedWord }

    fun checkUserGuess() {
        if (_uiState.value.isGameOver) return // ✅ Do nothing if game is over
        if (userGuess.equals(currentWord, ignoreCase = true)) {
            val updatedScore = _uiState.value.score + SCORE_INCREASE
            updateGameState(updatedScore)
        } else {
            _uiState.update { it.copy(isGuessedWordWrong = true) }
        }
        updateUserGuess("")
    }

    private fun updateGameState(updatedScore: Int) {
        if (usedWords.size == MAX_NO_OF_WORDS) {
            _uiState.update {
                it.copy(score = updatedScore, isGameOver = true, isGuessedWordWrong = false)
            }
        } else {
            _uiState.update {
                it.copy(
                    currentScrambledWord = pickRandomWordAndShuffle(),
                    currentWordCount = it.currentWordCount + 1,
                    score = updatedScore,
                    isGuessedWordWrong = false
                )
            }
        }
    }

    fun skipWord() {
        if (_uiState.value.isGameOver) return // ✅ Do nothing if game is over
        updateGameState(_uiState.value.score)
        updateUserGuess("")
    }



}
