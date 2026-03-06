package uk.ac.ucl.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import uk.ac.ucl.model.Model;
import uk.ac.ucl.model.ModelFactory;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/patientCrud")
public class PatientCrudServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Model model = ModelFactory.getModel();
        String action = request.getParameter("action");
        String message;
        String messageType;

        try {
            if ("add".equalsIgnoreCase(action)) {
                List<String> rowValues = getRowValuesFromRequest(request, model.getColumnNames().size(), "addValue_");
                boolean success = model.addRow(rowValues);
                message = success ? "Row added successfully." : "Unable to add row. Please check input values.";
                messageType = success ? "success" : "error";
            } else if ("edit".equalsIgnoreCase(action)) {
                int rowIndex = parseRowIndex(request.getParameter("rowIndex"));
                List<String> rowValues = getRowValuesFromRequest(request, model.getColumnNames().size(), "editValue_");
                boolean success = model.updateRow(rowIndex, rowValues);
                message = success ? "Row updated successfully." : "Unable to update row. Check row index and values.";
                messageType = success ? "success" : "error";
            } else if ("delete".equalsIgnoreCase(action)) {
                int rowIndex = parseRowIndex(request.getParameter("rowIndex"));
                boolean success = model.deleteRow(rowIndex);
                message = success ? "Row deleted successfully." : "Unable to delete row. Check row index.";
                messageType = success ? "success" : "error";
            } else if ("saveJson".equalsIgnoreCase(action)) {
                model.saveAsJson();
                message = "JSON file saved successfully.";
                messageType = "success";
            } else {
                message = "Unknown action.";
                messageType = "error";
            }
        } catch (IOException e) {
            message = "Failed to save CSV file: " + e.getMessage();
            messageType = "error";
        }

        String encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8);
        String redirectUrl = request.getContextPath() + "/patientList?message=" + encodedMessage + "&type="
                + messageType;
        response.sendRedirect(redirectUrl);
    }

    private List<String> getRowValuesFromRequest(HttpServletRequest request, int columnCount, String parameterPrefix) {
        ArrayList<String> values = new ArrayList<>();
        for (int index = 0; index < columnCount; index++) {
            String value = request.getParameter(parameterPrefix + index);
            values.add(value == null ? "" : value);
        }
        return values;
    }

    private int parseRowIndex(String rowIndexText) {
        if (rowIndexText == null || rowIndexText.isBlank()) {
            return -1;
        }
        try {
            return Integer.parseInt(rowIndexText.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
