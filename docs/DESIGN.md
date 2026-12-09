# ATM and Banking Simulation Design

The system models the rules that connect a bank account to an ATM. The user registers a card, opens an account for that card, and enters a PIN at the ATM. An authenticated user can deposit funds, withdraw cash, check the balance, and review the account's successful transactions. Ejecting the card ends the session. The simulation demonstrates failures such as card blocking, insufficient funds, and unavailable banknote combinations.

## Pattern mapping

| Pattern | Problem | Participant roles and classes |
| --- | --- | --- |
| State | Card, PIN, and transaction requests have different effects at different stages of an ATM session. | Context — `ATM`. State — `ATMState`. Concrete states — `NoCardState`, `CardInsertedState`, and `CorrectPinState`. |
| Chain of Responsibility | A withdrawal may need banknotes from several denominations, each with its own limited stock. | Client — `WithdrawCommand`. Handler and concrete handler — `CashDispenser`. Each configured instance handles one denomination and can forward the remainder to its successor. |
| Command | The ATM needs to execute different account operations through a common entry point and record successful results. | Command — `Transaction`. Concrete commands — `DepositCommand`, `WithdrawCommand`, and `BalanceInquiryCommand`. Creator — `CorrectPinState`. Invoker — `TransactionProcessor`. Receivers — `Account` and, for withdrawals, `CashDispenser`. |
| Proxy | Account operations require an active session. Withdrawals also require a per-session limit check. | Subject — `Account`. Real subject — `BankAccount`. Protection proxy — `SecurityAccountProxy`. Policy state — `Session`. `NeonBank` constructs the proxy and ATM transaction commands use it through `Account`. |

## Design choices and trade-offs

### State

`ATM` delegates user requests to its current `ATMState`. Each concrete state determines how to handle the request. For allowed transitions, the ATM updates its card, account, session, and state through dedicated methods. Both PIN cancellation and normal ejection use the same cleanup path. An enum with conditionals in each ATM operation would use fewer classes. State keeps each mode's responses together, at the cost of three classes and calls between the state objects and their context.

### Chain of Responsibility

Each `CashDispenser` instance handles one denomination. It tries a quantity from its own stock, delegates the remainder, and retries a smaller quantity if needed. For example, with one 50-unit note, three 20-unit notes, and no smaller notes, a request for 60 falls back from a failed 50-plus-10 attempt to three 20-unit notes. Stock changes when the successful plan is dispensed. A single bounded-change algorithm over a table of denominations could keep the search in one method. The chain models individual dispensers and their stock directly, at the cost of recursive calls and a potentially larger search when several combinations fail.

### Command

`CorrectPinState` creates the selected command and passes it to `TransactionProcessor`. The processor invokes `execute()` and adds the command to history after success. For a withdrawal that cannot be dispensed, `WithdrawCommand` uses `undo()` to restore the account balance and the session's withdrawal total before the processor reports failure. Direct calls in a single menu switch would require fewer classes. Commands keep the operation and its arguments together and give the processor one place to handle success, history, and failures, at the cost of command objects and additional delegation.

### Proxy

`NeonBank` returns a `SecurityAccountProxy` for the signed-in account. The proxy checks the session before forwarding balance changes and balance queries. It also checks the 2,000-unit withdrawal limit and updates the session total after a successful debit. Keeping these checks in every command would duplicate the policy. Adding them directly to `BankAccount` would tie balance accounting to ATM sessions. The proxy keeps session policy in one place, at the cost of another object and an extra call per operation.

## Class diagram

The diagram shows the main classes and the relationships used by the four patterns. Selected fields and methods describe the design.

