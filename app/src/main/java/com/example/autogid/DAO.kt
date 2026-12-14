import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.autogid.CarsEntity
import com.example.autogid.ServicePointEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DAO {
    @Query("SELECT * FROM cars ORDER BY id DESC")
    fun getAllCars(): Flow<List<CarsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cars: CarsEntity)

    @Delete
    suspend fun delete(car: CarsEntity)


    @Query("DELETE FROM cars WHERE id = :carId")
    suspend fun deleteById(carId: Int)


    @Update
    suspend fun update(car: CarsEntity)
}


@Dao
interface ServicePointDao {

    @Query("SELECT * FROM service_points")
    fun getAllPoints(): Flow<List<ServicePointEntity>>

    @Query("SELECT * FROM service_points WHERE type = :type")
    fun getPointsByType(type: String): Flow<List<ServicePointEntity>>

    @Insert
    suspend fun insertPoint(point: ServicePointEntity)

    @Insert
    suspend fun insertPoints(points: List<ServicePointEntity>)

    @Delete
    suspend fun deletePoint(point: ServicePointEntity)

    @Query("DELETE FROM service_points")
    suspend fun deleteAllPoints()

    @Query("SELECT COUNT(*) FROM service_points")
    suspend fun getPointsCount(): Int
}
