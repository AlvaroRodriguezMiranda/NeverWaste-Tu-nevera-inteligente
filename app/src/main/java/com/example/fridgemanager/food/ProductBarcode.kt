package com.example.fridgemanager.food

internal enum class ProductBarcodeFormat { EAN_13, EAN_8, UPC_A, UPC_E }

internal fun normalizeProductBarcode(raw: String?, format: ProductBarcodeFormat): String? {
    val digits = raw?.trim()?.takeIf { it.all { digit -> digit in '0'..'9' } } ?: return null
    val normalized = when (format) {
        ProductBarcodeFormat.EAN_13 -> digits.takeIf { it.length == 13 }
        ProductBarcodeFormat.EAN_8 -> digits.takeIf { it.length == 8 }
        ProductBarcodeFormat.UPC_A -> digits.takeIf { it.length == 12 }?.padStart(13, '0')
        ProductBarcodeFormat.UPC_E -> expandUpcE(digits)?.padStart(13, '0')
    }
    return normalized?.takeIf(::isValidProductBarcode)
}

internal fun isValidProductBarcode(code: String): Boolean {
    if (code.length !in listOf(8, 12, 13) || code.any { it !in '0'..'9' }) return false
    val weightedSum = code.reversed().mapIndexed { index, digit ->
        digit.digitToInt() * if (index % 2 == 0) 1 else 3
    }.sum()
    return weightedSum % 10 == 0
}

private fun expandUpcE(code: String): String? {
    if (code.length != 8 || code.first() !in '0'..'1') return null

    // UPC-E representa un GTIN-12 suprimiendo ceros según el último dígito del cuerpo.
    val body = code.substring(1, 7)
    val expanded = when (val last = body.last()) {
        '0', '1', '2' -> body.take(2) + last + "0000" + body.substring(2, 5)
        '3' -> body.take(3) + "00000" + body.substring(3, 5)
        '4' -> body.take(4) + "00000" + body[4]
        else -> body.take(5) + "0000" + last
    }
    return code.first() + expanded + code.last()
}
