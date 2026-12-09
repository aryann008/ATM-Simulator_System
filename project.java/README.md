# ATM Simulator (PS No. 7)

**Name:** ______  **Roll No.:** ______

## Problem
A console ATM where customers wait in a queue, log in with a PIN, check balance, deposit, withdraw and view a mini statement.

## How to run
    javac Main.java
    java Main

Run it from the folder that contains `accounts.txt`.

## Concepts used
| Concept | Where | Time |
|---|---|---|
| Queue | waiting customers (`poll`, `add`) | O(1) |
| Stack | transactions, latest shown first | push O(1), statement O(1) for 5 |
| Linear search | `findAccount` | O(n) |
| Array | accounts and note values | |
| Greedy | `dispense` | O(number of notes) |
| File handling | `loadData`, `saveData` | O(accounts + transactions) |

## Working
1. Load accounts and transactions, then queue all accounts in file order.
2. Serve the front customer. Three wrong PINs block the card.
3. Perform operations until logout.
4. Save data after each customer and on exit.

## Greedy method
Take as many 500 notes as possible, then 200, then 100. Because a 100 note exists, every multiple of 100 can be paid.

## Assumptions
- The ATM has an unlimited supply of notes.
- Deposits must be multiples of 100, up to 100000 each.
- A successful login resets the wrong PIN count.
- Account details option 1 keeps menu numbers 3, 4 and 5 matching the test cases.

## Test cases
Start each from the original `accounts.txt` with no `transactions.txt`.

| # | Input | Output |
|---|---|---|
| 1 | 1, PIN 1234 | Welcome, Riya. Balance 5000 |
| 2 | Balance set to 500, withdraw 500 | 500 x 1, Balance 0 |
| 3 | 1, PIN 0000 | Attempts left: 2 |
| 4 | Withdraw 1800, deposit 700, statement | 500 x 3, 200 x 1, 100 x 1; 3200; 3900; latest first |
