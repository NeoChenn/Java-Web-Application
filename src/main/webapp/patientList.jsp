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
    if (errorMessage != null)
    {
  %>
      <p style="color: red;"><%= errorMessage %></p>
  <%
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
</div>
<jsp:include page="/footer.jsp"/>
</body>
</html>
