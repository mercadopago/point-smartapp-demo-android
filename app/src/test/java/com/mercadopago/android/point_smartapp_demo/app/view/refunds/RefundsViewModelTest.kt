package com.mercadopago.android.point_smartapp_demo.app.view.refunds

import androidx.arch.core.executor.ArchTaskExecutor
import androidx.arch.core.executor.TaskExecutor
import com.mercadolibre.android.point_integration_sdk.nativesdk.exception.GenericErrorCode
import com.mercadolibre.android.point_integration_sdk.nativesdk.refund.provider.RefundError
import com.mercadolibre.android.point_integration_sdk.nativesdk.refund.provider.RefundErrorCode
import com.mercadolibre.android.point_integration_sdk.nativesdk.refund.provider.RefundCallback
import com.mercadolibre.android.point_integration_sdk.nativesdk.refund.provider.RefundProgressStatus
import com.mercadolibre.android.point_integration_sdk.nativesdk.refund.provider.RefundRequest
import com.mercadolibre.android.point_integration_sdk.nativesdk.refund.provider.RefundResponse
import com.mercadolibre.android.point_integration_sdk.nativesdk.refund.provider.RefundStatus
import com.mercadolibre.android.point_integration_sdk.nativesdk.refund.provider.Refunds
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RefundsViewModelTest {
    private val refunds = FakeRefunds()
    private val viewModel = RefundsViewModel().apply { sdkRefundsProvider = { refunds } }

    @Before
    fun setUp() {
        ArchTaskExecutor.getInstance().setDelegate(object : TaskExecutor() {
            override fun executeOnDiskIO(runnable: Runnable) = runnable.run()
            override fun postToMainThread(runnable: Runnable) = runnable.run()
            override fun isMainThread() = true
        })
    }

    @After
    fun tearDown() {
        ArchTaskExecutor.getInstance().setDelegate(null)
    }

    @Test
    fun refundEmitsProgressAndSuccessAndRestoresAvailability() {
        val request = RefundRequest(PAYMENT_ID)
        val response = RefundResponse(refundId = REFUND_ID)
        viewModel.performSdkRefund(request)
        assertTrue(viewModel.sdkLoading.value == true)
        refunds.callback.onProgress(RefundProgressStatus.PROCESSING)
        assertEquals(SdkRefundEvent.Progress(RefundProgressStatus.PROCESSING), viewModel.sdkResult.value)
        refunds.callback.onSuccess(response)
        assertFalse(viewModel.sdkLoading.value == true)
        assertEquals(SdkRefundEvent.Success(response), viewModel.sdkResult.value)
    }

    @Test
    fun unsupportedHostIsSurfacedAsError() {
        val error = RefundError(GenericErrorCode.NOT_SUPPORTED, NOT_SUPPORTED_MESSAGE)
        viewModel.performSdkRefund(RefundRequest(PAYMENT_ID))
        refunds.callback.onError(error)
        assertFalse(viewModel.sdkLoading.value == true)
        assertSame(error, (viewModel.sdkResult.value as SdkRefundEvent.Error).error)
    }

    @Test
    fun timeoutIsSurfacedAsUnknownOutcome() {
        val error = RefundError(RefundErrorCode.RESULT_TIMEOUT, TIMEOUT_MESSAGE)
        viewModel.performSdkRefund(RefundRequest(PAYMENT_ID))

        refunds.callback.onError(error)

        assertFalse(viewModel.sdkLoading.value == true)
        assertEquals(RefundErrorCode.RESULT_TIMEOUT, (viewModel.sdkResult.value as SdkRefundEvent.Error).error.code)
    }

    @Test
    fun hostErrorPreservesGeneratedKey() {
        val error = RefundError(
            code = RefundErrorCode.RESULT_TIMEOUT,
            message = TIMEOUT_MESSAGE,
            status = RefundStatus.ERROR,
            idempotencyKey = GENERATED_KEY,
            hostErrorCode = HOST_TIMEOUT_CODE,
        )
        viewModel.performSdkRefund(RefundRequest(PAYMENT_ID))

        refunds.callback.onError(error)

        val result = (viewModel.sdkResult.value as SdkRefundEvent.Error).error
        assertEquals(GENERATED_KEY, result.idempotencyKey)
        assertEquals(RefundStatus.ERROR, result.status)
        assertFalse(viewModel.sdkLoading.value == true)
    }

    @Test
    fun secondRefundIsIgnoredWhileFirstRequestIsProcessing() {
        val first = RefundRequest(PAYMENT_ID)
        viewModel.performSdkRefund(first)
        viewModel.performSdkRefund(RefundRequest(SECOND_PAYMENT_ID))
        assertEquals(listOf(first), refunds.requests)
    }

    @Test
    fun sdkInternalErrorClearsLoadingAndPreservesSuppliedKey() {
        val request = RefundRequest(PAYMENT_ID, idempotencyKey = SUPPLIED_KEY)
        val error = RefundError(
            code = GenericErrorCode.INTERNAL_ERROR,
            message = INTERNAL_ERROR_MESSAGE,
            idempotencyKey = request.idempotencyKey,
        )

        viewModel.performSdkRefund(request)
        refunds.callback.onError(error)

        assertFalse(viewModel.sdkLoading.value == true)
        assertSame(error, (viewModel.sdkResult.value as SdkRefundEvent.Error).error)
    }

    private class FakeRefunds : Refunds {
        val requests = mutableListOf<RefundRequest>()
        lateinit var callback: RefundCallback
        override fun refund(request: RefundRequest, callback: RefundCallback) {
            requests += request
            this.callback = callback
        }
    }

    private companion object {
        const val PAYMENT_ID = "123"
        const val REFUND_ID = "456"
        const val NOT_SUPPORTED_MESSAGE = "not supported"
        const val TIMEOUT_MESSAGE = "outcome unknown"
        const val GENERATED_KEY = "host-generated-key"
        const val HOST_TIMEOUT_CODE = "RESULT_TIMEOUT"
        const val SUPPLIED_KEY = "refund-key"
        const val INTERNAL_ERROR_MESSAGE = "An unexpected error occurred."
        const val SECOND_PAYMENT_ID = "456"
    }
}
