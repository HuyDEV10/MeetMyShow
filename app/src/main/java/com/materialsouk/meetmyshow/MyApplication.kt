package com.materialsouk.meetmyshow

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.ktx.initialize
import timber.log.Timber

// ✅ Không cần khởi tạo PayPal SDK nữa — dùng REST API trực tiếp trong PayPalWebActivity
class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        setupTimber()
        initializeFirebase()
    }

    private fun setupTimber() {
        if (BuildConfig.DEBUG) {
            Timber.plant(object : Timber.DebugTree() {
                override fun createStackElementTag(element: StackTraceElement): String {
                    return "(${element.fileName}:${element.lineNumber})#${element.methodName}"
                }
            })
        }
    }

    private fun initializeFirebase() {
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                Firebase.initialize(this)
                Timber.d("Firebase initialized successfully")
                val firebaseApp = FirebaseApp.getInstance()
                Timber.d("Firebase Auth: ${try { Firebase.auth; true } catch (e: Exception) { false }}")
                Timber.d("Firebase Firestore: ${try { Firebase.firestore; true } catch (e: Exception) { false }}")
            }
        } catch (e: Exception) {
            Timber.e(e, "Firebase initialization failed")
        }
    }
}