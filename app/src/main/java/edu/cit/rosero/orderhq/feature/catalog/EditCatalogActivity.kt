package edu.cit.rosero.orderhq.feature.catalog

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.showToast
import java.io.ByteArrayOutputStream

class EditCatalogActivity : AppCompatActivity(), EditCatalogContract.View {

    companion object {
        const val RESULT_DELETED = 2
    }

    private lateinit var presenter: EditCatalogPresenter
    private lateinit var ivProductImage: ImageView
    private lateinit var etProductName: EditText
    private lateinit var etProductAmount: EditText
    
    private var selectedImageBase64: String? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        uri?.let {
            val base64 = uriToBase64(it)
            if (base64 != null) {
                selectedImageBase64 = base64
                ivProductImage.setImageURI(it)
                ivProductImage.imageTintList = null
                ivProductImage.setPadding(0, 0, 0, 0)
                ivProductImage.scaleType = ImageView.ScaleType.CENTER_CROP
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_catalog)

        ivProductImage = findViewById(R.id.ivProductImage)
        etProductName = findViewById(R.id.etProductName)
        etProductAmount = findViewById(R.id.etProductAmount)

        presenter = EditCatalogPresenter(OrderHQApp.instance.database)
        presenter.attachView(this)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<android.view.View>(R.id.cvImage).setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            presenter.onDeleteClicked()
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            presenter.saveProduct(
                etProductName.text.toString().trim(),
                etProductAmount.text.toString().trim(),
                selectedImageBase64,
            )
        }

        val productId = intent.getStringExtra("PRODUCT_ID") ?: ""
        val name = intent.getStringExtra("PRODUCT_NAME") ?: ""
        val amount = intent.getDoubleExtra("PRODUCT_AMOUNT", 0.0)
        val image = intent.getStringExtra("PRODUCT_IMAGE")

        presenter.loadProduct(productId, name, amount, image)
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.detachView()
    }

    // ── EditCatalogContract.View ─────────────────────────────────────────────

    override fun populateForm(name: String, amount: Double, imageBase64: String?) {
        etProductName.setText(name)
        etProductAmount.setText(if (amount == 0.0) "" else amount.toString())
        selectedImageBase64 = imageBase64

        if (!imageBase64.isNullOrEmpty()) {
            try {
                val bytes = Base64.decode(imageBase64, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                ivProductImage.setImageBitmap(bitmap)
                ivProductImage.imageTintList = null
                ivProductImage.setPadding(0, 0, 0, 0)
                ivProductImage.scaleType = ImageView.ScaleType.CENTER_CROP
            } catch (e: Exception) {
                ivProductImage.setImageResource(R.drawable.ic_placeholder_image)
            }
        }
    }

    override fun showValidationError(message: String) {
        showToast(message)
    }

    override fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Delete Product")
            .setMessage("Are you sure you want to delete this product? This cannot be undone.")
            .setPositiveButton("Delete") { _, _ -> presenter.onDeleteConfirmed() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onProductSaved() {
        showToast("Product updated successfully")
        setResult(RESULT_OK)
        finish()
    }

    override fun onProductDeleted() {
        showToast("Product deleted")
        setResult(RESULT_DELETED)
        finish()
    }

    override fun closeScreen() {
        finish()
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun uriToBase64(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
            val bytes = outputStream.toByteArray()
            Base64.encodeToString(bytes, Base64.DEFAULT)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
