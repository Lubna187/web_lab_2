import com.fastcgi.FCGIInterface;
import http.RequestHandler;

/**
 * Entry point of the FastCGI server.
 * Start: java -DFCGI_PORT=24001 -jar server.jar
 */
public class Main {

    public static void main(String[] args) {
        FCGIInterface fcgi = new FCGIInterface();
        RequestHandler handler = new RequestHandler();

        // One process serves many requests: FCGIaccept() waits for the next one
        while (fcgi.FCGIaccept() >= 0) {
            handler.handle();
        }
    }
}
