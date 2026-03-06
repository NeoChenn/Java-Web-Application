This Java web app runs on embedded Tomcat and provides an interactive interface for viewing and managing patient records loaded from CSV data.

- Patient list view rendered as a table with dynamic column headers.
- Search and analysis operations:
  - Keyword row search
  - Find oldest patient
  - Find youngest patient
  - Count patients by city
  - Count patients by state
- Data update operations:
  - Add a new row
  - Edit an existing row 
  - Delete a row
  - CSV is rewritten after add/edit/delete operations.
- “Save to JSON” action writes out the data to a JSON file from the current DataFrame.
- Age distribution chart rendered on a dedicated chart page.


