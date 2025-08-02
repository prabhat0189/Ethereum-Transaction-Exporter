# Ethereum Wallet Transaction Exporter

This project provides a Java-based command-line tool to retrieve the transaction history for a specified Ethereum wallet address and export it to a structured CSV file. It leverages the Etherscan API to fetch various types of transactions.

## Setup

1.  **Clone the Repository (if applicable)**
    ```bash
    git clone <repository-url>
    cd <repository-name>
    ```

2.  **Update the Etherscan API Key**
    Open the `src/main/java/TransactionProcessor.java` file and replace `"YOUR_ETHERSCAN_API_KEY"` with your actual Etherscan API key.

    ```java
    // src/main/java/TransactionProcessor.java
    
    private static final String API_KEY = "YOUR_ETHERSCAN_API_KEY"; // <-- Replace this with your key
    ```

3.  **Configure Dependencies with Maven**
    This project uses `Gson` for JSON parsing and `opencsv` for CSV file generation. These dependencies are configured in the `pom.xml` file.

    ```xml
    <dependencies>
        <dependency>
            <groupId>com.google.code.gson</groupId>
            <artifactId>gson</artifactId>
            <version>2.10.1</version>
        </dependency>
        <dependency>
            <groupId>com.opencsv</groupId>
            <artifactId>opencsv</artifactId>
            <version>5.7.1</version>
        </dependency>
    </dependencies>
    ```

    Maven will automatically download these dependencies when you build the project.

## How to Run

Follow these steps to build and run the application from the command line.

1.  **Navigate to the project root directory** where the `pom.xml` file is located.

2.  **Compile the project** using Maven. This will download dependencies and compile the source code.
    ```bash
    mvn clean compile
    ```

3.  **Package the application** into an executable JAR file.
    ```bash
    mvn package
    ```
    This will create a `target` directory containing a file named something like `ethereum-exporter-1.0-SNAPSHOT.jar`.

4.  **Run the application** using the `java -jar` command.
    ```bash
    java -jar target/ethereum-exporter-1.0-SNAPSHOT.jar
    ```

    The application will prompt you to enter an Ethereum wallet address:
    ```
    Enter the Ethereum wallet address:
    ```

5.  **Enter the wallet address** and press `Enter`.
    ```
    Enter the Ethereum wallet address: 0xd620AADaBaA20d2af700853C4504028cba7C3333
    ```

    The script will fetch the transactions, process them, and create a CSV file in the same directory. The file will be named based on the wallet address (e.g., `0xd620AADaBaA20d2af700853C4504028cba7C3333_transactions.csv`).

## Example Usage

Input: 0xa39b189482f984388a34460636fea9eb181ad1a6

Output file: `0xa39b189482f984388a34460636fea9eb181ad1a6_transactions.csv`

The CSV file will contain columns like: `Transaction Hash`, `Date & Time`, `From Address`, `To Address`, `Transaction Type`, `Asset Symbol`, `Value / Amount`, and `Gas Fee (ETH)`.
