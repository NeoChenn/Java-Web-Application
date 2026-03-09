package uk.ac.ucl.servlets;

import com.fasterxml.jackson.databind.ObjectMapper;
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
import java.util.LinkedHashMap;

@WebServlet("/ageDistribution")
public class AgeDistributionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Model model = ModelFactory.getModel();
            LinkedHashMap<String, Integer> distribution = model.getAgeDistributionService()
                    .getAgeDistributionByDecade();

            ObjectMapper objectMapper = new ObjectMapper();
            String labelsJson = objectMapper.writeValueAsString(new ArrayList<>(distribution.keySet()));
            String countsJson = objectMapper.writeValueAsString(new ArrayList<>(distribution.values()));

            request.setAttribute("labelsJson", labelsJson);
            request.setAttribute("countsJson", countsJson);

            ServletContext context = getServletContext();
            RequestDispatcher dispatch = context.getRequestDispatcher("/ageDistribution.jsp");
            dispatch.forward(request, response);
        } catch (IOException e) {
            request.setAttribute("errorMessage", "Error loading chart data: " + e.getMessage());
            ServletContext context = getServletContext();
            RequestDispatcher dispatch = context.getRequestDispatcher("/error.jsp");
            dispatch.forward(request, response);
        }
    }
}
