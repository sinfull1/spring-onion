# Spring Onion Architecture — Developer Guide

This document explains the structural and behavioural design of this project and provides
step-by-step instructions for adding new activities — simple or composite.

---

## 1. The Three Layers

The project follows **Onion Architecture**. The single rule that governs everything is:

> **Dependencies only point inward. Infrastructure depends on Application. Application depends on Domain. Domain depends on nothing.**

```
┌──────────────────────────────────────────┐
│              Infrastructure              │  Controllers, Repos, Events, External Clients
│  ┌────────────────────────────────────┐  │
│  │           Application              │  │  Use-case orchestration, Ports
│  │  ┌──────────────────────────────┐  │  │
│  │  │          Domain              │  │  │  Pure business logic, entity identity
│  │  └──────────────────────────────┘  │  │
│  └────────────────────────────────────┘  │
└──────────────────────────────────────────┘
```

### Domain
- Contains the business rule and the entity identity contract.
- No I/O, no framework imports outside Spring's `@Component` for DI wiring.
- Receives a domain model, returns a plain result.
- **Owns entity identity**: domain aggregates implement `BaseEntity` and generate their
  own `UUID` on construction.

### Application
- Owns the **ports** (interfaces) that Infrastructure must implement.
- Translates between the domain model and the context used by the rest of the system.
- Holds the context type (`{Module}Context`) which carries the entity ID and business
  fields across layers.
- Spring `@Component` is allowed here only on the activity adapter class.

### Infrastructure
- Implements every port defined by Application.
- Owns HTTP controllers, the database repo, the event bus, event listeners, and external
  REST clients.
- All Spring wiring (`@RestController`, `@Repository`, `@Component`) lives here.
- **Never generates entity IDs.** Documents receive their ID from the context after the
  domain has executed.

---

## 2. The Identity Model

Every layer has exactly one identity contract. They form a chain of responsibility, not
an inheritance chain.

| Layer | Interface | Method | Meaning |
|---|---|---|---|
| Domain | `BaseEntity` | `UUID getId()` | The business entity's stable identity |
| Application | `BaseContext` | `UUID getEntityId()` | Which entity this operation is processing |
| Infrastructure | `BaseDocument` | `UUID getDocumentId()` | The persistence record key |
| Infrastructure | `BaseEvent` | `UUID getId()` | The event's identity (matches `documentId`) |

**The ID flows outward:**
1. An incoming request carries no ID.
2. The domain generates a `UUID` when it constructs the aggregate.
3. `{Module}DomainMapper.toContext(domain)` copies `domain.getId()` into the context as `entityId`.
4. `{Module}InfraMapper.toDocument(context)` uses `context.getEntityId()` as the `documentId`.
5. After `repo.save()`, the saved document's `documentId` becomes the event's `id`.

---

## 3. Structural Map — What Lives Where

