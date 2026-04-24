# Smart Campus – Sensor & Room Management API

**Name:** Sandes Damunugalla
**UoW ID:** w2121298
**Module:** 5COSC022W Client-Server Architectures (2025/26)  
**Title:** Smart Campus Sensor & Room Management API

---

## 1. API Overview

The Smart Campus API is a RESTful web service built using **JAX-RS (Jersey 2.32)** and deployed on **Apache Tomcat 9**. It provides a complete backend interface for managing university rooms and the sensors installed within them, including full CRUD operations, filtered search, nested sub-resources for sensor readings, structured error handling, and request/response logging.

### Base URL

```
http://localhost:8080/SmartCampusAPI/api/v1
```

---

## 3. How to Build and Run

### Prerequisites

- Java JDK 8 or higher
- Apache Maven
- Apache Tomcat 9 (configured in NetBeans)
- NetBeans IDE 18+

### Step-by-Step Instructions

**Step 1 – Clone the repository**

```bash
git clone https://github.com/[your-username]/SmartCampusAPI.git
```

Or download and extract the project ZIP.

**Step 2 – Open in NetBeans**

- Launch NetBeans IDE
- Go to **File → Open Project**
- Navigate to the `SmartCampusAPI` folder and click **Open Project**

**Step 3 – Verify Apache Tomcat 9 is configured**

- Open the **Services** tab in NetBeans
- Under **Servers**, confirm **Apache Tomcat or TomEE** appears
- If not: right-click **Servers → Add Server → Apache Tomcat or TomEE**, then browse to your Tomcat installation directory

**Step 4 – Clean and Build**

- Right-click the project → **Clean and Build**
- The Output panel must show `BUILD SUCCESS` before continuing

**Step 5 – Run the Application**

- Right-click the project → **Run**
- NetBeans will deploy the WAR to Tomcat and start the server automatically

**Step 6 – Verify the API is running**

Open Postman or a browser and navigate to:

```
http://localhost:8080/SmartCampusAPI-1.0-SNAPSHOT/api/v1
```

---

## 5. Sample curl Commands

> Replace `8080` with your actual Tomcat port if different.

### Command 1 – Discovery Endpoint

```bash
curl -X GET http://localhost:8080/SmartCampusAPI-1.0-SNAPSHOT/api/v1/ \
  -H "Accept: application/json"
```

**Expected 200 OK response:**

```json
{
  "version": "1.0",
  "description": "Smart Campus Sensor & Room Management API",
  "contact": {
    "role": "Lead Backend Architect",
    "email": "admin@smartcampus.ac.uk"
  },
  "endpoints": { "rooms": "/api/v1/rooms", "sensors": "/api/v1/sensors" }
}
```

---

### Command 2 – Create a New Room (POST)

```bash
curl -X POST http://localhost:8080/SmartCampusAPI-1.0-SNAPSHOT/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id": "ENG-201", "name": "Engineering Workshop", "capacity": 40}'
```

**Expected 201 Created response:**

```json
{
  "id": "ENG-201",
  "name": "Engineering Workshop",
  "capacity": 40,
  "sensorIds": []
}
```

---

### Command 3 – Filter Sensors by Type (GET with Query Parameter)

```bash
curl -X GET "http://localhost:8080/SmartCampusAPI-1.0-SNAPSHOT/api/v1/sensors?type=CO2" \
  -H "Accept: application/json"
```

**Expected 200 OK response:**

```json
[
  {
    "id": "CO2-001",
    "type": "CO2",
    "status": "ACTIVE",
    "currentValue": 450.0,
    "roomId": "LAB-101"
  }
]
```

---

### Command 4 – Add a Sensor Reading (POST Sub-Resource)

```bash
curl -X POST http://localhost:8080/SmartCampusAPI-1.0-SNAPSHOT/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 24.3}'
```

**Expected 201 Created response:**

```json
{
  "id": "a3f1c2d4-9b8e-4f21-b7c6-1d2e3f4a5b6c",
  "timestamp": 1745234567890,
  "value": 24.3
}
```

---

### Command 5 – Delete Room With Sensors (409 Conflict Demo)

```bash
curl -X DELETE http://localhost:8080/SmartCampusAPI-1.0-SNAPSHOT/api/v1/rooms/LIB-301 \
  -H "Accept: application/json"
```

**Expected 409 Conflict response:**

```json
{
  "errorMessage": "Cannot delete room LIB-301: it still has active sensors assigned.",
  "errorCode": 409,
  "documentation": "https://smartcampus.ac.uk/api/docs"
}
```

