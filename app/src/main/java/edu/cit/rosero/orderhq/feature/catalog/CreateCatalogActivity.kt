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
import androidx.appcompat.app.AppCompatActivity
import edu.cit.rosero.orderhq.R
import edu.cit.rosero.orderhq.app.OrderHQApp
import edu.cit.rosero.orderhq.app.showToast
import java.io.ByteArrayOutputStream

class CreateCatalogActivity : AppCompatActivity(), CreateCatalogContract.View {

    private lateinit var presenter: CreateCatalogPresenter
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
        setContentView(R.layout.activity_create_catalog)

        ivProductImage = findViewById(R.id.ivProductImage)
        etProductName = findViewById(R.id.etProductName)
        etProductAmount = findViewById(R.id.etProductAmount)

        presenter = CreateCatalogPresenter(
            OrderHQApp.instance.database,
            OrderHQApp.instance.preferencesManager,
        )
        presenter.attachView(this)

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<android.view.View>(R.id.cvImage).setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        findViewById<Button>(R.id.btnClear).setOnClickListener {
            presenter.onClearClicked()
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            presenter.saveProduct(
                etProductName.text.toString().trim(),
                etProductAmount.text.toString().trim(),
                selectedImageBase64
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        presenter.detachView()
    }

    // ── CreateCatalogContract.View ───────────────────────────────────────────

    override fun showValidationError(message: String) {
        showToast(message)
    }

    override fun showSaveSuccess() {
        showToast("Product saved successfully")
    }

    override fun showSaveFailure() {
        showToast("Failed to save product")
    }

    override fun clearForm() {
        etProductName.text.clear()
        etProductAmount.text.clear()
        selectedImageBase64 = null
        ivProductImage.setImageResource(R.drawable.ic_placeholder_image)
        ivProductImage.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#555555"))
        ivProductImage.setPadding(40, 40, 40, 40) // Match XML padding
        ivProductImage.scaleType = ImageView.ScaleType.CENTER_INSIDE
    }

    override fun closeScreen() {
        setResult(RESULT_OK)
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
