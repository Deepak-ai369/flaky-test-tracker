# flaky-test-tracker

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

A test that fails, then passes on re-run, wastes everyone's time. Feed this tool the JUnit XML report from each CI run and it ranks tests by how often their result flips between pass and fail.

- FLAKY: result changed between runs
- BROKEN: failed in every run
- stable / failing now

Reports are read recursively in relative path order. Use zero-padded run names for files or folders so the order matches your CI history. Try `java -cp out dev.deepak.flaky.FlakyTracker examples/nested` to compare `run-01/results.xml` with `run-02/results.xml`. Skipped tests are ignored.

No dependencies. Java 11+.

## Run

```bash
mkdir out && javac -d out src/main/java/dev/deepak/flaky/FlakyTracker.java
java -cp out dev.deepak.flaky.FlakyTracker samples
```

## Sample output

```
TEST                                                RUNS  FAILS  FLIPS VERDICT
app.AuthTest.login                                     4      2      3 FLAKY
app.OrderTest.create                                   4      4      0 BROKEN
app.UserTest.list                                      4      0      0 stable
```

## License

MIT, see [LICENSE](LICENSE).
