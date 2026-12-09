package com.example.fridgemanager.ui.fridge

import android.app.Activity
import com.example.fridgemanager.R
import com.example.fridgemanager.food.ProductBarcodeFormat
import com.example.fridgemanager.food.normalizeProductBarcode
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailabilityLight
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning

internal fun scanProductBarcode(activity: Activity, onResult: (barcode: String?, message: Int?) -> Unit) {
    val services = GoogleApiAvailabilityLight.getInstance().isGooglePlayServicesAvailable(activity)
    if (services != ConnectionResult.SUCCESS) {
        onResult(null, R.string.barcode_play_services)
        return
    }

    val options = GmsBarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E)
        .enableAutoZoom()
        .build()
    val scanner = GmsBarcodeScanning.getClient(activity, options)
    val scanTask = try {
        scanner.startScan()
    } catch (_: IllegalStateException) {
        onResult(null, R.string.barcode_scan_error)
        return
    }
    scanTask.addOnCompleteListener { task ->
        if (task.isSuccessful) {
            val barcode = normalizedBarcode(task.result)
            onResult(barcode, if (barcode == null) R.string.barcode_invalid else null)
        } else {
            val errorCode = (task.exception as? MlKitException)?.errorCode
            val message = when {
                task.isCanceled || errorCode == MlKitException.CODE_SCANNER_CANCELLED -> null
                errorCode == MlKitException.CODE_SCANNER_UNAVAILABLE -> {
                    val request = ModuleInstallRequest.newBuilder().addApi(scanner).build()
                    ModuleInstall.getClient(activity.applicationContext).installModules(request)
                        .addOnCompleteListener { install ->
                            onResult(
                                null,
                                if (install.isSuccessful) R.string.barcode_module_pending else R.string.barcode_scan_error
                            )
                        }
                    return@addOnCompleteListener
                }
                errorCode == MlKitException.CODE_SCANNER_GOOGLE_PLAY_SERVICES_VERSION_TOO_OLD ->
                    R.string.barcode_play_services
                else -> R.string.barcode_scan_error
            }
            onResult(null, message)
        }
    }
}

private fun normalizedBarcode(barcode: Barcode): String? {
    val format = when (barcode.format) {
        Barcode.FORMAT_EAN_13 -> ProductBarcodeFormat.EAN_13
        Barcode.FORMAT_EAN_8 -> ProductBarcodeFormat.EAN_8
        Barcode.FORMAT_UPC_A -> ProductBarcodeFormat.UPC_A
        Barcode.FORMAT_UPC_E -> ProductBarcodeFormat.UPC_E
        else -> return null
    }
    return normalizeProductBarcode(barcode.rawValue, format)
}
