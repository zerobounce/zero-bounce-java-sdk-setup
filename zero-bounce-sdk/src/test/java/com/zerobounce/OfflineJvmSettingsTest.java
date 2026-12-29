package com.zerobounce;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The JVM's connection and proxy system properties, which HttpClient read for the SDK up to
 * 5.6 and stopped reading in 5.7. SdkHttp now reads them itself; the real client is used, against
 * loopback servers. The TLS properties are in {@link J1TransportTlsTest}.
 */
class OfflineJvmSettingsTest {

    private static final String KEY = "jvm-settings-key";
    private static final String BASIC = "Basic "
            + Base64.getEncoder().encodeToString("proxy-user:proxy-pass".getBytes(StandardCharsets.UTF_8));

    private final Map<String, String> before = new LinkedHashMap<>();

    @BeforeEach
    void dropSharedClients() {
        SdkHttp.closeSharedClients();
    }

    @AfterEach
    void restore() {
        SdkHttp.closeSharedClients();
        before.forEach((name, value) -> {
            if (value == null) {
                System.clearProperty(name);
            } else {
                System.setProperty(name, value);
            }
        });
    }

    private void set(String name, String value) {
        before.putIfAbsent(name, System.getProperty(name));
        System.setProperty(name, value);
    }

    private static J1TransportServer.Responder ok() {
        return (request, out) -> J1TransportServer.keepAlive(out, 200, "OK", "application/json",
                J1TransportServer.CREDITS);
    }

    private static int get(String base) throws Exception {
        return SdkHttp.exchange("GET", URI.create(base + "/v2/getcredits?api_key=" + KEY),
                null, null, null, 5_000).status;
    }

    @Test
    void httpKeepAliveFalseTurnsConnectionReuseOff() throws Exception {
        try (J1TransportServer server = J1TransportServer.plain(ok(), 60_000)) {
            String base = "http://127.0.0.1:" + server.port();
            get(base);
            get(base);
            assertEquals(1, server.accepted(), "control: a connection is reused by default");

            SdkHttp.closeSharedClients();
            set("http.keepAlive", "false");
            get(base);
            get(base);
            assertEquals(3, server.accepted(), "each call should open its own connection");
        }
    }

    @Test
    void httpAgentReplacesTheDefaultUserAgent() throws Exception {
        try (J1TransportServer server = J1TransportServer.plain(ok(), 60_000)) {
            String base = "http://127.0.0.1:" + server.port();
            get(base);
            SdkHttp.closeSharedClients();
            set("http.agent", "customer-app/1.0");
            get(base);
            List<J1TransportServer.Req> requests = server.requests();
            assertTrue(requests.get(0).headers.get("user-agent").startsWith("Apache-HttpClient/"),
                    requests.get(0).headers.toString());
            assertEquals("customer-app/1.0", requests.get(1).headers.get("user-agent"));
        }
    }

    /** A proxy that wants Basic credentials and answers an authorised plain-HTTP request itself. */
    private static J1TransportServer.Responder authenticatingProxy(int authorisedStatus) {
        return (request, out) -> BASIC.equals(request.headers.get("proxy-authorization"))
                ? J1TransportServer.keepAlive(out, authorisedStatus, "Answer", "application/json",
                        J1TransportServer.CREDITS)
                : J1TransportServer.keepAlive(out, 407, "Proxy Authentication Required", "text/plain", new byte[0],
                        "Proxy-Authenticate: Basic realm=\"proxy\"");
    }

    @Test
    void httpProxyUserAndPasswordAnswerTheProxysChallenge() throws Exception {
        try (J1TransportServer proxy = J1TransportServer.plain(authenticatingProxy(200), 60_000)) {
            set("http.proxyHost", "127.0.0.1");
            set("http.proxyPort", String.valueOf(proxy.port()));
            set("http.proxyUser", "proxy-user");
            set("http.proxyPassword", "proxy-pass");
            assertEquals(200, get("http://proxied.invalid"));
            assertEquals(2, proxy.requests().size());
        }
    }

    /**
     * The route every production call takes: an https URL, so a CONNECT to the proxy. The proxy
     * refuses the authorised CONNECT with a 403, so no TLS server is needed behind it.
     */
    @Test
    void httpsProxyUserAndPasswordAnswerTheChallengeToConnect() throws Exception {
        try (J1TransportServer proxy = J1TransportServer.plain(authenticatingProxy(403), 60_000)) {
            set("https.proxyHost", "127.0.0.1");
            set("https.proxyPort", String.valueOf(proxy.port()));
            set("https.proxyUser", "proxy-user");
            set("https.proxyPassword", "proxy-pass");
            assertEquals(403, get("https://proxied.invalid"));
            List<J1TransportServer.Req> requests = proxy.requests();
            assertEquals(2, requests.size());
            assertEquals("CONNECT", requests.get(1).method);
            assertEquals("proxied.invalid:443", requests.get(1).target);
            for (J1TransportServer.Req request : requests) {
                assertFalse((request.target + request.headers).contains(KEY), "the proxy must not see the API key");
            }
        }
    }

    @Test
    void theProxysCredentialsAreNotSentToTheApiHost() throws Exception {
        try (J1TransportServer server = J1TransportServer.plain((request, out) ->
                J1TransportServer.keepAlive(out, 401, "Unauthorized", "text/plain", new byte[0],
                        "WWW-Authenticate: Basic realm=\"api\""), 60_000)) {
            // The JDK's default http.nonProxyHosts covers 127.*, so this call goes straight to the server.
            set("http.proxyHost", "proxy.invalid");
            set("http.proxyPort", "3128");
            set("http.proxyUser", "proxy-user");
            set("http.proxyPassword", "proxy-pass");
            assertEquals(401, get("http://127.0.0.1:" + server.port()));
            assertEquals(1, server.requests().size());
            assertFalse(server.requests().get(0).headers.containsKey("authorization"));
        }
    }
}
