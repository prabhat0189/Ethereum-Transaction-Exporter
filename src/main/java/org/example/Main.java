package org.example;
import java.util.Scanner;
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter the Ethereum wallet address:");
        String walletAddress = scanner.nextLine();

        if (walletAddress == null || walletAddress.isEmpty()) {
            System.err.println("Wallet address cannot be empty.");
            return;
        }

        TransactionProcessor processor = new TransactionProcessor();
        String filename = walletAddress + "_transactions.csv";
        processor.processAndExport(walletAddress, filename);

        scanner.close();
    }
}