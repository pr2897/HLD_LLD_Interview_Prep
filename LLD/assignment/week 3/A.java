import java.util.HashMap;
import java.util.Map;

record Request(String type, String url, String body, Map<String, String> header) {
    public Request updateHeader(String name, String value) {
        Map<String, String> updatedHeader =
                new HashMap<>(header == null ? Map.of() : header);
        updatedHeader.put(name, value);
        return new Request(type, url, body, updatedHeader);
    }
}

record Response(int code, String content) {}

interface HttpClient {
    Response send(Request request);
}

abstract class HttpClientDecorator implements HttpClient {
    protected HttpClient wrapped;
    public HttpClientDecorator(HttpClient wrapped) {
        this.wrapped = wrapped;
    }
}

class HttpClientLoggingDecorator extends HttpClientDecorator {
    public HttpClientLoggingDecorator(HttpClient wrapped) {
        super(wrapped);
    }

    @Override
    public Response send(Request request) {
        System.out.println("Logging Request: " + request.type() + " " + request.url() + " " + request.body() + " " + request.header()) ;
        return wrapped.send(request);
    }
}
class HttpClientRetryDecorator extends HttpClientDecorator {
    private int retryCount = 3;
    public HttpClientRetryDecorator(HttpClient wrapped, int retryLimit) {
        super(wrapped);
        retryCount = retryLimit;
    }

    public HttpClientRetryDecorator(HttpClient wrapepd) {
        super(wrapepd);
    }

    @Override
    public Response send(Request request) {

        Response response = null;  // willingly looping and overwriting response for demo purpose
        for (int i = 0; i < retryCount; i++) {
            try {
                System.out.println("Request attempt #"+(i+1) + " : " );
                response = wrapped.send(request);
            } catch (Exception e) {
                System.out.println("attempt #"+i+1 + " failed. retry...");
            }
        }

        return response;
    }
    
}
class HttpClientAuthHeaderDecorator extends HttpClientDecorator {
    private String token;

    public HttpClientAuthHeaderDecorator(HttpClient wrapped, String token) {
        super(wrapped);
        this.token = token;
    }

    @Override
    public Response send(Request request) {
        Request authenticatedRequest = request.updateHeader("Authorization", "Bearer " + token);
        return wrapped.send(authenticatedRequest);
    }

    
}

class BasicHttpClient implements HttpClient {
    public Response send(Request request) {
        return new Response(200, String.format("success: %s", request.url()));
    }
}


public class A {
    public static void main(String[] args) {
        HttpClient client1 = new HttpClientRetryDecorator(new HttpClientLoggingDecorator(new HttpClientAuthHeaderDecorator(new BasicHttpClient(), "sdfsd")));
        client1.send(new Request("GET", "test.com", "hello", null));


        System.out.println("-----");

        HttpClient client2 = new HttpClientLoggingDecorator(new BasicHttpClient());
        client2.send(new Request("POST", "test.com", "heelo ", null));
    }
}

/* Ans3 : The reason for different response in the order of execution. decorator adds the capabilities and order matter.
    if new LoggingClient(new RetryClient(base)), then the request is retried 3 times first (worst case) and finally the response is sent to logging, which is then logged.
    but if we are doing new RetryClient(new LoggingClient(base)), all the retry are logged as well. because retry is getting the decorated loggingClient.
*/