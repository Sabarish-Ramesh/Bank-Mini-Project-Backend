package com.rsdrawz.bankapplication.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggweConfig {

    @Bean
    public OpenAPI bankAppOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Kantar Bank API")
                        .description("""
                                ## 📖 Project Overview
                                Kantar Bank is a secure **digital banking application** built using Spring Boot (Backend) and Angular (Frontend).  
                                It provides JWT-based authentication, role-based access (Admin/Customer), and ensures **security, scalability, and usability**.

                                ## 🔑 Key Features
                                - **User Authentication & Authorization**
                                  - Register & Login using email + password
                                  - JWT token with embedded `uid` & `role`
                                  - Role-based access: `ROLE_CUSTOMER` vs `ROLE_ADMIN`

                                - **Customer Functions**
                                  - Create new bank accounts (Savings / Current)
                                  - View account details (only own accounts)
                                  - Deposit / Withdraw money with validation
                                  - Transfer funds securely (prevents self-transfer, invalid accounts)
                                  - View personal transaction history

                                - **Transaction Management**
                                  - Case-insensitive search by type (Deposit/Withdrawal/Transfer)
                                  - Filter by amount range and date range
                                  - Full transaction audit trail (who, when, what)

                                - **Admin Functions**
                                  - Manage customers (list all users with roles)
                                  - Manage accounts (view all accounts system-wide)
                                  - Monitor transactions across all users

                                - **Validation & Error Handling**
                                  - Prevents 0 or negative deposits/withdrawals
                                  - Prevents account creation with zero balance
                                  - User-friendly error messages from global exception handler
                                  - Unauthorized access blocked automatically by JWT filter

                                ## ✅ Advantages
                                - **Secure** → JWT + role-based guards ensure data isolation
                                - **Reliable** → Every operation logged in transactions
                                - **Scalable** → Modular services, DTOs, and specifications
                                - **User-Friendly** → Angular frontend with AuthGuards, minimal UI
                                - **Maintainable** → DTO mapping, validation annotations, centralized exception handling
                                - **Developer-Friendly** → Fully documented APIs with Swagger UI

                                ## 🚀 Tech Stack
                                - **Backend**: Spring Boot 3, Spring Security, JWT, JPA, Hibernate, Validation API
                                - **Frontend**: Angular 16 (standalone components, AuthGuards, JWT interceptor)
                                - **Database**: Any SQL (H2/Postgres/MySQL supported)
                                - **Docs**: Swagger (OpenAPI 3)

                                ---
                                """)
                        .version("1.0")
                        .contact(new Contact()
                                .name("Kantar Bank Team")
                                .email("support@kantarbank.com")
                                .url("https://www.kantar.com")))
                .servers(List.of(new Server().url("http://localhost:8000").description("Local server")));
    }
}
