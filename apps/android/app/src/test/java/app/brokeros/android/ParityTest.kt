package app.brokeros.android

import app.brokeros.android.core.Endpoints
import app.brokeros.android.data.ApiJson
import app.brokeros.android.data.BrokerApi
import app.brokeros.android.data.CommissionIn
import app.brokeros.android.data.Policy
import app.brokeros.android.data.Receipt
import app.brokeros.android.data.RemittedIn
import app.brokeros.android.data.SubscriptionPayment
import app.brokeros.android.data.cancelPolicy
import app.brokeros.android.data.commissionReceipts
import app.brokeros.android.data.httpClient
import app.brokeros.android.data.markRemitted
import app.brokeros.android.data.paymentReceiptUrl
import app.brokeros.android.data.revealIdNumber
import app.brokeros.android.data.setPolicyCommission
import app.brokeros.android.data.setPolicyNumber
import app.brokeros.android.data.subscriptionPayments
import app.brokeros.android.data.voidCommissionReceipt
import app.brokeros.android.data.voidPolicyPayment
import app.brokeros.android.ui.insurance.fractionToPercent
import app.brokeros.android.ui.insurance.percentToFraction
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private val json = headersOf(HttpHeaders.ContentType, "application/json")
private val endpoints = Endpoints("https://app.test", "https://api.test", "https://app.test")
private fun HttpRequestData.text() = (body as? OutgoingContent.ByteArrayContent)?.bytes()?.let(::String).orEmpty()

private const val POLICY = """{"id":"p1","description":"KCB 789C Honda Fit","client":{"id":"c1","display_name":"Achieng"},"insurer_name":"Jubilee",
  "status":"active","currency":"KES","unremitted":"20000.0000","version":3,
  "commission":{"base":"50000.0000","rate":"0.1","gross":"5000.0000","wht_rate":"0.1","wht":"500.0000","vat":"0","net":"4500.0000"},
  "payments":[{"id":"pay1","amount":"20000.0000","paid_on":"2026-12-01","method":"mpesa","paid_to":"agent","remitted_on":null,"voided_at":null},
              {"id":"pay2","amount":"5000.0000","paid_on":"2026-12-02","method":"bank","paid_to":"insurer","voided_at":null},
              {"id":"pay3","amount":"100.0000","paid_on":"2026-12-03","method":"cash","paid_to":"agent","voided_at":"2026-12-04T08:00:00Z","void_reason":"Wrong policy"}]}"""

/** The actions the web has and the app gained so the two match. */
class ParityTest {
    private fun api(seen: MutableList<HttpRequestData>, reply: String = POLICY) =
        BrokerApi(httpClient(MockEngine { r -> seen += r; respond(reply, HttpStatusCode.OK, json) }), endpoints) { "t" }

    @Test fun `a policy reads its commission and which payments still need passing on`() {
        val p = ApiJson.decodeFromString(Policy.serializer(), POLICY)
        assertEquals("4500.0000", p.commission?.net)
        assertEquals("0.1", p.commission?.rate)
        assertEquals(listOf(true, false, false), p.payments.map { it.toRemit })
        assertEquals("Wrong policy", p.payments[2].voidReason)
    }

    @Test fun `commission rates are typed as percentages and sent as fractions`() {
        assertEquals("10", fractionToPercent("0.1000"))
        assertEquals("12.5", fractionToPercent("0.125"))
        assertEquals("0.1", percentToFraction("10"))
        assertEquals("0.125", percentToFraction(" 12.5 "))
        assertNull(percentToFraction("101"))
        assertNull(percentToFraction("ten"))
    }

    @Test fun `policy corrections go to the right endpoints with a reason`() = runTest {
        val seen = mutableListOf<HttpRequestData>()
        val api = api(seen)
        api.cancelPolicy("p1", "Client sold the car")
        api.voidPolicyPayment("p1", "pay1", "Entered twice")
        api.markRemitted("p1", "pay1", RemittedIn("2026-12-11"))
        api.setPolicyCommission("p1", CommissionIn("0.1", "50000"))
        assertEquals(
            listOf("/api/v1/policies/p1/cancel", "/api/v1/policies/p1/payments/pay1/void", "/api/v1/policies/p1/payments/pay1/remitted", "/api/v1/policies/p1/commission"),
            seen.map { it.url.encodedPath },
        )
        assertEquals(HttpMethod.Put, seen[3].method)
        assertTrue(seen[0].text().contains("\"reason\":\"Client sold the car\""))
        assertTrue(seen[2].text().contains("\"remitted_on\":\"2026-12-11\""))
        assertFalse("no reference means none is sent", seen[2].text().contains("reference"))
        assertTrue(seen[3].text().contains("\"rate\":\"0.1\""))
    }

    @Test fun `the policy number is saved against the version on screen, and can be cleared`() = runTest {
        val seen = mutableListOf<HttpRequestData>()
        val api = api(seen)
        api.setPolicyNumber("p1", "JUB/MOT/123", 3)
        api.setPolicyNumber("p1", null, 3)
        assertEquals(HttpMethod.Patch, seen[0].method)
        assertEquals("W/\"3\"", seen[0].headers[HttpHeaders.IfMatch])
        assertTrue(seen[0].text().contains("\"policy_number\":\"JUB/MOT/123\""))
        assertTrue("clearing sends an explicit null", seen[1].text().contains("\"policy_number\":null"))
    }

    @Test fun `commission receipts list for the year and void with a reason`() = runTest {
        val seen = mutableListOf<HttpRequestData>()
        val receipt = """{"id":"r1","insurer_name":"Savanna","received_on":"2026-11-30","net":"5400.0000","wht":"600.0000","lines":[{"policy_id":"p1"},{"policy_id":"p2"}],"voided_at":null}"""
        val list = api(seen, "[$receipt]").commissionReceipts(2026)
        assertEquals(2, list.single().lines.size)
        assertEquals("2026", seen.single().url.parameters["year"])
        val r = ApiJson.decodeFromString(Receipt.serializer(), receipt)
        assertNull(r.voidedAt)
        api(seen, receipt).voidCommissionReceipt("r1", "Recorded twice")
        assertEquals("/api/v1/commission-receipts/r1/void", seen.last().url.encodedPath)
    }

    @Test fun `receipt links, the full ID number and plan payments`() = runTest {
        val seen = mutableListOf<HttpRequestData>()
        assertEquals("https://files.test/r.pdf", api(seen, """{"url":"https://files.test/r.pdf"}""").paymentReceiptUrl("pay9"))
        assertEquals("12345678", api(seen, """{"id_number":"12345678"}""").revealIdNumber("c1"))
        assertEquals("the reveal is a POST, so it is audited", HttpMethod.Post, seen.last().method)
        val history = api(seen, """[{"id":"s1","plan":"agency","billing_cycle":"monthly","amount":"1500.0000","status":"paid","receipt":"SLK4H7XYZ","created_at":"2026-11-01T09:00:00Z"}]""").subscriptionPayments()
        assertEquals(SubscriptionPayment("s1", "paid", "1500.0000", "agency", "SLK4H7XYZ", billingCycle = "monthly", createdAt = "2026-11-01T09:00:00Z"), history.single())
    }
}
