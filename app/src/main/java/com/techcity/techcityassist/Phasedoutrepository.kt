package com.techcity.techcityassist

import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * A model that exists in the `phones` spec collection. Whether it is
 * phased out is decided against live inventory at the moment it is needed
 * (see [PhasedOutRepository.phasedOutFor]), never stored.
 *
 * [phone] carries every spec field plus the document's own `colors`; its
 * `ram`/`storage` are left empty because a discontinued model has no single
 * in-stock variant. The option lists come from the document's
 * `storage_extra` (RAM) and `storage` arrays.
 */
data class PhasedOutModel(
    val phone: Phone,
    val ramOptions: List<String>,
    val storageOptions: List<String>
) {
    val key: String get() = modelKey(phone.manufacturer, phone.model)

    /**
     * The `Phone` handed to the comparison screen: all RAM and storage
     * options joined with " / " (the screen formats the units).
     */
    fun toComparisonPhone(): Phone = phone.copy(
        ram = ramOptions.joinToString(" / "),
        storage = storageOptions.joinToString(" / ")
    )
}

/** Case-insensitive identity of a model across inventory and spec docs. */
fun modelKey(manufacturer: String, model: String): String =
    "${manufacturer.trim().lowercase()}|${model.trim().lowercase()}"

/**
 * Session cache of the `phones` collection for the discontinued-model
 * picker. Loaded on first open, reused afterwards (spec FR 17). Thumbnails
 * are fetched per brand on demand and cached here as well.
 */
object PhasedOutRepository {
    private const val TAG = "PhasedOutRepo"

    @Volatile
    private var cachedModels: List<PhasedOutModel>? = null

    private val cachedImages = mutableMapOf<String, PhoneImages>()

    /** All parsed spec documents, deduplicated by model. Throws on a network/permission failure. */
    suspend fun loadAllSpecModels(forceRefresh: Boolean = false): List<PhasedOutModel> {
        if (!forceRefresh) cachedModels?.let { return it }

        val snapshot = FirebaseFirestore.getInstance().collection("phones").get().await()
        val parsed = snapshot.documents.mapNotNull { parseSpecDocument(it) }

        // Duplicate spec docs for one model: keep the most complete one.
        val deduped = parsed
            .groupBy { it.key }
            .map { (_, candidates) -> candidates.maxBy { it.completeness() } }

        cachedModels = deduped
        Log.d(TAG, "Loaded ${deduped.size} spec models")
        return deduped
    }

    /**
     * Models of [deviceType] whose key is not in [availableModelKeys]
     * (keys of every model with On-Hand/On-Display inventory, any variant,
     * any location).
     */
    fun phasedOutFor(
        models: List<PhasedOutModel>,
        deviceType: String,
        availableModelKeys: Set<String>
    ): List<PhasedOutModel> = models.filter { model ->
        model.phone.deviceType.equals(deviceType, ignoreCase = true) &&
                model.key !in availableModelKeys
    }

    /** Image docs for [phoneDocIds], served from cache where possible. Missing docs are simply absent. */
    suspend fun imagesFor(phoneDocIds: List<String>): Map<String, PhoneImages> {
        val result = mutableMapOf<String, PhoneImages>()
        val toFetch = mutableListOf<String>()
        synchronized(cachedImages) {
            phoneDocIds.forEach { id ->
                cachedImages[id]?.let { result[id] = it } ?: toFetch.add(id)
            }
        }
        if (toFetch.isEmpty()) return result

        val db = FirebaseFirestore.getInstance()
        toFetch.forEach { id ->
            try {
                val doc = db.collection("phone_images").document(id).get().await()
                if (doc.exists()) {
                    parsePhoneImagesDocument(doc.id, doc.data)?.let { images ->
                        result[id] = images
                        synchronized(cachedImages) { cachedImages[id] = images }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching images for $id", e)
            }
        }
        return result
    }

    /** Drop everything (e.g. on sign-out). */
    fun clear() {
        cachedModels = null
        synchronized(cachedImages) { cachedImages.clear() }
    }

    // ------------------------------------------------------------------

    private fun parseSpecDocument(doc: DocumentSnapshot): PhasedOutModel? {
        val manufacturer = doc.getString("manufacturer")?.trim().orEmpty()
        val model = doc.getString("model")?.trim().orEmpty()
        if (manufacturer.isEmpty() || model.isEmpty()) return null

        val phone = Phone(
            phoneDocId = doc.id,
            manufacturer = manufacturer,
            model = model,
            colors = stringList(doc.get("colors")),
            chipset = doc.getString("chipset") ?: "",
            frontCamera = doc.getString("frontCamera") ?: "",
            rearCamera = doc.getString("rearCamera") ?: "",
            batteryCapacity = doc.getLong("battery")?.toInt() ?: 0,
            displayType = doc.getString("display") ?: "",
            displaySize = doc.getString("displaySize") ?: "",
            os = doc.getString("os") ?: "",
            network = doc.getString("network") ?: "",
            resolution = doc.getString("resolution") ?: "",
            refreshRate = doc.getLong("resolution_extra")?.toInt() ?: 0,
            wiredCharging = doc.getLong("wiredCharging")?.toInt() ?: 0,
            deviceType = doc.getString("deviceType") ?: "",
            gpu = doc.getString("gpu") ?: "",
            cpu = doc.getString("cpu") ?: ""
        )
        return PhasedOutModel(
            phone = phone,
            ramOptions = stringList(doc.get("storage_extra")),
            storageOptions = stringList(doc.get("storage"))
        )
    }

    /** Firestore arrays may hold strings or numbers; normalise to trimmed strings, dropping blanks. */
    private fun stringList(raw: Any?): List<String> {
        val list = raw as? List<*> ?: return emptyList()
        return list.mapNotNull { item ->
            when (item) {
                null -> null
                is Number -> {
                    val d = item.toDouble()
                    if (d == Math.floor(d)) d.toLong().toString() else d.toString()
                }
                else -> item.toString().trim().ifEmpty { null }
            }
        }
    }

    private fun PhasedOutModel.completeness(): Int {
        val p = phone
        var score = 0
        listOf(
            p.chipset, p.frontCamera, p.rearCamera, p.displayType, p.displaySize,
            p.os, p.network, p.resolution, p.gpu, p.cpu, p.deviceType
        ).forEach { if (it.isNotBlank()) score++ }
        if (p.batteryCapacity > 0) score++
        if (p.refreshRate > 0) score++
        if (p.wiredCharging > 0) score++
        if (p.colors.isNotEmpty()) score++
        if (ramOptions.isNotEmpty()) score++
        if (storageOptions.isNotEmpty()) score++
        return score
    }
}
