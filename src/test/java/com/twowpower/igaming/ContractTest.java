package com.twowpower.igaming;

import java.nio.file.*;
import java.security.MessageDigest;
import java.util.HexFormat;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class ContractTest {
    static String hash(byte[] data) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
    }

    @Test void pinnedContract() throws Exception {
        assertEquals("fb7b5a13e04c36dbb9bad07d3fd94a737a21c284851bfdbcf3ba33292aaf3911",
            hash(Files.readAllBytes(Path.of("openapi.yaml"))));
        try (var in=Contract.class.getResourceAsStream("schemas.json")) {
            var rules=new String(in.readAllBytes(),UTF_8).replace("\r\n","\n");
            String expected="afdeece4a1af1109cd02349a177f9726e1472da2c7dd7b13ba15d88ee62b12fa";
            assertEquals(expected,hash(rules.getBytes(UTF_8)));
            for (String constraint:new String[]{"minLength","maxItems","required","additionalProperties","enum","pattern","const","minimum"})
                assertNotEquals(expected,hash(rules.replace(constraint,"removed").getBytes(UTF_8)));
        }
    }

    @ParameterizedTest @ValueSource(strings={"null","{}","{\"detail\":null}","{\"Detail\":\"a\"}",
        "{\"detail\":1}","{\"detail\":\"a\"} true","{\"detail\":\"\\udc00\"}",
        "{\"detail\":\"x\",\"\\u0064etail\":\"y\"}","{\"detail\":\"a\",\"x\":NaN}",
        "{\"detail\":\"a\",\"x\":Infinity}","{\"detail\":\"a\",\"x\":1e-2001}",
        "{\"detail\":\"a\",\"x\":1e2001}","{\"detail\":\"a\",\"\\ud800\":1}"})
    void invalid(String value) {
        assertThrows(SdkException.Response.class,()->Contract.decode(value.getBytes(UTF_8),ErrorResponse.class));
    }

    @Test void encodingAndExtensions() {
        assertThrows(SdkException.Response.class,()->Contract.decode(new byte[]{(byte)0xff},ErrorResponse.class));
        assertEquals("ok",Contract.decode("{\"detail\":\"ok\",\"extra\":[true,null]}".getBytes(UTF_8),ErrorResponse.class).detail());
        assertNull(Contract.decode("{}".getBytes(UTF_8),HTTPValidationError.class).detail());
        var issue=Contract.decode("{\"loc\":[1,\"field\"],\"msg\":\"m\",\"type\":\"t\"}".getBytes(UTF_8),ValidationError.class);
        assertEquals(2,issue.loc().size());
    }

    @ParameterizedTest @ValueSource(strings={"1.25","9223372036854775808","-9223372036854775809","\"1\"","true"})
    void integers(String numeric) {
        var data=("{\"http_status\":"+numeric+",\"final_url\":null,\"checked_at\":\"x\"}").getBytes(UTF_8);
        assertThrows(SdkException.Response.class,()->Contract.decode(data,ProfileCheck.class));
    }

    @Test void typedExtras() throws Exception {
        String catalog=Files.readString(Path.of("src/test/resources/CatalogResponse.json"));
        var mutated=catalog.replace("\"data_policy\": {","\"data_policy\": {\"bad\":1,");
        assertNotEquals(catalog,mutated);
        assertThrows(SdkException.Response.class,()->Contract.decode(mutated.getBytes(UTF_8),CatalogResponse.class));
    }

    @Test void complianceMutations() throws Exception {
        var original=Files.readString(Path.of("src/test/resources/ComplianceReport.json"));
        for (var pair:new String[][]{{"\"BR\"","\"br\""},{"\"1.0\"","\"2\""},{"18","-1"},
            {"https:","http:"},{"\"schema_version\"","\"other\":0,\"schema_version\""},
            {"\"basis\": null","\"basis\": \"\""},{"\"data_as_of\": null","\"data_as_of\": \"2025-02-29\""},
            {"\"reported_tax_ggr_percent\": null","\"reported_tax_ggr_percent\": -0.1"},
            {"[]","["+"{},".repeat(8)+"{}]"},{"\"basis\": null","\"basis\": \""+"x".repeat(121)+"\""}}) {
            String mutated=original.replace(pair[0],pair[1]);
            assertNotEquals(original,mutated);
            assertThrows(SdkException.Response.class,()->Contract.decode(mutated.getBytes(UTF_8),ComplianceReport.class));
        }
    }

    @Test void parserLimits() {
        String template="{\"detail\":\"ok\",\"x\":%s}";
        for (String v:new String[]{"[".repeat(101)+"0"+"]".repeat(101),"1."+"0".repeat(1001),
                "["+"0,".repeat(100000)+"0]","\""+"x".repeat(2100000)+"\""}) {
            assertThrows(SdkException.Response.class,()->Contract.decode(template.formatted(v).getBytes(UTF_8),ErrorResponse.class));
        }
    }

    @Test void invalidWagers() {
        for (var values:new double[][]{{0,0,1,96},{-1,2,1,96},{2,-1,1,96},{1,1,0,96},{1,1,1,0},
                {1,1,1,101},{Double.NaN,1,1,96},{1,Double.POSITIVE_INFINITY,1,96},
                {1,Double.MAX_VALUE,2,96},{Double.MAX_VALUE,Double.MAX_VALUE,1,96}}) {
            var request=new WageringRequest(values[0],values[1],values[2],values[3],WageringType.DEPOSIT_PLUS_BONUS);
            assertThrows(SdkException.Input.class,()->Contract.encode(request));
        }
        String invalid = new String(Contract.encode(new WageringRequest(1.,1.,1.,96.,WageringType.BONUS_ONLY)),UTF_8).replace("bonus_only","bad");
        assertThrows(SdkException.Response.class,()->Contract.decode(invalid.getBytes(UTF_8),WageringRequest.class));
    }
}
