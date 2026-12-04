# Workflow Postman / Usuario (TurnosYReservas)

## Prerrequisitos
- PostgreSQL compartido levantado (`CatalogAndSync/catalogandsync`: `docker compose up -d`).
- Bootstrap aplicado en DB compartida (rol/esquema `turnos`, base `turnosyreservas_test`). Ver `docker/init/01-turnos-role.sh` y `02-test-database.sh`.
- `.env` de TurnosYReservas completo (DB, catedra, `JWT_KMPUSER_SECRET`, `INTERNAL_SERVICE_JWT_SECRET`, `CATALOG_SERVICE_BASE_URL`).
- `.env` de CatalogAndSync con el **mismo** `INTERNAL_SERVICE_JWT_SECRET`.
- CatalogAndSync corriendo (para disponibilidad): expone `/internal/catalog/*` con JWT técnico interno.

## 1) Registro usuario (público)
`POST {{baseUrl}}/api/register`
```json
{
  "login": "admin",
  "password": "admin123",
  "firstName": "Admin",
  "lastName": "Local",
  "email": "admin@local.test",
  "langKey": "es"
}
```

## 2) Promover admin (Opción A, manual SQL)
```sql
INSERT INTO turnos.app_user_authority (user_id, authority_name)
SELECT id, 'ROLE_ADMIN' FROM turnos.app_user WHERE login = 'admin'
ON CONFLICT DO NOTHING;
```

## 3) Login (público)
`POST {{baseUrl}}/api/authenticate`
```json
{ "username": "admin", "password": "admin123" }
```
Respuesta:
```json
{ "id_token": "<JWT>" }
```
Guardar como `{{token}}`.

## 4) Consultar disponibilidad (autenticado)
`GET {{baseUrl}}/api/appointments/availability?date=2026-12-04&name=ana&categoryId=1&professionalId=10`
Headers:
- `Authorization: Bearer {{token}}`

Notas:
- `date` es opcional: si falta, usa el día actual.
- `name`, `categoryId`, `professionalId` son opcionales.
- Respuesta única con profesionales y sus slots disponibles (agenda vigente de CatalogAndSync menos ocupaciones de cátedra).

## 5) Flujo usuario completo
1. Registro en TurnosYReservas.
2. Login y obtención de `id_token` (JWT KMP).
3. KMP consulta disponibilidad en TurnosYReservas (Bearer usuario). TurnosYReservas consulta catálogo interno en CatalogAndSync (JWT técnico interno, no JWT usuario) y ocupaciones en cátedra.
4. Usuario elige slot.
5. (Próximo) Hold en cátedra vía TurnosYReservas (`externalPatientId` UUID).
6. (Próximo) Confirm hold -> `WAITING_FOR_PHONE`.
7. (Próximo) Kafka `AdditionalInformationRequested` -> KMP envía teléfono -> TurnosYReservas publica `AdditionalInformationSubmitted`.
8. (Próximo) Kafka resultado final (`AppointmentConfirmed` / rechazado / expirado / inválido).
9. (Próximo) Mis reservas / cancelación propia.

## Errores esperados
- 401: sin token o token inválido en endpoints protegidos.
- 400: credenciales inválidas / request inválido.
- 503: CatalogAndSync no disponible para disponibilidad.
