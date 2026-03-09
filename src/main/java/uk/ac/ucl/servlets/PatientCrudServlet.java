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
        ActionResult actionResult;

        try {
            actionResult = handleAction(action, request, model);
        } catch (IOException e) {
            actionResult = ActionResult.error("Failed to save CSV file: " + e.getMessage());
        }

        String encodedMessage = URLEncoder.encode(actionResult.message, StandardCharsets.UTF_8);
        String redirectUrl = request.getContextPath() + "/patientList?message=" + encodedMessage + "&type="
                + actionResult.messageType;
        response.sendRedirect(redirectUrl);
    }

    private ActionResult handleAction(String action, HttpServletRequest request, Model model) throws IOException {
        if (action == null || action.isBlank()) {
            return ActionResult.error("Unknown action.");
        }

        switch (action.trim().toLowerCase()) {
            case "add":
                return handleAdd(request, model);
            case "edit":
                return handleEdit(request, model);
            case "delete":
                return handleDelete(request, model);
            case "savejson":
                return handleSaveJson(model);
            default:
                return ActionResult.error("Unknown action.");
        }
    }

    private ActionResult handleAdd(HttpServletRequest request, Model model) throws IOException {
        List<String> rowValues = getRowValuesFromRequest(request, model.getColumnNames().size(), "addValue_");
        boolean success = model.getCrudService().addRow(rowValues);
        if (success) {
            return ActionResult.success("Row added successfully.");
        }
        return ActionResult.error("Unable to add row. Please check input values.");
    }

    private ActionResult handleEdit(HttpServletRequest request, Model model) throws IOException {
        int rowIndex = parseRowIndex(request.getParameter("rowIndex"));
        List<String> rowValues = getRowValuesFromRequest(request, model.getColumnNames().size(), "editValue_");
        boolean success = model.getCrudService().updateRow(rowIndex, rowValues);
        if (success) {
            return ActionResult.success("Row updated successfully.");
        }
        return ActionResult.error("Unable to update row. Check row index and values.");
    }

    private ActionResult handleDelete(HttpServletRequest request, Model model) throws IOException {
        int rowIndex = parseRowIndex(request.getParameter("rowIndex"));
        boolean success = model.getCrudService().deleteRow(rowIndex);
        if (success) {
            return ActionResult.success("Row deleted successfully.");
        }
        return ActionResult.error("Unable to delete row. Check row index.");
    }

    private ActionResult handleSaveJson(Model model) throws IOException {
        model.saveAsJson();
        return ActionResult.success("JSON file saved successfully.");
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

    private static final class ActionResult {
        private final String message;
        private final String messageType;

        private ActionResult(String message, String messageType) {
            this.message = message;
            this.messageType = messageType;
        }

        private static ActionResult success(String message) {
            return new ActionResult(message, "success");
        }

        private static ActionResult error(String message) {
            return new ActionResult(message, "error");
        }
    }
}
