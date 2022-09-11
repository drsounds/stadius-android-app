package se.stadius.app.features.shows

import android.content.Context
import se.stadius.app.features.nodes.OnNodeListFragmentInteractionListener
import se.stadius.app.AstralApplication
import se.stadius.app.features.nodes.NodeRecyclerViewAdapter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import se.stadius.app.R
import se.stadius.app.models.Show
import java.lang.RuntimeException
import java.util.ArrayList

/**
 * A fragment representing a list of Items.
 *
 *
 * Activities containing this fragment MUST implement the [OnNodeListFragmentInteractionListener]
 * interface.
 */
class ShowsFragment : Fragment() {
    // TODO: Customize parameters
    private var mColumnCount = 2
    private var mListener: OnNodeListFragmentInteractionListener? = null
    private val app: AstralApplication? = null
    private var adapter: NodeRecyclerViewAdapter? = null
    private val objects = ArrayList<Show>()
    private var recyclerView: RecyclerView? = null
    private var mCategoryId: String? = null
    private val mViewModel: ShowsViewModel
    private val shows: List<Show> = ArrayList()
    fun refresh() {
        val shows = ArrayList(objects)
        adapter = NodeRecyclerViewAdapter(shows, mListener, requireActivity())
        objects.clear()
        recyclerView!!.adapter = adapter
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (arguments != null) {
            mCategoryId = requireArguments().getString(ARG_CATEGORY_ID)
            mColumnCount = requireArguments().getInt(ARG_COLUMN_COUNT)
        }
        mViewModel.loadShowsInCategory(mCategoryId!!)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_shows_list, container, false)

        // Set the adapter
        if (view is RecyclerView) {
            val context = view.getContext()
            recyclerView = view
            if (mColumnCount <= 1) {
                recyclerView!!.layoutManager = LinearLayoutManager(context)
            } else {
                recyclerView!!.layoutManager = GridLayoutManager(context, mColumnCount)
            }
            adapter = NodeRecyclerViewAdapter(objects, mListener, requireActivity())
            recyclerView!!.adapter = adapter
        }
        return view
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mListener = if (context is OnNodeListFragmentInteractionListener) {
            context
        } else {
            throw RuntimeException(
                context.toString()
                        + " must implement OnListFragmentInteractionListener"
            )
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }

    companion object {
        // TODO: Customize parameter argument names
        private const val ARG_COLUMN_COUNT = "column-count"
        private const val ARG_CATEGORY_ID = "category_id"

        // TODO: Customize parameter initialization
        fun newInstance(columnCount: Int): ShowsFragment {
            val fragment = ShowsFragment()
            val args = Bundle()
            args.putInt(ARG_COLUMN_COUNT, columnCount)
            fragment.arguments = args
            return fragment
        }
    }

    /**
     * Mandatory empty constructor for the fragment manager to instantiate the
     * fragment (e.g. upon screen orientation changes).
     */
    init {
        mViewModel = ShowsViewModel()
    }
}