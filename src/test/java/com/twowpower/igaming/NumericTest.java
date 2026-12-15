package com.twowpower.igaming;

import java.math.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static com.twowpower.igaming.JsonValue.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class NumericTest {
    private ErrorResponse extension(String text) {
        return Contract.decode(("{\"detail\":\"ok\",\"x\":"+text+"}").getBytes(UTF_8), ErrorResponse.class);
    }

    @Test void exactExtensions() {
        for (String text: List.of("1e400","-1e400","1e-400","-1e-400","9223372036854775808",
                "0.12345678901234567890123456789","0e2000","1e-2000","1e2000")) {
            var expected=new JsonNumber(new BigDecimal(text));
            var record=extension("[{\"n\":"+text+"}]");
            assertEquals(new JsonArray(List.of(new JsonObject(Map.of("n",expected)))),record.extensions().get("x"));
            assertEquals(record,Contract.decode(Contract.wire(record),ErrorResponse.class));
            var request=new WageringRequest(1.,2.,3.,96.,null,record.extensions());
            assertEquals(request,Contract.decode(Contract.encode(request),WageringRequest.class));
            assertThrows(SdkException.Input.class,()->new WageringRequest(1.,2.,3.,96.,null,Map.of("bonus_amount",expected)));
        }
        assertEquals(new JsonNumber(new BigDecimal("1.00e400")),new JsonNumber(new BigDecimal("1e400")));
    }

    @ParameterizedTest @ValueSource(strings={"1","-1","1.","0.","-1.","1.2e","1E+","1e-","-1E-","1e+"})
    void boundaries(String prefix) {
        for (int length=999;length<=1003;length++) {
            String token=prefix+("1".equals(prefix)||"-1".equals(prefix)?"1":"0").repeat(length-prefix.length());
            if (length<=1000) {
                assertEquals(new JsonNumber(new BigDecimal(token)),extension(token).extensions().get("x"));
            } else {
                assertThrows(SdkException.Response.class,()->extension(token));
            }
            assertEquals(new JsonString(token),extension("\""+token+"\"").extensions().get("x"));
        }
    }

    @Test void literalLength() {
        // All values equal one. No range or precision rule can explain rejection.
        for (int length=999;length<=1003;length++) {
            String token="1e+"+"0".repeat(length-3);
            assertEquals(BigDecimal.ONE,new BigDecimal(token));
            if (length<=1000) Contract.checkNumber(token);
            else assertThrows(IllegalArgumentException.class,()->Contract.checkNumber(token));
        }
        assertThrows(SdkException.Response.class,()->extension("0."+"1".repeat(999)));
    }

    @Test void explicitExponent() {
        // The zero coefficient and decimal point keep scale and adjusted exponent in range.
        assertThrows(IllegalArgumentException.class,()->Contract.checkNumber("0.0e2001"));
        for (String v:List.of("1e-2001","1e2001","0e99999999999999","0.0e2001","1e-2147483648"))
            assertThrows(SdkException.Response.class,()->extension(v));
    }

    @Test void precision() {
        assertEquals(1000,new JsonNumber(new BigDecimal("9".repeat(1000))).value().precision());
        assertThrows(IllegalArgumentException.class,()->new JsonNumber(new BigDecimal("1"+"0".repeat(1000))));
        assertThrows(IllegalArgumentException.class,()->new JsonNumber(new BigDecimal("9".repeat(1200))));
    }

    @Test void compactOutput() {
        for (String input : List.of("1".repeat(999)+"0","1".repeat(997)+"e10")) {
            var original = extension(input);
            assertEquals(original,Contract.decode(Contract.wire(original),ErrorResponse.class));
            var request = new WageringRequest(1.,1.,1.,96.,null,original.extensions());
            assertEquals(request,Contract.decode(Contract.encode(request),WageringRequest.class));
        }
        assertThrows(IllegalArgumentException.class,()->new JsonNumber(new BigDecimal("-"+"1".repeat(1000))));
    }

    @Test void scale() {
        assertThrows(IllegalArgumentException.class,()->new JsonNumber(new BigDecimal("1e-2001")));
        assertThrows(IllegalArgumentException.class,()->new JsonNumber(new BigDecimal(BigInteger.ONE,Integer.MIN_VALUE)));
        assertThrows(SdkException.Response.class,()->extension("0.1e-2000"));
    }

    @Test void adjustedExponent() {
        assertThrows(IllegalArgumentException.class,()->new JsonNumber(new BigDecimal("11e2000")));
        assertThrows(SdkException.Response.class,()->extension("11e2000"));
    }

    @ParameterizedTest @ValueSource(strings={"1e400","-1e400","1e-400","-1e-400"})
    void typed(String token) {
        String input="{\"deposit_amount\":"+token+",\"bonus_amount\":1,\"wagering_multiplier\":1,\"slot_rtp_percent\":96}";
        assertThrows(SdkException.Response.class,()->Contract.decode(input.getBytes(UTF_8),WageringRequest.class));
        String profile="{\"http_status\":"+token+",\"final_url\":null,\"checked_at\":\"now\"}";
        assertThrows(SdkException.Response.class,()->Contract.decode(profile.getBytes(UTF_8),ProfileCheck.class));
    }
}
