package com.thisisbullish.grass.nfc

import android.app.Activity
import android.app.PendingIntent
import android.content.Intent
import android.content.IntentFilter
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Build
import android.util.Log

class NFCManager(private val activity: Activity) {
    
    companion object {
        private const val TAG = "NFCManager"
    }
    
    private var nfcAdapter: NfcAdapter? = NfcAdapter.getDefaultAdapter(activity)
    private var onTagScanned: ((String) -> Unit)? = null
    
    val isNfcAvailable: Boolean
        get() = nfcAdapter != null
    
    val isNfcEnabled: Boolean
        get() = nfcAdapter?.isEnabled == true
    
    fun setOnTagScannedListener(listener: (String) -> Unit) {
        onTagScanned = listener
    }
    
    fun enableForegroundDispatch() {
        if (nfcAdapter == null) {
            Log.w(TAG, "NFC not available on this device")
            return
        }
        
        val intent = Intent(activity, activity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        
        val pendingIntent = PendingIntent.getActivity(activity, 0, intent, flags)
        
        val techListsArray = arrayOf(
            arrayOf(Ndef::class.java.name),
            arrayOf(android.nfc.tech.NdefFormatable::class.java.name),
            arrayOf(android.nfc.tech.NfcA::class.java.name),
            arrayOf(android.nfc.tech.NfcB::class.java.name)
        )
        
        val filters = arrayOf(
            IntentFilter(NfcAdapter.ACTION_NDEF_DISCOVERED).apply {
                try {
                    addDataType("*/*")
                } catch (e: IntentFilter.MalformedMimeTypeException) {
                    Log.e(TAG, "Malformed mime type", e)
                }
            },
            IntentFilter(NfcAdapter.ACTION_TAG_DISCOVERED),
            IntentFilter(NfcAdapter.ACTION_TECH_DISCOVERED)
        )
        
        try {
            nfcAdapter?.enableForegroundDispatch(activity, pendingIntent, filters, techListsArray)
            Log.d(TAG, "NFC foreground dispatch enabled")
        } catch (e: Exception) {
            Log.e(TAG, "Error enabling NFC foreground dispatch", e)
        }
    }
    
    fun disableForegroundDispatch() {
        try {
            nfcAdapter?.disableForegroundDispatch(activity)
            Log.d(TAG, "NFC foreground dispatch disabled")
        } catch (e: Exception) {
            Log.e(TAG, "Error disabling NFC foreground dispatch", e)
        }
    }
    
    fun handleIntent(intent: Intent): Boolean {
        val action = intent.action
        
        if (action == NfcAdapter.ACTION_NDEF_DISCOVERED ||
            action == NfcAdapter.ACTION_TAG_DISCOVERED ||
            action == NfcAdapter.ACTION_TECH_DISCOVERED) {
            
            val tag: Tag? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(NfcAdapter.EXTRA_TAG, Tag::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(NfcAdapter.EXTRA_TAG)
            }
            
            tag?.let {
                val tagId = getTagId(it)
                Log.d(TAG, "NFC tag scanned: $tagId")
                onTagScanned?.invoke(tagId)
                return true
            }
        }
        
        return false
    }
    
    private fun getTagId(tag: Tag): String {
        // Try to read NDEF message first
        val ndef = Ndef.get(tag)
        if (ndef != null) {
            try {
                ndef.connect()
                val message = ndef.ndefMessage
                if (message != null && message.records.isNotEmpty()) {
                    val record = message.records[0]
                    val payload = String(record.payload, Charsets.UTF_8)
                    ndef.close()
                    if (payload.isNotEmpty()) {
                        return payload
                    }
                }
                ndef.close()
            } catch (e: Exception) {
                Log.w(TAG, "Could not read NDEF message", e)
            }
        }
        
        // Fall back to tag UID
        val uid = tag.id
        return if (uid != null && uid.isNotEmpty()) {
            "grass_tag_${uid.joinToString("") { String.format("%02x", it) }}"
        } else {
            "grass_tag_${System.currentTimeMillis()}"
        }
    }
}


