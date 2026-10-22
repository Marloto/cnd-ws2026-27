import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Servlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();
        try {
            switch (pathInfo) {
                case "/list":
                    Connection con = DatabaseConnection.initializeDatabase();
                    PreparedStatement st = con.prepareStatement("select id, name from employees");

                    // Execute the insert command using executeUpdate()
                    // to make changes in database
                    ResultSet resultSet = st.executeQuery();
                    String result = "";
                    while (resultSet.next()) {
                        int id = resultSet.getInt(1);
                        String name = resultSet.getString(2);
                        result += "<li>" + id + ": " + name + "</li>";
                    }

                    // Close all the connections
                    st.close();
                    con.close();
                    out.println("<html><body><ul>" + result + "</ul><a href=\"/form\">Add new</a></body></html>");
                    break;
                case "/api/employees":
                    // Mobile app needs JSON
                    Connection apiCon = DatabaseConnection.initializeDatabase();
                    PreparedStatement apiSt = apiCon.prepareStatement("select id, name from employees");
                    ResultSet apiResultSet = apiSt.executeQuery();
                    String json = "[";
                    while (apiResultSet.next()) {
                        if (json.length() > 1) {
                            json += ",";
                        }
                        json += "{\"id\":" + apiResultSet.getInt(1) + ",\"name\":\"" + apiResultSet.getString(2) + "\"}";
                    }
                    json += "]";
                    apiSt.close();
                    apiCon.close();
                    response.setContentType("application/json");
                    out.println(json);
                    break;
                case "/form":
                    out.println("<html><body><form action=\"insert\" method=\"post\"><input name=\"name\"><button>Save</button></form><a href=\"/list\">Back</a></body></html>");
                    break;
                case "/hello":
                    out.println("<html><body><b>Hello, World!</b></body></html>");
                    break;
                default:
                    response.setStatus(404);
                    out.println("<html><body><b>Not Found!</b></body></html>");
                    break;
            }
        } catch (Exception e) {
            response.setStatus(500);
            out.println("<html><body><b>Internal Server Error!</b><pre>" + e.getMessage() + "</pre></body></html>");
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        PrintWriter out = response.getWriter();
        try {
            switch (pathInfo) {
                case "/insert": {
                    String name = request.getParameter("name");

                    // Validation
                    if (name == null || name.isEmpty()) {
                        response.setStatus(400);
                        out.println("<html><body><b>Name must not be empty!</b><a href=\"/form\">Back</a></body></html>");
                        return;
                    }
                    if (name.length() > 20) {
                        response.setStatus(400);
                        out.println("<html><body><b>Name too long!</b><a href=\"/form\">Back</a></body></html>");
                        return;
                    }

                    Connection con = DatabaseConnection.initializeDatabase();

                    // No duplicate names allowed
                    PreparedStatement check = con.prepareStatement("select count(*) from employees where name = ?");
                    check.setString(1, name);
                    ResultSet checkResult = check.executeQuery();
                    checkResult.next();
                    if (checkResult.getInt(1) > 0) {
                        check.close();
                        con.close();
                        response.setStatus(400);
                        out.println("<html><body><b>Employee already exists!</b><a href=\"/form\">Back</a></body></html>");
                        return;
                    }
                    check.close();

                    // Generate next id
                    PreparedStatement maxId = con.prepareStatement("select max(id) from employees");
                    ResultSet maxIdResult = maxId.executeQuery();
                    maxIdResult.next();
                    int id = maxIdResult.getInt(1) + 1;
                    maxId.close();

                    PreparedStatement st = con.prepareStatement("insert into employees values(?, ?)");
                    st.setInt(1, id);
                    st.setString(2, name);

                    // Execute the insert command using executeUpdate()
                    // to make changes in database
                    st.executeUpdate();

                    // Close all the connections
                    st.close();
                    con.close();

                    // Notify HR service about new employee
                    HttpClient client = HttpClient.newHttpClient();
                    HttpRequest hrRequest = HttpRequest.newBuilder()
                            .uri(URI.create("http://localhost:9090/employees"))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString("{\"id\":" + id + ",\"name\":\"" + name + "\"}"))
                            .build();
                    HttpResponse<String> hrResponse = client.send(hrRequest, HttpResponse.BodyHandlers.ofString());
                    if (hrResponse.statusCode() != 200) {
                        throw new Exception("HR service returned " + hrResponse.statusCode());
                    }

                    out.println("<html><body><b>Element insert!</b><a href=\"/list\">Back to List</a></body></html>");
                    break;
                }
                case "/api/employees": {
                    // Mobile app needs JSON (copied from /insert)
                    String name = request.getParameter("name").trim();

                    if (name.isEmpty()) {
                        response.setStatus(400);
                        response.setContentType("application/json");
                        out.println("{\"error\":\"Name must not be empty\"}");
                        return;
                    }

                    Connection con = DatabaseConnection.initializeDatabase();

                    PreparedStatement maxId = con.prepareStatement("select max(id) from employees");
                    ResultSet maxIdResult = maxId.executeQuery();
                    maxIdResult.next();
                    int id = maxIdResult.getInt(1) + 1;
                    maxId.close();

                    PreparedStatement st = con.prepareStatement("insert into employees values(?, ?)");
                    st.setInt(1, id);
                    st.setString(2, name);
                    st.executeUpdate();
                    st.close();
                    con.close();

                    response.setStatus(201);
                    response.setContentType("application/json");
                    out.println("{\"id\":" + id + ",\"name\":\"" + name + "\"}");
                    break;
                }
                default:
                    response.setStatus(404);
                    out.println("<html><body><b>Not Found!</b></body></html>");
                    break;
            }
        } catch (Exception e) {
            response.setStatus(500);
            out.println("<html><body><b>Internal Server Error!</b><pre>" + e.getMessage() + "</pre></body></html>");
            e.printStackTrace();
        }
    }
}
