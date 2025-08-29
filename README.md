# BFH Java Spring Boot Starter

This starter automates the required workflow:
1) On startup, POST to generate a webhook and JWT.
2) Choose your SQL question based on your regNo's last two digits (ODD=Q1, EVEN=Q2).
3) Store the final SQL query locally (H2).
4) Submit the final query to the webhook using the JWT in the `Authorization` header.

## How to run

```bash
# From the project root:
mvn -q -DskipTests package

# Then run, passing **your** details and your final SQL query
java -jar target/bfh-java-0.0.1-SNAPSHOT.jar   --app.name="Your Name"   --app.regNo="REG12347"   --app.email="you@example.com"   --app.finalQuery="SELECT 1"
```

Logs will show the webhook URL and submission response. The solution is stored in H2 (in-memory).

## Where to edit

- `src/main/resources/application.yml` - defaults for name/regNo/email/finalQuery
- `WorkflowRunner` - overall orchestration
- `HiringClient` - WebClient calls

## Notes
- Authorization header is sent as the raw JWT, per spec. Change to `Bearer <token>` if the API expects a bearer scheme.
- If `webhook` is missing from the response, the client falls back to the fixed submit URL from the spec.