package vn.edu.vlsc.kiemtra_dinhky_2500114939

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import vn.edu.vlsc.kiemtra_dinhky_2500114939.databinding.ActivityMainBinding
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var cameraProvider: ProcessCameraProvider? = null
    private val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    private var isPaused = false
    private val scannedTextList = mutableListOf<String>()
    private val adapter = TextAdapter()

    private val textAnalyzer = TextAnalyzer { newLines ->
        if (!isPaused && newLines.isNotEmpty()) {
            runOnUiThread {
                var added = false
                for (line in newLines) {
                    if (line.isNotBlank() && !scannedTextList.contains(line)) {
                        scannedTextList.add(line)
                        added = true
                    }
                }
                if (added) {
                    updateUiList()
                }
            }
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            showPermissionDeniedStatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupRecyclerView()
        setupListeners()
        checkCameraPermission()
    }

    private fun setupRecyclerView() {
        binding.rvScannedText.layoutManager = LinearLayoutManager(this)
        binding.rvScannedText.adapter = adapter
        updateUiList()
    }

    private fun setupListeners() {
        binding.btnPauseResume.setOnClickListener {
            togglePauseResume()
        }

        binding.btnCopy.setOnClickListener {
            copyToClipboard()
        }

        binding.btnClear.setOnClickListener {
            clearScannedList()
        }
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            try {
                cameraProvider = cameraProviderFuture.get()
                bindCameraUseCases()
            } catch (e: Exception) {
                Log.e(TAG, "ProcessCameraProvider error", e)
                binding.tvStatus.setText(R.string.status_camera_error)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun bindCameraUseCases() {
        val provider = cameraProvider ?: return

        val preview = Preview.Builder().build().also {
            it.surfaceProvider = binding.previewView.surfaceProvider
        }

        val imageAnalysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also {
                it.setAnalyzer(analysisExecutor, textAnalyzer)
            }

        try {
            provider.unbindAll()
            provider.bindToLifecycle(
                this,
                CameraSelector.DEFAULT_BACK_CAMERA,
                preview,
                imageAnalysis
            )
        } catch (e: Exception) {
            Log.e(TAG, "Camera binding failed", e)
            binding.tvStatus.setText(R.string.status_camera_error)
        }
    }

    private fun togglePauseResume() {
        isPaused = !isPaused
        textAnalyzer.isPaused = isPaused

        if (isPaused) {
            binding.btnPauseResume.setText(R.string.btn_resume)
            binding.tvStatus.setText(R.string.status_paused)
        } else {
            binding.btnPauseResume.setText(R.string.btn_pause)
            binding.tvStatus.setText(R.string.status_scanning)
        }
    }

    private fun copyToClipboard() {
        if (scannedTextList.isEmpty()) {
            Toast.makeText(this, R.string.toast_empty_copy, Toast.LENGTH_SHORT).show()
            return
        }

        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Scanned Text", scannedTextList.joinToString("\n"))
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, R.string.toast_copied, Toast.LENGTH_SHORT).show()
    }

    private fun clearScannedList() {
        scannedTextList.clear()
        updateUiList()
    }

    private fun updateUiList() {
        val items = scannedTextList.map { TextItem(id = UUID.nameUUIDFromBytes(it.toByteArray()).toString(), text = it) }
        adapter.submitList(items)

        binding.tvItemCount.text = getString(R.string.status_item_count, scannedTextList.size)

        if (scannedTextList.isEmpty()) {
            binding.tvEmptyHint.visibility = View.VISIBLE
            binding.rvScannedText.visibility = View.GONE
        } else {
            binding.tvEmptyHint.visibility = View.GONE
            binding.rvScannedText.visibility = View.VISIBLE
        }
    }

    private fun showPermissionDeniedStatus() {
        binding.tvStatus.setText(R.string.status_permission_denied)
        Toast.makeText(this, R.string.status_permission_denied, Toast.LENGTH_LONG).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraProvider?.unbindAll()
        textAnalyzer.close()
        analysisExecutor.shutdown()
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}
