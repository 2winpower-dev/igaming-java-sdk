import com.twowpower.igaming.*

fun operations(api: IgamingClient) {
    val geo: GeoResponse = api.getGeoProfile("BR")
    val providers: ProviderListResponse = api.listProviders()
    val catalog: CatalogResponse = api.getCatalog()
    val games: GameSearchResponse = api.searchGames("")
    val report: ComplianceReport = api.getComplianceReport("BR")
    val date: String? = report.provenance().data_as_of()
    val result: WageringCalculationResponse = api.calculateWagering(
        WageringRequest(1.0, 2.0, 1.0, 96.0, WageringType.BONUS_ONLY))
}

fun main() {
    val row = ValidationError(listOf(Location.Index(1L)), "msg", "error", null, null,
        mapOf("extra" to JsonValue.JsonNull.INSTANCE))
    check(row.loc().first().value() == 1L)
    check(row.extensions()["extra"] == JsonValue.JsonNull.INSTANCE)
    check(runCatching { row.loc().clear() }.exceptionOrNull() is UnsupportedOperationException)
}
