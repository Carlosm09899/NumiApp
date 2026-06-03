package com.carlos.numiapp

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import kotlinx.coroutines.flow.Flow
import androidx.sqlite.db.SupportSQLiteDatabase

// --- 1. ENTIDAD DE ESTADÍSTICAS (El secreto de las monedas) ---
@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1, // ID FIJO: Esto asegura que siempre se actualice el MISMO usuario y no se queden las monedas en 20.
    val nombre: String = "Carlos",
    val xp: Float = 0f,
    val numicoins: Int = 20,
    val skinEquipada: String = "Noche Neón"
)

// --- 2. ENTIDAD DE RETOS (Para que la gráfica tenga coherencia) ---
@Entity(
    tableName = "retos_completados",
    indices = [Index(value = ["fecha"])]
)
data class RetoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fecha: Long, // Guardamos el tiempo exacto en milisegundos
    val tipo: String
)

data class DailyRetoCount(
    val dayBucket: Long,
    val total: Int
)

// --- 3. EL DAO (Los comandos de la MSI) ---
@Dao
interface UserStatsDao {
    // Monedas y XP
    @Query("SELECT * FROM user_stats WHERE id = 1")
    fun getUserStats(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1")
    suspend fun getUserStatsOnce(): UserStats?

    @Upsert // Actualiza si existe, inserta si no. ¡Vital para las monedas!
    suspend fun saveStats(stats: UserStats)

    // Gráfica de Insights: total de retos por bucket de día
    @Query("SELECT (fecha / 86400000) AS dayBucket, COUNT(*) AS total FROM retos_completados WHERE fecha >= :fechaInicio GROUP BY dayBucket ORDER BY dayBucket ASC")
    fun getConteoRetosSemanales(fechaInicio: Long): Flow<List<DailyRetoCount>>

    @Query("SELECT DISTINCT (fecha / 86400000) FROM retos_completados ORDER BY (fecha / 86400000) DESC")
    fun getDiasConActividadDesc(): Flow<List<Long>>

    @Query("SELECT COUNT(*) FROM retos_completados")
    fun getTotalRetosCompletados(): Flow<Int>

    @Query("SELECT COUNT(*) FROM retos_completados WHERE fecha >= :fechaInicio")
    fun getTotalRetosDesde(fechaInicio: Long): Flow<Int>

    @Insert
    suspend fun registrarRetoCompletado(reto: RetoEntity)

    @Query("DELETE FROM user_stats")
    suspend fun borrarStats()

    @Query("DELETE FROM retos_completados")
    suspend fun borrarRetosCompletados()

    @Transaction
    suspend fun resetearProgreso() {
        borrarStats()
        borrarRetosCompletados()
        saveStats(UserStats())
    }
}

// --- 4. LA BASE DE DATOS ---
@Database(entities = [UserStats::class, RetoEntity::class], version = 2, exportSchema = true)
abstract class NumiDatabase : RoomDatabase() {
    abstract fun userStatsDao(): UserStatsDao

    companion object {
        @Volatile
        private var INSTANCE: NumiDatabase? = null

        private val creationCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Insertar datos iniciales cuando la BD se crea por primera vez
                db.execSQL(
                    """
                    INSERT INTO user_stats (id, nombre, xp, numicoins, skinEquipada)
                    VALUES (1, 'Carlos', 0.0, 20, 'Noche Neón')
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE INDEX IF NOT EXISTS index_retos_completados_fecha ON retos_completados(fecha)")
            }
        }

        fun getDatabase(context: Context): NumiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NumiDatabase::class.java,
                    "numi_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(creationCallback)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}