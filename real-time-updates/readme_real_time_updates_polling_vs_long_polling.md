# Real-Time Updates – Polling vs Long Polling (Spring Boot)

This project is a **simple, interview-ready Spring Boot application** that demonstrates the **difference between HTTP
polling (with keep-alive)** and **HTTP long polling** using clear, end-to-end examples.

The goal is not production readiness, but **conceptual clarity** — how request/response behavior differs even though
both use HTTP.

---

## 1. What this project demonstrates

### HTTP Polling (with Keep-Alive)

- Client sends requests at a fixed interval (e.g., every 2 seconds)
- Server responds **immediately**, even if there is no new data
- TCP connection may be reused (keep-alive), but **each HTTP request is new**
- Higher latency and unnecessary requests when updates are infrequent

### HTTP Long Polling

- Client sends **one request and waits**
- Server holds the request open until:
    - Data becomes available, or
    - A timeout occurs
- Client immediately sends the next request after receiving a response
- Near real-time updates with fewer requests

---

## 2. Project structure

```
real-time-updates
├── pom.xml
└── src
    └── main
        ├── java
        │   └── com/ishan/realtimeupdates
        │       ├── RealTimeUpdatesApplication.java
        │       ├── controller
        │       │   ├── PollingController.java
        │       │   ├── LongPollingController.java
        │       │   └── EventProducerController.java
        │       └── store
        │           └── EventStore.java
        └── resources
            └── application.yml
```

---

## 3. Prerequisites

- Java **17+**
- Maven **3.8+**
- Any terminal (Command Prompt / PowerShell / Git Bash)

---

## 4. How to run the application

### Step 1: Navigate to project root

```
cd C:\Projects\Java\2026_hld_by_ishan\real-time-updates
```

### Step 2: Run Spring Boot

```
mvn spring-boot:run
```

### Step 3: Verify startup

You should see logs similar to:

```
Tomcat started on port 8080
Started RealTimeUpdatesApplication
```

The application runs on:

```
http://localhost:8080
```

---

## 5. Simple Polling (HTTP + Keep-Alive)

### Endpoint

```
GET /polling/updates
```

### What the server does

- Responds **immediately**
- Does not wait for any event
- Client is responsible for calling repeatedly

### Curl command

```
curl http://localhost:8080/polling/updates
```

### Expected response

```
Polling response at 2026-01-15T10:32:41.123Z
```

### Explanation

- Each request returns instantly
- If the client wants updates every 2 seconds, it must poll every 2 seconds
- Even if nothing changes, the request still happens

---

## 6. Long Polling

### Endpoint

```
GET /long-polling/updates
```

### What the server does

- Keeps the HTTP request **open**
- Waits up to **30 seconds** for an event
- Responds immediately when an event arrives

### Step 1: Start long polling (Terminal 1)

```
curl http://localhost:8080/long-polling/updates
```

#### Expected behavior

- The command **hangs**
- No response yet
- Server thread is waiting for data

This is **expected**.

---

## 7. Triggering an event

### Endpoint

```
POST /events/publish
```

### Step 2: Publish an event (Terminal 2)

```
curl -X POST http://localhost:8080/events/publish -d "Hello from server"
```

### Expected behavior

- Terminal 1 immediately receives:

```
Hello from server
```

- The long-polling request completes
- Client should immediately issue the next long-poll request

---

## 8. Long Polling timeout behavior

If **no event** is published within 30 seconds:

- Server responds with:

```
HTTP 204 No Content
```

- Client should re-issue the request immediately

This prevents connections from hanging forever.

---

## 9. Key interview talking points

### Important clarifications

- **Keep-Alive ≠ Long Polling**
- Keep-Alive only optimizes TCP connections
- Long polling changes **application behavior**

### Comparison summary

| Feature        | Polling             | Long Polling   |
|----------------|---------------------|----------------|
| Requests       | Many                | Few            |
| Server wait    | No                  | Yes            |
| Latency        | Depends on interval | Near real-time |
| Resource usage | Client-heavy        | Server-heavy   |

### Production note

> Blocking threads for long polling does not scale well. In production, this should be implemented using async
> mechanisms like `DeferredResult`, reactive WebClient, or replaced with SSE/WebSockets.

---

## 10. Why this project is interview-ready

- Minimal code
- Clear behavioral difference
- Easy to demo live
- Easy to extend into:
    - Async long polling
    - SSE
    - WebSockets

---

## 11. Async Long Polling (DeferredResult)

### Why async long polling is needed

The blocking long polling implementation holds a server (Tomcat) thread while waiting for an event. Under high
concurrency, this can exhaust the servlet thread pool and reduce throughput.

Async long polling solves this by **releasing the servlet thread immediately** and completing the response later when
data arrives.

Spring provides `DeferredResult` to implement this pattern.

---

### Async architecture overview

```
Client
  │
  │ GET /async-long-polling/updates
  │ (request thread released)
  ▼
Spring MVC
  │
  │ DeferredResult registered
  │
AsyncEventStore (in-memory)
  │
  │ POST /async-events/publish
  ▼
DeferredResult completed → HTTP response sent
```

