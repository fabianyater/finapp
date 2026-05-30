# TODO - FinApp

Este backlog esta priorizado para que FinApp sirva como evidencia tecnica para una vacante de desarrollador Java backend con Spring, arquitectura limpia, seguridad, pruebas, Docker, nube, CI/CD y event-driven architecture.

## Prioridad 0 - Higiene antes de mostrar el proyecto

- [ ] Corregir README para que lo documentado coincida con el estado real del proyecto.
  - [ ] Actualizar el listado real de migraciones existentes.
  - [ ] Documentar la cobertura real actual y no solo los umbrales deseados.
  - [ ] Agregar una seccion "Architecture decisions" con tradeoffs: MVC vs WebFlux, JPA vs reactive repositories, outbox vs publicar directo.
- [ ] Revisar codificacion de archivos Markdown para evitar caracteres corruptos.
- [ ] Asegurar que el proyecto compile, testee y genere reportes desde cero con el wrapper de Gradle.
- [ ] Resolver el warning de Git "dubious ownership" en el entorno local si sigue apareciendo.

## Prioridad 1 - Seguridad y OWASP

- [ ] Endurecer `SecurityConfig`.
  - [ ] Permitir publicamente solo endpoints de autenticacion, registro, password reset, email verification, Swagger/OpenAPI y health checks.
  - [ ] Cambiar el resto de rutas a `authenticated()`.
  - [ ] Mantener `@PreAuthorize` para reglas finas de metodo y administracion.
  - [ ] Agregar pruebas MVC para verificar que endpoints protegidos retornan 401 sin JWT.
- [ ] Revisar endpoints que aun no tengan `@PreAuthorize`.
- [ ] Implementar refresh token rotation.
  - [ ] Crear tabla `user_sessions`.
  - [ ] Guardar hash del refresh token, user agent, IP, expiracion y revocacion.
  - [ ] Revocar sesiones en logout y cambio de password.
- [ ] Agregar rate limiting por endpoints sensibles: login, password reset, email verification y refresh.
- [ ] Crear una seccion `docs/security.md`.
  - [ ] JWT, CORS, CSRF stateless, validaciones, manejo de errores, secretos por variables de entorno.
  - [ ] Riesgos OWASP Top 10 relevantes y como se mitigan.

## Prioridad 2 - Pruebas, TDD y calidad

- [ ] Hacer que `check` dependa de `checkCoverage`.
- [ ] Ajustar exclusions de JaCoCo para no medir interfaces simples, DTOs, generated code y clases de configuracion sin logica.
- [ ] Subir cobertura global real hasta minimo 60%.
- [ ] Subir cobertura de dominio hasta minimo 70%.
- [ ] Subir cobertura de application/usecase hasta minimo 65%.
- [ ] Agregar pruebas unitarias para casos de uso criticos.
  - [ ] `CreateTransactionService`
  - [ ] `CreateTransferService`
  - [ ] `UpdateTransactionService`
  - [ ] `AccountService`
  - [ ] `InviteMemberService`
  - [ ] `BudgetAlertChecker`
  - [ ] `DebtService`
  - [ ] `ProcessSubscriptionRemindersService`
- [ ] Agregar pruebas para value objects y reglas de dominio.
  - [ ] `Money`
  - [ ] `Email`
  - [ ] `PlainPassword`
  - [ ] `Account`
  - [ ] `Transaction`
  - [ ] `Subscription`
- [ ] Agregar pruebas para seguridad.
  - [ ] `JwtProvider`
  - [ ] `JwtAuthenticationFilter`
  - [ ] autorizacion de endpoints protegidos
  - [ ] acceso admin a metricas
- [ ] Agregar Testcontainers.
  - [ ] PostgreSQL container.
  - [ ] Verificar Flyway migrations.
  - [ ] Probar repositorios JPA con datos reales.
  - [ ] Probar un flujo completo: registrar usuario, login, crear cuenta, crear transaccion.

## Prioridad 3 - CI/CD

- [ ] Crear `.github/workflows/ci.yml`.
  - [ ] Ejecutar `./gradlew test`.
  - [ ] Ejecutar `./gradlew checkCoverage`.
  - [ ] Ejecutar `./gradlew bootJar`.
  - [ ] Construir imagen Docker.
- [ ] Agregar cache de Gradle en GitHub Actions.
- [ ] Publicar reportes de test y cobertura como artifacts.
- [ ] Agregar badge de CI en README.
- [ ] Opcional: publicar imagen a GHCR.
- [ ] Opcional: agregar workflow de release con version tag.

## Prioridad 4 - Docker y entorno local reproducible

