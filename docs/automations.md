# Automations

This page explains the checks that guard changes before they reach people. Each check is meant to fail loudly when something is wrong so a quiet problem does not slip through.

## Label validation

The label rules are checked before labels are applied to a pull request. The rules now use the current format and a broken rule stops the workflow instead of being ignored.

## Instrumented tests

Instrumented tests run on API 26 and API 35. A failure now fails the workflow. Reports are kept for each API level when a run fails so the cause is easier to find.

## Screenshots across API levels

Screenshots are captured on API 26 and API 35. Each level produces its own artifact. The workflow stops when capture fails or when no screenshot files are found.

## Release gates

A release must pass translation checks and unit tests before it is published. Coverage verification runs with those tests. Lint findings with error or fatal severity also stop the release.

## Coverage with Kotlin

Coverage reports include Java and Kotlin class output. The coverage gate uses the same inputs so future Kotlin code is measured instead of being left out.
