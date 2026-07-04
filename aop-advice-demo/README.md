# Spring AOP & Global Exception Handling - Study Guide & Interview Flashcards

This repository demonstrates the integration of **Spring AOP (Aspect-Oriented Programming)**, **Spring Validation**, and **Global Exception Handling** (`@RestControllerAdvice`).

It is structured as a study resource to help you quickly review core concepts and ace technical interviews for Java/Spring Boot developer roles.

---

## 📇 Part 1: Spring AOP Flashcards

### Flashcard 1: Core AOP Terminology
*   **Question:** What are the key building blocks of AOP? Define **Aspect**, **Join Point**, **Pointcut**, and **Advice**.
*   **Answer:**
    *   **Aspect:** A modularized cross-cutting concern (e.g., logging, transaction management, security). It is defined using `@Aspect` on a Spring `@Component`.
    *   **Join Point:** A specific point during program execution (such as method execution or exception handling). In Spring AOP, a join point **always** represents a method execution.
    *   **Pointcut:** A predicate/expression that matches join points. Advice is associated with a pointcut expression and runs at any join point matched by the pointcut (e.g., `execution(* com.demo.service.*.*(..))`).
    *   **Advice:** The action taken by an aspect at a particular join point. It represents the *code* that gets executed (e.g., `@Before`, `@After`, `@Around`).

---

### Flashcard 2: Types of Advice
*   **Question:** What are the five types of advice in Spring AOP, and when does each execute?
*   **Answer:**
    1.  `@Before`: Executes *before* the target method is invoked. Cannot prevent execution unless it throws an exception.
    2.  `@AfterReturning`: Executes *after* the target method completes successfully (without throwing an exception). Can access the returned value.
    3.  `@AfterThrowing`: Executes *if* the target method throws an exception. Can capture the exception object.
    4.  `@After` (Finally): Executes *after* the target method exits, regardless of whether it succeeded or threw an exception. Equivalent to a Java `finally` block.
    5.  `@Around`: Surrounds the target method invocation. It is the most powerful advice because it can:
        *   Control whether the target method runs at all by calling or omitting `ProceedingJoinPoint.proceed()`.
        *   Modify the input arguments.
        *   Modify or replace the returned value.
        *   Catch and handle or rethrow exceptions.

---

### Flashcard 3: Spring AOP vs. AspectJ
*   **Question:** What is the difference between Spring AOP and Full AspectJ?
*   **Answer:**
    | Feature | Spring AOP | AspectJ |
    | :--- | :--- | :--- |
    | **Goal** | Simple AOP integration with Spring IoC container | Complete, robust AOP framework |
    | **Weaving Time** | Runtime weaving | Compile-time, post-compile, or Load-time weaving |
    | **Weaving Method** | Proxy-based (JDK Dynamic or CGLIB) | Bytecode manipulation (Directly edits `.class` files) |
    | **Join Point Support** | Method execution only | Method/field access, constructor execution, static blocks, etc. |
    | **Performance** | Slower (overhead of proxy layers) | Faster (direct bytecode execution) |
    | **Dependency** | Simple, part of `spring-boot-starter-aop` | Requires AspectJ compiler (`ajc`) & build plugins |

---