- [ ] Crear `docker-compose.yml`.
  - [ ] Servicio `postgres`.
  - [ ] Servicio `rabbitmq`.
  - [ ] Servicio `finapp-api`.
  - [ ] Variables de entorno locales seguras para desarrollo.
- [ ] Agregar healthchecks para API, PostgreSQL y RabbitMQ.
- [ ] Documentar comandos de arranque local.
- [ ] Crear perfil `local-docker` si hace falta separar configuracion local normal y compose.

## Prioridad 5 - Outbox pattern y eventos internos

- [x] Crear migracion `outbox_events`.
  - [x] `id`
  - [x] `aggregate_type`
  - [x] `aggregate_id`
  - [x] `event_type`
  - [x] `payload` JSONB
  - [x] `status`
  - [x] `attempts`
  - [x] `last_error`
  - [x] `created_at`
  - [x] `processed_at`
- [x] Crear puerto de salida `IOutboxRepository`.
- [x] Crear adapter JPA para outbox.
- [x] Publicar eventos dentro de la misma transaccion del caso de uso.
  - [ ] `UserRegistered`
  - [x] `PasswordResetRequested`
  - [x] `EmailVerificationRequested`
  - [x] `BudgetExceeded`
  - [x] `SubscriptionReminderDue`
  - [x] `TransactionCreated`
  - [ ] `DebtPaymentRecorded`
- [x] Crear scheduler/worker que lea eventos pendientes.
- [ ] Implementar reintentos, backoff basico e idempotencia.
- [ ] Cifrar o proteger campos sensibles en payloads del outbox, especialmente tokens de email/password reset.
- [ ] Agregar pruebas de integracion con PostgreSQL para confirmar consistencia transaccional.

## Prioridad 6 - RabbitMQ y arquitectura orientada a eventos

- [x] Agregar dependencia Spring AMQP.
- [x] Crear configuracion RabbitMQ.
  - [x] Exchange `finapp.events`.
  - [x] Routing keys por tipo de evento.
  - [x] Queues para email y notificaciones.
  - [ ] Queue para resumenes mensuales.
  - [ ] Dead-letter queue.
- [x] Publicar eventos desde outbox hacia RabbitMQ.
- [x] Crear consumers funcionales.
  - [x] `EmailConsumer`
  - [x] `NotificationConsumer`
  - [ ] `MonthlySummaryConsumer`
- [ ] Garantizar idempotencia en consumers.
- [ ] Agregar Testcontainers con RabbitMQ.
- [x] Documentar el flujo outbox + RabbitMQ en `docs/backend-architecture.md`.

## Prioridad 7 - Separar API y worker

- [x] Crear perfiles `api` y `worker`.
- [x] Mover schedulers y consumers al perfil `worker`.
- [ ] Mantener controllers HTTP solo en perfil `api` si aplica.
- [ ] Ajustar Dockerfile o docker-compose para ejecutar dos procesos:
  - [ ] `finapp-api`
  - [ ] `finapp-worker`
- [x] Documentar escalabilidad: API escala por trafico HTTP, worker escala por backlog de eventos.

## Prioridad 8 - Nube e infraestructura como codigo

- [ ] Crear carpeta `infra/`.
- [ ] Agregar Terraform minimo para AWS.
  - [ ] RDS PostgreSQL o referencia a base administrada.
  - [ ] ECS/Fargate o App Runner para API.
  - [ ] Servicio separado para worker.
  - [ ] Secrets Manager para credenciales.
  - [ ] CloudWatch logs.
- [ ] Documentar alternativa simple de despliegue en Railway/Render si Terraform queda como demo.
- [ ] Agregar diagrama de despliegue cloud.
- [ ] Documentar variables de entorno requeridas por ambiente.

## Prioridad 9 - Observabilidad de produccion

- [ ] Agregar logs estructurados JSON.
- [ ] Agregar correlation ID por request.
- [ ] Exponer metricas con Micrometer/Prometheus.
- [ ] Crear dashboard Grafana basico.
- [ ] Medir:
  - [ ] latencia por endpoint
  - [ ] errores 4xx/5xx
  - [ ] conexiones DB
  - [ ] eventos outbox pendientes
  - [ ] eventos procesados/fallidos
  - [ ] mensajes en DLQ
  - [ ] emails enviados/fallidos
- [ ] Agregar alertas sugeridas en documentacion.

## Prioridad 10 - Idempotencia para operaciones financieras

