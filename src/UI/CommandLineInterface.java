package UI;

import ATM.ATM;
import Account.BankAccount;
import Bank.Bank;
import Bank.Card;
import Bank.NeonBank;
import Transaction.TransactionType;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CommandLineInterface {
    private static final String ACCOUNT_PREFIX = "TR-";
    private static final int CARD_NUMBER_LENGTH = 16;

    private final List<Card> cardList;
    private final Bank bank;
    private final ATM atm;
    private final Scanner sc;

    private int accountNumber;

    public CommandLineInterface(Scanner sc) {
        this.bank = new NeonBank();
        this.atm = new ATM(this.bank);
        this.sc = sc;
        this.cardList = new ArrayList<>();
    }

    // ---------------------------------------------------------------- menus

    public void boot() {
        while (true) {
            System.out.println();
            System.out.println("=== Welcome to Neon Bank ===");
            System.out.println("1. Bank System");
            System.out.println("2. ATM System");
            System.out.println("3. Exit");
            int option = readInt(": ");

            switch (option) {
                case 1 -> bankSystem();
                case 2 -> atmSystemEntry();
                case 3 -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Unknown option, please choose 1-3");
            }
        }
    }

    public void bankSystem() {
        while (true) {
            System.out.println();
            System.out.println("=== Banking System ===");
            System.out.println("1. Register Card");
            System.out.println("2. Register Account to Card");
            System.out.println("3. Back <-");
            int option = readInt(": ");

            switch (option) {
                case 1 -> cardRegister();
                case 2 -> accountRegister();
                case 3 -> { return; }
                default -> System.out.println("Unknown option, please choose 1-3");
            }
        }
    }

    public void atmSystemEntry() {
        while (true) {
            System.out.println();
            System.out.println("=== ATM ===");
            String cardNumber = readLine("Card Number (leave blank to go back): ");
            if (cardNumber.isEmpty()) {
                return;
            }
            if (!isValidCardNumber(cardNumber)) {
                System.out.println("Card number must be exactly " + CARD_NUMBER_LENGTH + " digits");
                continue;
            }

            Card card = findCard(cardNumber);
            if (card == null) {
                System.out.println("Card not found");
                continue;
            }

            atm.insertCard(card);
            while (atm.getCard() != null && !atm.isAuthenticated()) {
                String pin = readLine("PIN (leave blank to cancel): ");
                if (pin.isEmpty()) {
                    atm.ejectCard();
                    break;
                }
                atm.enterPin(pin);
            }

            if (atm.isAuthenticated()) {
                System.out.println("Successful entry");
                atmSystem();
            }
        }
    }

    public void atmSystem() {
        while (true) {
            System.out.println();
            System.out.println("=== ATM Menu ===");
            System.out.println("1. Withdraw");
            System.out.println("2. Deposit");
            System.out.println("3. Check Balance");
            System.out.println("4. View Transaction History");
            System.out.println("5. Back <-");
            int option = readInt(": ");

            switch (option) {
                case 1 -> atm.selectTransaction(TransactionType.WITHDRAW, readPositiveInt("Amount: "));
                case 2 -> atm.selectTransaction(TransactionType.DEPOSIT, readPositiveInt("Amount: "));
                case 3 -> atm.selectTransaction(TransactionType.BALANCE, 0);
                case 4 -> atm.selectTransaction(TransactionType.HISTORY, 0);
                case 5 -> {
                    atm.ejectCard();
                    return;
                }
                default -> System.out.println("Unknown option, please choose 1-5");
            }
        }
    }

    // -------------------------------------------------------- bank actions

    public void cardRegister() {
        System.out.println();
        System.out.println("=== New Card Registration ===");

        String cardNumber = readLine("Card Number (" + CARD_NUMBER_LENGTH + " digits): ");
        if (!isValidCardNumber(cardNumber)) {
            System.out.println("Card number must be exactly " + CARD_NUMBER_LENGTH + " digits. Returning");
            return;
        }
        if (findCard(cardNumber) != null) {
            System.out.println("This card number is already registered. Returning");
            return;
        }

        String holderName = readLine("Name: ");
        if (holderName.isEmpty()) {
            System.out.println("Name cannot be empty. Returning");
            return;
        }

        String pin = readNewPin();
        if (pin == null) {
            return;
        }

        Card card = new Card(cardNumber, holderName);
        cardList.add(card);
        bank.registerCard(card, pin);
        System.out.println("Card registration was complete: " + card);
    }

    public void accountRegister() {
        System.out.println();
        System.out.println("=== New Account Registration ===");

        String cardNumber = readLine("Card Number: ");
        if (!isValidCardNumber(cardNumber)) {
            System.out.println("Card number must be exactly " + CARD_NUMBER_LENGTH + " digits. Returning");
            return;
        }

        Card card = findCard(cardNumber);
        if (card == null) {
            System.out.println("Your card number is not registered in the system, create one first");
            return;
        }
        if (bank.hasAccount(card)) {
            System.out.println("Your card number already has an account");
            return;
        }

        String newAccountNumber = String.format("%s%03d", ACCOUNT_PREFIX, ++accountNumber);
        bank.registerAccount(card, new BankAccount(newAccountNumber, 0));
        System.out.println("Your account " + newAccountNumber + " has been created");
    }

    // ------------------------------------------------------------- helpers

    private Card findCard(String cardNumber) {
        for (Card card : cardList) {
            if (card.getCardNumber().equals(cardNumber)) {
                return card;
            }
        }
        return null;
    }

    private boolean isValidCardNumber(String cardNumber) {
        return cardNumber.matches("\\d{" + CARD_NUMBER_LENGTH + "}");
    }

    /** Asks for a 4-digit PIN twice. Returns the PIN, or null if invalid or not matching. */
    private String readNewPin() {
        String pin = readLine("PIN (4 digits): ");
        if (!pin.matches("\\d{4}")) {
            System.out.println("PIN must be exactly 4 digits. Returning");
            return null;
        }
        String confirm = readLine("Confirm PIN: ");
        if (!pin.equals(confirm)) {
            System.out.println("PINs do not match. Returning");
            return null;
        }
        return pin;
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number");
            }
        }
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a number greater than 0");
        }
    }
}
