package com.example.friends

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.internal.composableLambda
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.rememberAsyncImagePainter
import com.example.friends.ui.theme.FRIENDSTheme
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.getValue


const val MainScreen = "Main Screen";
const val GalleryScreen = "Gallery Screen" ;
const val ImageScreen= "Image Screen";
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val viewModel by viewModels<MainViewModel>()
        val db = LikedImagesDatabase.getDatabase(this)
        val likedImagesDao = db.likedImagesDao()
        installSplashScreen().apply {
            setKeepOnScreenCondition {
                !viewModel.isReady.value
            }
        }
        enableEdgeToEdge()
        setContent {
            FRIENDSTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MyNavGraph(likedImagesDao= likedImagesDao, viewModel = viewModel)
            }
        }
    }
}




@Composable
fun MyNavGraph(navController: NavHostController = rememberNavController(),likedImagesDao: LikedImagesDao,viewModel: MainViewModel){
    NavHost(
        navController,
        startDestination = MainScreen,
        enterTransition   = { zoomIn() },
        exitTransition    = { zoomOut() },
        popEnterTransition = { zoomIn() },
        popExitTransition  = { zoomOut() }
    ){
        composable(MainScreen){Screen(likedImagesDao,navController)}
        composable(GalleryScreen){Gallery(likedImagesDao = likedImagesDao,navController,viewModel)}
        composable(ImageScreen){ImageScreen(viewModel,likedImagesDao,navController)}
    }
}
    @OptIn(ExperimentalAnimationApi::class)
    private fun AnimatedContentTransitionScope<NavBackStackEntry>.zoomIn(): EnterTransition =
        scaleIn(
            initialScale = 0.8f,
            animationSpec = tween(durationMillis = 300)
        ) + fadeIn(animationSpec = tween(300))


    @OptIn(ExperimentalAnimationApi::class)
    private fun AnimatedContentTransitionScope<NavBackStackEntry>.zoomOut(): ExitTransition =
        scaleOut(
            targetScale = 1.2f,
            animationSpec = tween(durationMillis = 300)
        ) + fadeOut(animationSpec = tween(300))

@Composable
fun Screen(likedImagesDao: LikedImagesDao,navController: NavHostController) {
    var imageUrl by remember { mutableStateOf("") }
    val response = retrofit.create(ApiService::class.java)
    val scope = rememberCoroutineScope()
    var liked by remember { mutableStateOf(false) }
    val animatedScaling by animateFloatAsState(targetValue = if(liked) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "animated Scaling"
        )
    val animatedTranslation by animateFloatAsState(targetValue = if(liked) 1f else 0f,
        animationSpec = tween(durationMillis = 500,delayMillis = 500),
        label = "animated Translation"
    )
    val animatedAlpha by animateFloatAsState(targetValue = if(liked) 0f else 1f,
        animationSpec = tween(durationMillis = 500,delayMillis = 500),
        label = "animated Alpha"
    )


    LaunchedEffect(Unit) {
        imageUrl = response.getUrl().message
    }
    Box(modifier= Modifier
        .fillMaxSize()
        .background(Color.LightGray.copy(0.5f)),
    ){

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.LightGray.copy(0.5f))
        ) {
            if(imageUrl.isNotEmpty()){
                Image(painter = rememberAsyncImagePainter(model = imageUrl),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit){
                            detectTapGestures(
                                onDoubleTap = {
                                    scope.launch {
                                        likedImagesDao.insert(LikedImages(imageUrl = imageUrl , date = LocalDate.now()))
                                    }
                                    liked = !liked
                                }
                            )
                        },
                    contentScale = ContentScale.Fit
                )
                Icon(imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color.Red,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(70.dp)
                        .zIndex(1f)
                        .graphicsLayer(
                            scaleX = animatedScaling,
                            scaleY = animatedScaling,
                            alpha = animatedAlpha,
                            translationY = animatedTranslation * -100,
                        )
                )



            }
            else{
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(70.dp)
                        .align(Alignment.Center)
                )
                Icon(imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color.Red,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(70.dp)
                        .graphicsLayer(
                            scaleX = animatedScaling,
                            scaleY = animatedScaling,
                            alpha = animatedAlpha,
                            translationX = animatedTranslation * 100,
                        )
                )

            }
        }
        Row(modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .padding(start = 10.dp, end = 10.dp , bottom = 60.dp)
            .align(Alignment.BottomCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ){
            Button(modifier = Modifier
                .fillMaxWidth(0.3f)
                .fillMaxHeight()
                .border(2.dp ,Color.LightGray,RoundedCornerShape(15.dp))
                .clip(RoundedCornerShape(15.dp)),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                onClick = {
                    navController.navigate(GalleryScreen)
                }) {
                Icon(
                    painter = painterResource(R.drawable.photo_library),
                    contentDescription = null,
                    tint = Color.Black
                )
            }
            Button(modifier = Modifier
                .fillMaxWidth(0.8f)
                .fillMaxHeight()
                .border(2.dp ,Color.LightGray,RoundedCornerShape(15.dp))
                .clip(RoundedCornerShape(15.dp)),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                onClick = {
                    scope.launch{
                        liked = false
                        imageUrl = response.getUrl().message
                    } }) {
                Text(text="The Next Woof !! ")
            }
        }

    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MaterialTheme{
//        Screen(likedImagesDao = LikedImagesDao,navController = rememberNavController())
    }
}}
