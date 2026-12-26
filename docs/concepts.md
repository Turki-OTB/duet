# Concepts

Working notes for the Duet project (ECS635U). Written for my own reference
while reading Crafting Interpreters and the project literature.

## 1. Java vs Duet

Java is the language I write the interpreter in. Duet is the language the
interpreter runs. The interpreter is a Java program; a `.duet` file is its
input. Duet has no connection to Java - the same interpreter could be written
in C or Python and Duet would be unchanged.

## 2. Java bytecode vs Duet bytecode

Two unrelated things sharing a word. Java bytecode is produced by `javac` from
my `.java` files and is run by the JVM. Duet bytecode is produced by my own
compiler from a Duet AST and is run by my own VM. The JVM cannot read Duet
bytecode; my VM cannot read Java bytecode.

## 3. Bytecode vs machine code

Machine code is decoded by the physical CPU and is specific to a chip family.
Bytecode is decoded by a program, so it is portable: the same `.class` file
runs anywhere a JVM exists, because each platform has its own JVM build. My
Duet opcodes are numbers I invented; only `VM.java` knows what they mean.
Historically also called p-code, for "portable code".

## 4. Just-in-time (JIT) compilation

The JVM starts by interpreting Java bytecode, then compiles methods that run
often into machine code while the program runs. That machine code lives in
memory only and is discarded when the process ends, which is why every fresh
JVM starts slow (warm-up).

It compiles **code**, meaning Java methods. My Duet AST is data to the JVM, not
code, so it is never compiled - it is read, on every execution, by a Java
method the JIT has made fast.

## 5. Meta-compilation

RPython and GraalVM/Truffle derive a JIT from the interpreter itself,
specialising the interpreter against the specific program being run, so the AST
traversal is compiled away. Same timing as an ordinary JIT, one level deeper.
I am not using it: that is the case the existing papers already cover, and
plain Java is what most implementers actually use.

## 6. Ahead-of-time vs just-in-time

AOT compiles before the program runs: C and Rust to machine code, `javac` to
Java bytecode. JIT compiles during the run. Larose, Vollmer and Marr (2026)
used Rust, so AOT with no JIT at all. My project has AOT to Java bytecode plus
a JIT at runtime, which is a third situation neither paper tested.

## 7. Dispatch

The work of deciding which operation to run, before running it. Pure overhead,
paid per operation.

- Tree-walker: follow a pointer to a node, check its type.
- VM: read an opcode, jump through a jump table.

The indirect jump in a VM loop is hard for the CPU to predict when the
instruction sequence varies, though a tight loop with a short repeating pattern
predicts well. **Consequence for my evaluation:** benchmark programs must have
different shapes (tight loops, loops with branching, nested loops), or I would
only measure the easily predicted case.

Threaded dispatch, the usual fix in C interpreters, needs computed goto and is
not available in Java. Superinstructions are available and remain an option.

## 8. Hosted vs self-hosted

Hosted: the interpreter runs on another managed runtime. Mine is hosted on the
JVM, which is why Savrun-Yeniceri et al. (2014) applies - dispatch cost and
array-store checks come from the host, not from Java the language.

Self-hosted is unrelated: a language whose compiler is written in itself, like
`javac`. Duet could never be self-hosted; it has no strings or arrays.

## 9. Intermediate representation (IR)

A complete, engine-neutral form of the program between source and execution. My
AST is one; my Duet bytecode is a second. Naming that middle form is what lets
one front end feed two back ends, which is what makes the comparison fair.
Turning one IR into a lower-level one is called *lowering*.

Tokens are a representation but are not usually called an IR: they have no
structure to analyse or transform.

## 10. Syntax vs semantics

Syntax is shape: the EBNF grammar, section 3 of my specification, which becomes
the parser. Semantics is meaning: section 4, which becomes the interpreter.
`7 / 2` is legal syntax in many languages; it is 3 in Duet and 3.5 in Python.
Only the semantics decide.

## 11. Scope and binding

In Duet a scope is a block `{ }`, plus the whole program. A variable lives from
its declaration to the end of its block; inner blocks see outer ones; a
redeclared name hides the outer one. Binding is working out which declaration
each name refers to.

## 12. Static analysis

Work done on the program before running it: mainly binding, and type checking
in statically typed languages. Duet needs almost no type checking - everything
is an integer. Binding matters though: resolving each variable to a numbered
slot before execution replaces a hash-map lookup with an array index at
runtime. That is the variable-slot optimisation, built in Crafting Interpreters
chapter 11.

## 13. Compiler vs interpreter

Not opposites. A compiler translates one form to another and runs nothing. An
interpreter runs a program and stays present throughout.

My engine 2 **contains** a compiler (AST to bytecode) but the system as a whole
is still an interpreter: you hand it source, it produces output, no file is
written and there is no second command. CPython works the same way.

"Compile" means translate, not "produce machine code".

## 14. Passes, and a warning about clox

A pass is one complete sweep over the input.

- Engine 1: 2 passes (scan, parse), then execute by walking the tree.
- Engine 2: 3 passes (scan, parse, compile), then execute the bytecode.

Execution is not a pass: a loop revisits the same nodes or instructions many
times. The passes happen once and sit outside the timed region; execution
repeats and is what I measure. Engine 2 pays for an extra pass up front, hoping
to make the repeated part cheaper. Whether that trade pays off is the research
question.

Single-pass compilers emit output while parsing, with no tree. That is where
C's declare-before-use rule and header files come from. It compiles faster but
produces worse code, because optimisation needs to see the whole program.

**Warning:** Nystrom's clox (Crafting Interpreters part III) is single-pass - it
emits bytecode inside the parser, with no AST. I must not copy that structure.
My engine 2 must compile *from the shared AST*, or the two engines would have
separate front ends and the fairness argument collapses. Take his instruction
set and VM loop; keep my own two-pass structure.

## 15. Transpilation - an alternative I rejected

A transpiler translates one high-level language into another, e.g. TypeScript
to JavaScript, or early C++ to C via Cfront. The output is ordinary source code
in the target language, handled afterwards by that language's own toolchain.

A Duet-to-Java transpiler would have been a small amount of work, and Duet
programs would then run on the JVM with full JIT optimisation and garbage
collection, none of which I would have had to build.

**Rejected**, because it answers no research question. This project compares how
two interpreter designs *execute* programs; transpiling delegates execution
entirely to the host language, leaving nothing to measure. The same reasoning
rules out emitting Java bytecode directly.

To use in the final report's background chapter, as an alternative considered
and rejected with justification.
