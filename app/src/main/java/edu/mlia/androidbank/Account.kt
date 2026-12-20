package edu.mlia.androidbank

import org.simpleframework.xml.Element
import org.simpleframework.xml.ElementList
import org.simpleframework.xml.Root

enum class TypeCompte { COURANT, EPARGNE }

@Root(name = "compte", strict = false)
data class Account(
    @field:Element(required = false) var id: Long? = null,
    @field:Element var solde: Double = 0.0,
    @field:Element var dateCreation: String = "",
    @field:Element var type: TypeCompte = TypeCompte.COURANT,
)

@Root(name = "List", strict = false)
class AccountEnvelope {
    @field:ElementList(entry = "item", inline = true, required = false)
    var items: MutableList<Account> = mutableListOf()
}

interface BankRepository {
    val canEdit: Boolean get() = true
    suspend fun list(): List<Account>
    suspend fun create(account: Account)
    suspend fun update(account: Account)
    suspend fun delete(id: Long)
}
