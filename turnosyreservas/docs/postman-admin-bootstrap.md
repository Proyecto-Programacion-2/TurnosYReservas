# Admin local para Postman (Opcion A)

No hay bootstrap automatico de admin en codigo. Para probar endpoints con un usuario admin:

1. Registrar un usuario normal via `POST /api/register`.
2. Promoverlo a `ROLE_ADMIN` en la base compartida.

Ejemplo SQL (ajustar login):

```sql
INSERT INTO turnos.app_user_authority (user_id, authority_name)
SELECT id, 'ROLE_ADMIN'
FROM turnos.app_user
WHERE login = 'admin'
ON CONFLICT DO NOTHING;
```

Para generar un hash BCrypt localmente (sin exponer secretos), usar una herramienta local/`htpasswd`/Spring encoder en un scratch local. No guardar passwords en texto plano.

Login en Postman:

- `POST {{baseUrl}}/api/authenticate`
- body JSON:

```json
{
  "username": "admin",
  "password": "<tu-password-local>"
}
```

Respuesta:

```json
{ "id_token": "..." }
```

Usar `Authorization: Bearer {{id_token}}` en requests protegidos.
