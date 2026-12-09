# Commands

To run the solution for a given day against my input:

```bash
mvn exec:java -Dexec.mainClass=io.mchill.day#.Solution -Dexec.args=input.txt
```

To test the solution against the sample input:

```bash
mvn exec:java -Dexec.mainClass=io.mchill.day#.Solution -Dexec.args=sample.txt
```

To run unit tests:

```bash
mvn test -Dtest=io.mchill.day#.SolutionTest
```
