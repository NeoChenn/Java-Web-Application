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

@WebServlet("/runsearch")
public class SearchServlet extends HttpServlet {
  private static final String OP_SEARCH = "search";
  private static final String OP_OLDEST = "oldest";
  private static final String OP_YOUNGEST = "youngest";
  private static final String OP_COUNT_BY_CITY = "countbycity";
  private static final String OP_COUNT_BY_STATE = "countbystate";

  protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    doPost(request, response);
  }

  protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    String searchString = request.getParameter("searchstring");
    String operation = request.getParameter("operation");
    String normalizedOperation = operation == null ? OP_SEARCH : operation.trim().toLowerCase();
    if (normalizedOperation.isBlank()) {
      normalizedOperation = OP_SEARCH;
    }

    try {
      Model model = ModelFactory.getModel();
      List<String> columnNames = model.getColumnNames();
      request.setAttribute("columnNames", columnNames);
      request.setAttribute("operation", normalizedOperation);

      switch (normalizedOperation) {
        case OP_OLDEST:
          ArrayList<ArrayList<String>> oldestResult = new ArrayList<>();
          ArrayList<String> oldestPerson = model.findOldestPerson();
          if (!oldestPerson.isEmpty()) {
            oldestResult.add(oldestPerson);
          }
          request.setAttribute("results", oldestResult);
          break;

        case OP_YOUNGEST:
          ArrayList<ArrayList<String>> youngestResult = new ArrayList<>();
          ArrayList<String> youngestPerson = model.findYoungestPerson();
          if (!youngestPerson.isEmpty()) {
            youngestResult.add(youngestPerson);
          }
          request.setAttribute("results", youngestResult);
          break;

        case OP_COUNT_BY_CITY:
        case "countbyplace":
          if (searchString == null || searchString.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Please enter a city for Count By City.");
          } else {
            int countByCity = model.countPeopleByCity(searchString);
            request.setAttribute("resultMessage", "People living in " + searchString.trim() + ": " + countByCity);
            request.setAttribute("results", new ArrayList<ArrayList<String>>());
          }
          break;

        case OP_COUNT_BY_STATE:
          if (searchString == null || searchString.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Please enter a state for Count By State.");
          } else {
            int countByState = model.countPeopleByState(searchString);
            request.setAttribute("resultMessage",
                "People living in state " + searchString.trim() + ": " + countByState);
            request.setAttribute("results", new ArrayList<ArrayList<String>>());
          }
          break;

        case OP_SEARCH:
        default:
          if (searchString == null || searchString.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Please enter a search term.");
          } else {
            ArrayList<ArrayList<String>> searchResult = model.searchFor(searchString);
            request.setAttribute("results", searchResult);
          }
          break;
      }

      ServletContext context = getServletContext();
      RequestDispatcher dispatch = context.getRequestDispatcher("/searchResult.jsp");
      dispatch.forward(request, response);

    } catch (IOException e) {
      request.setAttribute("errorMessage", "Error loading data: " + e.getMessage());
      ServletContext context = getServletContext();
      RequestDispatcher dispatch = context.getRequestDispatcher("/error.jsp");
      dispatch.forward(request, response);
    }
  }
}