```
domain/
  common/
    IActivity.java                              ← root activity interface: execute(C) → R
    BaseEntity.java                             ← UUID getId()
  module/
    {Module}Domain.java                         ← domain aggregate (implements BaseEntity)
    {Module}DomainActivity.java                 ← pure business rule (@Component for DI)
    I{Module}DomainActivity.java                ← domain activity interface
    ports/
      outbound/
        IGeneric{Module}ApplicationActivity.java ← generic base extended by app inbound port (allowed exception)

application/
  common/
    BaseContext.java                            ← UUID getEntityId()
    GenericRepo.java                            ← port: persistence
    GenericEventPublisher.java                  ← port: publish events
    GenericEventListener.java                   ← port: consume events
    GenericExternalClient.java                  ← port: outgoing HTTP calls
  module/
    {Module}Context.java                        ← context: entityId + business fields + result
    {Module}DomainMapper.java                   ← maps context ↔ domain model
    {Module}ApplicationActivity.java            ← calls domain, returns new result context
    ports/
      inbound/
        I{Module}ApplicationActivity.java       ← port: how infrastructure calls into application (allowed exception)
      outbound/
        IGeneric{Module}InfraActivity.java      ← port: how application drives infrastructure

infrastructure/
  common/
    BaseDocument.java                           ← UUID getDocumentId()
    BaseEvent.java                              ← UUID getId() + String getType()
    GenericCouchbaseRepo.java                   ← generic repo implementation
    GenericInMemoryEventBus.java                ← generic event publisher + subscriber list
    GenericInMemoryEventListener.java           ← self-registering event listener base
    GenericRestClient.java                      ← generic outgoing HTTP client stub
    GenericCommandController.java               ← base for command (write) controllers
    GenericQueryController.java                 ← base for query (read) controllers
  module/
    {Module}Document.java                       ← persisted record (implements BaseDocument)
    {Module}InfraMapper.java                    ← maps request → document, document ↔ context
    {Module}InfraActivity.java                  ← orchestrator: repo + app activity + event
    ports/
      inbound/
        I{Module}InfraActivity.java             ← concrete type-binding of IGeneric{Module}InfraActivity
    controllers/
      {Module}Request.java                      ← HTTP request record
      {Module}AddController.java                ← POST endpoint (extends GenericCommandController)
      {Module}QueryController.java              ← GET endpoints (extends GenericQueryController)
    repository/
      {Module}CouchbaseRepo.java                ← typed repo (extends GenericCouchbaseRepo)
    events/
      {Module}Event.java                        ← event payload (UUID id, implements BaseEvent)
      {Module}EventMapper.java                  ← saved document → event
      {Module}EventPublisher.java               ← typed bus (extends GenericInMemoryEventBus)
      {Module}EventListener.java                ← typed listener (extends GenericInMemoryEventListener)
    external/
      {Module}ExternalRequest.java
      {Module}ExternalResponse.java
      {Module}ExternalClient.java               ← typed client (extends GenericRestClient)
```

---

## 4. Behavioural Flow — What Happens on a Request

### Write path — POST

```
HTTP POST /{module}  {feature1, feature2}
        │
        ▼
{Module}AddController.add(request)
  │  calls handle(request)  [GenericCommandController template]
  │    toDocument(request)  → {Module}InfraMapper.fromRequest(request)
  │                               → {Module}Document(documentId=null, f1, f2, result=null)
  │    executeActivity(doc) → I{Module}InfraActivity.execute(doc)
        │
        ▼
{Module}InfraActivity.execute(document)
  ├─ {Module}InfraMapper.toContext(document)
  │       → {Module}Context(entityId=null, f1, f2)
  │         (entityId null at this point — domain will generate it)
  │
  ├─ I{Module}ApplicationActivity.execute(context)
  │     │
  │     ├─ {Module}DomainMapper.toDomain(context)
  │     │       → new {Module}Domain(f1, f2)
  │     │         domain generates UUID → domain.id is now set
  │     │
  │     ├─ {Module}DomainActivity.execute(domain)
  │     │       → returns String result
  │     │
  │     ├─ {Module}DomainMapper.toContext(domain)
  │     │       → new {Module}Context(entityId=domain.getId(), f1, f2)
  │     │         entity ID is now propagated outward
  │     │
  │     └─ resultContext.setResult(result)
  │         returns new resultContext  (input context is NOT mutated)
  │
  ├─ {Module}InfraMapper.toDocument(resultContext)
  │       → {Module}Document(documentId=context.getEntityId(), f1, f2, result)
  │         document now has its identity
  │
  ├─ {Module}CouchbaseRepo.save(resultDocument)
  │       → returns savedDocument  (may differ from input if repo enriches it)
  │
  └─ {Module}EventPublisher.publish({Module}EventMapper.toEvent(savedDocument))
          │  event is published AFTER save — never before
          ▼
    {Module}EventListener.handle(event)   ← all subscribed listeners are notified
```

### Read path — GET

```
HTTP GET /{module}              HTTP GET /{module}/{id}
        │                               │
        ▼                               ▼
{Module}QueryController                 {Module}QueryController
  calls findAll()                         calls findById(id)
  [GenericQueryController template]       [GenericQueryController template]
        │                               │
        ▼                               ▼
{Module}CouchbaseRepo.findAll()   {Module}CouchbaseRepo.findById(id)
```

Query controllers bypass `{Module}InfraActivity` entirely — they go directly to the
repo. No event is published on reads.

---

## 5. The Generic Infrastructure Contracts

Every module wires into six generic contracts. You never modify the generics — you only
create a typed subclass or extension for your module.

