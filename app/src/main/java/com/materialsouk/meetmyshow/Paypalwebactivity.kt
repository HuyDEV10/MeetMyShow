package com.materialsouk.meetmyshow

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

/**
 * PayPalWebActivity — Thanh toán PayPal qua WebView + REST API Sandbox
 *
 * Luồng hoạt động:
 *  1. Gọi PayPal REST API để tạo Order → nhận approvalUrl
 *  2. Mở approvalUrl trong WebView để người dùng đăng nhập & approve
 *  3. PayPal redirect về returnUrl → bắt URL → capture order
 *  4. Trả kết quả SUCCESS về SeatingActivity
 *
 * HƯỚNG DẪN LẤY CREDENTIALS SANDBOX:
 *  1. Vào https://developer.paypal.com/dashboard/
 *  2. Apps & Credentials → Sandbox → tạo app → copy Client ID + Secret
 *  3. Dán vào strings.xml:
 *       <string name="paypal_client_id">YOUR_CLIENT_ID</string>
 *       <string name="paypal_client_secret">YOUR_CLIENT_SECRET</string>
 */
class PayPalWebActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private val client = OkHttpClient()

    // URL PayPal sẽ redirect về sau khi approve/cancel
    private val RETURN_URL = "https://meetmyshow.app/paypal/return"
    private val CANCEL_URL = "https://meetmyshow.app/paypal/cancel"
    private val PAYPAL_SANDBOX_BASE = "https://api-m.sandbox.paypal.com"

    companion object {
        const val EXTRA_AMOUNT = "amount"
        const val RESULT_SUCCESS = Activity.RESULT_OK
        const val RESULT_FAILED = Activity.RESULT_CANCELED
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).also {
            it.settings.javaScriptEnabled = true
            it.settings.domStorageEnabled = true
        }
        setContentView(webView)

        val amount = intent.getStringExtra(EXTRA_AMOUNT) ?: "1.00"

        // Bước 1: Lấy Access Token rồi tạo Order
        getAccessToken { token ->
            if (token != null) {
                createOrder(token, amount) { approvalUrl, orderId ->
                    if (approvalUrl != null) {
                        runOnUiThread { loadPayPalPage(approvalUrl, orderId!!, token) }
                    } else {
                        runOnUiThread { setResult(RESULT_FAILED); finish() }
                    }
                }
            } else {
                runOnUiThread { setResult(RESULT_FAILED); finish() }
            }
        }
    }

    // ===================== Lấy Access Token =====================
    private fun getAccessToken(callback: (String?) -> Unit) {
        val clientId = getString(R.string.paypal_client_id)
        val secret = getString(R.string.paypal_client_secret)
        val credentials = okhttp3.Credentials.basic(clientId, secret)

        val body = "grant_type=client_credentials"
            .toRequestBody("application/x-www-form-urlencoded".toMediaType())

        val request = Request.Builder()
            .url("$PAYPAL_SANDBOX_BASE/v1/oauth2/token")
            .addHeader("Authorization", credentials)
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = callback(null)
            override fun onResponse(call: Call, response: Response) {
                val token = response.body?.string()?.let {
                    JSONObject(it).optString("access_token")
                }
                callback(token)
            }
        })
    }

    // ===================== Tạo Order =====================
    private fun createOrder(token: String, amount: String, callback: (String?, String?) -> Unit) {
        val json = JSONObject().apply {
            put("intent", "CAPTURE")
            put("purchase_units", org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("amount", JSONObject().apply {
                        put("currency_code", "USD")
                        put("value", amount)
                    })
                })
            })
            put("application_context", JSONObject().apply {
                put("return_url", RETURN_URL)
                put("cancel_url", CANCEL_URL)
                put("brand_name", "MeetMyShow")
                put("user_action", "PAY_NOW")
            })
        }

        val body = json.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("$PAYPAL_SANDBOX_BASE/v2/checkout/orders")
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = callback(null, null)
            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: return callback(null, null)
                val obj = JSONObject(body)
                val orderId = obj.optString("id")
                val approvalUrl = obj.optJSONArray("links")?.let { links ->
                    (0 until links.length())
                        .map { links.getJSONObject(it) }
                        .firstOrNull { it.getString("rel") == "approve" }
                        ?.getString("href")
                }
                callback(approvalUrl, orderId)
            }
        })
    }

    // ===================== Capture Order =====================
    private fun captureOrder(token: String, orderId: String) {
        val body = "{}".toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("$PAYPAL_SANDBOX_BASE/v2/checkout/orders/$orderId/capture")
            .addHeader("Authorization", "Bearer $token")
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread { setResult(RESULT_FAILED); finish() }
            }
            override fun onResponse(call: Call, response: Response) {
                val status = response.body?.string()?.let {
                    JSONObject(it).optString("status")
                }
                runOnUiThread {
                    if (status == "COMPLETED") {
                        setResult(RESULT_SUCCESS)
                    } else {
                        setResult(RESULT_FAILED)
                    }
                    finish()
                }
            }
        })
    }

    // ===================== Mở WebView =====================
    private fun loadPayPalPage(approvalUrl: String, orderId: String, token: String) {
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val url = request.url.toString()
                return when {
                    url.startsWith(RETURN_URL) -> {
                        // Người dùng đã approve → capture
                        captureOrder(token, orderId)
                        true
                    }
                    url.startsWith(CANCEL_URL) -> {
                        setResult(RESULT_FAILED)
                        finish()
                        true
                    }
                    else -> false
                }
            }
        }
        webView.loadUrl(approvalUrl)
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack()
        else {
            setResult(RESULT_FAILED)
            super.onBackPressed()
        }
    }
}