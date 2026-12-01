package com.abdel.imagenytexto

import android.icu.text.RelativeDateTimeFormatter
import android.media.Image
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fitInside
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.overscroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathSegment
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import com.abdel.imagenytexto.ui.theme.ImagenYTextoTheme
import kotlin.random.Random
import androidx.compose.foundation.text.input.TextFieldState.Saver.restore
import androidx.compose.ui.graphics.graphicsLayer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Prueba()
        }
    }
}

@Composable
fun Prueba() {
    val ColorSaver = Saver<Color, Int>(
    save = { it.toArgb()},
    restore = { Color(it) }
    )
    val OffsetSaver = listSaver<Offset, Float>(
        save = {listOf(it.x, it.y)},
        restore = { Offset (it[0], it[1])}
    )

    var colorFondo by rememberSaveable(stateSaver = ColorSaver){  mutableStateOf(Color.White)}
    var posicionTexto by rememberSaveable(stateSaver = OffsetSaver){ mutableStateOf(Offset(0f,0f)) }
    //var colorFondo by remember{  mutableStateOf(Color.White)}
    //var posicionTexto by remember { mutableStateOf(Offset(0f,0f)) }
    var anchoPantalla by remember { mutableStateOf(0f) }
    var altoPantalla by remember { mutableStateOf(0f) }

    Box(modifier = Modifier
        .fillMaxSize()
        .padding(20.dp)
        .background(colorFondo)
        .onGloballyPositioned{coordinates ->
            anchoPantalla = coordinates.size.width.toFloat()
            altoPantalla = coordinates.size.height.toFloat()

        })

        {


        /*Image(
            painter = painterResource(id = R.drawable.imagen),
            contentDescription = "imagen de pizarra",
            modifier = Modifier.align(Alignment.Center).fillMaxSize()
        )*/
            imagenInteractiva()
        Text("Hola Señores",
            color = Color.Red, fontSize = 23.sp,
            fontStyle = FontStyle.Italic,
            modifier = Modifier
                .offset {
                    IntOffset(posicionTexto.x.toInt(), posicionTexto.y.toInt())
                }
                .pointerInput(Unit){
                    detectDragGestures { change, dragAmount ->
                        change.consume() // para no activar otros eventos
                        posicionTexto = Offset(
                            posicionTexto.x + dragAmount.x,
                            posicionTexto.y + dragAmount.y
                        )
                    }
                }
                .onGloballyPositioned{coordinates ->
                    //centramos el elemento texto
                    if (posicionTexto == Offset(0f,0f)){
                        posicionTexto = Offset(anchoPantalla/2,altoPantalla/2)
                    }
                }


        )
            Button(onClick = {colorFondo = colorAleatorio()},
                modifier = Modifier.align(Alignment.BottomCenter), colors = ButtonDefaults.buttonColors(
                    Color.Red)) {
                Text(text = "Cambiar Fondo", color = Color.White)

            }
    }
}
fun colorAleatorio(): Color{
    val rojo = Random.nextInt()
    val verde = Random.nextInt()
    val azul = Random.nextInt()

    return Color(rojo,verde,azul)
}

@Composable
fun imagenInteractiva(){
    // creamos variable para la escala de la imagen

    var escala by remember{ mutableStateOf(1f) }

    //otra para la posicion
    var posicion by remember{mutableStateOf(Offset.Zero) }
    //para habilitar gestos táctiles usamos la funcion detectTransformGestures()

    var rotacion by remember { mutableStateOf(0f) }
    Box(modifier = Modifier.fillMaxSize()
        .pointerInput(Unit){
            detectTransformGestures { _, desplazamiento, zoom, rotacionAngulo ->
                escala*=zoom    // actualizar el zoom
                posicion+=desplazamiento // actualizar la posicion
                rotacion +=rotacionAngulo
            }
            
        }
        , contentAlignment = Alignment.Center){
        Image(
            painter = painterResource(id = R.drawable.imagen),
            contentDescription = "imagen de pizarra",
            modifier = Modifier.graphicsLayer(
                scaleX = escala.coerceIn(0.1f, 7f), // limite de escala
                scaleY = escala.coerceIn(0.1f, 7f),

                translationX = posicion.x,
                translationY = posicion.y,
                rotationZ = rotacion
            )
        )

    }
}

@Preview(showBackground = true)
@Composable
fun PruebaPreview() {
    Prueba()
}

