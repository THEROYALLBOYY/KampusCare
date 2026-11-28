package id.ac.kampuscare.data
import kotlinx.coroutines.flow.Flow
class NoteRepository(private val dao: NoteDao) {
 fun notes(newest: Boolean): Flow<List<Note>> = if(newest) dao.newest() else dao.oldest()
 fun count(): Flow<Int> = dao.count()
 suspend fun find(id: Long)=dao.getById(id)
 suspend fun save(id: Long, title: String, category: String, location: String, description: String): Result<Long> {
  val t=title.trim(); val l=location.trim(); val d=description.trim()
  if(t.length !in 5..100) return Result.failure(IllegalArgumentException("Judul harus 5–100 karakter."))
  if(category !in listOf("Penerangan","Kebersihan","Perabot","Jaringan","Lainnya")) return Result.failure(IllegalArgumentException("Pilih kategori yang valid."))
  if(l.length !in 3..80) return Result.failure(IllegalArgumentException("Lokasi harus 3–80 karakter."))
  if(d.length !in 20..500) return Result.failure(IllegalArgumentException("Deskripsi harus 20–500 karakter."))
  return if(id==0L) Result.success(dao.insert(Note(title=t,category=category,location=l,description=d))) else {
   val old=dao.getById(id) ?: return Result.failure(IllegalStateException("Catatan tidak ditemukan."))
   dao.update(old.copy(title=t,category=category,location=l,description=d)); Result.success(id)
  }
 }
 suspend fun delete(id:Long):Boolean { val note=dao.getById(id) ?: return false; dao.delete(note); return true }
}
