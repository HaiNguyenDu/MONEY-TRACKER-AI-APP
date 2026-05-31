package com.example.moneytrackerai.core.common.result

import java.io.IOException
import java.net.SocketTimeoutException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ErrorMapperTest {

    @Test
    fun `maps 401 backend message to unauthorized`() {
        val error = ErrorMapper.fromHttpCode(
            code = 401,
            rawErrorBody = """
                {
                  "success": false,
                  "statusCode": 401,
                  "message": "Invalid email or password",
                  "error": "Unauthorized"
                }
            """.trimIndent(),
        )

        assertTrue(error is AppError.Unauthorized)
        assertEquals("Invalid email or password", (error as AppError.Unauthorized).message)
    }

    @Test
    fun `maps 400 message array to validation details`() {
        val error = ErrorMapper.fromHttpCode(
            code = 400,
            rawErrorBody = """
                {
                  "statusCode": 400,
                  "message": ["email must be an email", "password should not be empty"],
                  "error": "Bad Request"
                }
            """.trimIndent(),
        )

        assertTrue(error is AppError.Validation)
        assertEquals(
            listOf("email must be an email", "password should not be empty"),
            (error as AppError.Validation).details,
        )
    }

    @Test
    fun `maps bill scan not receipt code from details object`() {
        val error = ErrorMapper.fromHttpCode(
            code = 400,
            rawErrorBody = """
                {
                  "success": false,
                  "statusCode": 400,
                  "message": "The uploaded image does not look like a receipt, bill, or invoice",
                  "error": "Bad Request",
                  "details": {
                    "code": "BILL_SCAN_NOT_RECEIPT"
                  }
                }
            """.trimIndent(),
        )

        assertTrue(error is AppError.Validation)
        assertEquals(
            "The uploaded image does not look like a receipt, bill, or invoice",
            (error as AppError.Validation).message,
        )
        assertEquals("BILL_SCAN_NOT_RECEIPT", error.code)
    }

    @Test
    fun `maps 500 malformed body to server fallback`() {
        val error = ErrorMapper.fromHttpCode(
            code = 500,
            rawErrorBody = "<html>server exploded</html>",
            fallbackMessage = "Internal Server Error",
        )

        assertTrue(error is AppError.Server)
        assertEquals("Internal Server Error", (error as AppError.Server).message)
    }

    @Test
    fun `maps io exception to network`() {
        val error = ErrorMapper.fromThrowable(IOException("offline"))

        assertEquals(AppError.Network, error)
    }

    @Test
    fun `maps socket timeout to timeout`() {
        val error = ErrorMapper.fromThrowable(SocketTimeoutException("timeout"))

        assertEquals(AppError.Timeout, error)
    }
}
