# Duet

Final year project, ECS635U, Queen Mary University of London.
Student: Turki Alotaibi (240684851). Supervisor: Dr Marc Roth.

Comparing a tree-walking interpreter against a bytecode virtual machine
for Duet, a small language, both written in plain Java.

## Layout

- `src/main/java/duet` - scanner, parser, AST, and the two engines
- `src/test/java/duet` - JUnit tests
- `programs` - Duet test and benchmark programs
- `docs` - language specification and logbook

## Build and run

    mvn compile
    java -cp target/classes duet.Main programs/sum.duet

## Environment

JDK: Temurin 25.0.5.1+2 (LTS). All measurements taken on one machine.
