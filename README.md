# ATM and Banking Simulation

This Java terminal application simulates a bank counter and an ATM. The bank counter registers cards and links them to accounts. The ATM verifies PINs, accepts deposits, dispenses cash from a finite stock, and shows balances and transaction history.

## Build and run

Use JDK 21 and run these commands from the repository root. The application uses the Java standard library.

**Windows PowerShell**

```powershell
$sources = Get-ChildItem -Path .\src -Recurse -Filter *.java |
    Select-Object -ExpandProperty FullName
javac -d out $sources
if ($LASTEXITCODE -eq 0) { java -cp out Main }
```

**macOS or Linux**

```sh
find src -name '*.java' -print0 | xargs -0 javac -d out && java -cp out Main
```

## Try the ATM

1. From the main menu, choose **1. Bank System**. Choose **1. Register Card** and enter the sample card number `1111222233334444`, the name `Demo Customer`, and the PIN `1357` twice.
2. Choose **2. Register Account to Card** and enter the same card number. The account starts with a zero balance.
3. Choose **3. Back** and then **2. ATM System**. Enter the card number and PIN.
4. Choose **2. Deposit** and enter `500`. Then choose **1. Withdraw** and enter `385`. With the initial stock, the ATM dispenses one each of the `200`, `100`, `50`, `20`, `10`, and `5` denominations.
5. Choose **3. Check Balance** to see `115` and **4. View Transaction History** to see the deposit, withdrawal, and balance inquiry. Choose **5. Back** to eject the card.

Use a separate sample card to demonstrate blocking. Three wrong PIN entries in a single insertion attempt cause the bank to block that card. A withdrawal can also be declined because of insufficient funds, the 2,000-unit session limit, or the available banknotes.

The simulation stores cards, balances, banknote stock, and transaction history in memory. Restarting the application resets the simulation.

See the [design documentation](docs/DESIGN.md) for the pattern mapping, trade-offs, class diagram, and four sequence diagrams.
