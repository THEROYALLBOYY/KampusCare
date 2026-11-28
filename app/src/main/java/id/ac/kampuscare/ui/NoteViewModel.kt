package id.ac.kampuscare.ui
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.ac.kampuscare.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
class NoteViewModel(app:Application):AndroidViewModel(app) {
 private val repo=NoteRepository(AppDatabase.get(app).noteDao()); private val prefs=Prefs(app)
 private val order=MutableStateFlow(prefs.newest)
 val notes=order.flatMapLatest { repo.notes(it) }.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000), emptyList())
 val count=repo.count().stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),0)
 fun setNewest(v:Boolean){prefs.newest=v;order.value=v}
 suspend fun get(id:Long)=repo.find(id)
 suspend fun save(id:Long,t:String,c:String,l:String,d:String)=repo.save(id,t,c,l,d)
 fun delete(id:Long,done:(Boolean)->Unit){viewModelScope.launch { done(repo.delete(id)) }}
}
