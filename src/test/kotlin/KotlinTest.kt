import com.twowpower.igaming.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class KotlinTest {
    @Test fun invalidCountry() {
        val client = IgamingClient()
        assertThrows<SdkException.Input> { client.getGeoProfile("123") }
    }

    @Test fun immutable() {
        val model = GameSearchResponse("", 0L, emptyList(), emptyMap())
        assertThrows<UnsupportedOperationException> { model.items().clear() }
        val mode: WageringType? = WageringRequest(1.0,1.0,1.0,96.0,null).wagering_type()
        check(mode == null)
    }

    fun signatures(client: IgamingClient) {
        val code: String = client.getGeoProfile("BR").currency().code()
        val providers: List<ProviderItem> = client.listProviders().providers()
        val catalog: List<CatalogEntry> = client.getCatalog().entries()
        val games: List<GameItem> = client.searchGames("").items()
        val report: ComplianceReport = client.getComplianceReport("BR")
        val result: WageringCalculationResponse = client.calculateWagering(WageringRequest(1.0,1.0,1.0,96.0,null))
    }
}
