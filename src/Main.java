import UI.CommandLineInterface;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        CommandLineInterface cli = new CommandLineInterface(sc);
        cli.boot();
    }

}