- [ ] Crear tabla `idempotency_keys`.
  - [ ] `id`
  - [ ] `user_id`
  - [ ] `key`
  - [ ] `request_hash`
  - [ ] `response_status`
  - [ ] `response_body` JSONB
  - [ ] `resource_type`
  - [ ] `resource_id`
  - [ ] `created_at`
  - [ ] `expires_at`
- [ ] Soportar header `Idempotency-Key`.
- [ ] Aplicar a:
  - [ ] crear transaccion
  - [ ] crear transferencia
  - [ ] registrar pago de suscripcion
  - [ ] registrar pago de deuda
  - [ ] aceptar invitacion
- [ ] Responder conflicto si se reutiliza la misma key con payload distinto.
- [ ] Agregar pruebas de concurrencia/reintento.

## Prioridad 11 - Audit log

- [ ] Crear tabla `activity_logs`.
  - [ ] `id`
  - [ ] `actor_user_id`
  - [ ] `account_id`
  - [ ] `entity_type`
  - [ ] `entity_id`
  - [ ] `action`
  - [ ] `before` JSONB
  - [ ] `after` JSONB
  - [ ] `occurred_at`
- [ ] Registrar acciones relevantes.
  - [ ] `TRANSACTION_CREATED`
  - [ ] `TRANSACTION_UPDATED`
  - [ ] `TRANSACTION_DELETED`
  - [ ] `ACCOUNT_MEMBER_INVITED`
  - [ ] `ACCOUNT_MEMBER_REMOVED`
  - [ ] `BUDGET_CREATED`
  - [ ] `BUDGET_UPDATED`
  - [ ] `SUBSCRIPTION_CANCELLED`
  - [ ] `DEBT_PAYMENT_RECORDED`
- [ ] Exponer endpoint para consultar actividad por cuenta.
- [ ] Agregar pruebas de autorizacion: solo miembros de cuenta pueden ver logs.

## Prioridad 12 - WebFlux/reactivo sin reescribir toda la API

- [ ] Mantener MVC para CRUD principal, salvo que haya una razon fuerte para migrar.
- [ ] Agregar una feature reactiva puntual.
  - [ ] Endpoint SSE para notificaciones en tiempo real.
  - [ ] O stream de eventos administrativos para outbox.
- [ ] Documentar por que se usa WebFlux solo en ese caso.
- [ ] Agregar pruebas del endpoint reactivo.

## Prioridad 13 - IA aplicada al producto

- [ ] Convertir la integracion LLM en una feature de negocio demostrable.
- [ ] Crear `ai_suggestions`.
  - [ ] `id`
  - [ ] `user_id`
  - [ ] `account_id`
  - [ ] `suggestion_type`
  - [ ] `input_reference_type`
  - [ ] `input_reference_id`
  - [ ] `payload` JSONB
  - [ ] `status`
  - [ ] `accepted_at`
  - [ ] `rejected_at`
  - [ ] `created_at`
- [ ] Casos candidatos:
  - [ ] clasificacion automatica de transacciones importadas
  - [ ] sugerencias de presupuesto
  - [ ] deteccion de gasto inusual
  - [ ] resumen mensual generado
- [ ] Permitir aceptar/rechazar sugerencias.
- [ ] Medir precision por usuario/categoria.

## Roadmap de producto

### Balance historico por mes

- [ ] Crear endpoint `GET /accounts/{accountId}/balance?asOf=<ISO date>`.
- [ ] Calcular `initialBalance + SUM(income) - SUM(expense)` con `occurredOn <= asOf`.
- [ ] Usar `dateTo` del mes seleccionado desde el frontend.

### Comparar mes actual vs mes anterior

- [ ] Mostrar variacion porcentual de gastos/ingresos respecto al mes anterior.
- [ ] Calcular por categoria y total.

### Grafica de tendencia multi-mes

- [ ] Crear endpoint para ingresos vs gastos de los ultimos 6-12 meses.
- [ ] Preparar respuesta optimizada para barras agrupadas o lineas.

### Metas de ahorro

- [ ] Crear entidad de metas con monto objetivo, fecha limite y cuenta asociada.
- [ ] Mostrar progreso.
- [ ] Crear notificaciones `GOAL_MILESTONE` y `GOAL_AT_RISK`.

### Exportar transacciones

- [ ] Revisar export CSV actual.
- [ ] Agregar export Excel si aporta valor.
- [ ] Soportar filtros por rango de fechas, cuenta y categoria.

### Notificaciones adicionales

- [ ] `UNUSUAL_EXPENSE`: gasto supera X veces el promedio historico de la categoria.
- [ ] `MONTHLY_SUMMARY`: resumen al cierre de mes.
- [ ] `BUDGET_REMAINING`: presupuesto con saldo restante al final del mes.
