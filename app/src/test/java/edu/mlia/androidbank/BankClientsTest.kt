package edu.mlia.androidbank

import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class BankClientsTest {
    @Test
    fun readsJSONAndXMLThroughRetrofit() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(MockResponse().setHeader("Content-Type","application/json")
                .setBody("""[{"id":2,"solde":18.25,"dateCreation":"2026-12-01","type":"EPARGNE"}]"""))
            server.enqueue(MockResponse().setHeader("Content-Type","application/xml")
                .setBody("<List><item><id>2</id><solde>18.25</solde><dateCreation>2026-12-01</dateCreation><type>EPARGNE</type></item></List>"))
            for (xml in listOf(false,true)) {
                val account = RestBank(xml,server.url("/").toString()).list().single()
                assertEquals(2L,account.id!!)
                assertEquals(18.25,account.solde,0.001)
                assertEquals(TypeCompte.EPARGNE,account.type)
                assertEquals(if (xml) "application/xml" else "application/json",server.takeRequest().getHeader("Accept"))
            }
        }
    }

    @Test
    fun readsCreatesAndDeletesAccountThroughLiveSoap() = runBlocking {
        val base = System.getenv("MLIAEDU_TEST_SOAP_URL")
        org.junit.Assume.assumeTrue(base != null)
        val service = SoapBank(requireNotNull(base))
        val ids = service.list().mapNotNull { it.id }.toSet()
        service.create(Account(solde=27.40, dateCreation="2026-12-01", type=TypeCompte.COURANT))
        val account = service.list().single { it.id !in ids }
        assertEquals(27.40,account.solde,0.001)
        service.delete(requireNotNull(account.id))
        assertFalse(service.list().any { it.id == account.id })
    }
}
