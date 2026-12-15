import com.twowpower.igaming.*;
import java.util.*;

/** Public surface checks using the packaged JAR only. */
public final class Consumer {
    public static void main(String[] args) {
        var mode = WageringType.DEPOSIT_PLUS_BONUS;
        var extra = Map.<String,JsonValue>of("field", JsonValue.JsonNull.INSTANCE);
        var request = new WageringRequest(1., 2., 3., 96., mode, extra);
        if (request.wagering_type()!=mode || !request.extensions().equals(extra))
            throw new AssertionError();
        try {
            request.extensions().clear();
            throw new AssertionError();
        } catch (UnsupportedOperationException expected) {
            System.out.println("Immutable extensions");
        }
        var error = new ValidationError(List.of(new Location.Index(1L)), "msg", "code", null, null, extra);
        if (error.input()!=null || !error.loc().get(0).value().equals(1L)) throw new AssertionError();
        try {
            new WageringRequest(null, 1., 1., 1., null);
            throw new AssertionError();
        } catch (NullPointerException expected) {
            System.out.println("Required argument checked");
        }
    }
}
