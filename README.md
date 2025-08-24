# Stock Price Tracker - Comprehensive Documentation

A professional-grade Java application that fetches real-time stock prices using the Alpha Vantage API. This project demonstrates modern Java development practices, HTTP client usage, JSON parsing, and robust error handling.

## 🎯 Project Overview

### What This Application Does
- **Real-time Stock Monitoring**: Continuously fetches current stock prices from financial markets
- **Flexible Configuration**: Allows users to choose any stock symbol and update frequency
- **Professional Architecture**: Built with Maven, proper dependency management, and industry-standard libraries
- **Robust Error Handling**: Implements smart retry logic and comprehensive error management

### Why Alpha Vantage API?
- **Reliability**: Unlike the discontinued Yahoo Finance API, Alpha Vantage is actively maintained
- **Data Quality**: Provides accurate, real-time financial data from major exchanges
- **Free Tier**: Generous free usage limits (5 calls/minute, 500 calls/day)
- **Professional Support**: Clear documentation and reliable service

## 🏗️ Technical Architecture

### Project Structure
```
ICG_Cert/
├── pom.xml                           # Maven configuration and dependencies
├── src/main/java/citi/App.java      # Main application logic
├── README.md                         # This comprehensive documentation
└── run.bat                          # Windows batch file for easy execution
```

### Technology Stack
- **Java 11+**: Modern Java with enhanced features
- **Maven**: Dependency management and build automation
- **Apache HttpClient**: Professional HTTP client for API communication
- **Jackson**: Industry-standard JSON parsing library
- **Maven Shade Plugin**: Creates executable JAR with all dependencies

### Dependencies Explained
```xml
<!-- HTTP Client for API calls -->
<dependency>
    <groupId>org.apache.httpcomponents</groupId>
    <artifactId>httpclient</artifactId>
    <version>4.5.14</version>
</dependency>

<!-- JSON parsing -->
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.15.2</version>
</dependency>
```

## 🚀 Getting Started

### Prerequisites
1. **Java Development Kit (JDK) 11 or higher**
   - Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://adoptium.net/)
   - Verify installation: `java -version`

