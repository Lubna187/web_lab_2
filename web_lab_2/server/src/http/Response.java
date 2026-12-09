package http;

import java.nio.charset.StandardCharsets;

/** Builds and sends one HTTP response with a JSON body. */
public class Response {

    private final HttpStatus status;
    private final String json;

    public Response(HttpStatus status, String json) {
        this.status = status;
        this.json = json;
    }

    /**
     * httpd.conf uses "FastCgiExternalServer ... -nph",
     * so we must write the full status line "HTTP/1.1 200 OK" ourselves.
     * The FastCGI library redirects System.out to the web server.
     */
    public void send() {
        int length = json.getBytes(StandardCharsets.UTF_8).length; // length in bytes, not chars
        System.out.print("HTTP/1.1 " + status.toStatusLine() + "\r\n"
                + "Content-Type: application/json; charset=utf-8\r\n"
                + "Content-Length: " + length + "\r\n"
                + "\r\n"
                + json);
        System.out.flush();
    }

    public static Response error(HttpStatus status, String message) {
        return new Response(status, "{\"error\":\"" + message + "\"}");
    }
}
