package edu.mlia.androidbank

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.simplexml.SimpleXmlConverterFactory
import retrofit2.http.*

private interface AccountsApi {
    @GET("api/comptes") suspend fun list(): List<Account>
    @GET("api/comptes") suspend fun listXml(): AccountEnvelope
    @POST("api/comptes") suspend fun create(@Body account: Account): Account
    @PUT("api/comptes/{id}") suspend fun update(@Path("id") id: Long, @Body account: Account): Account
    @DELETE("api/comptes/{id}") suspend fun delete(@Path("id") id: Long)
}

class RestBank(private val xml: Boolean, baseUrl: String = BuildConfig.REST_URL) : BankRepository {
    private val api = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okhttp3.OkHttpClient.Builder().addInterceptor { chain ->
            val media = if (xml) "application/xml" else "application/json"
            chain.proceed(chain.request().newBuilder().header("Accept", media).build())
        }.build())
        .addConverterFactory(if (xml) SimpleXmlConverterFactory.createNonStrict() else GsonConverterFactory.create())
        .build().create(AccountsApi::class.java)

    override suspend fun list() = if (xml) api.listXml().items else api.list()
    override suspend fun create(account: Account) { api.create(account) }
    override suspend fun update(account: Account) { api.update(requireNotNull(account.id), account) }
    override suspend fun delete(id: Long) { api.delete(id) }
}
