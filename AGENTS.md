# TurnosYReservas — Servicio de turnos y reservas

Backend Java con Spring Boot (JHipster opcional). Arquitectura hexagonal, principios SOLID. Repositorio: `github.com/Proyecto-Programacion-2/TurnosYReservas`.

## Rol
- Construye disponibilidad combinando horarios semanales vigentes (provenientes de CatalogAndSync) con las ocupaciones del servicio central.
- Crea y confirma holds temporales via REST; participa del flujo asincronico Kafka (telefono, confirmacion, rechazo, expiracion, proceso invalido).
- Conserva una maquina de estados local de cada proceso/reserva y recupera procesos pendientes o interrumpidos.
- Antes de cada operacion obtiene informacion vigente de CatalogAndSync; los datos descriptivos historicos guardados en una reserva no actuan como catalogo vigente.
- Cada proceso y reserva quedan asociados al usuario final que los inicio. Las APIs de catedra operan sobre toda la cuenta tecnica: el servicio debe aplicar la propiedad por usuario y nunca exponer reservas ajenas ni el JWT tecnico a KMP.

## Documentacion fuente de verdad (copiadas en este repo)
- `PROJECT_STATEMENT-v1.md` — responsabilidades del servicio (secciones 4.2, 5, 7 y 8).
- `INTEGRATION_REFERENCE-v2.md` — contratos reales REST/Redis/Kafka (secciones 8-18; diagrama de reserva en 17).

Si estos documentos desincronizan con el resto, mandan los de la raiz: `/home/franco/Facultad/Programacion-2/`.

Cada repositorio replica tambien `ARQUITECTURA.md`. Al modificar cualquiera de estos documentos, propagar el cambio a los 3 repositorios y a la raiz.

## Pautas
- Agente cooperador, no generador de codigo: escribir codigo solo cuando se pida; consultar antes de modificar archivos.
- CRITICO: decisiones internas (motor de BD, maquina de estados, idempotencia, timeouts/reintentos, autenticacion entre servicios) se consultan al usuario. NUNCA asumir.
- Persistencia principal en gestor de BD servidor (prohibido H2/SQLite/embebidas). Infraestructura del backend y dependencias: Docker Compose.