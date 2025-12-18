// Kotlin - Archivo: src/main/java/com/example/apilist/ui/screens/FavoritesScreen.kt
package com.example.apilist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import com.example.apilist.viewmodel.Screen1ViewModel
import com.example.apilist.ui.components.InstagramProfile

@Composable
fun FavoritesScreen(myViewModel: Screen1ViewModel, navController: NavController) {
    val favorites by myViewModel.favorites.observeAsState(emptyList())

    LaunchedEffect(Unit) {
        myViewModel.fetchFavorites()
    }
    Box(modifier = Modifier.background(Color.Black)) {


        if (favorites.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("No sigues a nadie :()", color = Color.White)
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(favorites) { favorite ->
                    InstagramProfile(
                        profileImage = favorite.urlImage,
                        name = favorite.firstName,
                        indice = favorite.idPosition,
                        viewModel = myViewModel,
                        navController = navController
                    )
                }
            }
        }
    }
}