| Contract | Application port | Infrastructure base | Module subclass |
|---|---|---|---|
| Persistence | `GenericRepo<T>` | `GenericCouchbaseRepo<T extends BaseDocument>` | `{Module}CouchbaseRepo` |
| Event publish | `GenericEventPublisher<T>` | `GenericInMemoryEventBus<T extends BaseEvent>` | `{Module}EventPublisher` |
| Event consume | `GenericEventListener<T>` | `GenericInMemoryEventListener<T extends BaseEvent>` | `{Module}EventListener` |
| Write HTTP | — | `GenericCommandController<Req, Doc>` | `{Module}AddController` |
| Read HTTP | — | `GenericQueryController<Doc extends BaseDocument>` | `{Module}QueryController` |
| Outgoing HTTP | `GenericExternalClient<Req, Res>` | `GenericRestClient<Req, Res>` | `{Module}ExternalClient` |

---

## 6. Adding a Simple Activity — Step-by-Step

Use this checklist when adding any new module (replace `{Module}` and `{module}` throughout).

### Step 1 — Domain layer (3 files)

**`domain/module/{Module}Domain.java`**
```java
@Getter
public class {Module}Domain implements BaseEntity {
    UUID id;
    String feature1;
    String feature2;

    // Used when creating a new aggregate — domain generates its own ID
    public {Module}Domain(String feature1, String feature2) {
        this(UUID.randomUUID(), feature1, feature2);
    }

    // Used when reconstructing an existing aggregate from storage
    public {Module}Domain(UUID id, String feature1, String feature2) {
        this.id = id;
        this.feature1 = feature1;
        this.feature2 = feature2;
    }
}
```

**`domain/module/I{Module}DomainActivity.java`**
```java
public interface I{Module}DomainActivity extends IActivity<{Module}Domain, String> {}
```

**`domain/module/{Module}DomainActivity.java`**
```java
@Component
public class {Module}DomainActivity implements I{Module}DomainActivity {
    @Override
    public String execute({Module}Domain domain) {
        // pure business rule — no framework, no I/O
        return domain.getFeature1() + domain.getFeature2();
    }
}
```

> `@Component` is required so Spring can inject the domain activity into the
> application adapter via constructor injection.

---

### Step 2 — Application layer (5 files)

**`application/module/{Module}Context.java`**
```java
@Getter
@Setter
public class {Module}Context implements BaseContext {
    UUID entityId;
    String feature1;
    String feature2;
    String result;

    public {Module}Context(UUID entityId, String feature1, String feature2) {
        this.entityId = entityId;
        this.feature1 = feature1;
        this.feature2 = feature2;
    }
}
```

> `entityId` is `null` when the context is first created from an incoming request.
> It is populated by `{Module}DomainMapper.toContext(domain)` after domain execution.

**`application/module/{Module}DomainMapper.java`**
```java
public class {Module}DomainMapper {

    public static {Module}Domain toDomain({Module}Context ctx) {
        if (ctx.getEntityId() != null) {
            // reconstructing an existing aggregate (e.g. update flow)
            return new {Module}Domain(ctx.getEntityId(), ctx.getFeature1(), ctx.getFeature2());
        }
        // new aggregate — domain generates the UUID
        return new {Module}Domain(ctx.getFeature1(), ctx.getFeature2());
    }

    public static {Module}Context toContext({Module}Domain domain) {
        // copies domain.getId() outward so the ID is available to infrastructure
        return new {Module}Context(domain.getId(), domain.getFeature1(), domain.getFeature2());
    }
}
```

**`application/module/ports/inbound/I{Module}ApplicationActivity.java`**
```java
public interface I{Module}ApplicationActivity
        extends IGeneric{Module}ApplicationActivity<{Module}Context, {Module}Context> {}
```

**`application/module/ports/outbound/IGeneric{Module}InfraActivity.java`**
```java
public interface IGeneric{Module}InfraActivity<C, R> extends IActivity<C, R> {
    R execute(C context);
}
```

**`application/module/{Module}ApplicationActivity.java`**
```java
@Component
public class {Module}ApplicationActivity implements I{Module}ApplicationActivity {

    final I{Module}DomainActivity domainActivity;

    public {Module}ApplicationActivity(I{Module}DomainActivity domainActivity) {
        this.domainActivity = domainActivity;
    }

    @Override
    public {Module}Context execute({Module}Context ctx) {
        {Module}Domain domain = {Module}DomainMapper.toDomain(ctx);
        String result = domainActivity.execute(domain);
        // build a NEW context from the domain — captures domain-generated ID
        // the input ctx is never mutated
        {Module}Context resultCtx = {Module}DomainMapper.toContext(domain);
        resultCtx.setResult(result);
        return resultCtx;
    }
}
```

