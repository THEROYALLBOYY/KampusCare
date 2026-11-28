package id.ac.kampuscare
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import id.ac.kampuscare.databinding.ActivityMainBinding
import id.ac.kampuscare.ui.*
class MainActivity:AppCompatActivity(){private lateinit var b:ActivityMainBinding
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);b=ActivityMainBinding.inflate(layoutInflater);setContentView(b.root)
 if(savedInstanceState==null) show(HomeFragment())
 b.bottomNav.setOnItemSelectedListener { item -> when(item.itemId){R.id.nav_home->show(HomeFragment());R.id.nav_list->show(NoteListFragment());R.id.nav_settings->show(SettingsFragment())};true }
 }
 fun show(fragment:Fragment){supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer,fragment).commit()}
 fun openDetail(id:Long){show(DetailFragment.newInstance(id));b.bottomNav.menu.findItem(R.id.nav_list).isChecked=true}
 fun openForm(id:Long=0){startActivity(android.content.Intent(this,FormActivity::class.java).putExtra(FormActivity.EXTRA_ID,id))}
}
