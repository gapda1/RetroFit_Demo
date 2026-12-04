package udg.cuvalles.retrofit_demo

import retrofit2.http.GET

interface ApiService {

    @GET("posts")
    suspend fun obtenerPosts(): List<Post>

}