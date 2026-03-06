<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html>
<head>
  <jsp:include page="/meta.jsp"/>
  <title>Patient Data App</title>
</head>
<body>
<jsp:include page="/header.jsp"/>
<div class="main">
  <h1>Search Result</h1>
  <%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String resultMessage = (String) request.getAttribute("resultMessage");
    if (errorMessage != null)
    {
  %>
      <p style="color: red;"><%= errorMessage %></p>
  <%
    }
    if (resultMessage != null)
    {
  %>
      <p><%= resultMessage %></p>
  <%
    }
    List<String> columnNames = (List<String>) request.getAttribute("columnNames");
    ArrayList<ArrayList<String>> results = (ArrayList<ArrayList<String>>) request.getAttribute("results");
    if (results != null && results.size() != 0)
    {
    %>
    <table>
      <thead>
        <tr>
          <%
            if (columnNames != null)
            {
              for (String columnName : columnNames)
              {
          %>
          <th><%= columnName %></th>
          <%
              }
            }
          %>
        </tr>
      </thead>
      <tbody>
        <%
          for (ArrayList<String> row : results)
          {
        %>
        <tr>
          <%
            for (String value : row)
            {
          %>
          <td><%= value %></td>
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
    } else if (errorMessage == null && resultMessage == null)
    {%>
      <p>Nothing found</p>
  <%}%>
</div>
<jsp:include page="/footer.jsp"/>
</body>
</html>