package org.example;

import com.google.gson.annotations.SerializedName;

public class Transaction {

    @SerializedName("hash")
    private String hash;
    @SerializedName("timeStamp")
    private String timeStamp;
    @SerializedName("from")
    private String from;
    @SerializedName("to")
    private String to;
    @SerializedName("value")
    private String value;
    @SerializedName("gasUsed")
    private String gasUsed;
    @SerializedName("gasPrice")
    private String gasPrice;
    @SerializedName("input")
    private String input;

    // ERC-20 specific fields
    @SerializedName("tokenSymbol")
    private String tokenSymbol;
    @SerializedName("contractAddress")
    private String contractAddress;
    @SerializedName("tokenName")
    private String tokenName;
    @SerializedName("tokenDecimal")
    private String tokenDecimal;

    // ERC-721/1155 specific fields
    @SerializedName("tokenID")
    private String tokenID;

    // Getters
    public String getHash() { return hash; }
    public String getTimeStamp() { return timeStamp; }
    public String getFrom() { return from; }
    public String getTo() { return to; }
    public String getValue() { return value; }
    public String getGasUsed() { return gasUsed; }
    public String getGasPrice() { return gasPrice; }
    public String getInput() { return input; }
    public String getTokenSymbol() { return tokenSymbol; }
    public String getContractAddress() { return contractAddress; }
    public String getTokenName() { return tokenName; }
    public String getTokenDecimal() { return tokenDecimal; }
    public String getTokenID() { return tokenID; }
}