---

### Command 6 – Register Sensor With Non-Existent Room (422 Demo)

```bash
curl -X POST http://localhost:8080/SmartCampusAPI-1.0-SNAPSHOT/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEMP-999","type":"Temperature","status":"ACTIVE","currentValue":0.0,"roomId":"FAKE-999"}'
```

**Expected 422 Unprocessable Entity response:**

```json
{
  "errorMessage": "Cannot create sensor: Room ID FAKE-999 does not exist.",
  "errorCode": 422,
  "documentation": "https://smartcampus.ac.uk/api/docs"
}
```

---

### Command 7 – Post Reading to Maintenance Sensor (403 Demo)

```bash
curl -X POST http://localhost:8080/SmartCampusAPI-1.0-SNAPSHOT/api/v1/sensors/OCC-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value": 15.0}'
```

**Expected 403 Forbidden response:**

```json
{
  "errorMessage": "Sensor OCC-001 is under maintenance and cannot accept readings.",
  "errorCode": 403,
  "documentation": "https://smartcampus.ac.uk/api/docs"
}
```

---

## 6. Report – Answers to Questions

---

### Part 1.1 – JAX-RS Resource Class Lifecycle

By default, JAX-RS creates a new instance of each resource class for every HTTP request. This behaviour is known as the per-request lifecycle, as specified by the JAX-RS specification. The runtime generates the resource object, executes the corresponding method, and then discards the object entirely, without reusing or sharing it across requests. This has a significant impact on in-memory data management. Since each request receives a new resource object, any data stored as instance variables within a resource class will be lost once the request concludes. Therefore, two consecutive requests will not have access to or share any data stored in this manner.

To address this issue, all application data for rooms, sensors, and readings is stored in static fields of the MockDatabase class. Static fields are linked to the class itself rather than to any specific instance, meaning they persist throughout the JVM process and are shared across all requests. However, this approach raises concerns regarding thread safety. Tomcat handles multiple requests simultaneously by utilizing a thread pool, which enables multiple threads to read and modify the same static data concurrently. To mitigate this risk, the project employs ConcurrentHashMap to manage the ROOMS, SENSORS, and READINGS collections, and Collections.synchronizedList for the sensor ID lists. These thread-safe structures help prevent race conditions, such as multiple threads simultaneously attempting to add sensors to the same room, which could result in data corruption or lost updates if a regular HashMap were used.

---

### Part 1.2 – HATEOAS and the Value of Hypermedia

HATEOAS (Hypermedia as the Engine of Application State) is considered a hallmark of advanced RESTful design because it makes an API self-describing and dynamically navigable. Instead of requiring clients to rely on external documentation to determine which URLs to call, each response includes hypermedia links that tell the client which resources are available and how to reach them. This mirrors how the web itself works a user visits a single homepage and follows links without memorising every URL in advance. In this project, the discovery endpoint at GET /api/v1/ returns links to /api/v1/rooms and /api/v1/sensors. A client only needs to know this single entry-point URL; the rest of the API is discoverable from responses. The primary benefit for client developers compared to static documentation is reduced coupling and resilience to change. When a server changes a URL path or adds a new endpoint, clients navigating via hypermedia links automatically discover the new structure. With static documentation, every URL change requires updating documentation, communicating it to all client teams, and applying it in every client codebase a slow, error-prone process. Hypermedia as the Engine of Application State embeds the navigation map directly into API responses, keeping clients and servers loosely coupled and independently evolvable.

---

### Part 2.1 – Returning IDs vs Full Room Objects

Returning only room IDs results in a minimal response payload, which conserves network bandwidth. However, this approach requires the client to issue a separate HTTP GET request for each ID to obtain essential data, such as room names and capacities. In a system with 100 rooms, this could result in 101 HTTP round trips: one for the initial list request and one for each room. This situation, known as the N+1 problem, introduces considerable cumulative latency and increases the load on both the network and the server.
While providing complete room objects in a single response consumes more bandwidth for that one request, it provides all the necessary information to the client in a single round trip. As a result, the client can quickly display room names, capacities, and sensor counts without additional network queries, resulting in a faster, more responsive user experience. For the Smart Campus API, the optimal design approach is to return complete room objects from the GET /api/v1/rooms endpoint. Each room object is concise, consisting of only a few strings and integer fields, making bandwidth costs negligible compared to the benefits of avoiding multiple follow-up requests.

---

### Part 2.2 – Idempotency of the DELETE Operation

