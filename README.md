- product-service (Maven)
- 
  Java 21
- Maven
- group-id: com.iprody.crm
  artifact-id: product-service
  version 0.0.1-SNAPSHOT
  Netty port: 8080, 8443, Debug: 5005
- PostgresSQL: 5432
- Неблокирующий I/O - Spring Reactive Web
- R2DBC
- Docker
- 
  Checkstyle:
  Для генерации html отчета "mvn site" \target\reports\checkstyle.html
- Flyway:
  .\mvnw.cmd flyway:repair - for flyway checksum repair
- Swagger UI:
  http://localhost:8080/swagger-ui/index.html
- Grafana UI:
  http://localhost:3000/
- Prometheus
  http://localhost:9090/
- Keycloak UI 
  http://localhost:8080/
- http://127.0.0.1:8080/realms/iprody-realm/protocol/openid-connect/token
- product_admin pass: !QAZxdr5
- product_user pass: !QAZxdr5
- client_secret: topsecret123

- Performance test
  k6 run --out influxdb=http://localhost:8086/k6 performance-test.js

