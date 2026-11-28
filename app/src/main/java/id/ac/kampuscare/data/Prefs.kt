package id.ac.kampuscare.data
import android.content.Context
class Prefs(context:Context) { private val p=context.getSharedPreferences("kampuscare_prefs",Context.MODE_PRIVATE)
 var newest:Boolean get()=p.getBoolean("newest",true); set(v){p.edit().putBoolean("newest",v).apply()}
 var name:String get()=p.getString("name","")?:""; set(v){p.edit().putString("name",v).apply()}
 var nim:String get()=p.getString("nim","")?:""; set(v){p.edit().putString("nim",v).apply()}
 var kelas:String get()=p.getString("kelas","")?:""; set(v){p.edit().putString("kelas",v).apply()}
}