---

### Step 3 — Infrastructure layer (14 files)

**`infrastructure/module/{Module}Document.java`**
```java
@Getter
public class {Module}Document implements BaseDocument {
    UUID documentId;   // set to the entity's UUID after domain execution
    String feature1;
    String feature2;
    String result;

    public {Module}Document(UUID documentId, String feature1, String feature2, String result) {
        this.documentId = documentId;
        this.feature1 = feature1;
        this.feature2 = feature2;
        this.result = result;
    }
}
```

**`infrastructure/module/{Module}InfraMapper.java`**
```java
public class {Module}InfraMapper {

    public static {Module}Document fromRequest({Module}Request req) {
        // documentId is null here — domain will generate the UUID
        return new {Module}Document(null, req.feature1(), req.feature2(), null);
    }

    public static {Module}Context toContext({Module}Document doc) {
        return new {Module}Context(doc.getDocumentId(), doc.getFeature1(), doc.getFeature2());
    }

    public static {Module}Document toDocument({Module}Context ctx) {
        // entityId from context becomes the document's persistent key
        return new {Module}Document(ctx.getEntityId(), ctx.getFeature1(), ctx.getFeature2(), ctx.getResult());
    }
}
```

**`infrastructure/module/ports/inbound/I{Module}InfraActivity.java`**
```java
public interface I{Module}InfraActivity
        extends IGeneric{Module}InfraActivity<{Module}Document, {Module}Document> {}
```

**`infrastructure/module/{Module}InfraActivity.java`**
```java
@Component
public class {Module}InfraActivity implements I{Module}InfraActivity {

    private final {Module}CouchbaseRepo repo;
    private final I{Module}ApplicationActivity appActivity;
    private final {Module}EventPublisher eventPublisher;

    public {Module}InfraActivity({Module}CouchbaseRepo repo,
                                  I{Module}ApplicationActivity appActivity,
                                  {Module}EventPublisher eventPublisher) {
        this.repo = repo;
        this.appActivity = appActivity;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public {Module}Document execute({Module}Document document) {
        {Module}Context ctx = {Module}InfraMapper.toContext(document);
        {Module}Context resultCtx = appActivity.execute(ctx);
        {Module}Document resultDoc = {Module}InfraMapper.toDocument(resultCtx);
        {Module}Document savedDoc = repo.save(resultDoc);            // save first
        eventPublisher.publish({Module}EventMapper.toEvent(savedDoc)); // event after save
        return savedDoc;
    }
}
```

**`infrastructure/module/repository/{Module}CouchbaseRepo.java`**
```java
@Repository
public class {Module}CouchbaseRepo extends GenericCouchbaseRepo<{Module}Document> {}
```

**`infrastructure/module/events/{Module}Event.java`**
```java
@Getter
public class {Module}Event implements BaseEvent {
    private final UUID id;       // matches savedDoc.getDocumentId()
    private final String type = "{MODULE}_COMPLETED";
    private final String feature1;
    private final String feature2;
    private final String result;

    public {Module}Event(UUID id, String feature1, String feature2, String result) {
        this.id = id;
        this.feature1 = feature1;
        this.feature2 = feature2;
        this.result = result;
    }
}
```

**`infrastructure/module/events/{Module}EventMapper.java`**
```java
public class {Module}EventMapper {
    public static {Module}Event toEvent({Module}Document doc) {
        return new {Module}Event(
                doc.getDocumentId(),
                doc.getFeature1(),
                doc.getFeature2(),
                doc.getResult()
        );
    }
}
```

**`infrastructure/module/events/{Module}EventPublisher.java`**
```java
@Component
public class {Module}EventPublisher extends GenericInMemoryEventBus<{Module}Event> {}
```

**`infrastructure/module/events/{Module}EventListener.java`**
```java
@Component
public class {Module}EventListener extends GenericInMemoryEventListener<{Module}Event> {

    public {Module}EventListener({Module}EventPublisher publisher) {
        super(publisher);  // self-registers with the bus on construction
    }

    @Override
    protected void handle({Module}Event event) {
        // react to the event here
    }
}
```

