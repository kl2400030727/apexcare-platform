## 🚀 Live Cloud Deployment
You can access the live deployed Eureka Server here: https://href-generous-convention-tokyo.trycloudflare.com

\# ApexCare Healthcare Operations Platform



A microservices-based backend for hospital patient registration, appointment scheduling, and billing.



\## Architecture

\- \*\*Eureka Server (8761):\*\* Service discovery

\- \*\*API Gateway (8090):\*\* Single entry point with JWT enforcement

\- \*\*Auth Service (8089):\*\* BCrypt password hashing and JWT generation

\- \*\*Patient Service (8086):\*\* Patient CRUD

\- \*\*Appointment Service (8087):\*\* Scheduling with Feign inter-service communication

\- \*\*Billing Service (8088):\*\* Invoice generation



\## Review 2 Updates

\- \*\*Security:\*\* Implemented JWT enforcement at the API Gateway and added Role-Based Access Control (Admin vs Receptionist).

\- \*\*Error Handling:\*\* Added Global Exception Handlers for standardized 400, 404, and 409 responses.

\- \*\*Inter-Service:\*\* Validated Feign communication between Appointment and Patient services.

\- \*\*Testing:\*\* Added JUnit 5 and Mockito unit tests for Patient, Appointment, and Billing services.



\## How to Run

1\. Start MySQL and create the 4 databases.

2\. Start `eureka-server`.

3\. Start `auth-service`, `patient-service`, `appointment-service`, `billing-service`.

4\. Start `api-gateway`.

<!-- Review 2 branch tracking -->