The DELETE operation is indeed idempotent in this context, as idempotency concerns the server's state rather than response codes. According to the REST specification, an operation is deemed idempotent if multiple executions of the same request result in the same server state as a single execution. For example, an initial DELETE of an existing room without sensors removes it from MockDatabase.ROOMS and returns a 204 No Content response. A subsequent DELETE request for the same room ID returns a 404 Not Found response because no corresponding room exists. After both DELETE requests, the server state remains unchanged: the room is no longer present in the system, and no further modifications occur as a result of the second request. This satisfies the criteria for idempotency. Although the response codes differ (204 vs. 404), the REST standard specifies that the server state must remain consistent, not that the response codes must align. Therefore, a client inadvertently sending a duplicate DELETE request can interpret a 404 as confirmation that the room is absent, achieving the desired outcome and proceeding without complications.

---

### Part 3.1 – @Consumes and Content-Type Mismatch Handling

The `@Consumes(MediaType.APPLICATION_JSON)` annotation informs the JAX-RS runtime that the decorated method is designed to handle only request bodies formatted as application/JSON. If a client submits data with a different Content-Type header, such as text/plain or application/xml, the following occurs: Before invoking the resource method, JAX-RS checks the Content-Type header and compares it against the specified value in the `@Consumes` annotation. If there is a mismatch, the request is promptly rejected with an HTTP 415 Unsupported Media Type response.
As a result, the method's body is never executed, and no data processing takes place. This mechanism is essential for ensuring both correctness and security. Without this annotation, a text/plain body containing data that Jackson cannot interpret would result in an unhandled JsonParseException, subsequently causing a confusing 500 Internal Server Error. By employing the `@Consumes` annotation, JAX-RS acts as a gatekeeper for content types at the framework level, guaranteeing that the resource method only receives properly formatted JSON that can be safely converted into the desired Java object. The 415 responses further serve to clearly inform the API consumer of the required format.

---

### Part 3.2 – @QueryParam vs Path-Based Filtering

Using a query parameter for filtering (e.g., GET /api/v1/sensors?type=CO2) is generally considered a better practice than embedding the filter in the path (e.g., /api/v1/sensors/type/CO2) for several reasons.

**Semantic Accuracy:** URL paths are designed to identify resources, and the path /api/v1/sensors accurately represents the collection of sensors. The addition of ?type=CO2 indicates a query related to that collection. In contrast, /api/v1/sensors/type/CO2 implies the existence of a sub-resource named 'type' under sensors, which is semantically misleading and could confuse developers as well as HTTP caching mechanisms.

**Optionality:** Query parameters are optional by default. The route GET /api/v1/sensors can function without any filters (retrieving all sensors) or with applied filters. In contrast, filtering via the path necessitates separate route patterns for both filtered and unfiltered scenarios, which can complicate routing.

**Composability:** It is straightforward to combine multiple query parameters; for example, adding ?type=CO2&status=ACTIVE seamlessly introduces an additional filter. Using path-based methods to support multiple simultaneous filters can quickly lead to complex, hard-to-read path templates.

**Industry Standards:** This practice is widely recognized in REST architecture, with paths typically representing resources and query strings used to refine or filter responses.

---

### Part 4.1 – Architectural Benefits of the Sub-Resource Locator Pattern

The Sub-Resource Locator pattern offers significant architectural and maintenance advantages for REST APIs that handle nested or contextual data structures. In this project, the `SensorResource` class includes a method annotated solely with `@Path("/{sensorId}/readings")`, without any HTTP method annotations (such as @GET or @POST). This indicates to the JAX-RS runtime that the method is intended to function as a locator rather than a handler. Its primary role is to extract the `sensorId` from the URL, create an instance of the `SensorReadingResource` that corresponds to that context, and return it. The JAX-RS runtime then invokes this object to manage the actual HTTP request.

This approach promotes a clear separation of responsibilities: `SensorResource` focuses exclusively on sensor functionalities, while `SensorReadingResource` is dedicated to overseeing reading history. Each class serves a distinct purpose. If changes are necessary in the logic related to readings, such as adding pagination or implementing access controls, only the `SensorReadingResource` needs to be modified. A developer can easily work with this class, assured that it contains all pertinent details regarding readings, rather than having to sift through unrelated sensor management code.

