# SonarSource tutorial and lab

Java 11-compatible Maven project based on the provided BYU SonarSource starter.

## Build and run

Use a JDK 11 or newer and Maven 3.9 or newer. The cloud workflow uses JDK 21.

```sh
mvn clean verify
java -cp target/classes edu.byu.cs.sonar.Main readMe1.txt readMe2.txt readMe3.txt 5
```

Open `pom.xml` as a Maven project in IntelliJ. The shared `Main` run configuration
supplies the three input filenames and `5`, with the project root as its working directory.

Coverage reports are generated at `target/site/jacoco/index.html` and
`target/site/jacoco/jacoco.xml`. Maven verification enforces at least 80% line
coverage and 80% branch coverage without excluding application classes.

## Tutorial fixes

- Replaced the retained Scanner field with the file path and a scanner factory.
- Read files explicitly as UTF-8 and closed each scanner with try-with-resources,
  including when a search or indexed read throws an exception.
- Propagated missing-file exceptions to Main and printed a useful console error.
- Used an explicit locale when lowercasing the selected letter.
- Compared reader paths by value, handled null and unrelated types in equals,
  and derived hashCode from the same fields as equals. Sentences no longer need
  to be numeric to compute a hash code.
- Added a private constructor to the Main utility class.
- Used only the tutorial's two permitted suppressions: S106 for console output
  and S1166 for the concise console error. The current `java:` rule namespace
  replaces the older `squid:` namespace shown in the lab.
- Updated JaCoCo to support the installed JDK and configured its XML report for
  SonarQube Cloud. Removed obsolete Sonar properties and moved cloud analysis
  out of the ordinary package lifecycle so local builds do not need a token.

The tutorial intentionally retains a running word count: each call to
`howManyWordsInFile()` adds another complete file's count. Reopening the other
files means indexed reads and searches start at the beginning on each call.
These semantics follow steps 17-20 and are covered by regression tests.

## Verification

The original six starter tests passed before edits. The expanded suite contains
26 tests covering the sample inputs, deterministic sentence output, missing
files, empty files, out-of-range reads, unsuccessful searches, repeated reads,
UTF-8 input, resource closure, locale independence, and equality/hash-code behavior.

Local `mvn clean verify` passed with 100% line and branch coverage.

## Cloud analysis

Cloud setup and the final quality-gate result are being verified. No cloud
quality-gate result is claimed until the GitHub Actions analysis finishes.

## References

- [SonarQube Cloud GitHub Actions setup](https://docs.sonarsource.com/sonarqube-cloud/analyzing-source-code/ci-based-analysis/github-actions-for-sonarcloud/)
- [Java test coverage](https://docs.sonarsource.com/sonarqube-cloud/analyzing-source-code/test-coverage/java-test-coverage/)
- [JaCoCo release history](https://www.jacoco.org/jacoco/trunk/doc/changes.html)
