package com.example.friends

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.time.LocalDate


data class DogImageUrl(
    val message: String,
    val status: String,
)

val retrofit: Retrofit = Retrofit
    .Builder()
    .baseUrl("https://dog.ceo/api/breeds/image/")
    .addConverterFactory(GsonConverterFactory.create())
    .build()


interface ApiService {
    @GET("random")
    suspend fun getUrl():DogImageUrl
}


// Store the liked Images
@Entity(tableName = "liked_images")
data class LikedImages(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val imageUrl:String,
    val date: LocalDate
)

@Dao
interface LikedImagesDao{
    @Insert
    suspend fun insert(likedImages: LikedImages)

    @Query("SELECT * FROM liked_images")
    suspend fun getAllLikedImages(): List<LikedImages>

    @Query("DELETE FROM liked_images WHERE imageUrl = :imageUrl")
    suspend fun deleteLikedImage(imageUrl: String)

    @Delete
    suspend fun delete(likedImages: LikedImages)
}

@Database(entities = [LikedImages::class],version = 1)
@TypeConverters(Converters::class)
abstract class LikedImagesDatabase: RoomDatabase(){
    abstract fun likedImagesDao(): LikedImagesDao

    companion object{
        @Volatile
        private var INSTANCE: LikedImagesDatabase? = null

        fun getDatabase(context: Context): LikedImagesDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    LikedImagesDatabase::class.java,
                    "pups_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }

    }
}

class Converters {

    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? {
        return value?.let { LocalDate.ofEpochDay(it) }
    }

    @TypeConverter
    fun toEpochDay(date: LocalDate?): Long? {
        return date?.toEpochDay()
    }
}
