# MesaTech Cloud (DSY1107) – Evaluación 3

Sistema de solicitudes con Catálogo y Solicitudes (Spring Boot 4.1.1, Java 21), BFF, Front React,
RabbitMQ y Apache Kafka, autenticación con Microsoft Entra ID, desplegado en **6 EC2** + **2 RDS** + **API Gateway** (que también sirve el front por HTTPS).

URL del sistema: https://nx0t5fph3d.execute-api.us-east-1.amazonaws.com/

## 1. Arquitectura

```
Navegador ──HTTPS──> API Gateway (GET / y /{proxy+}, sin autorizador) ──HTTP:80──> EC2-6 Front (nginx, React+MSAL)
    │
    └─ Bearer JWT ─HTTPS─> API Gateway (HTTP API, JWT authorizer Entra) ──HTTP:8080──> EC2-5 BFF
                                                                   ├──8082──> EC2-1 Catálogo ──> RDS catalogo_db
                                                                   └──8081──> EC2-2 Solicitudes ─> RDS solicitudes_db
Catálogo ──RabbitMQ (categoria.creada)──> EC2-4 RabbitMQ ──> Solicitudes (copia local de categorías)
Solicitudes/Catálogo ──Kafka──> EC2-3 Kafka (3 tópicos x 3 particiones + 3 DLT)
```

| EC2 | Carpeta | IP privada fija | Puerto | IP pública |
|---|---|---|---|---|
| 1 Catálogo | `ec2-1-catalogo` | 10.0.1.20 | 8082 | no necesita |
| 2 Solicitudes | `ec2-2-solicitudes` | 10.0.1.21 | 8081 | no necesita |
| 3 Kafka (+Kafka UI) | `ec2-3-kafka` | 10.0.1.10 | 9092 / 8080 | solo para administrar |
| 4 RabbitMQ | `ec2-4-rabbitmq` | 10.0.1.11 | 5672 / 15672 | solo para administrar |
| 5 BFF | `ec2-5-bff` | 10.0.1.30 | 8080 | **Elastic IP** (destino de API Gateway) |
| 6 Front | `ec2-6-front` | 10.0.1.40 | 80 | **Elastic IP** (destino de API Gateway) |

VPC 10.0.0.0/16 · subred EC2 10.0.1.0/24 · RDS en 10.0.2.0/24 y 10.0.3.0/24 (un RDS por microservicio).
Entre EC2 se usan IP privadas fijas (no cambian al reiniciar), por eso el sistema se puede demostrar desde cualquier PC sin tocar nada.
**Si usa otras IP**, solo cambie el `.env` de cada EC2 (indicado abajo).

Seguridad (Security Groups): Front 80 y BFF 8080 abiertos (API Gateway no tiene IP fija; el BFF exige JWT) · Catálogo 8082 y Solicitudes 8081 ← solo SG del BFF ·
RabbitMQ 5672 ← SG Catálogo y Solicitudes, 15672 ← su IP · Kafka 9092 ← SG Catálogo y Solicitudes, 8080 (Kafka UI) ← su IP · RDS 3306 ← solo SG de su microservicio · SSH 22 ← cualquier origen, solo con la llave `.pem`.

## 2. Despliegue en AWS – orden de arranque

RDS → Kafka y RabbitMQ → Catálogo y Solicitudes → BFF → Front.

En **cada EC2** (Ubuntu/Amazon Linux), con la carpeta correspondiente copiada (`git clone` y entrar a la carpeta, o `scp -r`):

```
bash install-docker.sh        # solo la primera vez; cierre y vuelva a abrir la sesión SSH
cp .env.example .env
nano .env                     # cambie lo que diga CAMBIAR (claves, endpoint RDS, IP si usa otras)
bash levantar.sh              # se niega a iniciar si queda algún CAMBIAR
```

Qué editar en cada `.env`:
- **EC2-3 Kafka**: `KAFKA_ADVERTISED_HOST` = IP privada de esa EC2 (10.0.1.10).
- **EC2-4 RabbitMQ**: 4 claves. Las de publicador y consumidor deben ser **las mismas** que en los `.env` de Catálogo y Solicitudes.
- **EC2-1 Catálogo**: `DB_HOST` = endpoint del RDS de catálogo, `DB_PASSWORD`, `RABBITMQ_HOST`, `RABBITMQ_PASSWORD` (publicador), `KAFKA_BOOTSTRAP_SERVERS`.
- **EC2-2 Solicitudes**: igual con RDS de solicitudes y clave de consumidor.
- **EC2-5 BFF**: `CATALOGO_URL`, `SOLICITUDES_URL` (IP privadas de EC2-1 y EC2-2).
- **EC2-6 Front**: `REACT_APP_API_URL` = URL de API Gateway. Estas variables se incrustan al construir, así que si cambian hay que repetir `bash levantar.sh`.

Bases de datos: ejecute `sql/catalogo.sql` en el RDS de catálogo y `sql/solicitudes.sql` en el de solicitudes (crea BD y usuario de aplicación; cambie la clave dentro del script).

Front por HTTPS: en API Gateway agregue las rutas `GET /` (integración `http://<EIP-front>/`) y `GET /{proxy+}` (`http://<EIP-front>/{proxy}`) sin autorizador, y registre `https://<id>.execute-api.us-east-1.amazonaws.com/` (con barra final) como redirect URI tipo **SPA** en Entra. Front y API comparten origen, así que no se necesita CORS (`CORS_ENABLED=false` en el BFF). CloudFront no se usa: el rol del Learner Lab no permite crear distribuciones.
Las instancias de AWS Learner Lab se detienen al cerrar la sesión; los contenedores usan `restart: unless-stopped` y vuelven solos al encender (respete el orden de arranque si algo falla).

## 3. Pruebas

**RabbitMQ**: crear categoría (Administrador) → aparece en Solicitudes (`/v2/solicitudes/categorias-disponibles`); crear solicitud (Cliente); cambiar estado (Operador); comparar `/v1` y `/v2`; RabbitMQ UI muestra exchange `catalogo.exchange` y cola `solicitudes.catalogo.queue`.

**Kafka**: al crear una solicitud, cambiar su estado o renombrar una prioridad se publica el evento correspondiente; en Kafka UI (EC2 Kafka, puerto 8080) se ve el mensaje en su partición, y el consumidor guarda el resultado en `atencion_solicitud`, `historial_estado` o `revision_prioridad` del RDS dueño. Los eventos inválidos van al tópico `.dlt`.
Logs JSON: `logs/operacion.jsonl` en cada microservicio.

## 4. Versiones

Java 21 (LTS) · Spring Boot 4.1.1 · Maven 3.9 (en Docker) · MySQL 8.x (RDS) · RabbitMQ 4.3 · Confluent Kafka/Zookeeper 7.9.0 · Kafka UI v0.7.2 · React 19 · Node 22 · nginx alpine.

## 5. Estado verificado

Todos los servicios se compilaron con `docker compose build` en sus EC2 y están probados de punta a punta (pruebas P1–P8 de mensajería con RabbitMQ y pruebas de eventos, validación, particiones, idempotencia y lag con Kafka). Detalle y evidencias: informe de la Evaluación 3 (Word).

## 6. Detener y recuperar

Detener: `docker compose stop` en cada EC2 (o detener las instancias desde la consola). Recuperar, en orden: RDS disponibles → Kafka y RabbitMQ → Catálogo y Solicitudes → BFF → Front. Los contenedores tienen `restart: unless-stopped` y vuelven solos al encender la EC2.
