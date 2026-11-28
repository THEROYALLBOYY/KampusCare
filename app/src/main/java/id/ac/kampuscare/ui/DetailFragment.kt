package id.ac.kampuscare.ui
import android.os.Bundle
import android.view.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import id.ac.kampuscare.MainActivity
import id.ac.kampuscare.databinding.FragmentDetailBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch
class DetailFragment:Fragment(){private var _b:FragmentDetailBinding?=null;private val b get()=_b!!;private lateinit var vm:NoteViewModel;private var id=0L
 companion object{fun newInstance(id:Long)=DetailFragment().apply{arguments=Bundle().apply{putLong("id",id)}}}
 override fun onCreateView(i:LayoutInflater,c:ViewGroup?,s:Bundle?):View{_b=FragmentDetailBinding.inflate(i,c,false);id=requireArguments().getLong("id");vm=ViewModelProvider(requireActivity())[NoteViewModel::class.java];viewLifecycleOwner.lifecycleScope.launch{val n=vm.get(id);if(n==null){android.widget.Toast.makeText(requireContext(),"Catatan tidak ditemukan",android.widget.Toast.LENGTH_SHORT).show();requireActivity().onBackPressedDispatcher.onBackPressed()}else{b.detailTitle.text=n.title;b.detailCategory.text="Kategori: ${n.category}";b.detailLocation.text="Lokasi: ${n.location}";b.detailDescription.text=n.description;b.detailDate.text=SimpleDateFormat("dd MMM yyyy, HH:mm",Locale("id")).format(Date(n.createdAt))}}
 b.detailEdit.setOnClickListener{(activity as MainActivity).openForm(id)};b.detailDelete.setOnClickListener{AlertDialog.Builder(requireContext()).setTitle("Hapus catatan?").setMessage("Catatan ini akan dihapus dari perangkat.").setPositiveButton("Hapus"){_,_->vm.delete(id){requireActivity().runOnUiThread{android.widget.Toast.makeText(requireContext(),if(it)"Catatan dihapus" else "Catatan tidak ditemukan",android.widget.Toast.LENGTH_SHORT).show();(activity as MainActivity).show(NoteListFragment())}}}.setNegativeButton("Batal",null).show()};return b.root}
 override fun onDestroyView(){super.onDestroyView();_b=null}}
