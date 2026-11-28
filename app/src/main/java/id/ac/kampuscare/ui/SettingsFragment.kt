package id.ac.kampuscare.ui
import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import id.ac.kampuscare.data.Prefs
import id.ac.kampuscare.databinding.FragmentSettingsBinding
class SettingsFragment:Fragment(){private var _b:FragmentSettingsBinding?=null;private val b get()=_b!!;private lateinit var prefs:Prefs
 override fun onCreateView(i:LayoutInflater,c:ViewGroup?,s:Bundle?):View{_b=FragmentSettingsBinding.inflate(i,c,false);prefs=Prefs(requireContext());b.radioNewest.isChecked=prefs.newest;b.radioOldest.isChecked=!prefs.newest;b.orderGroup.setOnCheckedChangeListener{_,checked->prefs.newest=checked==b.radioNewest.id;(androidx.lifecycle.ViewModelProvider(requireActivity())[NoteViewModel::class.java]).setNewest(prefs.newest)};b.nameInput.setText(prefs.name);b.nimInput.setText(prefs.nim);b.classInput.setText(prefs.kelas);b.saveIdentity.setOnClickListener{prefs.name=b.nameInput.text.toString().trim();prefs.nim=b.nimInput.text.toString().trim();prefs.kelas=b.classInput.text.toString().trim();Toast.makeText(requireContext(),"Identitas disimpan",Toast.LENGTH_SHORT).show()};return b.root}
 override fun onDestroyView(){super.onDestroyView();_b=null}}
