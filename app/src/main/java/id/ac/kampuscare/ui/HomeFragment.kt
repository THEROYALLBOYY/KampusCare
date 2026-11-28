package id.ac.kampuscare.ui
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import id.ac.kampuscare.MainActivity
import id.ac.kampuscare.databinding.FragmentHomeBinding
import kotlinx.coroutines.launch
class HomeFragment:Fragment(){private var _b:FragmentHomeBinding?=null;private val b get()=_b!!;private lateinit var vm:NoteViewModel
 override fun onCreateView(i:LayoutInflater,c:ViewGroup?,s:Bundle?):View{_b=FragmentHomeBinding.inflate(i,c,false);vm=ViewModelProvider(requireActivity())[NoteViewModel::class.java];b.btnAdd.setOnClickListener{(activity as MainActivity).openForm()};b.btnSeeList.setOnClickListener{(activity as MainActivity).show(NoteListFragment())};viewLifecycleOwner.lifecycleScope.launch{vm.count.collect{b.txtCount.text=it.toString()}};return b.root}
 override fun onDestroyView(){super.onDestroyView();_b=null}}
