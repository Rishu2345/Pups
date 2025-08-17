package com.example.friends

import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Gallery(likedImagesDao: LikedImagesDao,navController: NavHostController,viewModel: MainViewModel){
    var likedImages by remember { mutableStateOf<List<LikedImages>>(emptyList()) }
    val groupedByMonth = likedImages.groupBy {
        "${it.date.month} ${it.date.year}"
    }
    LaunchedEffect(Unit) {
        likedImages = likedImagesDao.getAllLikedImages()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(horizontal = 10.dp)
        ) {
            Icon(imageVector = Icons.Default.Home,
                contentDescription = null,
                modifier = Modifier
                    .padding(start = 10.dp)
                    .height(35.dp)
                    .align(Alignment.TopStart)
                    .clickable {
                        navController.navigate("Main Screen")
                    },
                tint = Color.Black
            )
            Text(
                text = "Gallery",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(8.dp)
                    .align(Alignment.TopCenter),
                textAlign = TextAlign.Center
            )

        }


        if (likedImages.isEmpty()) {
            Image(painter = painterResource(R.drawable.undraw_page_eaten_b2rt),
            contentDescription = null,
                modifier = Modifier
                    .fillMaxSize(0.6f)

            )
        }else {
            LazyColumn {
                groupedByMonth.forEach { (month, images) ->
                    stickyHeader {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                        ) {
                            Text(
                                text = month,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                                    .align(Alignment.Center),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    item {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 500.dp),
                            contentPadding = PaddingValues(4.dp)
                        ) {
                            items(images) { likedImage ->
                                Image(
                                    painter = rememberAsyncImagePainter(likedImage.imageUrl),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(4.dp)
                                        .aspectRatio(1f)
                                        .clickable {
                                            viewModel.setLikedImage(likedImage)
                                            navController.navigate("Image Screen")
                                        },
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImageScreen(viewModel: MainViewModel,likedImagesDao: LikedImagesDao,navController: NavHostController){
    val likedImage: LikedImages? = viewModel.getLikedImage()
    val scope = rememberCoroutineScope()
    Box(modifier = Modifier
        .fillMaxSize()
        .background(Color.Black)
        .safeDrawingPadding()
    ){
        Box(modifier = Modifier
            .align(Alignment.TopStart)
            .padding(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Closing the image view",
                modifier = Modifier
                    .size(30.dp)
                    .align(Alignment.Center)
                    .clickable{navController.popBackStack()},
                tint = Color.White
            )
        }
        Box(modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Closing the image view",
                modifier = Modifier
                    .size(30.dp)
                    .align(Alignment.Center)
                    .clickable{
                        scope.launch {
                            likedImage?.let {
                                likedImagesDao.deleteLikedImage(it.imageUrl)
                                navController.popBackStack()
                            }
                        }
                    },
                tint = Color.Red
            )
        }
        likedImage?.let{
            Image(
                painter = rememberAsyncImagePainter(likedImage.imageUrl),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
            )
        } ?: Toast.makeText(LocalContext.current,"Image not found",Toast.LENGTH_SHORT).show()
    }
}