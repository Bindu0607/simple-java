package works.buddy.samples;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

public class WorksWithHerokuServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/plain");
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);

        PrintWriter writer = response.getWriter();
        writer.println("Buddy Works with Heroku");
        writer.println("Timestamp    : " + LocalDateTime.now());
        writer.println("Request URI  : " + request.getRequestURI());
        writer.println("HTTP Method  : GET");
        writer.flush();
        writer.close();
    }
}
