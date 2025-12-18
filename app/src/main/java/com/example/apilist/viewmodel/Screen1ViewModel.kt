// Archivo: app/src/main/java/com/example/apilist/viewmodel/Screen1ViwModel.kt
package com.example.apilist.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.apilist.data.database.CharacterEntity
import com.example.apilist.data.network.Response.Repository
import com.example.apilist.data.network.Response.Result
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class Screen1ViewModel : ViewModel() {

    private val _loading = MutableLiveData(true)
    val loading = _loading

    // Lista de resultados de la API
    private val _characters = MutableLiveData<List<Result>>(emptyList())
    val characters get() = _characters

    // LiveData para favoritos (entidades guardadas en la BD)
    private val _favorites = MutableLiveData<List<CharacterEntity>>(emptyList())
    val favorites get() = _favorites

    private val _indexDetails = MutableLiveData<Int>(0)
    val indexDetails = _indexDetails

    private val _buttonFollow = MutableLiveData(false)
    val buttonFollow = _buttonFollow

    private val repository = Repository()

    fun changeStatButtonFollow(indice: Int) {
        _buttonFollow.value = !_buttonFollow.value!!
    }

    fun resetButtonFollow() {
        _buttonFollow.value = false
    }

    fun setIndexDetails(numberIndex: Int) {
        _indexDetails.value = numberIndex
    }

    fun getCharacters() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.getAllCharacters()
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val newResults = response.body()?.results ?: emptyList()
                        _characters.value = _characters.value.orEmpty() + newResults
                        _loading.value = false
                        Log.d("CHIVATO", _characters.value?.get(0)?.name?.first ?: "")
                    } else {
                        Log.e("Error", response.message())
                    }
                }
            } catch (e: Exception) {
                Log.e("Exception", e.message ?: "Error desconocido")
            }
        }
    }

    fun isFavorite(position: Int): Boolean {
        // Comprueba en la lista de favoritos si existe un CharacterEntity con idPosition igual al index
        return _favorites.value?.any { it.idPosition == position } ?: false
    }

    // Kotlin - Archivo: src/main/java/com/example/apilist/viewmodel/Screen1ViwModel.kt
    fun addFavorite(position: Int) {
        val list = _characters.value ?: return
        if (position !in list.indices) return
        val result = list[position]
        val characterEntity = CharacterEntity(
            idPosition = position,
            username = result.login.username,
            name = result.name.title + " " + result.name.last,
            firstName = result.name.first,
            age = result.dob.age,
            nat = result.nat,
            urlImage = result.picture.medium
        )
        // Actualización inmediata del estado local
        _favorites.value = (_favorites.value ?: emptyList()).toMutableList().apply {
            if (!any { it.idPosition == position }) add(characterEntity)
        }
        // Luego se procede a guardar en la base de datos
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.saveAsFavorite(characterEntity)
            } catch (e: Exception) {
                Log.e("addFavorite", e.message ?: "Error al guardar favorito")
            }
        }
    }

    fun removeFavorite(position: Int) {
        // Se obtiene el favorito a eliminar antes de actualizar la lista local
        val favorite = _favorites.value?.find { it.idPosition == position }
        if (favorite != null) {
            viewModelScope.launch(Dispatchers.IO) {
                try {
                    // Se elimina el favorito de la base de datos
                    repository.deleteFavorite(favorite)
                    // Posteriormente se actualiza la lista local en el hilo principal
                    withContext(Dispatchers.Main) {
                        _favorites.value = (_favorites.value ?: emptyList()).toMutableList().apply {
                            removeAll { it.idPosition == position }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("removeFavorite", e.message ?: "Error al eliminar favorito")
                }
            }
        }
    }


    fun restoreFollowers() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.deleteAllFavorites()
                withContext(Dispatchers.Main) {
                    _favorites.value = emptyList()
                }
            } catch (e: Exception) {
                Log.e("restoreFollowers", e.message ?: "Error al restaurar seguidores")
            }
        }
    }
    // Recupera la lista de favoritos de la base de datos
    fun fetchFavorites() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val favList = repository.getFavorites()
                withContext(Dispatchers.Main) {
                    _favorites.value = favList
                }
            } catch (e: Exception) {
                Log.e("fetchFavorites", e.message ?: "Error al obtener favoritos")
            }
        }
    }
}