# Topic 10 — Java 8 to 21: Hands-on

Four exercises covering the most-asked modern Java features.

## Files

```
src/main/java/com/learn/modernjava/
├── streams/        ← Lambdas + Stream API
├── optionals/      ← Optional patterns
├── records/        ← Records (Java 16) — DTO modernization
└── patternmatch/   ← Sealed classes + switch pattern matching (Java 21)
```

## Run each

```bash
mvn -q exec:java -Dexec.mainClass="com.learn.modernjava.streams.StreamsDemo"
mvn -q exec:java -Dexec.mainClass="com.learn.modernjava.optionals.OptionalDemo"
mvn -q exec:java -Dexec.mainClass="com.learn.modernjava.records.RecordsDemo"
mvn -q exec:java -Dexec.mainClass="com.learn.modernjava.patternmatch.PatternMatchDemo"
```
