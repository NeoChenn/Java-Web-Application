package uk.ac.ucl.servlets;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import uk.ac.ucl.model.Model;
import uk.ac.ucl.model.ModelFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The SearchServlet handles HTTP requests for performing patient searches.
 * It is mapped to the URL "/runsearch".
 *
 * This servlet demonstrates:
 * 1. Handling both GET and POST requests.
 * 2. Interacting with a Model via a Factory pattern.
 * 3. Input validation.
 * 4. Error handling and forwarding to error pages.
 * 5. Request-scoped attribute passing to JSPs for rendering results.
 */
@WebServlet("/runsearch")
public class SearchServlet extends HttpServlet {

  /**
   * Handles HTTP GET requests.
   *
   * By calling doPost, this allows search results to be bookmarked and refreshed
   * (since many browsers default to GET for URL-based navigation).
   *
   * @param request  the HttpServletRequest object that contains the request the
   *                 client has made of the servlet
   * @param response the HttpServletResponse object that contains the response the
   *                 servlet sends to the client
   * @throws ServletException if the request for the GET could not be handled
   * @throws IOException      if an input or output error is detected when the
   *                          servlet handles the GET request
   */
  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    doPost(request, response);
  }

  /**
   * Handles HTTP POST requests.
   * This is where the core search logic resides.
   *
   * @param request  the HttpServletRequest object that contains the request the
   *                 client has made of the servlet
   * @param response the HttpServletResponse object that contains the response the
   *                 servlet sends to the client
   * @throws ServletException if the request for the POST could not be handled
   * @throws IOException      if an input or output error is detected when the
   *                          servlet handles the POST request
   */
  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    // 1. Retrieve request parameters.
    String searchString = request.getParameter("searchstring");
    String operation = request.getParameter("operation");
    if (operation == null || operation.isBlank()) {
      operation = "search";
    }

    try {
      // 2. Get the singleton instance of the Model.
      // The Model handles the actual data processing and search logic.
      Model model = ModelFactory.getModel();

      // 3. Dispatch operation and place data into request attributes for JSP
      // rendering.
      List<String> columnNames = model.getColumnNames();
      request.setAttribute("columnNames", columnNames);
      request.setAttribute("operation", operation);

      if ("oldest".equalsIgnoreCase(operation)) {
        ArrayList<ArrayList<String>> oldestResult = new ArrayList<>();
        ArrayList<String> oldestPerson = model.findOldestPerson();
        if (!oldestPerson.isEmpty()) {
          oldestResult.add(oldestPerson);
        }
        request.setAttribute("results", oldestResult);
      } else if ("youngest".equalsIgnoreCase(operation)) {
        ArrayList<ArrayList<String>> youngestResult = new ArrayList<>();
        ArrayList<String> youngestPerson = model.findYoungestPerson();
        if (!youngestPerson.isEmpty()) {
          youngestResult.add(youngestPerson);
        }
        request.setAttribute("results", youngestResult);
      } else if ("countByCity".equalsIgnoreCase(operation)) {
        if (searchString == null || searchString.trim().isEmpty()) {
          request.setAttribute("errorMessage", "Please enter a city for Count By City.");
        } else {
          int count = model.countPeopleByCity(searchString);
          request.setAttribute("resultMessage", "People living in " + searchString + ": " + count);
          request.setAttribute("results", new ArrayList<ArrayList<String>>());
        }
      } else if ("countByState".equalsIgnoreCase(operation)) {
        if (searchString == null || searchString.trim().isEmpty()) {
          request.setAttribute("errorMessage", "Please enter a state for Count By State.");
        } else {
          int count = model.countPeopleByState(searchString);
          request.setAttribute("resultMessage", "People living in state " + searchString + ": " + count);
          request.setAttribute("results", new ArrayList<ArrayList<String>>());
        }
      } else {
        if (searchString == null || searchString.trim().isEmpty()) {
          request.setAttribute("errorMessage", "Please enter a search term.");
        } else {
          ArrayList<ArrayList<String>> searchResult = model.searchFor(searchString);
          request.setAttribute("results", searchResult);
        }
      }

      // 5. Forward the request to the JSP page for display.
      // RequestDispatcher.forward() is used to send the request/response objects to
      // another resource (JSP).
      ServletContext context = getServletContext();
      RequestDispatcher dispatch = context.getRequestDispatcher("/searchResult.jsp");
      dispatch.forward(request, response);

    } catch (IOException e) {
      // 6. Exception Handling.
      // If there is an issue loading the model or data, log the error and forward to
      // a dedicated error page.
      request.setAttribute("errorMessage", "Error loading data: " + e.getMessage());
      ServletContext context = getServletContext();
      RequestDispatcher dispatch = context.getRequestDispatcher("/error.jsp");
      dispatch.forward(request, response);
    }
  }
}
