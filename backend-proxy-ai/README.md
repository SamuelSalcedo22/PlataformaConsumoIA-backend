# Proxy AI Backend

Backend Spring Boot para el taller del patrón Proxy.

## Requisitos
- Java 21
- Maven 3.9+ o Docker

## Ejecutar en local con Maven
```bash
mvn spring-boot:run
```

## Ejecutar en local con Docker
```bash
docker build -t proxy-ai-backend .
docker run -p 8080:8080 proxy-ai-backend
```

## Variables útiles
- `PORT`: puerto del servidor
- `ALLOWED_ORIGINS`: orígenes CORS separados por coma  
  Ejemplo:
  ```bash
  ALLOWED_ORIGINS=http://localhost:5173,https://tu-frontend.vercel.app
  ```

## Header requerido
Todas las peticiones usan el header:
```http
X-User-Id: demo-free
```

Usuarios demo sugeridos:
- `demo-free`
- `demo-pro`
- `demo-enterprise`

## Endpoints
- `POST /api/ai/generate`
- `GET /api/quota/status`
- `GET /api/quota/history`
- `POST /api/quota/upgrade`

## Despliegue en Railway
1. Sube este proyecto a un repositorio propio.
2. En Railway crea un nuevo proyecto desde GitHub.
3. Railway detectará el `Dockerfile`.
4. Agrega esta variable:
   - `ALLOWED_ORIGINS=https://TU-FRONTEND.vercel.app,http://localhost:5173`
5. Despliega.
