package se.stadius.app.features.record

import android.app.Application
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import com.android.billingclient.api.*
import com.google.common.collect.ImmutableList
import kotlinx.coroutines.*
import se.stadius.app.R
import se.stadius.app.createStadiusService


class RecordBookActivity : AppCompatActivity(), PurchasesUpdatedListener {

    private val purchasesUpdatedListener =
        PurchasesUpdatedListener { billingResult, purchases ->
            // To be implemented in a later section.
        }

    private var billingClient = BillingClient.newBuilder(this)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build()
        )
        .build()
    @OptIn(DelicateCoroutinesApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode ==  BillingClient.BillingResponseCode.OK) {
                    // The BillingClient is ready. You can query purchases here.
                }
            }
            override fun onBillingServiceDisconnected() {
                // Try to restart the connection on the next request to
                // Google Play by calling the startConnection() method.
            }
        })
        setContentView(R.layout.activity_record_book)
        titleTextField = findViewById(R.id.titleTextField)
        descriptionTextField = findViewById(R.id.descriptionTextField)
        uploadTextFileButton = findViewById(R.id.uploadTextFileButton)
        submitButton = findViewById(R.id.submitButton)
        submitButton!!.setOnClickListener {
            GlobalScope.launch {
                requestAudioBookGeneration()
            }
        }
    }
    private var titleTextField : EditText? = null
    private var descriptionTextField : EditText? = null
    private var uploadTextFileButton : Button? = null
    private var submitButton : Button? = null

    private suspend fun requestAudioBookGeneration(
    ) {
        val stadiusService = createStadiusService(this)

        val audiobook = stadiusService.generateAudiobook(
            name = titleTextField!!.text.toString(),
            description = descriptionTextField!!.text.toString(),
            text = "",
            language = "sv"
        )

    }
    suspend fun submitBook() {
        /*
        val params =
            QueryProductDetailsParams.newBuilder()
                .setProductList(
                    ImmutableList.of(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId("create_audiobook")
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build()))


        // leverage queryProductDetails Kotlin extension function
        val productDetailsResult = withContext(Dispatchers.IO) {
            billingClient.queryProductDetails(params.build())
        }
        val productDetails : ProductDetails = productDetailsResult.productDetailsList!![0]
        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                // retrieve a value for "productDetails" by calling queryProductDetailsAsync()
                .setProductDetails(productDetails)
                // to get an offer token, call ProductDetails.subscriptionOfferDetails()
                // for a list of offers that are available to the user
                //.setOfferToken(selectedOfferToken)
                .build()
        )
        // Launch the billing flow
        val billingResult = billingClient.launchBillingFlow(this)
         */
    }
    @OptIn(DelicateCoroutinesApi::class)
    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {

                break;
            }
        } else if (billingResult.responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            // Handle an error caused by a user cancelling the purchase flow.
        } else {
            // Handle any other error codes.
        }
    }
}