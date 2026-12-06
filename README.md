# flaky-test-tracker

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

A test that fails, then passes on re-run, wastes everyone's time. Feed this tool the JUnit XML report from each CI run and it ranks tests by how often their result flips between pass and fail.

- FLAKY: result changed between runs
- BROKEN: failed in every run
- stable / failing now

Reports are read in file-name order, so name them by run (`run-01.xml`, `run-02.xml`, or a build number with zero padding). Skipped tests are ignored.

No dependencies. Java 11+.

## Run

```bash
mkdir out && javac -d out src/main/java/dev/deepak/flaky/FlakyTracker.java
java -cp out dev.deepak.flaky.FlakyTracker samples
```

### Filter by minimum runs

Use `--min-runs` to hide tests with fewer than the specified number of runs.

```bash
java -cp out dev.deepak.flaky.FlakyTracker samples --min-runs 3
```

The minimum run count must be a non-negative integer. Without this option, all tests are displayed.

## Sample output

```
TEST                                                RUNS  FAILS  FLIPS VERDICT
app.AuthTest.login                                     4      2      3 FLAKY
app.OrderTest.create                                   4      4      0 BROKEN
app.UserTest.list                                      4      0      0 stable
```

## License

MIT, see [LICENSE](LICENSE).