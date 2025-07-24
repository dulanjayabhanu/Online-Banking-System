<div align="left">
  <img src="doc-assets/main_wall.webp" alt="Main poster of Online Banking System"/>
</div>

<h2 align="center">Banking System – With Enterprice Java Beans(EJB) and Time Services</h2>
<h4 align="center">Empowering enterprise banking through EJB-driven architecture and secure transactional flow</h4>

## Overview

This project represents a full-fledged enterprise-grade banking system developed using Jakarta EE technologies. It is designed to manage critical banking operations such as user authentication, fund transfers, account interest accrual, and administrative workflows. Built with a layered architecture and deployed as an Enterprise Application Archive (EAR), the system demonstrates key enterprise concepts including modularization, transaction management, custom security, and concurrency handling.

The primary goal of this project is to simulate the real-world operation of a secure fund transfer system within a banking environment. It incorporates advanced Enterprise JavaBeans (EJB) services like TimerService, interceptors, and managed transactions, alongside modern ORM, caching, and testing methodologies. The project showcases a robust and maintainable solution that is scalable, secure, and suitable for both academic evaluation and real-world banking simulations.

## System Architecture

<div align="center">
  <img src="doc-assets/obs_sequence_diagram.webp" alt="Online Banking system home page"/>
</div>

The application is architected as a modular enterprise system, split into distinct modules: `banking-user`, `banking-account`, `banking-core`, and `banking-web`. Each module is responsible for encapsulating specific functionality. For instance, user management operations are handled by the `banking-user` module, while core logic such as interceptors and utility classes are located in the `banking-core` module. 

The front-end web interface is built with JSP, supported by Servlets and Filters in the `banking-web` module. Backend operations are powered by EJB Stateless and Singleton Beans, integrating tightly with the ORM layer implemented using Hibernate. The persistence configuration leverages automatic table generation using `hibernate.hbm2ddl.auto=update`.

This multi-layered structure encourages separation of concerns and improves maintainability, testability, and scalability.

## Key Functionalities

The system supports secure user authentication with role-based access control, enabling differentiated views and permissions for users and administrators. Users can perform immediate or scheduled fund transfers, subject to validations like transfer limits and minimum account balance requirements.

Scheduled transfers are managed via EJB `TimerService`, ensuring that transactions are executed only when the specified date and time is reached. Daily interest is calculated automatically using a Singleton EJB, with interceptors logging the full lifecycle of the interest computation.

The application supports custom exceptions such as `PendingUserAccessViolationException`, used to control system access for unapproved user registrations. Exception mapping is also extended to custom JSP error pages, ensuring clear communication to end users.

Interceptors are a core feature of this system. They are employed to log system behavior, track user actions (such as login attempts), monitor execution times of fund transfers, and ensure auditability of scheduled processes. Each interceptor writes to its own designated log file, allowing fine-grained analysis.

<div align="center">
  <img src="doc-assets/ui/home.webp" alt="Online Banking system home page" width="49%"/>
  <img src="doc-assets/ui/login.webp" alt="Online Banking system Login page" width="49%"/>
  <img src="doc-assets/ui/user_dashboard.webp" alt="Online Banking system user dashboard page" width="49%"/>
  <img src="doc-assets/ui/new_fund_transfer.webp" alt="Online Banking system new funf transfer page" width="49%"/>
  <img src="doc-assets/ui/admin_home.webp" alt="Online Banking system admin home page" width="49%"/>
  <img src="doc-assets/ui/pending_user_manage.webp" alt="Online Banking system admin user manage page" width="49%"/>
  <img src="doc-assets/ui/user_reject_notice.webp" alt="Online Banking system user reject notice page" width="49%"/>
  <img src="doc-assets/ui/pending_user_still_not_approved_notice.webp" alt="Online Banking system user still not approved page" width="49%"/>
  <img src="doc-assets/ui/unauthorized_access.webp" alt="Online Banking system unauthorized access page" width="49%"/>
</div>

## Security and Access Control

The application does not rely on container-managed security realms. Instead, it uses a custom implementation of authentication and authorization through `AppIdentityStore` and `AuthenticationMechanism`. This approach allows full control over credential management and session handling, enabling the integration of domain-specific rules such as pending account status.

All sensitive data, including user passwords, are encrypted before storage. URL parameters in GET requests are encoded using Base64 to prevent tampering. Role-based access control is enforced where applicable using annotations such as `@RolesAllowed`, though these are carefully excluded from timer-invoked methods to avoid runtime exceptions.

## Logging and Performance Observability

The system implements a structured logging framework using Java's built-in `Logger` API. Interceptors are configured to log events into dedicated log files located under the `logs/` directory. For example:

