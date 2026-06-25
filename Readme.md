# 🚀 Auth Server (Spring Boot + JWT + Multi-Tenant + Audit Logging)

A production-style authentication and authorization server built using Spring Boot.  
It supports JWT-based authentication, role & permission-based access control, multi-tenancy, and audit logging.

---

## 📌 Features

### 🔐 Authentication & Security
- JWT-based authentication
- Spring Security filter chain
- Password encryption using BCrypt
- Stateless session management

### 👥 Authorization
- Role-based access control (RBAC)
- Permission-based access support
- Method-level security using `@PreAuthorize`

### 🏢 Multi-Tenancy
- Tenant isolation using `tenantId`
- Tenant context handling per request

### 🧾 Audit Logging
- Stores all API requests in database
- Tracks username, tenantId, endpoint, status
- Useful for monitoring and debugging

### 🔄 Token System
- JWT Access Token
- Refresh Token support
- Token validation and claims extraction

---

## 🛠 Tech Stack

- Java 17
- Spring Boot 3+
- Spring Security
- JWT (JJWT)
- Hibernate / JPA
- MySQL
- Maven

---

## 🧱 Architecture Overview