In contrast, consolidating all nested path handlers into a single, large controller class leads to an ever-expanding file as the API evolves. Such a file becomes increasingly difficult to comprehend, test, and modify safely, as changes in one section may inadvertently affect another. The Sub-Resource Locator pattern establishes clear boundaries for resource responsibilities, allowing each class to be tested independently and maintaining overall organization within the codebase as new resources are introduced. Additionally, reusability is enhanced since the `SensorReadingResource` receives its sensorId in its constructor, enabling it to function effectively without being tightly coupled to a specific URL format. This design facilitates extensibility without necessitating structural changes to its parent resources.

---

### Part 5.2 – HTTP 422 vs HTTP 404 for Missing References

When a client submits a new sensor with a `roomId` that cannot be found, the request is valid in terms of syntax, as it is a well-formed JSON, the Content-Type is appropriate, all mandatory fields are included, and the endpoint URL `/api/v1/sensors` resolves correctly. The server has fully received, processed, and understood the request. The issue does not stem from any deficiencies in the URL; rather, it lies in a reference within the request body that points to a non-existent entity. Returning an HTTP 404 Not Found status is semantically correct when the resource specified by the request URL itself cannot be located. For example, executing `GET /api/v1/rooms/FAKE-999` returns a 404 because the URL explicitly targets a missing room. However, applying a 404 status to the sensor creation failure could lead to confusion: the endpoint `/api/v1/sensors` is indeed valid and exists. This may leave the client unsure whether the issue lies with the URL or the request body.

In contrast, an HTTP 422 Unprocessable Entity response indicates that the server has understood the request and that the URL is valid; however, the request body contains a logical inconsistency that prevents processing. While the JSON format is correct, the roomId field references a nonexistent room. A 422 response provides clients with a clear, actionable indication that the request was understood, but that the referenced information is invalid. This enables developers to quickly identify and rectify the mistake in their payload without questioning the validity of the endpoint itself.

---

### Part 5.4 – Security Risks of Exposing Java Stack Traces

Exposing raw Java stack traces to external API consumers poses several significant cybersecurity risks.

Technology and Framework Disclosure: A stack trace can reveal the exact Java class hierarchy, package names, library names, and their version numbers. For instance, a trace might disclose details such as org.glassfish.jersey:2.32 or com.fasterxml.jackson with specific version indications. Attackers can cross-reference this information against public CVE databases to identify known exploits that target those precise combinations of libraries.

Internal Architecture Exposure: Stack traces provide insights into the application's internal structure, including class names, method names, line numbers, and the full call chain. This creates a detailed map of the server's internal logic that attackers can exploit to craft targeted inputs that trigger specific failure points.

File System and Path Information: Often, stack traces contain absolute file paths from the build environment, disclosing directory structures, operating system details, and even developer usernames (e.g., C:\Users\developer\projects\SmartCampusAPI). These details aid attackers in their reconnaissance efforts for further exploitation.

Logic and Business Rule Inference: By systematically triggering various stack traces, an attacker can deduce the application’s internal decision-making logic, validation rules, and data-flow information that should remain confined to the server environment.

The GenericExceptionMapper in this project mitigates these risks by capturing all unhandled Throwables, logging the actual error privately on the server, and returning only a generic HTTP 500 response to the client with a safe, non-revealing message.

---

### Part 5.5 – JAX-RS Filters vs Manual Logging in Every Method

Utilizing a JAX-RS filter class for logging offers significant advantages over the manual insertion of Logger.info() calls within each resource method for several key reasons.

Firstly, it eliminates code duplication. The Smart Campus API has resource methods across multiple classes, including DiscoveryResource, RoomResource, SensorResource, and SensorReadingResource. If each method were to individually log incoming requests and outgoing responses, the same logging statements would be redundantly repeated throughout the codebase. In contrast, the LoggingFilter executes this logic once, automatically applying it to every request and response, thus requiring no additional code in the resource classes.

Secondly, it promotes separation of concerns. Resource methods should concentrate solely on business logic such as creating rooms, registering sensors, and retrieving readings. Integrating logging code within these methods blurs the lines between distinct concerns, making them more complex and harder to read. Filters uphold a clear architectural boundary by keeping cross-cutting concerns, such as logging, authentication, and CORS, within dedicated infrastructure classes that remain separate from the core application logic.

Lastly, it ensures consistency and reliability. With manual logging, there is always the possibility that a developer may overlook adding a logging statement to a new method or inadvertently remove one during refactoring. A filter-based approach assures that every request and response is logged without exception, regardless of how many methods are added or altered in the future. This guarantees that the logging behavior is reliable, predictable, and consistent throughout the entire API lifecycle.