**`infrastructure/module/controllers/{Module}Request.java`**
```java
public record {Module}Request(String feature1, String feature2) {}
```

**`infrastructure/module/controllers/{Module}AddController.java`**
```java
@RestController
@RequestMapping("/{module}")
public class {Module}AddController
        extends GenericCommandController<{Module}Request, {Module}Document> {

    private final I{Module}InfraActivity activity;  // inject the interface, not the concrete class

    public {Module}AddController(I{Module}InfraActivity activity) {
        this.activity = activity;
    }

    @PostMapping
    public {Module}Document add(@RequestBody {Module}Request request) {
        return handle(request);
    }

    @Override
    protected {Module}Document toDocument({Module}Request request) {
        return {Module}InfraMapper.fromRequest(request);  // no UUID here — domain generates it
    }

    @Override
    protected {Module}Document executeActivity({Module}Document document) {
        return activity.execute(document);
    }
}
```

**`infrastructure/module/controllers/{Module}QueryController.java`**
```java
@RestController
@RequestMapping("/{module}")
public class {Module}QueryController extends GenericQueryController<{Module}Document> {

    private final {Module}CouchbaseRepo repo;

    public {Module}QueryController({Module}CouchbaseRepo repo) {
        this.repo = repo;
    }

    @Override
    protected GenericRepo<{Module}Document> getRepo() { return repo; }

    @Override
    protected String entityName() { return "{Module}"; }

    @GetMapping
    public Collection<{Module}Document> getAll() { return findAll(); }

    @GetMapping("/{id}")
    public {Module}Document getById(@PathVariable String id) { return findById(id); }
}
```

**`infrastructure/module/external/{Module}ExternalRequest.java`**
```java
@Getter
public class {Module}ExternalRequest {
    private final String input;
    public {Module}ExternalRequest(String input) { this.input = input; }
}
```

**`infrastructure/module/external/{Module}ExternalResponse.java`**
```java
@Getter
public class {Module}ExternalResponse {
    private final String result;
    public {Module}ExternalResponse(String result) { this.result = result; }
}
```

**`infrastructure/module/external/{Module}ExternalClient.java`**
```java
@Component
public class {Module}ExternalClient
        extends GenericRestClient<{Module}ExternalRequest, {Module}ExternalResponse> {}
```

---

## 7. Adding a Composite Activity

A **composite activity** is one that runs multiple domain activities in sequence and
combines their results. All the rules above still apply — only `{Module}ApplicationActivity`
changes.

### What changes vs. a simple activity

| File | Simple | Composite |
|---|---|---|
| `{Module}ApplicationActivity` | calls one domain activity | calls two or more; threads result through context |
| `{Module}InfraActivity` | identical | identical |
| Everything else | identical | identical |

### Example: a `SumAndLabel` composite

The rule: concatenate two strings (reuse `AdditionDomainActivity`), then prefix the
result with a label (a second domain activity `LabelDomainActivity`).

**Step 1 — add the second domain activity** (follow Step 1 above for the `Label` module).

**Step 2 — define the port for the composite** in application layer:

```java
// application/module/ports/inbound/ISumAndLabelApplicationActivity.java
public interface ISumAndLabelApplicationActivity
        extends IGenericSumAndLabelApplicationActivity<SumAndLabelContext, SumAndLabelContext> {}
```

**Step 3 — composite application adapter**

```java
// application/module/SumAndLabelApplicationActivity.java
@Component
public class SumAndLabelApplicationActivity implements ISumAndLabelApplicationActivity {

    private final IAdditionDomainActivity additionActivity;
    private final ILabelDomainActivity    labelActivity;

    public SumAndLabelApplicationActivity(IAdditionDomainActivity additionActivity,
                                          ILabelDomainActivity labelActivity) {
        this.additionActivity = additionActivity;
        this.labelActivity    = labelActivity;
    }

    @Override
    public SumAndLabelContext execute(SumAndLabelContext ctx) {
        // Step A: concatenate — let domain generate the entity ID
        AdditionDomain addDomain = AdditionDomainMapper.toDomain(ctx.toAdditionContext());
        String sum = additionActivity.execute(addDomain);

        // Step B: label the result
        LabelDomain labelDomain = new LabelDomain(ctx.getLabel(), sum);
        String labelledResult = labelActivity.execute(labelDomain);

        SumAndLabelContext resultCtx = new SumAndLabelContext(addDomain.getId(), ctx.getFeature1(),
                                                              ctx.getFeature2(), ctx.getLabel());
        resultCtx.setResult(labelledResult);
        return resultCtx;
    }
}
```

