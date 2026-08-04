# Topic 09 — Java Core: Hands-on

Three short demos. No Spring. Run any one to see its concept in action.

## Files

```
src/main/java/com/learn/javacore/
├── EqualsHashCodeDemo.java   ← TODO  the hashCode contract
├── CollectionsDemo.java      ← TODO  ArrayList vs LinkedList vs HashSet vs TreeSet
└── ExceptionsDemo.java       ← TODO  checked vs unchecked, try-with-resources, multi-catch
```

## Run

```bash
mvn -q exec:java -Dexec.mainClass="com.learn.javacore.EqualsHashCodeDemo"
mvn -q exec:java -Dexec.mainClass="com.learn.javacore.CollectionsDemo"
mvn -q exec:java -Dexec.mainClass="com.learn.javacore.ExceptionsDemo"
```
