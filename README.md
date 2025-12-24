# Generic SLR Parser in Java

## Objective

The objective of this program is to implement a **Generic SLR (Simple LR) Parser** in Java that works for **any given context-free grammar**.
The program automatically:

* Accepts grammar rules as input
* Computes FIRST and FOLLOW sets
* Constructs LR(0) item sets
* Builds the SLR parsing table (ACTION and GOTO)
* Simulates shift–reduce parsing
* Determines whether an input string is **accepted or rejected**

This project helps in understanding the **internal working of SLR parsing**.

---

## Features

* Grammar is **not hardcoded**
* Supports **epsilon (`@`) productions**
* Automatically generates:

  * FIRST sets
  * FOLLOW sets
  * LR(0) states
  * SLR parsing table
* Displays **step-by-step parsing trace**
* Shows whether the input string is **ACCEPTED or REJECTED**
* Allows checking **multiple input strings** in a single run

---

## File Structure

```
SLRParser_Generic.java
README.md
```

The entire implementation is contained in **one Java file**.

---

## Input Format

### Grammar Rules

* Use `@` to represent epsilon
* Use single-character symbols
* The first production is treated as the start symbol

Example:

```
Enter number of productions: 
S->CC
S->C
C->cC
C->d
```

### Input String

```
Enter input string: cdcd
```

---

## Output

The program prints:

* Grammar with rule numbers
* FIRST sets
* FOLLOW sets
* LR(0) item sets
* SLR parsing table
* Parsing steps in tabular format:

```
Step | Stack | Input | Remaining Input | Action
```

* Final result:

  * `Input ACCEPTED`
  * `Input REJECTED`

---

## Sample Output – Accepted String

📸 **Accepted Output**

<img width="445" height="904" alt="image" src="https://github.com/user-attachments/assets/9b67437a-34ca-408c-8cb3-fb3b065b3763" />

---

## Sample Output – Rejected String

<img width="443" height="130" alt="image" src="https://github.com/user-attachments/assets/1abbdac0-f1bb-4b61-8861-f117495a2f43" />


---

## How to Run

```bash
javac SLRParser_Generic.java
java SLRParser_Generic
```

---