```mermaid
classDiagram
    direction TB
    class ATM {
        -ATMState state
        -Card currentCard
        -Account account
        -Session session
        +insertCard(Card card)
        +enterPin(String pin)
        +selectTransaction(TransactionType type, int amount)
        +ejectCard()
        +acceptCard(Card card)
        +authenticateCard(String pin)
        +finishCardSession()
    }
    class ATMState {
        <<interface>>
        +insertCard(Card card)
        +enterPin(String pin)
        +selectTransaction(TransactionType type, int amount)
        +ejectCard()
    }
    class Bank {
        <<interface>>
        +verifyPin(Card card, String pin) boolean
        +getAccount(Card card, Session session) Account
    }
    class Account {
        <<interface>>
        +withdraw(int amount)
        +deposit(int amount)
        +getBalance() int
    }
    class Session {
        +isActive() boolean
        +invalidate()
        +getWithdrawnThisSession() int
    }
    class TransactionType {
        <<enumeration>>
        WITHDRAW
        DEPOSIT
        BALANCE
        HISTORY
    }
    class Transaction {
        <<interface>>
        +execute()
        +undo()
        +getDescription() String
        +getAccountNumber() String
    }
    class TransactionProcessor {
        +execute(Transaction transaction)
        +getHistory() List~Transaction~
    }
    class CashDispenser {
        -int denomination
        -int count
        +plan(int amount, Map plan) boolean
        +dispense(Map plan)
    }
    Main ..> CommandLineInterface : starts
    CommandLineInterface --> ATM : sends requests
    CommandLineInterface --> Bank : registers cards and accounts
    ATM --> ATMState : delegates to current state
    ATMState <|.. NoCardState
    ATMState <|.. CardInsertedState
    ATMState <|.. CorrectPinState
    NoCardState --> ATM : accepts card
    CardInsertedState --> ATM : authenticates or ends session
    CorrectPinState --> ATM : ends session
    ATM --> Bank : verifies PIN and obtains account
    ATM --> Card : current card
    ATM --> Session : current session
    ATM --> Account : current account
    ATM *-- TransactionProcessor
    ATM *-- CashDispenser : head of chain
    ATMState ..> TransactionType : selects
    Bank <|.. NeonBank
    NeonBank ..> SecurityAccountProxy : creates
    Account <|.. BankAccount
    Account <|.. SecurityAccountProxy
    SecurityAccountProxy --> Account : wraps
    SecurityAccountProxy --> Session : checks
    Session --> Card : identifies
    CorrectPinState ..> DepositCommand : creates
    CorrectPinState ..> WithdrawCommand : creates
    CorrectPinState ..> BalanceInquiryCommand : creates
    Transaction <|.. DepositCommand
    Transaction <|.. WithdrawCommand
    Transaction <|.. BalanceInquiryCommand
    TransactionProcessor --> Transaction : executes and records
    DepositCommand --> Account : deposits
    WithdrawCommand --> Account : debits or restores
    BalanceInquiryCommand --> Account : queries
    WithdrawCommand --> CashDispenser : plans and dispenses
    CashDispenser --> CashDispenser : next denomination
```

## State sequence diagram

This scenario starts with an accepted card. The third failed PIN attempt blocks the card and ends the insertion. A successful PIN opens a session that ends on ejection.

```mermaid
sequenceDiagram
    actor User
    participant UI as CommandLineInterface
    participant ATM
    participant NoCard as NoCardState
    participant Waiting as CardInsertedState
    participant Ready as CorrectPinState
    participant Bank as NeonBank
    participant Session

    User->>UI: Enter registered card number
    UI->>ATM: insertCard(card)
    ATM->>NoCard: insertCard(card)
    NoCard->>ATM: acceptCard(card)
    ATM->>Bank: isCardBlocked(card)
    Bank-->>ATM: false
    ATM->>Bank: hasAccount(card)
    Bank-->>ATM: true
    Note over ATM,Waiting: Set current card and switch to CardInsertedState
    User->>UI: Enter PIN
    UI->>ATM: enterPin(pin)
    ATM->>Waiting: enterPin(pin)
    Waiting->>ATM: authenticateCard(pin)
    ATM->>Bank: verifyPin(card, pin)
    Bank-->>ATM: PIN result
    alt Correct PIN
        ATM->>Session: Construct session for card
        ATM->>Bank: getAccount(card, session)
        Bank-->>ATM: Account proxy
        Note over ATM,Ready: Store session and account and switch to CorrectPinState
        User->>UI: Choose Back in the ATM menu
        UI->>ATM: ejectCard()
        ATM->>Ready: ejectCard()
        Ready->>ATM: finishCardSession()
        ATM->>Session: invalidate()
        Note over ATM,NoCard: Clear card and account and switch to NoCardState
    else Incorrect PIN with attempts left
        ATM->>ATM: Increment attempts and keep CardInsertedState
    else Third incorrect PIN
        ATM->>Bank: blockCard(card)
        ATM->>ATM: finishCardSession()
        Note over ATM,NoCard: Clear card and switch to NoCardState
    end
```

