package http;

import area.AreaChecker;
import com.fastcgi.FCGIInterface;
import model.Point;
import model.Result;
import storage.ResultStorage;
import util.QueryParser;
import validation.ValidationException;
import validation.Validator;

import java.util.Map;

/** Handles one request: check method -> validate -> check area -> save -> answer. */
public class RequestHandler {

    private final Validator validator = new Validator();
    private final AreaChecker areaChecker = new AreaChecker();
    private final ResultStorage storage = new ResultStorage("results.txt"); // kept between requests and saved to results.txt

    public void handle() {
        long start = System.nanoTime();
        try {
            process(start).send();
        } catch (ValidationException e) {
            Response.error(HttpStatus.BAD_REQUEST, e.getMessage()).send();
        } catch (Exception e) {
            Response.error(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error").send();
        }
    }

    private Response process(long start) {
        // CGI variables sent by Apache
        String method = FCGIInterface.request.params.getProperty("REQUEST_METHOD");
        String query = FCGIInterface.request.params.getProperty("QUERY_STRING", "");

        if (!"GET".equalsIgnoreCase(method)) {
            return Response.error(HttpStatus.METHOD_NOT_ALLOWED, "Only GET requests are allowed");
        }

        // Empty query: page was just opened, return saved results only
        if (query.isBlank()) {
            return new Response(HttpStatus.OK, storage.toJson());
        }

        Map<String, String> params = QueryParser.parse(query);
        Point point = validator.validate(params.get("x"), params.get("y"), params.get("r"));
        boolean hit = areaChecker.isHit(point);

        long executionTime = (System.nanoTime() - start) / 1000; // microseconds
        storage.add(new Result(point, hit, executionTime));

        return new Response(HttpStatus.OK, storage.toJson());
    }
}
