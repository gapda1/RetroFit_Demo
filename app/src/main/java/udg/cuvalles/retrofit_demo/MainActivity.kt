package udg.cuvalles.retrofit_demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException

private val AzulOscuro = Color(0xFF1E3A5F)
private val AzulPrincipal = Color(0xFF3674B5)
private val AzulClaro = Color(0xFFDCEBFA)
private val GrisFondo = Color(0xFFEFF3F8)
private val GrisTexto = Color(0xFF64748B)
private val Blanco = Color(0xFFFFFFFF)
private val Rojo = Color(0xFFC62828)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = AzulPrincipal,
                    background = GrisFondo,
                    surface = Blanco,
                    onSurface = AzulOscuro
                )
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = GrisFondo
                ) { innerPadding ->

                    PantallaPosts(
                        modifier = Modifier.padding(innerPadding)
                    )

                }
            }
        }
    }
}

@Composable
fun PantallaPosts(modifier: Modifier = Modifier) {

    var posts by remember {
        mutableStateOf<List<Post>>(emptyList())
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var error by remember {
        mutableStateOf("")
    }

    var intento by remember {
        mutableStateOf(0)
    }

    LaunchedEffect(intento) {

        cargando = true
        error = ""

        try {

            posts = RetrofitClient.api.obtenerPosts()

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            error = "No se pudieron obtener las publicaciones"

        } finally {

            cargando = false

        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = AzulOscuro
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Publicaciones",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = "Consulta de API con Retrofit",
                    fontSize = 14.sp,
                    color = AzulClaro
                )

            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (cargando) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    CircularProgressIndicator(
                        color = AzulPrincipal
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Cargando publicaciones...",
                        color = GrisTexto
                    )

                }
            }

        } else if (error.isNotEmpty()) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = error,
                        color = Rojo,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { intento++ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AzulPrincipal
                        )
                    ) {

                        Text("Reintentar")

                    }
                }
            }

        } else {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Listado de posts",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulOscuro
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AzulPrincipal
                ) {

                    Text(
                        text = "${posts.size}",
                        color = Blanco,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                    )

                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {

                items(posts, key = { it.id }) { post ->

                    TarjetaPost(post)

                }
            }
        }
    }
}

@Composable
fun TarjetaPost(post: Post) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AzulClaro
                ) {

                    Text(
                        text = "Post #${post.id}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AzulOscuro,
                        modifier = Modifier.padding(8.dp)
                    )

                }

                Text(
                    text = "Usuario ${post.userId}",
                    fontSize = 12.sp,
                    color = GrisTexto
                )

            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = post.title.replaceFirstChar {
                    it.uppercase()
                },
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = AzulOscuro
            )

            Spacer(modifier = Modifier.height(8.dp))

            HorizontalDivider(
                color = AzulClaro
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = post.body,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = GrisTexto
            )

        }
    }
}