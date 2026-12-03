package org.example.servlet;

import jakarta.servlet.Filter;
import jakarta.servlet.SessionTrackingMode;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;
import org.apache.tomcat.util.http.Rfc6265CookieProcessor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Set;

public final class SessionLesson extends HttpServlet {
    private static final int PORT = 8096;
    private static final String NAME = "displayName";

    public static void main(String[] args) throws Exception {
        var tomcat = new Tomcat();
        tomcat.setBaseDir("build/session-lesson");
        tomcat.setPort(PORT);
        tomcat.getConnector().setProperty("address", "127.0.0.1");

        var context = tomcat.addContext("", Files.createDirectories(
                java.nio.file.Path.of("build/session-lesson/docroot")).toAbsolutePath().toString());
        context.addServletContainerInitializer((classes, servletContext) ->
                servletContext.setSessionTrackingModes(Set.of(SessionTrackingMode.COOKIE)), Set.of());
        context.setUseHttpOnly(true);
        var cookies = new Rfc6265CookieProcessor();
        cookies.setSameSiteCookies("lax");
        context.setCookieProcessor(cookies);

        Tomcat.addServlet(context, "lesson", new SessionLesson());
        for (String path : new String[]{"", "/name", "/home", "/logout"}) {
            context.addServletMappingDecoded(path, "lesson");
        }

        Filter requireName = (request, response, chain) -> {
            var session = ((HttpServletRequest) request).getSession(false);
            if (session == null || session.getAttribute(NAME) == null) {
                redirect((HttpServletResponse) response, "/");
                return;
            }
            chain.doFilter(request, response);
        };
        var filter = new FilterDef();
        filter.setFilterName("requireName");
        filter.setFilter(requireName);
        context.addFilterDef(filter);
        var mapping = new FilterMap();
        mapping.setFilterName(filter.getFilterName());
        mapping.addURLPattern("/home");
        context.addFilterMap(mapping);

        tomcat.start();
        System.out.println("Session lesson: http://127.0.0.1:" + PORT + "/");
        tomcat.getServer().await();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        switch (request.getRequestURI()) {
            case "/" -> html(response, """
                    <h1>Как да те наричаме?</h1>
                    <form method="post" action="/name">
                      <label>Име <input name="name" maxlength="40" required></label>
                      <button>Запомни</button>
                    </form>
                    """);
            case "/home" -> {
                var session = request.getSession(false);
                String name = session == null ? null : (String) session.getAttribute(NAME);
                if (name == null) {
                    redirect(response, "/");
                    return;
                }
                // Минизадача: променете само текста на поздрава.
                String greeting = "Здравей, ";
                html(response, "<h1>" + greeting + escapeText(name) + "!</h1>"
                        + "<form method='post' action='/logout'><button>Изход</button></form>");
            }
            default -> response.sendError(405);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        switch (request.getRequestURI()) {
            case "/name" -> {
                request.setCharacterEncoding(StandardCharsets.UTF_8);
                String submitted = request.getParameter("name");
                if (submitted == null || submitted.isBlank() || submitted.strip().length() > 40) {
                    response.sendError(400, "Enter a name between 1 and 40 characters.");
                    return;
                }
                request.getSession().setAttribute(NAME, submitted.strip());
                redirect(response, "/home");
            }
            case "/logout" -> {
                var session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                redirect(response, "/");
            }
            default -> response.sendError(405);
        }
    }

    private static void redirect(HttpServletResponse response, String location) {
        response.setStatus(HttpServletResponse.SC_SEE_OTHER);
        response.setHeader("Location", location);
        response.setHeader("Cache-Control", "no-store");
    }

    private static void html(HttpServletResponse response, String body) throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write("<!doctype html><html lang='bg'><meta charset='UTF-8'>"
                + "<title>Демо: HTTP сесии</title><main>" + body + "</main></html>");
    }

    private static String escapeText(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
