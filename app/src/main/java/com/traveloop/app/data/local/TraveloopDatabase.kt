package com.traveloop.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.sqlite.db.SupportSQLiteDatabase
import com.traveloop.app.data.model.ActivityItem
import com.traveloop.app.data.model.PackingItem
import com.traveloop.app.data.model.Stop
import com.traveloop.app.data.model.Trip
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.Executors

@Dao
interface TripDao {
    @Query("SELECT * FROM trips ORDER BY startDate ASC")
    fun getAllTrips(): Flow<List<Trip>>

    @Query("SELECT * FROM trips WHERE id = :tripId LIMIT 1")
    fun getTripById(tripId: Long): Flow<Trip?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: Trip): Long

    @Update
    suspend fun updateTrip(trip: Trip)

    @Delete
    suspend fun deleteTrip(trip: Trip)
}

@Dao
interface StopDao {
    @Query("SELECT * FROM stops WHERE tripId = :tripId ORDER BY orderIndex ASC")
    fun getStopsForTrip(tripId: Long): Flow<List<Stop>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStop(stop: Stop): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStops(stops: List<Stop>)

    @Update
    suspend fun updateStop(stop: Stop)

    @Query("DELETE FROM stops WHERE id = :stopId")
    suspend fun deleteStop(stopId: Long)

    @Query("DELETE FROM stops WHERE tripId = :tripId")
    suspend fun deleteStopsForTrip(tripId: Long)
}

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities WHERE stopId = :stopId")
    fun getActivitiesForStop(stopId: Long): Flow<List<ActivityItem>>

    @Query("SELECT * FROM activities WHERE stopId IN (SELECT id FROM stops WHERE tripId = :tripId)")
    fun getActivitiesForTrip(tripId: Long): Flow<List<ActivityItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(activity: ActivityItem): Long

    @Update
    suspend fun updateActivity(activity: ActivityItem)

    @Query("DELETE FROM activities WHERE id = :activityId")
    suspend fun deleteActivity(activityId: Long)
}

@Dao
interface PackingDao {
    @Query("SELECT * FROM packing_items WHERE tripId = :tripId ORDER BY category ASC")
    fun getPackingItemsForTrip(tripId: Long): Flow<List<PackingItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackingItem(item: PackingItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackingItems(items: List<PackingItem>)

    @Update
    suspend fun updatePackingItem(item: PackingItem)

    @Delete
    suspend fun deletePackingItem(item: PackingItem)

    @Query("DELETE FROM packing_items WHERE tripId = :tripId")
    suspend fun deletePackingItemsForTrip(tripId: Long)
}

// Represent predefined search database for cities and recommended activities
data class PredefinedCity(
    val id: String,
    val name: String,
    val country: String,
    val costIndex: Int, // 1 to 5 stars
    val popularity: Int, // 1 to 10
    val imageUrl: String,
    val description: String
)

data class PredefinedActivity(
    val name: String,
    val category: String,
    val cost: Double,
    val durationMinutes: Int,
    val description: String
)

@Database(
    entities = [Trip::class, Stop::class, ActivityItem::class, PackingItem::class],
    version = 1,
    exportSchema = false
)
abstract class TraveloopDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun stopDao(): StopDao
    abstract fun activityDao(): ActivityDao
    abstract fun packingDao(): PackingDao

    companion object {
        @Volatile
        private var INSTANCE: TraveloopDatabase? = null

        fun getDatabase(context: Context): TraveloopDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TraveloopDatabase::class.java,
                    "traveloop_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Trigger database initialization/pre-population if needed
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }

        // Mock Static database for search feature so that search works offline without internet
        val predefinedCities = listOf(
            PredefinedCity("paris", "Paris", "France", 4, 10, "paris_cover", "The City of Light, known for romance, world-class gastronomy, and the Eiffel Tower."),
            PredefinedCity("tokyo", "Tokyo", "Japan", 4, 9, "tokyo_cover", "A neon-lit metropolis combining ancient traditions, culinary delights, and modern tech."),
            PredefinedCity("nyc", "New York City", "USA", 5, 10, "nyc_cover", "The Big Apple, featuring Central Park, Broadway shows, and iconic skyscrapers."),
            PredefinedCity("london", "London", "UK", 4, 9, "london_cover", "A historic center of culture, double-decker buses, royal palaces, and museums."),
            PredefinedCity("rome", "Rome", "Italy", 3, 9, "rome_cover", "The Eternal City, packing ancient ruins, the Vatican, and incredible pasta."),
            PredefinedCity("sydney", "Sydney", "Australia", 4, 8, "sydney_cover", "Famous for the Opera House, sandy surf beaches, and sunny weather."),
            PredefinedCity("dubai", "Dubai", "UAE", 5, 8, "dubai_cover", "A luxury oasis of futuristic architecture, desert safaris, and high-end shopping."),
            PredefinedCity("bangkok", "Bangkok", "Thailand", 2, 9, "bangkok_cover", "A vibrant street-life hub filled with ornate shrines, markets, and spicy cuisine."),
            PredefinedCity("capetown", "Cape Town", "South Africa", 3, 8, "capetown_cover", "Stunning coastal vistas, Table Mountain hikes, and historic vineyards."),
            PredefinedCity("cairo", "Cairo", "Egypt", 2, 7, "cairo_cover", "The gateway to the ancient Pyramids of Giza, Sphinx, and the historic Nile river."),
            PredefinedCity("rio", "Rio de Janeiro", "Brazil", 3, 8, "rio_cover", "Energetic Copacabana beach, Carnival festivals, and the Christ the Redeemer statue."),
            PredefinedCity("delhi", "New Delhi", "India", 2, 8, "delhi_cover", "A colorful assault on the senses, featuring Mughal monuments and street food."),
            PredefinedCity("amsterdam", "Amsterdam", "Netherlands", 4, 8, "amsterdam_cover", "Scenic canals, historic brick architecture, and thousands of bicycles."),
            PredefinedCity("reykjavik", "Reykjavik", "Iceland", 5, 7, "reykjavik_cover", "Volcanic geology, thermal pools, and a front-row seat to the Northern Lights."),
            PredefinedCity("singapore", "Singapore", "Singapore", 4, 9, "singapore_cover", "A lush green city-state, known for futuristic gardens, cleanliness, and food courts.")
        )

