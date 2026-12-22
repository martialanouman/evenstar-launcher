package app.evenstar.launcher.adapter.persistence.room

import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import java.io.File
import org.json.JSONObject

private val SCHEMAS =
    File("schemas/app.evenstar.launcher.adapter.persistence.room.EvenstarDatabase")

/**
 * Crée une base [version] depuis le schéma exporté, puis exécute [seed]. Room la migre et valide
 * le schéma à l'ouverture. (MigrationTestHelper lit les schémas dans les assets de l'APK de test,
 * que Robolectric ne charge pas.)
 */
fun createFromSchema(file: File, version: Int, vararg seed: String) {
    val schema = JSONObject(File(SCHEMAS, "$version.json").readText()).getJSONObject("database")
    val entities = schema.getJSONArray("entities")
    file.parentFile!!.mkdirs()
    AndroidSQLiteDriver().open(file.path).apply {
        for (i in 0 until entities.length()) {
            val entity = entities.getJSONObject(i)
            val table = entity.getString("tableName")
            execSQL(entity.getString("createSql").replace("\${TABLE_NAME}", table))
            val indices = entity.optJSONArray("indices") ?: continue
            for (j in 0 until indices.length()) {
                execSQL(
                    indices.getJSONObject(j).getString("createSql").replace("\${TABLE_NAME}", table)
                )
            }
        }
        seed.forEach(::execSQL)
        execSQL("PRAGMA user_version = $version")
        close()
    }
}
