# Sistema de Reserva de Vuelos

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-black?style=for-the-badge&logo=json-web-tokens&logoColor=000000)
![Stripe](https://img.shields.io/badge/Stripe-626CD9?style=for-the-badge&logo=Stripe&logoColor=white)

Backend robusto desarrollado en **Java** diseñado para gestionar la venta y reserva de boletos de avión. Este proyecto demuestra la implementación de estándares de seguridad modernos y la integración de servicios financieros de terceros.

## 🛡️ Seguridad y Autenticación
El sistema implementa un modelo de seguridad basado en **Stateless Authentication**:
- **JSON Web Tokens (JWT):** Gestión de sesiones segura mediante tokens firmados para la autorización de compras y acceso a perfiles.
- **Cifrado de Datos:** Manejo de información sensible siguiendo las mejores prácticas de seguridad en el backend.



## 💳 Integración de Pagos (Stripe)
Se ha implementado el **Stripe Java SDK** para gestionar el flujo transaccional de los boletos:
- **Checkout Seguro:** Procesamiento de pagos con tarjetas de crédito/débito.
- **Validación de Transacciones:** Lógica de negocio para confirmar la reserva únicamente tras la verificación exitosa del pago.
- **Manejo de Reembolsos y Errores:** Control de excepciones en pasarela de pagos para asegurar la integridad financiera del sistema.



## ✨ Características del Proyecto
- **Gestión de Vuelos:** Consulta de disponibilidad de asientos y rutas en tiempo real.
- **Reserva de Boletos:** Sistema de "locking" para evitar la sobreventa de asientos durante el proceso de pago.
- **Roles de Usuario:** Diferenciación entre clientes y administradores mediante claims en el JWT.
- **Historial de Compras:** Registro persistente de transacciones vinculadas al perfil del usuario.

## 🛠️ Stack Tecnológico
- **Lenguaje:** Java 17+
- **Framework Principal:** Spring Boot / Java EE
- **Seguridad:** Spring Security + JWT Library
- **Persistencia:** Hibernate / JPA con base de datos SQL
- **Gestión de Dependencias:** Maven / Gradle
- **API de Pagos:** Stripe SDK
