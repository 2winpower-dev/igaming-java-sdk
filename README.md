# iGaming Market SDK

Java 17 client for the 2WinPower Market and Game Directory API 1.2.0.
MIT license. Planned coordinates are `com.2wpower:igaming-market-sdk:1.0.0`.
This project builds locally. Publication and signing are separate release steps.

## Build and verification

Run from the repository root with Maven 3.9, JDK 17 and Python 3.11 on PATH.

```powershell
mvn clean verify
python inspect_api.py
python scripts/audit.py
```

Maven builds the binary, source and API documentation archives in `target`.
JUnit starts loopback servers. Kotlin compilation and a Kotlin JUnit test run
during verification. See `target/site/jacoco/index.html` for coverage.
No API key or live API access is needed. Maven may download dependencies.

The Maven tests pin the exact OpenAPI bytes and the normalized validation
resource. Preserve the line endings of `openapi.yaml`. For a semantic check
use Python 3.11 with PyYAML and run `python inspect_api.py` with or without optimization.
It compares the checked-in records, validation rules and fixtures with fresh
generation and checks operation metadata and 41 schema, operation and global mutations.
`python scripts/generate.py` rewrites those files. Review changes to the
pinned digest, supported schema keywords and client methods before adopting
a new contract. This generator targets only the current document.
The audit command sends the three runtime Maven coordinates to OSV.
Pass explicit group:artifact:version arguments to check other packages.

## Java

```java
import com.twowpower.igaming.*;
import java.time.Duration;

class Example {
    static void run() {
        var api = new IgamingClient("https://api.2wpower.com", Duration.ofSeconds(10));
        GeoResponse geo = api.getGeoProfile("BR");
        ProviderListResponse providers = api.listProviders();
        CatalogResponse catalog = api.getCatalog();
        GameSearchResponse games = api.searchGames("Sweet Bonanza");
        WageringCalculationResponse calculation = api.calculateWagering(
            new WageringRequest(100.0, 100.0, 35.0, 96.2, null));
        ComplianceReport report = api.getComplianceReport("BR");
    }
}
```

## Kotlin

```kotlin
import com.twowpower.igaming.*

fun example() {
    val api = IgamingClient()
    val currency = api.getGeoProfile("BR").currency().code()
    val games = api.searchGames("").items()
    val reportDate: String? = api.getComplianceReport("BR").provenance().data_as_of()
    val result = api.calculateWagering(
        WageringRequest(100.0, 100.0, 35.0, 96.2, WageringType.DEPOSIT_PLUS_BONUS))
}
```

Calls block the current thread. Reuse one client across threads. In coroutine
applications use an appropriate blocking I/O dispatcher. Record accessors use
wire names. JetBrains annotations (provided scope, no runtime dependency) mark
required and nullable components. Kotlin checks these annotations. Constructors
reject missing non-null references. They copy collections, including nested
JSON containers, using immutable snapshots. Use well-typed inputs. As with
Java generics generally, raw collections and unchecked casts violate the API
contract. Use JsonValue.JsonNull.INSTANCE for JSON null inside a container.
Java null is reserved for nullable properties and omitted optional fields.
ValidationError.input distinguishes omission from explicit JsonNull. Omission
of wagering_type selects the server default. Its explicit JSON null is invalid.

### Pre-release API changes

Open records now take a final Map<String, JsonValue> extensions argument.
Pass Map.of() or emptyMap() when no additional members are needed. The five
argument WageringRequest constructor remains, with WageringType replacing
String. CatalogEntry.entry_type uses EntryType. Both wagering models use
WageringType. Enum constants are uppercase versions of wire values.
ValidationError.loc uses Location.Field or Location.Index. Exact integers
such as 1.0 and 1e0 become the same Long. ValidationError.input, ctx values
and CatalogResponse.coverage values use JsonValue. Closed records have no
extensions. No public operation was renamed.

```java
var request = new WageringRequest(1.0, 2.0, 3.0, 96.0,
    WageringType.BONUS_ONLY,
    java.util.Map.of("custom", new JsonValue.JsonString("example")));
```

Additional members are written at the same level as known properties.
Names are case sensitive. Collisions with known wire keys are rejected.
JsonNumber stores a normalized BigDecimal. Numeric value survives a round
trip, while whitespace, member order and the original number spelling may
change. The structural constructor checks do not run wagering business rules.
Client operations validate those rules before sending.

## Input and response policy

Both country operations require two ASCII letters. This applies the ISO-2
description to the geo operation even though its schema only specifies a string.
An empty search requests all games. Query text is encoded as UTF-8.

