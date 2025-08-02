package org.example;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.opencsv.CSVWriter;

import java.io.FileWriter;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;

public class TransactionProcessor {

    private static final String API_KEY = "IPD5939UFRQGSAPP4R2DUUCMBWMI6CWINV";
    private static final String API_BASE_URL = "https://api.etherscan.io/api";

    public void processAndExport(String walletAddress, String filename) {
        List<String[]> allTransactions = new ArrayList<>();

        // CSV header
        allTransactions.add(new String[]{
                "Transaction Hash", "Date & Time", "From Address", "To Address",
                "Transaction Type", "Asset Contract Address", "Asset Symbol / Name",
                "Token ID", "Value / Amount", "Gas Fee (ETH)"
        });

        // Fetch and process different types of transactions
        try {
            fetchNormalTransactions(walletAddress, allTransactions);
            fetchInternalTransactions(walletAddress, allTransactions);
            fetchTokenTransactions(walletAddress, "ERC20", allTransactions);
            fetchTokenTransactions(walletAddress, "ERC721", allTransactions);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error fetching transactions. Please check the address or API key.");
            return;
        }

        // Write to CSV
        try (CSVWriter writer = new CSVWriter(new FileWriter(filename))) {
            writer.writeAll(allTransactions);
            System.out.println("Successfully exported transaction history to " + filename);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error writing to CSV file.");
        }
    }

    private void fetchNormalTransactions(String address, List<String[]> transactions) throws Exception {
        String url = String.format(API_BASE_URL + "?module=account&action=txlist&address=%s&startblock=0&endblock=99999999&sort=asc&apikey=%s", address, API_KEY);
        List<Transaction> normalTxns = fetchData(url);
        for (Transaction tx : normalTxns) {
            transactions.add(createCsvRecord(tx, "ETH transfer", "ETH", null, null));
        }
    }

    private void fetchInternalTransactions(String address, List<String[]> transactions) throws Exception {
        String url = String.format(API_BASE_URL + "?module=account&action=txlistinternal&address=%s&startblock=0&endblock=99999999&sort=asc&apikey=%s", address, API_KEY);
        List<Transaction> internalTxns = fetchData(url);
        for (Transaction tx : internalTxns) {
            transactions.add(createCsvRecord(tx, "Internal Transfer", "ETH", null, null));
        }
    }

    // Etherscan's "tokentx" action fetches both ERC-20 and ERC-721 tokens. We will use the same method and differentiate by transaction type.
    private void fetchTokenTransactions(String address, String type, List<String[]> transactions) throws Exception {
        String url = String.format(API_BASE_URL + "?module=account&action=tokentx&address=%s&startblock=0&endblock=99999999&sort=asc&apikey=%s", address, API_KEY);
        List<Transaction> tokenTxns = fetchData(url);
        for (Transaction tx : tokenTxns) {
            String transactionType = getTokenType(tx);
            if (transactionType.equalsIgnoreCase(type)) {
                transactions.add(createCsvRecord(tx, transactionType, tx.getTokenSymbol(), tx.getContractAddress(), tx.getTokenID()));
            }
        }
    }

    private String getTokenType(Transaction tx) {
        if (tx.getTokenID() != null && !tx.getTokenID().isEmpty()) {
            return "ERC-721";
        }
        if (tx.getTokenSymbol() != null && !tx.getTokenSymbol().isEmpty()) {
            return "ERC-20";
        }
        return "Contract Interaction";
    }

    private List<Transaction> fetchData(String apiUrl) throws Exception {
        URL url = new URL(apiUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        if (conn.getResponseCode() != 200) {
            throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
        }

        Gson gson = new Gson();
        JsonObject jsonResponse = gson.fromJson(new InputStreamReader(conn.getInputStream()), JsonObject.class);
        JsonArray result = jsonResponse.getAsJsonArray("result");

        List<Transaction> txns = new ArrayList<>();
        if (result != null) {
            for (int i = 0; i < result.size(); i++) {
                txns.add(gson.fromJson(result.get(i), Transaction.class));
            }
        }

        conn.disconnect();
        return txns;
    }

    private String[] createCsvRecord(Transaction tx, String transactionType, String assetSymbol, String contractAddress, String tokenId) {
        String value = formatValue(tx.getValue(), tx.getTokenDecimal());
        String gasFee = calculateGasFee(tx.getGasUsed(), tx.getGasPrice());
        String dateTime = formatTimestamp(tx.getTimeStamp());

        return new String[]{
                tx.getHash(),
                dateTime,
                tx.getFrom(),
                tx.getTo(),
                transactionType,
                contractAddress,
                assetSymbol,
                tokenId,
                value,
                gasFee
        };
    }

    private String formatValue(String value, String tokenDecimal) {
        if (value == null || value.isEmpty()) return "0";
        BigDecimal ethValue = new BigDecimal(value);
        int decimals = (tokenDecimal != null && !tokenDecimal.isEmpty()) ? Integer.parseInt(tokenDecimal) : 18;
        BigDecimal divisor = new BigDecimal(10).pow(decimals);
        return ethValue.divide(divisor).toPlainString();
    }

    private String calculateGasFee(String gasUsed, String gasPrice) {
        if (gasUsed == null || gasPrice == null) return "0";
        BigDecimal used = new BigDecimal(gasUsed);
        BigDecimal price = new BigDecimal(gasPrice);
        BigDecimal gasFeeInWei = used.multiply(price);
        BigDecimal gasFeeInEth = gasFeeInWei.divide(new BigDecimal("1000000000000000000"));
        return gasFeeInEth.toPlainString();
    }

    private String formatTimestamp(String timestamp) {
        if (timestamp == null) return "";
        long timestampLong = Long.parseLong(timestamp) * 1000L;
        Date date = new Date(timestampLong);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
        return sdf.format(date);
    }
}