`SumAndLabelContext` carries `feature1`, `feature2`, `label`, and `result`.
Everything in Infrastructure (repo, events, controllers, mapper) follows the exact same
steps as Section 6 — nothing changes structurally.

---

## 8. Naming Conventions Cheat-Sheet

The `I` prefix is reserved for **interfaces only**. Concrete classes never carry it.

| Concept | Pattern | Example |
|---|---|---|
| Domain aggregate | `{Module}Domain` | `AdditionDomain` |
| Domain activity interface | `I{Module}DomainActivity` | `IAdditionDomainActivity` |
| Domain activity class | `{Module}DomainActivity` | `AdditionDomainActivity` |
| Generic domain port | `IGeneric{Module}ApplicationActivity` | `IGenericAdditionApplicationActivity` |
| Application context | `{Module}Context` | `AdditionContext` |
| Application mapper | `{Module}DomainMapper` | `AdditionDomainMapper` |
| Application activity class | `{Module}ApplicationActivity` | `AdditionApplicationActivity` |
| Application inbound port | `I{Module}ApplicationActivity` | `IAdditionApplicationActivity` |
| Application outbound port | `IGeneric{Module}InfraActivity` | `IGenericAdditionInfraActivity` |
| Infrastructure document | `{Module}Document` | `AdditionDocument` |
| Infrastructure mapper | `{Module}InfraMapper` | `AdditionInfraMapper` |
| Infrastructure activity class | `{Module}InfraActivity` | `AdditionInfraActivity` |
| Infra typed port | `I{Module}InfraActivity` | `IAdditionInfraActivity` |
| Repository | `{Module}CouchbaseRepo` | `AdditionCouchbaseRepo` |
| Event payload | `{Module}Event` | `AdditionEvent` |
| Event publisher | `{Module}EventPublisher` | `AdditionEventPublisher` |
| Event listener | `{Module}EventListener` | `AdditionEventListener` |
| Event mapper | `{Module}EventMapper` | `AdditionEventMapper` |
| External client | `{Module}ExternalClient` | `AdditionExternalClient` |
| HTTP request record | `{Module}Request` | `AdditionRequest` |
| Write controller | `{Module}AddController` | `AdditionAddController` |
| Read controller | `{Module}QueryController` | `AdditionQueryController` |

---

## 9. Rules to Never Break

1. **Domain classes import nothing outside `domain/`.** No I/O, no infra, no application
   packages. The only framework import permitted is `@Component` for Spring DI.

2. **Application classes never import from `infrastructure/`.** Only domain and
   application packages.

3. **The `I` prefix is for interfaces only.** Concrete classes and Spring components
   do not carry it.

4. **Infrastructure is the only layer that wires most Spring beans** (`@RestController`,
   `@Repository`). `@Component` is also used on domain activity classes (to enable DI)
   and application activity classes.

5. **Entity identity is generated by the domain.** The controller and mapper never call
   `UUID.randomUUID()`. `fromRequest` produces a document with a null `documentId`.
   The domain's no-ID constructor generates the UUID on first construction.

6. **Every layer boundary has exactly one mapper.** `{Module}DomainMapper` converts
   context ↔ domain. `{Module}InfraMapper` converts request → document → context.

7. **`{Module}InfraActivity` is the only place that calls the repo and the event
   publisher.** Write controllers never touch the repo directly.

8. **Save before publish.** `repo.save()` is always called before
   `publisher.publish()`. Events carry the state of the saved record, not a pre-save
   projection.

9. **Query controllers bypass `{Module}InfraActivity`.** They extend
   `GenericQueryController` and go directly to the repo. No event is published on reads.

10. **Generic base classes are never modified.** Create a typed subclass for your module.

11. **Application activities return a new context.** The `execute` method in
    `{Module}ApplicationActivity` always returns the context produced by
    `{Module}DomainMapper.toContext(domain)` — never the mutated input context.
    This ensures the entity ID is always sourced from the domain.