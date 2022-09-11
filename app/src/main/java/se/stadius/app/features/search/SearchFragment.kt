package se.stadius.app.features.search

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import se.stadius.app.R

class SearchFragment : Fragment() {

    /*
    companion object {
        fun newInstance() = SearchFragment()
    }
    */

    private lateinit var viewModel: SearchViewModel2

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (activity != null) {
            requireActivity().onSearchRequested()
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel = ViewModelProvider(this)[SearchViewModel2::class.java]
        // TODO: Use the ViewModel
    }

}