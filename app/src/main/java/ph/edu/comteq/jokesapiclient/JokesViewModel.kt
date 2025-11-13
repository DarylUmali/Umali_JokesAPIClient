package ph.edu.comteq.jokesapiclient

import android.R.attr.id
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch


sealed class JokesUiState{
    object Idle: JokesUiState() // initial state
    object Loading: JokesUiState() // fetching data
    data class Success(val jokes: List<Joke>): JokesUiState() //Data fetching success
    data class Error(val message: String): JokesUiState() // failed
}


class JokesViewModel : ViewModel() {
    private val api = RetrofitInstance.jokesAPI

    //    private: only viewmodel can change
    private val _uiState = MutableStateFlow<JokesUiState>(JokesUiState.Idle)

    //    public: can be observed by UI
    val uiState: MutableStateFlow<JokesUiState> = _uiState

    //fetch jokes
    fun getJokes() {
        viewModelScope.launch {
            _uiState.value = JokesUiState.Loading
            try {
                val jokes = api.getJokes()
                _uiState.value = JokesUiState.Success(jokes)
            } catch (e: Exception) {
                _uiState.value = JokesUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun addJoke(setup: String, punchline: String){
        viewModelScope.launch{
            try{
                val newJoke = Joke(id = null, setup = setup, punchline = punchline)
                api.addJoke(newJoke)
                getJokes()
            } catch (e: Exception){
                _uiState.value = JokesUiState.Error(
                    e.message ?: "Unknown Error"
                )
            }
        }
    }
    fun deleteJoke(id: Int) {
        viewModelScope.launch {
            try {
                api.deleteJoke(id)
                getJokes()
            } catch (e: Exception) {
                _uiState.value = JokesUiState.Error(
                    "Failed to delete joke: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }
    fun updateJoke(id: Int,setup:String,punchline: String) {
        viewModelScope.launch {
            try {
                var updateJoke = Joke(id = id, setup = setup, punchline = punchline)
                api.updateJoke(id, updateJoke)
                getJokes()
            } catch (e: Exception) {
                _uiState.value = JokesUiState.Error(
                    "Failed to update joke: ${e.message ?: "Unknown error"}"
                )
            }
        }
    }
}


