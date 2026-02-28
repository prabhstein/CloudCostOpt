# Modern Auth App (Spring Boot)

Spring Boot web application with:
- Local registration/login (name, username, password)
- Google OAuth2 login
- Modern minimal UI using Thymeleaf + custom CSS
- Maven build, JUnit 5 tests, Docker support

## Tech Stack
- Java 25
- Spring Boot + Spring Security + OAuth2 Client + Spring Data JPA
- Maven
- Thymeleaf (recommended minimal frontend for Spring MVC)
- H2 database (for demo/dev)

## Run Locally

Option A: env vars (quick)

1. Set Google OAuth env vars:

```bash
export GOOGLE_CLIENT_ID=your-client-id
export GOOGLE_CLIENT_SECRET=your-client-secret
```

2. Start app:

```bash
mvn spring-boot:run
```

3. Open:
- `http://localhost:8080/login`
- H2 console: `http://localhost:8080/h2-console`

Option B: local profile file (recommended for repeat local runs)

1. Create local profile file from template:

```bash
cp src/main/resources/application-local.properties.template src/main/resources/application-local.properties
```

2. Edit `src/main/resources/application-local.properties` with your real Google client credentials.

3. Start with local profile:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

## Google OAuth Setup

In Google Cloud Console configure redirect URI:

```text
http://localhost:8080/login/oauth2/code/google
```

For Azure deployment use your Azure App FQDN:

```text
https://<your-app-name>.<region>.azurecontainerapps.io/login/oauth2/code/google
```

## Test

```bash
mvn test
```

## Docker

Build and run locally:

```bash
docker build -t modern-auth-app:latest .
docker run -p 8080:8080 \
  -e GOOGLE_CLIENT_ID=$GOOGLE_CLIENT_ID \
  -e GOOGLE_CLIENT_SECRET=$GOOGLE_CLIENT_SECRET \
  modern-auth-app:latest
```

## Deploy to Azure Container Apps

```bash
az login
az group create --name rg-modern-auth --location eastus
az acr create --resource-group rg-modern-auth --name <acrName> --sku Basic
az acr login --name <acrName>
docker tag modern-auth-app:latest <acrName>.azurecr.io/modern-auth-app:latest
docker push <acrName>.azurecr.io/modern-auth-app:latest

az containerapp env create --name modern-auth-env --resource-group rg-modern-auth --location eastus
az containerapp create \
  --name modern-auth-app \
  --resource-group rg-modern-auth \
  --environment modern-auth-env \
  --image <acrName>.azurecr.io/modern-auth-app:latest \
  --target-port 8080 \
  --ingress external \
  --registry-server <acrName>.azurecr.io \
  --env-vars GOOGLE_CLIENT_ID=$GOOGLE_CLIENT_ID GOOGLE_CLIENT_SECRET=$GOOGLE_CLIENT_SECRET
```

## Production Notes
- Prefer PostgreSQL/MySQL instead of in-memory H2.
- Re-enable CSRF and use secure session settings.
- Store OAuth secrets in Azure Key Vault / Container Apps secrets.
