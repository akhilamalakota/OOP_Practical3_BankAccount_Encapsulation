# OOP Practical 3 — BankAccount Encapsulation (AM25417406)

## Aim
Develop a BankAccount class with private fields and accessors/mutators that keep
the balance non-negative, and write test cases showing that the invariant cannot
be broken from outside the class.

## Encapsulation Design
- `accountNumber`, `holderName`, `balance` are `private` (and `accountNumber` is `final`).
- No public field access and no `setBalance()` method exists.
- The constructor rejects empty account/holder and negative opening balance.
- `deposit(amount)` rejects non-positive amounts.
- `withdraw(amount)` rejects non-positive amounts and overdrafts (`amount > balance`).
- `setHolderName()` rejects empty names.
- Invariant: **balance is always >= 0**.

## Why outside code cannot break it
`acc.balance = -999;` or `acc.accountNumber = "X";` causes a compile-time error
because the fields are private. The only state-changing operations are validated
public methods, so every accepted change preserves the invariant.

## Test Cases (14/14 pass)
Valid construction, deposit, withdrawal, exact-balance withdrawal to zero, valid
name change; rejected cases: negative/zero deposit, overdraft, negative withdrawal,
negative opening balance, empty name, withdrawal from zero balance. Failed
operations leave the balance unchanged.

## How to compile and run
```bat
javac BankAccountTest.java
java BankAccountTest
```

## Files
- `BankAccountTest.java`, `output.txt`, `screenshots/`
