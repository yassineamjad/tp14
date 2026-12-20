package edu.mlia.androidbank

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.ksoap2.SoapEnvelope
import org.ksoap2.serialization.MarshalFloat
import org.ksoap2.serialization.SoapObject
import org.ksoap2.serialization.SoapSerializationEnvelope
import org.ksoap2.transport.HttpTransportSE

class SoapBank(private val url: String = BuildConfig.SOAP_URL) : BankRepository {
    override val canEdit = false

    override suspend fun list(): List<Account> = withContext(Dispatchers.IO) {
        val response = invoke("getComptes")
        (0 until response.propertyCount).mapNotNull { index ->
            val item = response.getProperty(index) as? SoapObject ?: return@mapNotNull null
            Account(
                id = item.getPropertySafelyAsString("id").toLong(),
                solde = item.getPropertySafelyAsString("solde").toDouble(),
                dateCreation = item.getPropertySafelyAsString("dateCreation").take(10),
                type = TypeCompte.valueOf(item.getPropertySafelyAsString("type")),
            )
        }
    }

    override suspend fun create(account: Account) = withContext(Dispatchers.IO) {
        invoke("createCompte", mapOf("solde" to account.solde, "type" to account.type.name))
        Unit
    }

    override suspend fun update(account: Account) {
        throw UnsupportedOperationException("Le contrat SOAP ne propose pas la modification.")
    }

    override suspend fun delete(id: Long) = withContext(Dispatchers.IO) {
        invoke("deleteCompte", mapOf("id" to id))
        Unit
    }

    private fun invoke(operation: String, parameters: Map<String, Any> = emptyMap()): SoapObject {
        val namespace = "http://service.tp13.tp.com/"
        val request = SoapObject(namespace, operation)
        parameters.forEach { (name, value) -> request.addProperty(name, value) }
        val envelope = SoapSerializationEnvelope(SoapEnvelope.VER11)
        MarshalFloat().register(envelope)
        envelope.implicitTypes = true
        envelope.setAddAdornments(false)
        envelope.setOutputSoapObject(request)
        HttpTransportSE(url, 6000).call("", envelope)
        return envelope.bodyIn as? SoapObject ?: run {
            envelope.response
            error("Réponse SOAP inattendue.")
        }
    }
}
