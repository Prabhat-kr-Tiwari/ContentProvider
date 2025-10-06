package com.prabhat.contentprovider

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.MutableLiveData
import com.prabhat.contentprovider.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private var _binding: ActivityMainBinding? = null
    private val binding: ActivityMainBinding
        get() = _binding!!
    private val list: MutableLiveData<MutableSet<String>> = MutableLiveData()

    private lateinit var requestPermissionLauncher: ActivityResultLauncher<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        _binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        requestPermissionLauncher =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) {
                    list.postValue(getContactList())
                }
            }

        list.postValue(getContactList())
        list.observe(this) {
            it?.let {
                binding.rvContacts.adapter = MainAdapter(it.toList())
            }
        }
    }

    @SuppressLint("Range")
    private fun getContactList(): MutableSet<String> {
        val set = mutableSetOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val hasPermission = ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                val contentResolver = applicationContext.contentResolver
                val cursor = contentResolver.query(
                    ContactsContract.Contacts.CONTENT_URI,
                    null,
                    null,
                    null,
                    null
                )

                cursor?.use {
                    val nameColumnIndex = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    if (nameColumnIndex >= 0 && it.moveToFirst()) {
                        do {
                            val name = it.getString(nameColumnIndex)
                            if (!name.isNullOrEmpty()) {
                                set.add(name)
                            }
                        } while (it.moveToNext())
                    }
                }
            } else {
                requestPermissionLauncher.launch(android.Manifest.permission.READ_CONTACTS)
            }
        }

        return set
    }
}