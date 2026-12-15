package com.twowpower.igaming;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;
import static com.twowpower.igaming.JsonValue.*;

class ModelTest {
    final ObjectMapper mapper = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
    final Set<String> seen = new HashSet<>();
    final JsonNode rules;
    ModelTest() throws Exception {
        rules = mapper.readTree(Contract.class.getResourceAsStream("schemas.json"));
    }

    void add(JsonNode value, JsonNode rule) throws Exception {
        if (value.isNull()) return;
        if (rule.has("anyOf")) rule=rule.get("anyOf").get(0);
        if (rule.has("$ref")) rule=rules.get(rule.get("$ref").asText().substring(21));
        if (value.isArray()) {
            for (var v:value) add(v,rule.path("items"));
        } else if (rule.has("properties")) {
            for (var entry:value.properties()) add(entry.getValue(),rule.path("properties").path(entry.getKey()));
            if (rule.path("additionalProperties").asBoolean(true)) {
                var current=rule;
                rules.properties().stream().filter(e->e.getValue()==current).forEach(e->seen.add(e.getKey()));
                var obj=(ObjectNode)value;
                obj.putNull("extensions");
                obj.put("Query","other");
                obj.set("nested",mapper.readTree("[null,true,\"x\",{\"n\":1.23456789123456789012345}]"));
            }
        }
    }

    void round(Class<?> type,String text) throws Exception {
        var expected=mapper.readTree(text);
        add(expected,rules.required(type.getSimpleName()));
        Object record=Contract.decode(mapper.writeValueAsBytes(expected),type);
        var actual=mapper.readTree(Contract.wire(record));
        assertEquals(expected,actual,type.getSimpleName());
    }

    @Test void allOpenRecords() throws Exception {
        for (Class<?> type:List.of(GameSearchResponse.class,GeoResponse.class,ProviderListResponse.class,
                CatalogResponse.class,WageringCalculationResponse.class))
            round(type, Files.readString(Path.of("src/test/resources/"+type.getSimpleName()+".json")));
        round(ErrorResponse.class,"{\"detail\":\"ok\"}");
        round(HTTPValidationError.class,"{\"detail\":[{\"loc\":[1,\"x\"],\"type\":\"t\",\"msg\":\"m\",\"input\":null,\"ctx\":{\"k\":null}}]}");
        round(WageringRequest.class,"{\"deposit_amount\":1.0,\"bonus_amount\":0.0,\"slot_rtp_percent\":96.0,\"wagering_multiplier\":1.0}");
        assertEquals(19,seen.size(),seen.toString());
    }

    @Test void immutable() {
        var list=new ArrayList<JsonValue>();
        list.add(JsonNull.INSTANCE);
        var array=new JsonArray(list);
        var map=new HashMap<String,JsonValue>();
        map.put("Query",array);
        var obj=new JsonObject(map);
        map.put("nested",obj);
        assertFalse(obj.value().containsKey("nested"));
        var items=new ArrayList<GameItem>();
        var response=new GameSearchResponse("x",0L,items,map);
        int hash=response.hashCode();
        items.add(null);
        map.clear();
        list.clear();
        assertThrows(UnsupportedOperationException.class,()->response.items().clear());
        assertThrows(UnsupportedOperationException.class,()->response.extensions().clear());
        assertThrows(UnsupportedOperationException.class,()->obj.value().clear());
        assertThrows(UnsupportedOperationException.class,()->array.value().clear());
        IntStream.range(0,100).parallel().forEach(i->assertEquals(hash,response.hashCode()));
        assertEquals(JsonNull.INSTANCE,array.value().get(0));
        assertThrows(NullPointerException.class,()->new WageringRequest(null,1.,1.,1.,null));
        assertThrows(SdkException.Input.class,()->new WageringRequest(1.,1.,1.,1.,null,Map.of("wagering_type",array)));
        var valid=new WageringRequest(1.,1.,1.,1.,null,Map.of("X",obj));
        assertEquals(valid,Contract.decode(Contract.encode(valid),WageringRequest.class));
    }

    @Test void integerUnion() {
        for (var n:List.of("1","1.0","1e0")) {
            var data=("{\"msg\":\"m\",\"type\":\"t\",\"loc\":["+n+"]}").getBytes(UTF_8);
            var item=Contract.decode(data,ValidationError.class);
            assertNull(item.input());
            assertEquals(new Location.Index(1L),item.loc().get(0));
        }
    }

    @Test void sourcesBoundary() throws Exception {
        var report=(ObjectNode)mapper.readTree(Files.readString(Path.of("src/test/resources/ComplianceReport.json")));
        var sources=report.putArray("sources");
        for (int i=0;i<8;i++) sources.addObject().put("title","Reference").put("url","https://example.org/"+i);
        var good=Contract.decode(mapper.writeValueAsBytes(report),ComplianceReport.class);
        assertEquals(new RegulatorySource("Reference","https://example.org/7"),good.sources().get(7));
        sources.add(sources.get(0));
        assertThrows(SdkException.Response.class,()->Contract.decode(mapper.writeValueAsBytes(report),ComplianceReport.class));
    }
}
