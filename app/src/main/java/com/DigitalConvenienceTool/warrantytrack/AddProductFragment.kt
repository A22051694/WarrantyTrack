package com.DigitalConvenienceTool.warrantytrack

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.DigitalConvenienceTool.warrantytrack.data.AppDatabase
import com.DigitalConvenienceTool.warrantytrack.data.Product
import com.DigitalConvenienceTool.warrantytrack.data.ProductRepository
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Calendar

class AddProductFragment : Fragment() {
    private var selectedPurchaseDate: Long = System.currentTimeMillis()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_product, container, false)

        val editName = view.findViewById<TextInputEditText>(R.id.edit_name)
        val editVendor = view.findViewById<TextInputEditText>(R.id.edit_vendor)
        val editPurchaseDate = view.findViewById<TextInputEditText>(R.id.edit_purchase_date)
        val editWarranty = view.findViewById<TextInputEditText>(R.id.edit_warranty_months)
        val editReceipt = view.findViewById<TextInputEditText>(R.id.edit_receipt)
        val editNotes = view.findViewById<TextInputEditText>(R.id.edit_notes)
        val buttonSave = view.findViewById<Button>(R.id.button_save)

        val dateFmt = DateFormat.getDateInstance()
        editPurchaseDate.setText(dateFmt.format(selectedPurchaseDate))

        editPurchaseDate.setOnClickListener {
            val cal = Calendar.getInstance().apply { timeInMillis = selectedPurchaseDate }
            DatePickerDialog(
                requireContext(),
                { _, year, month, dayOfMonth ->
                    cal.set(year, month, dayOfMonth)
                    selectedPurchaseDate = cal.timeInMillis
                    editPurchaseDate.setText(dateFmt.format(selectedPurchaseDate))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        val db = AppDatabase.getDatabase(requireContext())
        val repo = ProductRepository(db.productDao())

        val editProductId = arguments?.getLong("edit_product_id") ?: 0L
        if (editProductId != 0L) {
            CoroutineScope(Dispatchers.Main).launch {
                val existing = repo.getById(editProductId)
                existing?.let { p ->
                    editName.setText(p.name)
                    editVendor.setText(p.vendor ?: "")
                    selectedPurchaseDate = p.purchaseDate
                    editPurchaseDate.setText(dateFmt.format(selectedPurchaseDate))
                    editReceipt.setText(p.receiptNumber ?: "")
                    editNotes.setText(p.notes ?: "")
                    
                    val months = if (p.expiryDate > p.purchaseDate) {
                        val diff = p.expiryDate - p.purchaseDate
                        (diff / (1000L * 60 * 60 * 24 * 30)).toInt()
                    } else 0
                    editWarranty.setText(months.toString())
                }
            }
        }

        buttonSave.setOnClickListener {
            val name = editName.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter a product name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val vendor = editVendor.text.toString().trim().ifEmpty { null }
            val receipt = editReceipt.text.toString().trim().ifEmpty { null }
            val notes = editNotes.text.toString().trim().ifEmpty { null }
            val months = editWarranty.text.toString().toIntOrNull() ?: 0
            
            val cal = Calendar.getInstance().apply { timeInMillis = selectedPurchaseDate }
            if (months > 0) cal.add(Calendar.MONTH, months)
            val expiryDate = cal.timeInMillis

            CoroutineScope(Dispatchers.IO).launch {
                if (editProductId != 0L) {
                    val existing = repo.getById(editProductId)
                    if (existing != null) {
                        val updated = existing.copy(
                            name = name,
                            vendor = vendor,
                            purchaseDate = selectedPurchaseDate,
                            expiryDate = expiryDate,
                            receiptNumber = receipt,
                            notes = notes,
                            updatedAt = System.currentTimeMillis()
                        )
                        repo.update(updated)
                    }
                } else {
                    val product = Product(
                        name = name,
                        vendor = vendor,
                        purchaseDate = selectedPurchaseDate,
                        expiryDate = expiryDate,
                        receiptNumber = receipt,
                        notes = notes,
                        price = null,
                        photoUri = null
                    )
                    repo.insert(product)
                }

                CoroutineScope(Dispatchers.Main).launch {
                    requireActivity().supportFragmentManager.popBackStack()
                }
            }
        }

        return view
    }
}
