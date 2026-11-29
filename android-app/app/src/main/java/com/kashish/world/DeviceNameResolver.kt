package com.kashish.world

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import java.util.Locale

/**
 * Resolves a human-friendly marketing device name (e.g. "Redmi A1", "iQOO Z10")
 * instead of raw internal OEM model codes (e.g. "Xiaomi 220733SI" or "vivo I2407").
 */
object DeviceNameResolver {

    @Volatile
    private var cachedFriendlyName: String? = null

    private val MARKET_NAME_PROPS = listOf(
        "ro.product.marketname",
        "ro.product.odm.marketname",
        "ro.product.vendor.marketname",
        "ro.product.system.marketname",
        "ro.vendor.oplus.market.name",
        "ro.oppo.market.name",
        "ro.realme.market.name",
        "ro.vivo.product.release.name",
        "ro.iqoo.market.name",
        "ro.vivo.market.name",
        "ro.config.marketing_name"
    )

    private val KNOWN_BRAND_PREFIXES = listOf(
        "redmi", "poco", "iqoo", "vivo", "xiaomi", "realme", "oppo",
        "oneplus", "samsung", "galaxy", "motorola", "moto", "nothing",
        "pixel", "google", "iphone", "infinix", "tecno", "lava", "honor", "huawei"
    )

    // Exact OEM model-code -> marketing name lookup for common Indian & global devices
    private val MODEL_CODE_MAP: Map<String, String> = mapOf(
        // Redmi A1 / A1+ / A2 / A3
        "220733SI" to "Redmi A1",
        "220733SG" to "Redmi A1",
        "220733SL" to "Redmi A1",
        "220733SH" to "Redmi A1",
        "220733SPI" to "Redmi A1+",
        "23026RN54G" to "Redmi A2",
        "23028RN4DG" to "Redmi A2",
        "23028RN4DI" to "Redmi A2",
        "23028RNCAG" to "Redmi A2+",
        "23129RN51X" to "Redmi A3",
        "23129RN51H" to "Redmi A3",
        "2404ARN45I" to "Redmi A3x",
        // Popular Redmi / Redmi Note models
        "2201117TI" to "Redmi Note 11",
        "2201117TG" to "Redmi Note 11",
        "22111317I" to "Redmi Note 12 5G",
        "23021RAA2Y" to "Redmi Note 12",
        "2312DRA50I" to "Redmi Note 13 Pro 5G",
        "2312CRAD3I" to "Redmi Note 13 5G",
        "23053RN02I" to "Redmi 12",
        "23076RN4BI" to "Redmi 12 5G",
        "23124RN87I" to "Redmi 13C",
        "23124RN87G" to "Redmi 13C",
        "24040RN64Y" to "Redmi 13 5G",
        "2409BRN2CI" to "Redmi 14C",
        "2411DRN47I" to "Redmi 14C 5G",
        // iQOO models
        "I2407" to "iQOO Z10",
        "I2408" to "iQOO Z10x",
        "I2409" to "iQOO Z10 Lite",
        "I2406" to "iQOO Z10 Turbo",
        "V2452A" to "iQOO Z10",
        "I2401" to "iQOO Z9",
        "I2402" to "iQOO Z9x",
        "I2403" to "iQOO Z9s",
        "I2404" to "iQOO Z9s Pro",
        "I2301" to "iQOO Neo 7 Pro",
        "I2302" to "iQOO Z7 Pro",
        "I2304" to "iQOO Z7s",
        "I2218" to "iQOO Neo 7",
        "I2216" to "iQOO Z7",
        "I2213" to "iQOO Neo 6",
        "I2017" to "iQOO Z5",
        "I2201" to "iQOO Z6",
        "I2202" to "iQOO Z6 Pro",
        // Popular Samsung models
        "SM-A145F" to "Samsung Galaxy A14",
        "SM-A146B" to "Samsung Galaxy A14 5G",
        "SM-A155F" to "Samsung Galaxy A15",
        "SM-A156B" to "Samsung Galaxy A15 5G",
        "SM-A346E" to "Samsung Galaxy A34 5G",
        "SM-A546E" to "Samsung Galaxy A54 5G",
        "SM-A556E" to "Samsung Galaxy A55 5G",
        "SM-M146B" to "Samsung Galaxy M14 5G",
        "SM-M346B" to "Samsung Galaxy M34 5G",
        "SM-S918B" to "Samsung Galaxy S23 Ultra",
        "SM-S928B" to "Samsung Galaxy S24 Ultra"
    )

