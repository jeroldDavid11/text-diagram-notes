# Note-Taking App with Diagrams from Text

My own note-taking app (Spring Boot REST API) that I am growing into a tool for teachers and students: type a diagram as plain text inside a note, and see it drawn as a clean flowchart. The drawing is done by a **graph layout engine I am writing myself** in Java.

```
Start -> Check homework -> Done?
Done? -> Yes: Next lesson
Done? -> No: Help student -> Check homework
```

## What works today

A REST API for notes: create, list, get, update and delete, stored in memory, with validation (a note must have a title) and JUnit + Mockito tests.

| Method | Path | What it does |
|---|---|---|
| POST | `/notes` | Create a note (`{"title": "...", "body": "..."}`), returns 201 |
| GET | `/notes` | List all notes |
| GET | `/notes/{id}` | Get one note, or 404 |
| PUT | `/notes/{id}` | Update a note, or 404 |
| DELETE | `/notes/{id}` | Delete a note, 204 or 404 |

A blank title returns 400 Bad Request.

## Project goal: my own diagram layout engine

**The hard part** is the layout: placing boxes and arrows so the diagram is readable. I will implement a layered (Sugiyama-style) layout from scratch, using only the Java standard library:

1. **Parser** for a small diagram language (nodes, arrows, labels, groups), with clear error messages and line numbers
2. **Cycle removal**, so loops still draw top to bottom
3. **Layer assignment** (longest path, then network simplex) to keep edges short
4. **Crossing reduction** (barycenter / median heuristics with transposition) to untangle the lines
5. **Coordinate assignment** (Brandes-Köpf) so boxes line up neatly
6. **Edge routing** around boxes, then **SVG output** (PNG export through Java's built-in image tools)

**Targets (checked by automated tests on 1,000 generated graphs):**

| Goal | Target |
|---|---|
| No overlapping boxes | 0 overlaps on all 1,000 graphs |
| Few crossed lines | on small graphs (up to 12 nodes), within 10% of the best possible, found by brute force |
| Speed | a 500-node diagram lays out in under 1 second |
| Same input, same picture | identical SVG every run |
| Parser | every invalid example gives an error with the right line number |

**Frontend:** a page I will write myself in plain HTML, CSS and JavaScript (system fonts only), with text on the left and a live diagram on the right, plus SVG/PNG export.

**Planned sessions:** 1) diagram language and parser, generated test graphs; 2) cycle removal and layer assignment; 3) crossing reduction and the brute-force checker; 4) coordinate assignment and edge routing; 5) SVG/PNG output and diagrams stored in notes; 6) live editor page; 7) performance and tuning until every target passes.

All notes and diagrams are made up. Everything runs offline.

## Run it

Needs Java 21 and Maven.

```bash
mvn spring-boot:run      # API at http://localhost:8080/notes
mvn test                 # run the tests (JaCoCo coverage report in target/site/jacoco)
```

Try it with curl:

```bash
curl -X POST http://localhost:8080/notes -H "Content-Type: application/json" \
     -d '{"title": "Sample Note", "body": "This is a sample note"}'
curl http://localhost:8080/notes
```

## Project layout

```
src/main/java/com/notetaking/
  controller/   REST endpoints
  service/      business rules
  dao/          storage (in memory for now)
  model/        Note
src/test/java/  JUnit + Mockito tests
```

## License

MIT. See [LICENSE](LICENSE).