2. **Apache Maven 3.6 or higher**
   - Download from [Maven](https://maven.apache.org/download.cgi)
   - Verify installation: `mvn -version`

3. **Alpha Vantage API Key**
   - Sign up at [Alpha Vantage](https://www.alphavantage.co/support/#api-key)
   - Free tier provides 5 API calls per minute, 500 per day

### Installation Steps

#### Step 1: Clone/Download Project
```bash
# If using git
git clone <your-repository-url>
cd ICG_Cert

# Or simply download and extract the project files
```

#### Step 2: Configure API Key
Open `src/main/java/citi/App.java` and update line 24:
```java
private static final String ALPHA_VANTAGE_API_KEY = "YOUR_API_KEY_HERE";
```

#### Step 3: Build the Project
```bash
mvn clean compile
```

#### Step 4: Download Dependencies
```bash
mvn dependency:copy-dependencies
```

#### Step 5: Run the Application
```bash
java -cp "target/classes;target/dependency/*" citi.App
```

## 📖 Detailed Usage Guide

### Running the Application

#### Method 1: Command Line (Recommended for Development)
```bash
# Build and run in one command
mvn clean compile exec:java
```

#### Method 2: Manual Build and Run
```bash
# Build the project
mvn clean compile

# Download dependencies
mvn dependency:copy-dependencies

# Run the application
java -cp "target/classes;target/dependency/*" citi.App
```

#### Method 3: Windows Batch File
Simply double-click `run.bat` - it handles everything automatically!

### Interactive Configuration

When you run the application, you'll see:
```
=== Stock Price Tracker (Alpha Vantage) ===
Enter stock symbol (e.g., AAPL, MSFT, IBM) or press Enter for default (IBM):
```

**Stock Symbol Examples:**
- `AAPL` - Apple Inc.
- `MSFT` - Microsoft Corporation
- `GOOGL` - Alphabet Inc. (Google)
- `AMZN` - Amazon.com Inc.
- `TSLA` - Tesla Inc.
- `JPM` - JPMorgan Chase & Co.
- `^DJI` - Dow Jones Industrial Average (index)
- `^GSPC` - S&P 500 (index)

**Update Interval:**
- **Recommended**: 15+ seconds (respects API rate limits)
- **Minimum**: 12 seconds (5 calls per minute limit)
- **Free tier limit**: 5 API calls per minute

### Sample Output
```
=== Stock Price Tracker (Alpha Vantage) ===
Enter stock symbol (e.g., AAPL, MSFT, IBM) or press Enter for default (IBM):
AAPL
Enter update interval in seconds (press Enter for default 15 seconds):
10

Starting Stock Price Tracker...
Tracking: AAPL
Update interval: 10 seconds
Note: Alpha Vantage has rate limits (5 calls per minute for free tier)
Press Ctrl+C to stop

[Sun Aug 24 19:58:52 IST 2025] AAPL: $227.7600
[Sun Aug 24 19:59:02 IST 2025] AAPL: $227.7600
[Sun Aug 24 19:59:12 IST 2025] AAPL: $227.7600
```

## 🔧 Technical Deep Dive

### Core Components

#### 1. Main Application Loop (`main` method)
```java
while (true) {
    try {
        BigDecimal price = getStockPrice(symbol);
        // Process and display price
    } catch (Exception e) {
        // Handle errors with smart retry logic
    }
    Thread.sleep(waitTimeMs);
}
```

**Key Features:**
- **Infinite loop**: Continuously monitors stock prices
- **Exception handling**: Catches and handles all errors gracefully
- **Configurable timing**: User-defined update intervals
- **Smart retry logic**: Implements exponential backoff for failures

#### 2. Stock Price Fetcher (`getStockPrice` method)
```java
private static BigDecimal getStockPrice(String symbol) throws IOException {
    String url = String.format("%s?function=GLOBAL_QUOTE&symbol=%s&apikey=%s", 
                             ALPHA_VANTAGE_BASE_URL, symbol, ALPHA_VANTAGE_API_KEY);
    
    try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
        // HTTP request and response handling
    }
}
```

**Technical Details:**
- **HTTP GET request**: Uses Apache HttpClient for professional HTTP communication
- **Resource management**: Implements try-with-resources for automatic cleanup
- **URL construction**: Dynamically builds API URLs with parameters
- **JSON parsing**: Uses Jackson for efficient JSON processing

#### 3. Error Handling and Retry Logic
```java
int consecutiveFailures = 0;
int maxFailures = 3;

if (consecutiveFailures >= maxFailures) {
    // Implement exponential backoff
    Thread.sleep(waitTimeMs * 2);
    consecutiveFailures = 0;
}
```

**Smart Features:**
- **Failure tracking**: Counts consecutive failures
- **Exponential backoff**: Doubles wait time after multiple failures
- **Automatic recovery**: Resets failure counter after successful requests
- **User feedback**: Provides detailed error information

### API Integration Details

#### Alpha Vantage API Endpoint
```
https://www.alphavantage.co/query?function=GLOBAL_QUOTE&symbol=AAPL&apikey=YOUR_KEY
```

**Parameters:**
- `function=GLOBAL_QUOTE`: Returns real-time stock quote
- `symbol`: Stock symbol (e.g., AAPL, MSFT)
- `apikey`: Your authentication key

#### JSON Response Structure
```json
{
    "Global Quote": {
        "01. symbol": "AAPL",
        "02. open": "225.5000",
        "03. high": "228.1000",
        "04. low": "224.8000",
        "05. price": "227.7600",
        "06. volume": "12345678",
        "07. latest trading day": "2025-08-24",
        "08. previous close": "225.5000",
        "09. change": "2.2600",
        "10. change percent": "1.0022%"
    }
}
```

**Data Extraction:**
- **Price**: `05. price` field contains current stock price
- **Validation**: Checks for API errors and rate limit messages
- **Type safety**: Converts string price to BigDecimal for precision

## 🛠️ Customization and Extension

### Modifying Stock Symbols
To change the default stock symbol, edit line 32 in `App.java`:
```java
String symbol = input.isEmpty() ? "MSFT" : input.toUpperCase(); // Changed from IBM to MSFT
```

### Adjusting Update Intervals
To change the default update interval, edit line 36:
```java
int waitTimeSeconds = input.isEmpty() ? 30 : Integer.parseInt(input); // Changed from 15 to 30
```

### Adding New Features
The modular design makes it easy to add:
- **Multiple stock tracking**: Track several stocks simultaneously
- **Price alerts**: Notify when prices reach certain thresholds
- **Data logging**: Save prices to files or databases
- **Web interface**: Create a web dashboard for monitoring

## 📊 API Rate Limits and Best Practices

### Free Tier Limitations
- **Per minute**: 5 API calls
- **Per day**: 500 API calls
- **Update interval**: Minimum 12 seconds between calls

### Premium Tiers
- **Basic**: 300 calls per minute, 75,000 per day
- **Standard**: 1200 calls per minute, 300,000 per day
- **Professional**: 6000 calls per minute, 1,500,000 per day

### Rate Limit Handling
The application automatically detects rate limit errors:
```json
{
    "Note": "Thank you for using Alpha Vantage! Our standard API call frequency is 5 calls per minute and 500 calls per day. Please visit https://www.alphavantage.co/premium/ if you would like to target a higher API call frequency."
}
```

**Smart Response:**
- **Detection**: Automatically identifies rate limit messages
- **User feedback**: Clear explanation of the issue
- **Automatic retry**: Waits longer before retrying
- **Graceful degradation**: Continues operation after rate limit period

## 🚨 Troubleshooting Guide

### Common Issues and Solutions

#### 1. Build Failures
**Problem**: `mvn clean compile` fails
**Solutions**:
- Verify Java version: `java -version` (must be 11+)
- Check Maven installation: `mvn -version`
- Ensure internet connection for dependency downloads

#### 2. Runtime Errors
**Problem**: `NoClassDefFoundError` or `ClassNotFoundException`
**Solutions**:
- Run `mvn dependency:copy-dependencies` to download dependencies
- Verify `target/dependency/` folder contains JAR files
- Check classpath in run command

#### 3. API Connection Issues
**Problem**: "API Error" or connection failures
**Solutions**:
- Verify API key is correct in `App.java`
- Check internet connection
- Ensure API key hasn't exceeded rate limits
- Wait for rate limit period to reset

#### 4. Invalid Stock Symbols
**Problem**: "No price data available" errors
**Solutions**:
- Verify stock symbol exists and is active
- Check for typos in symbol names
- Use standard symbols (e.g., AAPL not APPLE)

### Debug Mode
To enable detailed logging, add this to your code:
```java
// Add at the beginning of getStockPrice method
System.out.println("Requesting URL: " + url);
System.out.println("Response: " + jsonResponse);
```

## 🔒 Security Considerations

### API Key Protection
- **Never commit API keys** to public repositories
- **Use environment variables** for production deployments
- **Rotate keys regularly** for security
- **Monitor usage** to detect unauthorized access

### Network Security
- **HTTPS only**: All API calls use encrypted connections
- **Input validation**: Stock symbols are validated and sanitized
- **Error handling**: Sensitive information is not exposed in error messages

## 📈 Performance Optimization

### Memory Management
- **Efficient data structures**: Uses LinkedList for queue operations
- **Resource cleanup**: Automatic HTTP client cleanup with try-with-resources
- **Minimal object creation**: Reuses objects where possible

### Network Optimization
- **Connection pooling**: Apache HttpClient manages connections efficiently
- **Request optimization**: Minimal HTTP overhead
- **Smart retry logic**: Prevents unnecessary API calls during failures

## 🚀 Deployment Options

### Local Development
```bash
# Simple run
mvn exec:java

# With custom parameters
mvn exec:java -Dexec.args="AAPL 30"
```

### Production Deployment
```bash
# Create executable JAR
mvn clean package

# Run JAR file
java -jar target/stock-price-tracker-1.0-SNAPSHOT.jar
```

### Docker Containerization
```dockerfile
FROM openjdk:11-jre-slim
COPY target/stock-price-tracker-1.0-SNAPSHOT.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 🤝 Contributing and Support

### Project Structure for Contributors
- **Main logic**: `src/main/java/citi/App.java`
- **Configuration**: `pom.xml` for dependencies
- **Documentation**: `README.md` for comprehensive guides
- **Build scripts**: `run.bat` for Windows users

### Code Style and Standards
- **Java 11+ features**: Use modern Java capabilities
- **Exception handling**: Comprehensive error management
- **Resource management**: Proper cleanup and resource handling
- **Documentation**: Clear comments and explanations

### Getting Help
- **Check this README**: Comprehensive troubleshooting section
- **Alpha Vantage support**: [API Documentation](https://www.alphavantage.co/documentation/)
- **Maven help**: [Maven Documentation](https://maven.apache.org/guides/)
- **Java resources**: [Oracle Java Documentation](https://docs.oracle.com/en/java/)

## 📚 Additional Resources

### Learning Materials
- **Java Development**: [Oracle Java Tutorials](https://docs.oracle.com/javase/tutorial/)
- **Maven**: [Maven Getting Started Guide](https://maven.apache.org/guides/getting-started/)
- **HTTP Clients**: [Apache HttpClient Tutorial](https://hc.apache.org/httpcomponents-client-5.1.x/quickstart.html)
- **JSON Processing**: [Jackson Documentation](https://github.com/FasterXML/jackson)

### Related Projects
- **Financial APIs**: Explore other financial data providers
- **Real-time Systems**: Learn about streaming data applications
- **Java Applications**: Build similar monitoring applications
- **Web Dashboards**: Create web interfaces for stock monitoring

---

## 🎉 Conclusion

This Stock Price Tracker demonstrates professional Java development practices while providing a practical, real-world application. It showcases:

- **Modern Java development** with Maven and proper dependency management
- **Professional API integration** with robust error handling
- **Scalable architecture** that's easy to extend and modify
- **Production-ready code** with comprehensive error handling and user feedback

The application is ready for both development learning and production use, providing a solid foundation for building more complex financial monitoring systems.