- `user_login_intercept_logger.log` tracks login attempts and results.
- `fund_transfer_logger.log` captures timing and data involved in transfer operations.
- `daily_interest_calculation_logger.log` monitors scheduled interest computations.

Sample logs indicate fund transfer operations completing within 116–260ms, and interest calculations finishing within approximately 1.4 seconds. These logs are instrumental in performance analysis, debugging, and system evaluation.

## Scheduling and Timer Services

A highlight of the system is its use of scheduled fund transfers. Users can initiate transactions to be executed at a future date and time, selected via a `datetime-local` input. Validations ensure that the scheduled time is in the future and no more than 30 days ahead.

EJB's TimerService triggers the `@Timeout` method, which revalidates account conditions (e.g., sufficient funds and minimum balance rules) at execution time. If the transfer fails due to insufficient balance, the transaction is canceled, and a log entry is generated.

## Performance Testing

To ensure the robustness and responsiveness of the system under varying loads, multiple performance testing strategies were adopted. These tests were conducted using **Apache Benchmark (ab)** and **Apache JMeter**, two widely accepted tools for evaluating web application scalability and behavior under concurrent user activity.

During the **Apache Benchmark** phase, specific endpoints such as `/login.jsp` and `/user/index.jsp` were tested for latency and throughput. The benchmarking involved simulating multiple concurrent requests (e.g., 50 to 100 users) and measuring the time taken to serve each request, total time taken for all requests, and failed request counts. These metrics helped verify the baseline performance and responsiveness of static and session-protected pages.

For more complex and stateful operations, **Apache JMeter** was utilized to simulate user scenarios such as **logging in** and **initiating 20 simultaneous fund transfers**. To maintain authentication sessions, the test plan was equipped with an `HTTP Cookie Manager`, and pre-login requests were configured to establish valid user sessions. This allowed the simulation of realistic load on the fund transfer process, including both immediate and scheduled transfer operations.

<div align="center">
  <img src="doc-assets/test/measure_login_and_home_page_load_time.webp" alt="measure login and home page load time" width="49%"/>
  <img src="doc-assets/test/20_simultaneous_fund_transfers.webp" alt="20 simultaneous fund transfers" width="49%"/>
</div>

JMeter also facilitated measuring throughput, average response time, and error rates. Special attention was given to concurrency scenarios and the impact of internal session validation, transaction locking, and fund availability during concurrent transfers.

<div align="center">
  <img src="doc-assets/test/page_refresh_underload.webp" alt="page refresh under load.webp" width="49%"/>
  <img src="doc-assets/test/concurrent_login.webp" alt="concurrent login" width="49%"/>
</div>

Logs recorded during these operations (especially `fund_transfer_logger.log`) further confirmed the transaction execution times, typically ranging between **116 ms and 260 ms**, while scheduled interest calculations (via `daily_interest_calculation_logger.log`) consistently executed in **1.4 to 1.5 seconds**. These results validated the system’s efficiency and confirmed its capability to handle realistic banking operations with acceptable performance margins.

Together, these performance tests provided confidence in the system's scalability and readiness for concurrent usage in controlled environments.

<div align="center">
  <img src="doc-assets/test/start_10_shedulers_simultaneously.webp" alt="start 10 shedulers simultaneously" width="49%"/>
</div>

## Technologies Used

The following technologies and tools were integrated into the system:

| Layer/Component         | Technology                             |
|-------------------------|----------------------------------------|
| Enterprise Backend      | Jakarta EE (EJB, Timer, Interceptor)   |
| ORM & Database          | Hibernate ORM + MySQL                  |
| Web Frontend            | JSP, HTML, CSS, Servlets               |
| Build Tool              | Maven (EAR Packaging)                  |
| Authentication Layer    | Custom Identity Store                  |
| Caching                 | EhCache (2nd-level Hibernate Cache)    |
| Logging Framework       | Java Util Logging + FileHandler        |
| Testing Tools           | Apache Benchmark, JMeter               |
| Server                  | GlassFish Server 7.0.21                |

## Future Enhancements

Although the current system is functionally complete, further enhancements can be considered, including:

- Email notifications for scheduled transfer confirmations and failures  
- Real-time dashboards for transaction monitoring  
- Integration of CAPTCHA or 2FA for login  
- A reporting module for administrators  
- Enhanced concurrency control for high-volume use

## License

This project is licensed under the MIT License. See the [LICENSE](https://github.com/dulanjayabhanu/Online-Banking-System/blob/main/LICENSE) file for more details.

>Note :<br/>
>This project is developed purely for educational and demonstration purposes. All features and data are fictional and intended to illustrate advanced concepts in enterprise software development.
