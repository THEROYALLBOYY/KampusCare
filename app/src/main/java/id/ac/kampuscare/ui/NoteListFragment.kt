package id.ac.kampuscare.ui
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import id.ac.kampuscare.MainActivity
import id.ac.kampuscare.databinding.FragmentListBinding
import kotlinx.coroutines.launch
class NoteListFragment:Fragment(){private var _b:FragmentListBinding?=null;private val b get()=_b!!;private lateinit var vm:NoteViewModel;private lateinit var adapter:NoteAdapter
 override fun onCreateView(i:LayoutInflater,c:ViewGroup?,s:Bundle?):View{_b=FragmentListBinding.inflate(i,c,false);vm=ViewModelProvider(requireActivity())[NoteViewModel::class.java];adapter=NoteAdapter{(activity as MainActivity).openDetail(it.id)};b.recyclerNotes.layoutManager=LinearLayoutManager(requireContext());b.recyclerNotes.adapter=adapter;viewLifecycleOwner.lifecycleScope.launch{vm.notes.collect{adapter.submit(it);b.txtEmpty.visibility=if(it.isEmpty())View.VISIBLE else View.GONE}};return b.root}
 override fun onDestroyView(){super.onDestroyView();_b=null}}