### Flashcard 4: JDK Dynamic Proxy vs. CGLIB
*   **Question:** How does Spring AOP implement runtime proxying? When does it use JDK Dynamic Proxies vs. CGLIB?
*   **Answer:**
    *   **JDK Dynamic Proxy:** Used when the target class implements at least one interface. It creates a proxy object that implements the target interfaces. Built into Java SE.
    *   **CGLIB Proxy:** Used when the target class does not implement any interfaces. It generates a subclass of the target class at runtime (using bytecode generation). It cannot proxy `final` classes or `final` methods (since subclasses can't override final methods).
    *   **Spring Boot Default:** Since Spring Boot 2.x, CGLIB is the default proxying mechanism (`spring.aop.proxy-target-class=true`) even if interfaces are present, to avoid casting issues in dependency injection.

---

### Flashcard 5: The Self-Invocation Trap
*   **Question:** Why do aspects (and annotations like `@Transactional` or `@Async`) fail when a method inside a class calls another method in the same class? How do you fix it?
*   **Answer:**
    *   **The Cause:** Spring AOP is proxy-based. When a client bean calls a method, it calls it on the *proxy*. The proxy executes the aspect advice and then delegates to the actual target bean. However, when the target bean calls one of its *own* methods internally (`this.methodB()`), the call bypasses the proxy entirely, meaning no aspect logic is executed.
    *   **The Solutions:**
        1.  **Self-Injection:** Inject the bean into itself using `@Autowired` or `ObjectProvider` and make the call through the injected instance:
            ```java
            @Autowired
            private MyService self;
            public void methodA() { self.methodB(); } // Bypasses trap
            ```
        2.  **Using AopContext (Requires config):** Enable `exposeProxy = true` on `@EnableAspectJAutoProxy` and retrieve the proxy programmatically:
            ```java
            public void methodA() {
                ((MyService) AopContext.currentProxy()).methodB();
            }
            ```
        3.  **Refactoring:** Move `methodB` to a separate bean.

---

## 📇 Part 2: ControllerAdvice & Exception Handling Flashcards

### Flashcard 6: Global Exception Handling Architecture
*   **Question:** How does Spring Boot handle exceptions globally at the Web Layer?
*   **Answer:**
    1.  **The Interception:** When a controller throws an exception, the request is intercepted by the `DispatcherServlet`.
    2.  **The Resolvers:** The `DispatcherServlet` queries its configured `HandlerExceptionResolver` chain.
    3.  **The ControllerAdvice:** The `ExceptionHandlerExceptionResolver` executes. It scans for classes annotated with `@ControllerAdvice` or `@RestControllerAdvice`.
    4.  **The Handler:** It looks for a method annotated with `@ExceptionHandler` that matches the thrown exception (or its parent exception).
    5.  **The Response:** The method executes, serializes the response (typically as JSON in `@RestControllerAdvice`), and returns it to the client.

---

### Flashcard 7: `@ControllerAdvice` vs. `@RestControllerAdvice`
*   **Question:** What is the difference between `@ControllerAdvice` and `@RestControllerAdvice`?
*   **Answer:**
    *   `@ControllerAdvice` is a template-friendly exception handler. It typically returns view names (e.g., Thymeleaf templates or JSP pages). If you want to return JSON/XML data from it, you must annotate individual handler methods with `@ResponseBody`.
    *   `@RestControllerAdvice` is a convenience annotation that combines `@ControllerAdvice` and `@ResponseBody`. All handler methods inside it automatically serialize their return values directly to the HTTP response body (ideal for REST APIs).

---

### Flashcard 8: Intercepting Validation Constraints
*   **Question:** How do you catch and customize bean validation errors (e.g., `@NotBlank`, `@Min`) globally?
*   **Answer:**
    *   When Spring fails to validate an incoming `@RequestBody` annotated with `@Valid`, it throws a `MethodArgumentNotValidException`.
    *   You intercept this in your `@RestControllerAdvice` class by registering an `@ExceptionHandler(MethodArgumentNotValidException.class)` method.
    *   You can extract individual field names and validation messages using:
        ```java
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            String field = error.getField();
            String message = error.getDefaultMessage();
        });
        ```

---

## 🛠️ Part 3: Demo Project Reference Map

The accompanying codebase implements all these patterns in a clear, self-contained flow:

### 1. The Core Entities & Services
*   [UserDto.java](file:///c:/Users/rajar/Downloads/jpa/aop-advice-demo/src/main/java/com/demo/aopadvice/dto/UserDto.java): Declares validation constraints (`@NotBlank`, `@Email`, `@Min`, `@Max`).
*   [UserService.java](file:///c:/Users/rajar/Downloads/jpa/aop-advice-demo/src/main/java/com/demo/aopadvice/service/UserService.java): Implements simulated database queries, raises custom exceptions, and contains a slow method annotated with `@LogExecutionTime`.

### 2. The Aspects (AOP)
*   [LoggingAspect.java](file:///c:/Users/rajar/Downloads/jpa/aop-advice-demo/src/main/java/com/demo/aopadvice/aspect/LoggingAspect.java): Demonstrates standard execution pointcuts matching the service package, logging parameters, returns, and exceptions using `@Before`, `@AfterReturning`, `@AfterThrowing`, and `@After`.
*   [PerformanceAspect.java](file:///c:/Users/rajar/Downloads/jpa/aop-advice-demo/src/main/java/com/demo/aopadvice/aspect/PerformanceAspect.java): Uses `@Around` on the custom `@LogExecutionTime` annotation to measure execution latency.

### 3. The Web Controllers & Exception Handlers
*   [UserController.java](file:///c:/Users/rajar/Downloads/jpa/aop-advice-demo/src/main/java/com/demo/aopadvice/controller/UserController.java): The REST endpoint triggering validation (`@Valid`), throwing custom errors, or triggering performance measurement.
*   [GlobalExceptionHandler.java](file:///c:/Users/rajar/Downloads/jpa/aop-advice-demo/src/main/java/com/demo/aopadvice/exception/GlobalExceptionHandler.java): Implements `@RestControllerAdvice` to translate exceptions into clean `ErrorResponse` objects with proper HTTP statuses (400 for validation, 404 for not found, 500 for others).

---

## 🏃 Running and Testing the Demo

### Prerequisites
*   Java 21 installed.
*   Maven installed.

### Start the Application
Run the following command from the root of the project:
```bash
mvn spring-boot:run
```
The application starts on port `8081`.

### Test Endpoints

#### 1. Success Flow (Gets all users)
```bash
curl http://localhost:8081/api/users
```
*(Check the console logs to see the AOP `Before` and `AfterReturning` aspect outputs).*

#### 2. Exception Flow (User Not Found)
```bash
curl http://localhost:8081/api/users/999
```
*   **Result:** HTTP Status `404 Not Found`.
*   **Response Body:** Standardized JSON error response.
*   *(Check logs to see AOP `AfterThrowing` aspect intercepts the exception).*

#### 3. Validation Flow (Invalid User Creation)
```bash
curl -X POST http://localhost:8081/api/users \
     -H "Content-Type: application/json" \
     -d '{"name":"","email":"invalid-email","age":12}'
```
*   **Result:** HTTP Status `400 Bad Request`.
*   **Response Body:** Custom validation JSON map containing field-level details.

#### 4. Around Advice Performance Flow (Slow call)
```bash
curl http://localhost:8081/api/users/1/slow
```
*   **Result:** Delays for 800ms before returning.
*   **Logs Output:**
    ```text
    [AOP Performance] Around: Entering method UserService.getSlowUserInfo(..)
    [AOP Logging] Before method: getSlowUserInfo | Args: [1]
    [AOP Logging] After returning from: getSlowUserInfo | Returned: UserDto(...)
    [AOP Logging] After (finally) method: getSlowUserInfo
    [AOP Performance] Around: Exiting method UserService.getSlowUserInfo(..) | Total execution time: 805 ms
    ```
