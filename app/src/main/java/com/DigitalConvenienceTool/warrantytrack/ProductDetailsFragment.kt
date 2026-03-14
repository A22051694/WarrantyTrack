package com.DigitalConvenienceTool.warrantytrack

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.DigitalConvenienceTool.warrantytrack.data.AppDatabase
import com.DigitalConvenienceTool.warrantytrack.data.ProductRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.DateFormat

class ProductDetailsFragment : Fragment() {

    companion object {
        private const val ARG_PRODUCT_ID = "product_id"

        fun newInstance(productId: Long): ProductDetailsFragment {
            val f = ProductDetailsFragment()
            val args = Bundle()
            args.putLong(ARG_PRODUCT_ID, productId)
            f.arguments = args
            return f
        }
    }

    private var productId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            productId = it.getLong(ARG_PRODUCT_ID, 0)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_product_details, container, false)

        val tvName = view.findViewById<TextView>(R.id.tv_name)
        val tvVendor = view.findViewById<TextView>(R.id.tv_vendor)
        val tvReceipt = view.findViewById<TextView>(R.id.tv_receipt)
        val tvPurchase = view.findViewById<TextView>(R.id.tv_purchase)
        val tvExpiry = view.findViewById<TextView>(R.id.tv_expiry)
        val tvNotes = view.findViewById<TextView>(R.id.tv_notes)
        val btnEdit = view.findViewById<Button>(R.id.button_edit)
        val btnDelete = view.findViewById<Button>(R.id.button_delete)

        val db = AppDatabase.getDatabase(requireContext())
        val repo = ProductRepository(db.productDao())

        CoroutineScope(Dispatchers.Main).launch {
            val product = repo.getById(productId)
            if (product == null) {
                requireActivity().supportFragmentManager.popBackStack()
                return@launch
            }

            val dateFmt = DateFormat.getDateInstance()
            tvName.text = product.name
            tvVendor.text = product.vendor ?: "No vendor specified"
            tvReceipt.text = product.receiptNumber ?: "N/A"
            tvPurchase.text = dateFmt.format(product.purchaseDate)
            tvExpiry.text = dateFmt.format(product.expiryDate)
            tvNotes.text = product.notes ?: ""

            btnEdit.setOnClickListener {
                val frag = AddProductFragment()
                val args = Bundle()
                args.putLong("edit_product_id", product.id)
                frag.arguments = args
                requireActivity().supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, frag)
                    .addToBackStack(null)
                    .commit()
            }

            btnDelete.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Delete Product")
                    .setMessage("Are you sure you want to delete this product?")
                    .setPositiveButton("Delete") { _, _ ->
                        CoroutineScope(Dispatchers.IO).launch {
                            repo.delete(product)
                            CoroutineScope(Dispatchers.Main).launch {
                                requireActivity().supportFragmentManager.popBackStack()
                            }
                        }
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }

        return view
    }
}