    fun getFriendlyDeviceName(context: Context? = null): String {
        cachedFriendlyName?.let { if (it.isNotBlank()) return it }

        val rawModel = (Build.MODEL ?: "").trim()
        val upperModel = rawModel.uppercase(Locale.US)
        val rawBrand = (Build.BRAND ?: "").trim()
        val rawManufacturer = (Build.MANUFACTURER ?: "").trim()

        // 1. Direct lookup table match by Build.MODEL (most reliable on Android Go / stripped ROMs)
        MODEL_CODE_MAP[upperModel]?.let { mapped ->
            cachedFriendlyName = mapped
            return mapped
        }

        // 2. Check OEM system properties (ro.product.marketname, ro.iqoo.market.name, etc.)
        for (prop in MARKET_NAME_PROPS) {
            val valStr = getSystemProperty(prop)
            if (isMeaningfulMarketName(valStr, rawModel)) {
                val formatted = formatWithBrand(valStr, rawBrand, rawManufacturer)
                cachedFriendlyName = formatted
                return formatted
            }
        }

        // 3. Check user/system Settings.Global device_name and Settings.Secure bluetooth_name
        if (context != null) {
            val settingsCandidate = readSettingsDeviceName(context)
            if (isMeaningfulMarketName(settingsCandidate, rawModel)) {
                val formatted = formatWithBrand(settingsCandidate, rawBrand, rawManufacturer)
                cachedFriendlyName = formatted
                return formatted
            }
        }

        // 4. Smart fallback: avoid ugly duplication and format Brand + Model cleanly
        val fallback = formatWithBrand(rawModel, rawBrand, rawManufacturer)
            .ifBlank { "Android Device" }
        cachedFriendlyName = fallback
        return fallback
    }

    fun getRawHardwareModel(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL}".trim()
    }

    @SuppressLint("PrivateApi")
    private fun getSystemProperty(key: String): String {
        return try {
            val spClass = Class.forName("android.os.SystemProperties")
            val getMethod = spClass.getMethod("get", String::class.java, String::class.java)
            (getMethod.invoke(null, key, "") as? String)?.trim() ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun readSettingsDeviceName(context: Context): String {
        val cr = context.contentResolver ?: return ""
        val candidates = mutableListOf<String>()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
                Settings.Global.getString(cr, Settings.Global.DEVICE_NAME)?.let { candidates.add(it) }
            }
            Settings.Global.getString(cr, "device_name")?.let { candidates.add(it) }
        } catch (_: Exception) {}
        try {
            Settings.Secure.getString(cr, "bluetooth_name")?.let { candidates.add(it) }
        } catch (_: Exception) {}
        try {
            Settings.System.getString(cr, "device_name")?.let { candidates.add(it) }
        } catch (_: Exception) {}

        for (raw in candidates) {
            val cleaned = raw.trim()
            if (cleaned.isNotBlank() && !cleaned.equals("android", ignoreCase = true)) {
                return cleaned
            }
        }
        return ""
    }

    private fun isMeaningfulMarketName(candidate: String, rawModel: String): Boolean {
        val c = candidate.trim()
        if (c.length < 2) return false
        if (c.equals("unknown", ignoreCase = true) || c.equals("null", ignoreCase = true)) return false
        // Ignore if it's literally the same ugly alphanumeric SKU code (e.g. "220733SI" or "I2407")
        if (c.equals(rawModel, ignoreCase = true) && looksLikeInternalModelCode(c)) return false
        return true
    }

    private fun looksLikeInternalModelCode(value: String): Boolean {
        val trimmed = value.trim()
        // e.g. 220733SI, SM-A145F, I2407, V2310, RMX3710, CPH2523
        return Regex("""^(?:\d{6}[A-Z]{1,4}|[IV]\d{4}[A-Z]?|SM-[A-Z0-9]+|RMX\d+|CPH\d+|M\d{4}[A-Z0-9]+)$""", RegexOption.IGNORE_CASE)
            .matches(trimmed)
    }

    private fun formatWithBrand(name: String, rawBrand: String, rawManufacturer: String): String {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return ""

        val lowerName = cleanName.lowercase(Locale.US)
        // If market/device name already starts with a recognizable brand (e.g., "Redmi A1", "iQOO Z10", "Galaxy A54")
        if (KNOWN_BRAND_PREFIXES.any { lowerName.startsWith(it) }) {
            return cleanName
        }

        val brandCandidate = when {
            rawBrand.isNotBlank() && !rawBrand.equals("google", ignoreCase = true) -> rawBrand
            rawManufacturer.isNotBlank() -> rawManufacturer
            else -> ""
        }.trim()

        if (brandCandidate.isBlank()) return cleanName
        if (lowerName.contains(brandCandidate.lowercase(Locale.US))) {
            return cleanName
        }

        val formattedBrand = brandCandidate.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString()
        }
        return "$formattedBrand $cleanName"
    }
}
