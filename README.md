# TrainConsistManagement

An interactive console application in Java for managing a train consist (the ordered list of
bogies that make up a train). It was built over 7 use cases, each one showing a different Java
collection used for the job it fits best.

## Features (use cases)

| UC | Feature | Collection used | Where |
|----|---------|-----------------|-------|
| 1 | Initialize a train and display a summary | `LinkedList` | `TrainConsist.printSummary` |
| 2 | Add, remove and check passenger bogies | `List` operations | `TrainConsist.addEnd`, `removeById`, `passengerBogies` |
| 3 | Track unique bogie IDs (duplicates rejected) | `HashSet` | `TrainConsist` (`ids`) |
| 4 | Maintain an ordered consist (insert anywhere, remove first or last) | `LinkedList` | `TrainConsist.insertAt`, `removeFirst`, `removeLast` |
| 5 | Preserve insertion order of bogie types, no repeats | `LinkedHashSet` | `TrainConsist.formation` |
| 6 | Map each bogie type to its capacity, total seats per type | `EnumMap` | `BogieType`, `TrainConsist.capacityByType` |
| 7 | Sort bogies by capacity (ascending or descending) | `Comparator` | `TrainConsist.sortedByCapacity` |

## Design notes

- `Bogie` is an immutable `record`. IDs are stored in upper case, so `bg1` and `BG1` count as the same ID.
- Rule violations (duplicate ID, bad position, empty train, unknown ID) throw
  `InvalidTrainOperationException`, and the train is never left half-changed.
- Sorting returns a sorted **copy**, so the train keeps its real running order.
- Capacity comes from the bogie type, so there is one place to change a number.

## Run

Requires JDK 17 or newer.

```bash
mkdir out
javac -d out App/src/*.java App/test/*.java
java -cp out TrainConsistManagement            # interactive menu
java -cp out TrainConsistManagement --demo     # scripted demo of all 7 use cases
java -cp out TrainConsistTests                 # tests, no libraries needed
```

### Menu

```
 1. Show train
 2. Add bogie at the end
 3. Add bogie at the front
 4. Insert bogie at a position
 5. Remove bogie by ID
 6. Remove first bogie
 7. Remove last bogie
 8. Seats by bogie type
 9. Sort bogies by capacity
10. Show formation (distinct types in order)
 0. Exit
```

The menu starts with a sample train: Engine, Sleeper, AC Chair, First Class, Guard.

## Project structure

```
App/src/    application code (TrainMenu = interactive UI, TrainConsist = engine)
App/test/   dependency-free test runner
```
