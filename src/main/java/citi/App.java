package citi;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Scanner;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class App {

    // Alpha Vantage API configuration
    private static final String ALPHA_VANTAGE_API_KEY = "ZIQNPO5ISXEY8F10"; // Your API key
    private static final String ALPHA_VANTAGE_BASE_URL = "https://www.alphavantage.co/query";
    
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("=== Stock Price Tracker (Alpha Vantage) ===");
        System.out.println("Enter stock symbol (e.g., AAPL, MSFT, IBM) or press Enter for default (IBM):");
        
        String input = scanner.nextLine().trim();
        String symbol = input.isEmpty() ? "IBM" : input.toUpperCase();
        
        System.out.println("Enter update interval in seconds (press Enter for default 15 seconds):");
        input = scanner.nextLine().trim();
        int waitTimeSeconds = input.isEmpty() ? 15 : Integer.parseInt(input);
        int waitTimeMs = waitTimeSeconds * 1000;
        
        System.out.println("\nStarting Stock Price Tracker...");
        System.out.println("Tracking: " + symbol);
        System.out.println("Update interval: " + waitTimeSeconds + " seconds");
        System.out.println("Note: Alpha Vantage has rate limits (5 calls per minute for free tier)");
        System.out.println("Press Ctrl+C to stop\n");
        
        // Queue for containing timestamps and stock price
        Queue<ArrayList<Object>> stockDataQueue = new LinkedList<>();
        
        int consecutiveFailures = 0;
        int maxFailures = 3;
        
        // This is the loop for querying data
        while (true) {
            try {
                BigDecimal price = getStockPrice(symbol);
                
                if (price != null) {
                    // Record the timestamp for the query
                    Date timestamp = new Date();
                    
                    // Add the stockData to the queue, in the form (timestamp, price)
                    ArrayList<Object> stockData = new ArrayList<Object>();
                    stockData.add(timestamp);
                    stockData.add(price);
                    stockDataQueue.add(stockData);
                    
                    // Print the stockData
                    System.out.println("[" + timestamp + "] " + symbol + ": $" + price);
                    
                    // Reset failure counter on success
                    consecutiveFailures = 0;
                    
                } else {
                    System.out.println("No price data available for " + symbol);
                    consecutiveFailures++;
                }
                
            } catch (Exception e) {
                consecutiveFailures++;
                System.out.println("Error (" + consecutiveFailures + "/" + maxFailures + "): " + e.getMessage());
                
                if (consecutiveFailures >= maxFailures) {
                    System.out.println("\nToo many consecutive failures. Possible issues:");
                    System.out.println("1. Internet connection problem");
                    System.out.println("2. Alpha Vantage API rate limit reached");
                    System.out.println("3. Stock symbol '" + symbol + "' might be invalid");
                    System.out.println("4. API service might be temporarily unavailable");
                    System.out.println("\nTrying again in " + (waitTimeMs * 2 / 1000) + " seconds...");
                    
                    try {
                        Thread.sleep(waitTimeMs * 2);
                    } catch (InterruptedException ie) {
                        System.out.println("Interrupted. Stopping...");
                        break;
                    }
                    
                    consecutiveFailures = 0; // Reset counter after longer wait
                }
            }
            
            // Wait before repeating the query
            try {
                Thread.sleep(waitTimeMs);
            } catch (InterruptedException e) {
                System.out.println("Interrupted. Stopping...");
                break;
            }
        }
        
        scanner.close();
    }
    
    private static BigDecimal getStockPrice(String symbol) throws IOException {
        String url = String.format("%s?function=GLOBAL_QUOTE&symbol=%s&apikey=%s", 
                                 ALPHA_VANTAGE_BASE_URL, symbol, ALPHA_VANTAGE_API_KEY);
        
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(url);
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                HttpEntity entity = response.getEntity();
                String jsonResponse = EntityUtils.toString(entity);
                
                ObjectMapper mapper = new ObjectMapper();
                JsonNode rootNode = mapper.readTree(jsonResponse);
                
                // Check for API error messages
                if (rootNode.has("Error Message")) {
                    throw new IOException("API Error: " + rootNode.get("Error Message").asText());
                }
                
                if (rootNode.has("Note")) {
                    throw new IOException("Rate limit reached: " + rootNode.get("Note").asText());
                }
                
                // Extract price from Global Quote
                JsonNode globalQuote = rootNode.get("Global Quote");
                if (globalQuote != null && globalQuote.has("05. price")) {
                    String priceStr = globalQuote.get("05. price").asText();
                    return new BigDecimal(priceStr);
                }
                
                return null;
            }
        }
    }
}