Use the same currency for both amounts. In addition to schema constraints,
amounts must be finite and nonnegative with at least one positive amount.
The multiplier must be finite and positive. RTP must be in (0, 100].
A null request type omits the field and selects the API default
`bonus_only`. Zero bonus with positive deposit is valid. For
`deposit_plus_bonus` the base is the sum. The base and its product with
the multiplier must remain finite. These checks follow the Go and Rust SDKs.
Inputs are checked at invocation. Double arithmetic is approximate.

Jackson handles UTF-8 JSON after strict decoding. The schema checker runs
before record binding. Required nullable fields must be present. Unknown keys
in open records are checked and retained recursively in extensions.
Map properties retain entries. Closed records reject extra keys. Integers
in typed Long fields must be mathematically integral and fit a signed 64-bit
value. Typed Double fields must remain finite without rounding a nonzero
value to zero. Extensions and other JsonValue numbers use exact BigDecimal
values, including 1e400 and 1e-400. Before tree construction, Jackson tokens
are checked against a limit of 1,000 characters per number, counting every
sign, digit, decimal point and exponent marker. Strings are unaffected.
Precision is limited to 1,000 digits. The explicit exponent, adjusted
exponent (precision minus scale minus one) and scale each have absolute
limit 2,000. This permits large reference values while bounding coefficient
work and exponent changes. Constructors check precision, scale and adjusted
exponent before normalization and require a wire representation within
1,000 characters. Serialization uses compact decimal or exponent notation
without expanding large powers of ten. Wagering extensions also pass wire checks.
Nesting
is limited to 100. Jackson enforces a 100,000 token budget while parsing,
its own number length constraint and a 2,097,152 character string
limit in addition to the wire size limit. The token budget leaves headroom
above the supplied examples and bounds wide trees composed of tiny values.
Very large otherwise valid responses can be rejected. Peak heap depends
on concurrent calls, number shapes and JVM settings.
Dates with a date format use strict ISO calendar dates.

## Transport and failures

The default origin is `https://api.2wpower.com` with a 15 second network
deadline. Supply an origin without credentials, path prefix, query or fragment.
HTTP is restricted to canonical dotted 127/8 addresses and [::1].
Use trusted configuration. The SDK uses the JVM default TLS context and
hostname verification. It does not change JVM properties. Applications must
keep JVM trust, hostname verification and HTTP debug settings secure.

The Java HTTP/1.1 client uses a direct connection without a cookie handler,
automatic redirects, telemetry or SDK retries. A POST body can be supplied
only once. A loopback test drops the connection after reading the POST and
checks the request count. JDK connection retries and cancellation are internal.
The SDK cannot prove exactly-once delivery or prevent every header retransmission.
A timeout or disconnect may occur after the server received a request.

The client sends Accept-Encoding identity and accepts only absent
Content-Encoding or one case-insensitive identity token. A declared length
above 2 MiB is rejected before buffering. A separate streaming byte counter
applies without a length header. The JDK can reject malformed framing as a
network failure before passing headers to the subscriber.

The deadline covers waiting for headers and the body. Elapsed time is
checked again after the future returns. Synchronous setup, DNS and scheduling
may delay reporting or cause a near-boundary response to time out. Cancellation is best
effort and DNS or socket cleanup may outlive the call. JSON validation and
binding happen afterwards. The SDK buffers at most 2 MiB of success payload.
Transport buffers and decoded objects use additional memory. Only HTTP 200
with application/json or, for reports, application/vnd.2wpower.compliance-report+json
is accepted. An optional UTF-8 charset is supported. Error payloads are
cancelled without parsing or retaining them.

Catch `SdkException` or one of its nested subtypes.

| Type | Meaning |
| --- | --- |
| Input | Invalid origin, timeout or arguments |
| Http | Unexpected HTTP response, available through status() |
| Response | Invalid media type, size, encoding, JSON or schema |
| Timeout | Deadline expired |
| Network | Transport failure or interrupted caller, with interrupt flag restored on interruption |

Messages omit URLs, query strings and payloads. Avoid logging record contents.
Compliance reports contain reference data and may be outdated.


## Audit checks

Python packages the root LICENSE into all three JARs in package. During verify
each license is checked byte for byte and negative copies are tested in memory.
JaCoCo checks bundle coverage of 95% lines and 90% branches. Maven debug logs
can contain sensitive local configuration. Keep them private.

```powershell
mvn -B -ntp clean verify -X *> local.log
python -O inspect_api.py
python scripts/controls.py
python scripts/resolved.py local.log
python scripts/probes.py D:\Java\igaming-java-sdk-audit-01
```

The last command uses the external audit Wire.java, wire.py and kc files,
Python cryptography and the cached Kotlin compiler. It writes only test data
under target/probes. The resolved audit sends public Maven coordinates for
project scopes and populated plugin realms to OSV. Review resolved-osv.json.
The baseline scripts/contract.json pins normalized routes and schemas.
Unknown validation rules fail generation. Annotation fields and x- metadata
do not change runtime validation. Review any baseline update independently.
