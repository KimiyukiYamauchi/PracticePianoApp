package com.example.practicepianoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.practicepianoapp.ui.theme.PracticePIanoAppTheme
import com.example.practicepianoapp.R

import android.media.MediaPlayer
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.runtime.DisposableEffect

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.pointer.pointerInput

//import android.media.AudioAttributes
//import android.media.AudioAttributes.CONTENT_TYPE_MUSIC
//import android.media.AudioAttributes.USAGE_GAME
//import android.media.SoundPool
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.mutableStateListOf

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticePIanoAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Main(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Main(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    
    // 音声リソースのリスト(白鍵盤)
    val whiteRowIds = remember<List<Int>> {
        listOf(
            R.raw.c1, R.raw.d1, R.raw.e1, R.raw.f1, R.raw.g1, R.raw.a1, R.raw.b1, R.raw.c2
        )
    }

    // 音声リソースのリスト(黒鍵盤)
    val blackRowIds = remember<List<Int?>> {
        listOf(
            R.raw.c1s, R.raw.d1s, null, R.raw.f1s, R.raw.g1s, R.raw.a1s, null
        )
    }


    // 白鍵盤用 MediaPlayer の生成処理
    val whiteKeys = remember(whiteRowIds, isPreview) {
        if (isPreview) {
            emptyList()
        } else {
            whiteRowIds.map { id ->
                MediaPlayer.create(context, id)
            }
        }
    }

    // 黒鍵盤用 MediaPlayer の生成処理
    val blackKeys = remember(blackRowIds, isPreview) {
        if (isPreview) {
            emptyList()
        } else {
            blackRowIds.map { id ->
               id?.let { MediaPlayer.create(context, it) }
            }
        }
    }



    DisposableEffect(whiteKeys) {
        onDispose {
            whiteKeys.forEach { it?.release() }
            blackKeys.forEach { it?.release() }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxHeight()) {
            whiteRowIds.indices.forEach { index ->
                val mediaPlayer = whiteKeys.getOrNull(index)
                KeyBox(
                    modifier = Modifier
                        .padding(1.dp)
                        .weight(1f)
                        .fillMaxHeight(),
                    normalColor = Color.White,
                    pressedColor = Color.LightGray,
                    onPlay = {
                        mediaPlayer?.seekTo(0)
                        mediaPlayer?.start()
                    }
                ) // Boxの閉じカッコ
            } // forEachの閉じカッコ
        } // 白鍵盤Rowの閉じカッコ

        // 黒鍵盤の配置(白鍵盤の上に重ねる)
        Row(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.weight(0.5f)) // 最初に半分の余白
            blackKeys.forEach { mediaPlayer ->
                if (mediaPlayer == null) {
                    Spacer(modifier = Modifier.weight(1f)) // 黒鍵盤がない場合
                } else {
                    KeyBox( // 黒鍵盤1つ分
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(0.55f) // 黒鍵盤は白鍵盤より高さを短くする
                            .padding(15.dp, 1.dp, 15.dp, 0.dp),
                        normalColor = Color.Black,
                        pressedColor = Color.Gray,
                        onPlay = {
                            mediaPlayer.seekTo(0)
                            mediaPlayer.start()
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.weight(0.5f)) // 最後の半分の余白
        }
    } // Boxの閉じカッコ
} // Mainの閉じカッコ

@Composable
fun KeyBox(
    modifier: Modifier,
    normalColor: Color,
    pressedColor: Color,
    onPlay: () -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .border(1.dp, Color.Gray)
            .background(if (pressed) pressedColor else normalColor)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onPlay()
                        try {
                            awaitRelease()
                        } finally {
                            pressed = false
                        }
                    }
                )
            } // pointerInputの閉じカッコ
    ) // Boxの閉じカッコ
} // KeyBoxの閉じカッコ

@Preview(showBackground = true)
@Composable
fun MainPreview() {
    PracticePIanoAppTheme {
        Main()
    }
}