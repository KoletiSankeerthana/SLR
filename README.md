# Generic SLR Parser in Java

## Objective

The objective of this program is to **implement a Generic SLR (Simple LR) Parser** in Java that works for **any given context-free grammar**.
The program automatically:

* Accepts grammar rules as input
* Computes FIRST and FOLLOW sets
* Constructs LR(0) item sets
* Builds the SLR parsing table (ACTION and GOTO)
* Simulates shift–reduce parsing
* Determines whether an input string is **accepted or rejected** by the grammar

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

> The entire implementation is contained in **one Java file**.

---

## Input Format

### Grammar Rules

* Use `@` to represent epsilon
* Use single-character symbols
* The first production is treated as the start symbol

Example:

```
Enter number of productions: 4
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

📸 **Accepted Output Screenshot**

Add the image in your repository (for example inside an `images/` folder) and reference it here:

```
<img width="523" height="923" alt="image" src="https://github.com/user-attachments/assets/7efdc68b-cf60-4dc5-ade8-bfb6600ca693" />

```

```markdown

```

---

## Sample Output – Rejected String

📸 **Rejected Output Screenshot**

Add the image in your repository and reference it here:

```
images/rejected_output.png
```

```markdown
<img width="546" height="176" alt="image" src="https://github.com/user-attachments/assets/8718bbea-9701-4431-bd82-1c53a471b8b2" />

```

## How to Run

```bash
javac SLRParser_Generic.java
java SLRParser_Generic
```

---
