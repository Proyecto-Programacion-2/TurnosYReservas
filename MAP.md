# MAP.md — TurnosYReservas

Plan de desarrollo de ESTE repositorio, autocontenido. El mapa global del proyecto (las 8 fases y su orden) vive en `MAP.md` en la raiz del workspace y no se propaga. Fuentes de verdad: `PROJECT_STATEMENT-v1.md`, `INTEGRATION_REFERENCE-v2.md`, `ARQUITECTURA.md`, `CatalogAndSync/Docs/CU_1.md` (cuenta del usuario final).

## Dependencias de otros repos
- **Entradas necesarias para avanzar**: para construir la grilla de disponibilidad (F4) necesitas que exista el contrato interno de *agenda vigente* de CatalogAndSync (Fase 3 de ese repo). Para el flujo del telefono (F5) el usuario ingresa el numero desde la app KMP.
- **Salidas que otros consumen de vos**: KMPapp consume disponibilidad, inicio de reserva, ingreso de telefono y resultados.
- **Ojo**: el cliente de catedra (REST/Redis/Kafka) se escribe aca porque los repos son separados (PS §13.1); no se comparte con CatalogAndSync.

## Decisiones abiertas (no asumir; consultar al usuario)
| Decision | Bloquea | Referencia |
| --- | --- | --- |
| Motor de BD y entidades internas (PostgreSQL decidido; modelo pendiente) | F4 / F5 | ARQUITECTURA §4 |
| Maquina de estados local del proceso/reserva | F5 | PS §10 |
| Idempotencia/dedup y mensajes fuera de orden | F5 | PS §10 |
| Origen y formato de `externalPatientId` | F5 | IR §2.1 |
| Timeouts, backoff, limites de reintentos e indisponibilidad | F5 | ARQUITECTURA §4 |
| Autenticacion interna hacia CatalogAndSync (JWT de usuario vs JWT tecnico) | F5 | PS §9 |
| Consulta vs push del estado de "mis reservas" | F6 | ARQUITECTURA §4 |

## Estado del repo
HOY NO TIENE MODULO DE BUILD ni codigo: el scaffold de Maven/Spring Boot es trabajo entero (F4 arranca con eso).

## Fase 4 — Scaffold y disponibilidad

- 4.1 Modulo Maven (Java + Spring Boot; `./mvnw`, no hay `mvn` en PATH). Compose local con esquema `turnos` y usuario sin permisos sobre `catalog` — Compose DECIDIDO y PENDIENTE: no existe `docker-compose.yml`; levantara SOLO PostgreSQL (Kafka, Redis y la API son de la catedra, IR §3).
- 4.2 Config externalizada: hosts/topics/credenciales del bloque `integration` (IR §5.1 / §5.3) por variable de entorno; jamas en el repo. JWT tecnico dura 1 ano; si se pierde: nueva cuenta tecnica (IR §5.4).
- 4.3 Cliente de catedra duplicado (ver dependencias): REST para ocupaciones y holds, consumidor/producer Kafka, Redis solo lectura cuando corresponda.
- 4.4 `GET /api/appointment-occupancies`: reservas confirmadas + holds; `CONFIRMED` prevalece sobre `HELD` (IR §8).
- 4.5 Grilla = horarios semanales disponibles (agenda vigente de CatalogAndSync) − ocupaciones (IR §8, PS §7).
- 4.6 Degradacion si el catalogo no responde: se siguen atendiendo operaciones propias (PS §8).

## Fase 5 — Reserva y maquina de estados

- 5.1 `externalPatientId` (decision abierta): identificador estable del usuario final que viaja a la catedra.
- 5.2 Estado local del proceso + asociacion al usuario final; persistencia de procesos y reservas.
- 5.3 `POST /api/appointment-holds` → guardar `expiresAt` (el TTL lo manda la catedra; una copia local no lo extiende). `POST .../confirm` → `202 WAITING_FOR_PHONE`.
- 5.4 Consumidor `AdditionalInformationRequested` (acciones) con dedup por `eventId`; pedir el telefono a KMP.
- 5.5 Publicar `AdditionalInformationSubmitted` con los campos EXACTOS: `eventType`, `schemaVersion`, `eventId`, key = `reservationProcessId`, `requestEventId` (IR §15.5). Un campo mal escrito rompe el contrato.
- 5.6 Resultados finales por Kafka (`AppointmentConfirmed` | `AdditionalInformationRejected` reintentable | `AppointmentProcessExpired` | `AppointmentProcessInvalid`): estados finales que NO retroceden; un evento tardio no reabre (IR §18.3); REST y Kafka convergen sin duplicados.
- 5.7 Recuperacion de procesos pendientes o interrumpidos tras reinicio (IR §18).

## Fase 6 — Mis reservas, cancelacion y avisos

- 6.1 "Mis reservas": la API de catedra devuelve TODA la cuenta tecnica; filtrar por propietario local y nunca exponer reservas ajenas (IR §11).
- 6.2 Cancelar reserva propia confirmada → `POST /api/appointments/{pid}/cancel` → `AppointmentCancelled` (IR §12, §15.10).
- 6.3 Notificar al usuario la baja externa de su turno (CU_1 §1.5).
- 6.4 Decidir polling vs push del estado (decision abierta).