---

### Async endpoints

#### Async consumer (long polling)

```
GET /async-long-polling/updates
```

Behavior:

- Request waits up to **30 seconds**
- Server thread is **not blocked**
- Response is sent when an event is published
- If no event arrives, a timeout response is returned

#### Async producer

```
POST /async-events/publish
```

Publishes an event only for async long polling consumers.

---

### Code walkthrough

#### AsyncLongPollingController

- Creates a `DeferredResult` with a timeout
- Registers it with `AsyncEventStore`
- Returns immediately, releasing the servlet thread

Key idea:
> The HTTP response is completed later, outside the request thread.

---

#### AsyncEventStore

Responsibilities:

- Track waiting async clients
- Complete all waiting requests when an event arrives
- Clean up completed or timed-out requests

This allows:

- Many concurrent long-polling clients
- Zero thread blocking

---

### End-to-end async flow (demo)

**Terminal 1 – start async long polling**

```
curl http://localhost:8080/async-long-polling/updates
```

Expected:

- Request blocks on client side
- Server thread is free

**Terminal 2 – publish async event**

```
curl -X POST http://localhost:8080/async-events/publish -d "Async event"
```

**Terminal 1 output:**

```
Async event
```

---

### Blocking vs Async long polling (interview comparison)

| Aspect           | Blocking | Async (DeferredResult) |
|------------------|----------|------------------------|
| Servlet thread   | Blocked  | Released               |
| Scalability      | Limited  | High                   |
| Memory usage     | Low      | Slightly higher        |
| Production-ready | ❌        | ✅                      |

---

### When to use DeferredResult

Use async long polling when:

- You expect many concurrent clients
- Events are infrequent
- You must stay on HTTP (no WebSockets/SSE)

---

### Interview-ready takeaway

> "Long polling must be implemented asynchronously using DeferredResult or reactive APIs to avoid servlet thread
> exhaustion."

---

## 12. Possible next enhancements

- Add Server-Sent Events (SSE)
- Compare with WebSockets
- Add thread metrics and logs
- Add load testing notes

---

## 13. Server-Sent Events (SSE)

### What is SSE

Server-Sent Events (SSE) is a **one-way, server-to-client streaming mechanism** over HTTP. The server keeps a **single
long-lived HTTP connection open** and continuously pushes events to the client.

SSE is ideal when:

- Updates flow only from server → client
- Low latency is required
- Full duplex communication is not needed

---

### Key characteristics

- Uses standard HTTP (no protocol upgrade)
- Content-Type: `text/event-stream`
- Single TCP connection
- Server push (no polling)
- Automatic reconnection supported by browsers

---

### SSE architecture

```
Client
  │
  │ GET /sse/subscribe
  │ (connection kept open)
  ▼
Spring MVC (SseEmitter)
  │
  │ push events
  ▼
Client receives continuous updates
```

---

### SSE endpoints

#### Subscribe to events

```
GET /sse/subscribe
```

Behavior:

- Opens a long-lived HTTP connection
- Server can push multiple events over the same connection
- No additional client requests required

#### Publish SSE events

```
POST /sse-events/publish
```

Publishes an event to all connected SSE clients.

---

### Code overview

#### SseController

- Registers a new `SseEmitter`
- Keeps the connection open indefinitely
- Cleans up emitter on completion, timeout, or error

#### SseEventStore

Responsibilities:

- Maintain active SSE connections
- Broadcast events to all subscribers
- Remove broken or closed connections

---

### End-to-end demo (curl)

**Terminal 1 – subscribe**

```
curl http://localhost:8080/sse/subscribe
```

The command stays open.

**Terminal 2 – publish events**

```
curl -X POST http://localhost:8080/sse-events/publish -d "Event 1"
curl -X POST http://localhost:8080/sse-events/publish -d "Event 2"
```

**Terminal 1 output:**

```
event:message
data:Event 1

event:message
data:Event 2
```

---

### SSE vs Long Polling (interview comparison)

| Aspect        | Long Polling | SSE      |
|---------------|--------------|----------|
| Communication | Pull         | Push     |
| Requests      | Repeated     | Single   |
| Latency       | Low          | Very low |
| Thread usage  | Medium       | Very low |
| Complexity    | Medium       | Low      |

---

### When to choose SSE

Use SSE when:

- Communication is one-way
- Real-time updates are required
- Browser support is acceptable

Avoid SSE when:

- Client must send frequent messages
- Binary data is required
- Very high fan-out is needed without a broker

---

### Interview-ready takeaway

> "SSE is the simplest and most efficient solution for one-way real-time updates over HTTP, sitting cleanly between long
> polling and WebSockets."

---

## 14. Possible next enhancements

- Add WebSockets for bi-directional communication
- Add JavaScript `EventSource` client
- Add scaling discussion with message brokers

---

**Author**: Ishan
**Purpose**: HLD / System Design Interview Preparation

