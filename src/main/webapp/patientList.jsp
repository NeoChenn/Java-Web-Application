<%@ page import="java.util.List" %>
<%@ page import="uk.ac.ucl.model.Column" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html>
<head>
  <jsp:include page="/meta.jsp"/>
  <title>Patient Data App</title>
</head>
<body>
<jsp:include page="/header.jsp"/>
<div class="main">
  <h2>Patients:</h2>
  <%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String message = (String) request.getAttribute("message");
    String messageType = (String) request.getAttribute("messageType");
    if (errorMessage != null)
    {
  %>
      <p style="color: red;"><%= errorMessage %></p>
  <%
    }
    if (message != null)
    {
      if ("success".equalsIgnoreCase(messageType))
      {
  %>
      <p style="color: green;"><%= message %></p>
  <%
      }
      else
      {
  %>
      <p style="color: red;"><%= message %></p>
  <%
      }
    }
  %>
  <%
    List<String> columnNames = (List<String>) request.getAttribute("columnsNames");
    List<Column> columns = (List<Column>) request.getAttribute("columns");

    if (columnNames != null && !columnNames.isEmpty() && columns != null && !columns.isEmpty())
    {
      int rowCount = columns.get(0).getSize();
  %>
  <table>
    <thead>
      <tr>
        <th>ROW_INDEX</th>
        <%
          for (String columnName : columnNames)
          {
        %>
        <th><%= columnName %></th>
        <%
          }
        %>
      </tr>
    </thead>
    <tbody>
      <%
        for (int rowIndex = 0; rowIndex < rowCount; rowIndex++)
        {
      %>
      <tr>
        <td><%= rowIndex %></td>
        <%
          for (Column column : columns)
          {
        %>
        <td><%= column.getRowValue(rowIndex) %></td>
        <%
          }
        %>
      </tr>
      <%
        }
      %>
    </tbody>
  </table>
  <%
    }
    else
    {
  %>
    <p>No patient data available.</p>
  <%
    }
  %>

  <h3>Add New Row</h3>
  <form method="post" action="${pageContext.request.contextPath}/patientCrud">
    <input type="hidden" name="action" value="add"/>
    <%
      if (columnNames != null)
      {
        for (int columnIndex = 0; columnIndex < columnNames.size(); columnIndex++)
        {
    %>
    <label><%= columnNames.get(columnIndex) %></label>
    <input type="text" name="addValue_<%= columnIndex %>"/>
    <%
        }
      }
    %>
    <button type="submit">Add Row</button>
  </form>

  <h3>Edit Existing Row</h3>
  <form method="post" action="${pageContext.request.contextPath}/patientCrud">
    <input type="hidden" name="action" value="edit"/>
    <label>Row Index</label>
    <input type="number" name="rowIndex" min="0" required/>
    <%
      if (columnNames != null)
      {
        for (int columnIndex = 0; columnIndex < columnNames.size(); columnIndex++)
        {
    %>
    <label><%= columnNames.get(columnIndex) %></label>
    <input type="text" name="editValue_<%= columnIndex %>"/>
    <%
        }
      }
    %>
    <button type="submit">Update Row</button>
  </form>

  <h3>Delete Row</h3>
  <form method="post" action="${pageContext.request.contextPath}/patientCrud">
    <input type="hidden" name="action" value="delete"/>
    <label>Row Index</label>
    <input type="number" name="rowIndex" min="0" required/>
    <button type="submit">Delete Row</button>
  </form>

  <h3>Save Data</h3>
  <form method="post" action="${pageContext.request.contextPath}/patientCrud">
    <input type="hidden" name="action" value="saveJson"/>
    <button type="submit">Save to JSON</button>
  </form>
</div>
<jsp:include page="/footer.jsp"/>
</body>
</html>