        val predefinedActivitiesMap = mapOf(
            "paris" to listOf(
                PredefinedActivity("Eiffel Tower Visit", "Sightseeing", 35.0, 120, "Skip-the-line elevator access to the top deck for breathtaking panoramas."),
                PredefinedActivity("Louvre Museum Tour", "Sightseeing", 22.0, 180, "Guided walk through history to see the Mona Lisa and Venus de Milo."),
                PredefinedActivity("Seine River Cruise", "Sightseeing", 15.0, 60, "A relaxing boat ride along Paris's historic heart under beautiful bridges."),
                PredefinedActivity("Croissant Baking Class", "Food", 50.0, 90, "Learn the secrets of folding puff pastry with a local Parisian baker.")
            ),
            "tokyo" to listOf(
                PredefinedActivity("Senso-ji Temple Walk", "Sightseeing", 0.0, 60, "Tokyo's oldest and most iconic Buddhist temple in Asakusa."),
                PredefinedActivity("Shibuya Crossing View", "Sightseeing", 5.0, 30, "Watch the world's busiest pedestrian crossing from an elevated cafe."),
                PredefinedActivity("Sushi Making Experience", "Food", 60.0, 120, "Hands-on instruction from a veteran sushi chef on preparing nigiri and rolls."),
                PredefinedActivity("Akihabara Tech Tour", "Adventure", 10.0, 90, "Explore retro gaming lounges, anime shops, and maid cafes in Electric Town.")
            ),
            "nyc" to listOf(
                PredefinedActivity("Summit One Vanderbilt", "Sightseeing", 45.0, 90, "A multi-sensory glass-elevator experience looking down on Manhattan."),
                PredefinedActivity("Central Park Bike Rental", "Adventure", 20.0, 120, "Cycle past Bethesda Fountain, Strawberry Fields, and the reservoir."),
                PredefinedActivity("Broadway Show", "Sightseeing", 120.0, 150, "Experience world-class live theater in the heart of Times Square."),
                PredefinedActivity("Chelsea Market Food Crawl", "Food", 30.0, 90, "Sample tacos, gelato, and lobster rolls from historic warehouse vendors.")
            ),
            "london" to listOf(
                PredefinedActivity("Tower of London Tour", "Sightseeing", 32.0, 120, "See the Crown Jewels and learn history from the Yeoman Warders."),
                PredefinedActivity("London Eye Flight", "Sightseeing", 40.0, 45, "A slow rotation in a glass capsule offering 360-degree views of Big Ben."),
                PredefinedActivity("Pub Dinner in Soho", "Food", 25.0, 90, "Traditional fish and chips paired with a local craft ale."),
                PredefinedActivity("British Museum Walk", "Sightseeing", 0.0, 120, "Explore human history through the Rosetta Stone and Parthenon sculptures.")
            ),
            "rome" to listOf(
                PredefinedActivity("Colosseum & Forum Entry", "Sightseeing", 24.0, 180, "Walk through the gladiator arena and the birthplace of the Republic."),
                PredefinedActivity("Vatican Museums & Chapel", "Sightseeing", 30.0, 240, "See Michelangelo's Sistine Chapel ceiling and St. Peter's Basilica."),
                PredefinedActivity("Trastevere Pizza Tour", "Food", 40.0, 120, "Guided neighborhood walk to taste Roman woodfired pizza and suppli."),
                PredefinedActivity("Gelato Making Class", "Food", 45.0, 90, "Learn to whip fresh organic ingredients into smooth artisanal gelato.")
            )
        )

        // Return activities for any search based on category and matching city or fallback list
        fun getActivitiesForCity(cityId: String): List<PredefinedActivity> {
            val key = cityId.lowercase()
            return predefinedActivitiesMap[key] ?: listOf(
                PredefinedActivity("Guided City Walk", "Sightseeing", 15.0, 90, "Discover hidden historic gems and landmarks with a local guide."),
                PredefinedActivity("Traditional Culinary Tasting", "Food", 35.0, 120, "Sample authentic street food and local delicacies."),
                PredefinedActivity("Scenic Viewpoint Hike", "Adventure", 0.0, 150, "Climb to the highest panoramic point for spectacular vistas."),
                PredefinedActivity("Local Craft Workshop", "Shopping", 25.0, 60, "Make your own souvenir with instructions from a local artisan.")
            )
        }
    }
}