## Chain of Responsibility sequence diagram

The chart shows the successful planning branch for a 300-unit withdrawal from the initial stock. A failed remainder leads the current handler to try fewer notes. Both the planning and dispensing calls follow the linked dispensers.

```mermaid
sequenceDiagram
    participant Command as WithdrawCommand
    participant First as CashDispenser 200
    participant Second as CashDispenser 100
    participant Tail as Remaining dispensers

    Command->>First: plan(300, plan)
    Note right of First: Try one 200-unit note
    First->>Second: plan(100, plan)
    Note right of Second: Use one 100-unit note and finish the remainder
    Second-->>First: true with 100-unit note in plan
    First-->>Command: true with 200-unit note added
    Command->>First: dispense(plan)
    Note right of First: Decrement 200-unit stock
    First->>Second: dispense(plan)
    Note right of Second: Decrement 100-unit stock
    Second->>Tail: dispense(plan)
    Note right of Tail: Zero notes requested for each remaining denomination
```

## Command sequence diagram

This scenario uses a deposit to show command creation, invocation, and history updates. The processor records success after the command returns.

```mermaid
sequenceDiagram
    participant UI as CommandLineInterface
    participant ATM
    participant State as CorrectPinState
    participant Processor as TransactionProcessor
    participant Command as DepositCommand
    participant Account as SecurityAccountProxy
    participant Real as BankAccount

    UI->>ATM: selectTransaction(DEPOSIT, amount)
    ATM->>State: selectTransaction(DEPOSIT, amount)
    State->>Command: Construct with account and amount
    State->>Processor: execute(command)
    Processor->>Command: execute()
    Command->>Account: deposit(amount)
    Account->>Real: deposit(amount) after access check
    alt Deposit succeeds
        Real-->>Account: Return
        Account-->>Command: Return
        Command-->>Processor: Return
        Processor->>Processor: Add command to history
        Note over Processor: Print the success message
    else Balance limit would be exceeded
        Real-->>Account: IllegalStateException
        Account-->>Command: Propagate exception
        Command-->>Processor: Propagate exception
        Note over Processor: Print failure and skip the history append
    end
```

## Proxy sequence diagram

A withdrawal request reaches the real account only after the proxy checks the session and its withdrawal limit. The successful branch here ends at account debit. The withdrawal command then handles cash planning and dispensing.

```mermaid
sequenceDiagram
    participant Client as WithdrawCommand
    participant Proxy as SecurityAccountProxy
    participant Session
    participant Account as BankAccount

    Client->>Proxy: withdraw(amount)
    Proxy->>Session: isActive()
    Session-->>Proxy: Session status
    alt Session has ended
        Proxy-->>Client: SecurityException
    else Session is active
        Proxy->>Session: getWithdrawnThisSession()
        Session-->>Proxy: Session total
        alt Amount would exceed the session limit
            Proxy-->>Client: IllegalStateException
        else Amount meets the session limit
            Proxy->>Account: withdraw(amount)
            alt Debit succeeds
                Account-->>Proxy: Return
                Proxy->>Session: addWithdrawnThisSession(amount)
                Proxy-->>Client: Return
            else Insufficient funds
                Account-->>Proxy: IllegalStateException
                Proxy-->>Client: Propagate exception
            end
        end
    end
```
