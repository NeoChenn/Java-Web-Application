<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html>
  <head>
    <jsp:include page="/meta.jsp" />
    <title>Age Distribution</title>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
  </head>
  <body>
    <jsp:include page="/header.jsp" />
    <div class="main">
      <h2>Age Distribution (Decades)</h2>
      <canvas id="ageDistributionChart" height="120"></canvas>
    </div>
    <jsp:include page="/footer.jsp" />

    <script id="labelsData" type="application/json">
      ${labelsJson}
    </script>
    <script id="countsData" type="application/json">
      ${countsJson}
    </script>
    <script>
      const labelsDataElement = document.getElementById("labelsData");
      const countsDataElement = document.getElementById("countsData");
      const labels = JSON.parse(
        (labelsDataElement && labelsDataElement.textContent) || "[]",
      );
      const counts = JSON.parse(
        (countsDataElement && countsDataElement.textContent) || "[]",
      );

      const chartContext = document.getElementById("ageDistributionChart");
      new Chart(chartContext, {
        type: "bar",
        data: {
          labels: labels,
          datasets: [
            {
              label: "Patients",
              data: counts,
              borderWidth: 1,
            },
          ],
        },
        options: {
          responsive: true,
          scales: {
            y: {
              beginAtZero: true,
              ticks: {
                precision: 0,
              },
            },
          },
        },
      });
    </script>
  </body>
</html>
