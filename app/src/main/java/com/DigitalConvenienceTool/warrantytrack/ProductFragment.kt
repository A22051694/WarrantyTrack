package com.DigitalConvenienceTool.warrantytrack

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.DigitalConvenienceTool.warrantytrack.data.AppDatabase
import com.DigitalConvenienceTool.warrantytrack.data.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * A fragment representing a list of Items.
 */
class ProductFragment : Fragment() {

    private var columnCount = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        arguments?.let {
            columnCount = it.getInt(ARG_COLUMN_COUNT)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_product_list, container, false)

        // Set the adapter and observe DB
        if (view is RecyclerView) {
            val db = AppDatabase.getDatabase(requireContext())
            val repo = ProductRepository(db.productDao())
            val adapter = ProductRecyclerViewAdapter(listOf()) { product ->
                requireActivity().supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, ProductDetailsFragment.newInstance(product.id))
                    .addToBackStack(null)
                    .commit()
            }

            with(view) {
                layoutManager = when {
                    columnCount <= 1 -> LinearLayoutManager(context)
                    else -> GridLayoutManager(context, columnCount)
                }
                this.adapter = adapter
            }

            CoroutineScope(Dispatchers.Main).launch {
                repo.getAll().collect { list ->
                    adapter.updateData(list)
                }
            }
        }
        return view
    }

    companion object {

        // TODO: Customize parameter argument names
        const val ARG_COLUMN_COUNT = "column-count"

        // TODO: Customize parameter initialization
        @JvmStatic
        fun newInstance(columnCount: Int) =
            ProductFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_COLUMN_COUNT, columnCount)
                }
            }
    }
}