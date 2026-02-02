# LeonBetParser

**LeonBetParser** is a Java-based multi-threaded parser for extracting sports events, leagues, matches, and markets from [LeonBet](https://leonbets.com). It fetches structured data for selected sports (Football, Tennis, Ice Hockey, Basketball) and outputs it as `FinalModel` objects.

## Features

- Fetches available sports, regions, and leagues.
- Extracts matches (limited to 2 per league for demonstration).
- Retrieves market data and outcomes with odds for each match.
- Uses a **thread pool** for concurrent fetching (`THREAD_NUMBER = 3` by default).
- Supports **proxy usage** through `HttpClient`.

## Usage

You can run the parser by executing the `main` method:

```java
LeonBetParser parser = new LeonBetParser();
parser.run();
```

The parser will print the collected `FinalModel` data to the console.

## Configuration

- **Threads**: Maximum of 3 threads (`THREAD_NUMBER` constant). Exceeding this throws an exception.
- **Sports**: By default, it parses Football, Tennis, Ice Hockey, and Basketball. You can modify the `sports` list as needed.
- **Proxy**:
    - The parser uses `HttpClient` with proxy settings:

      ```java
      private static final String HOSTNAME = "138.229.107.132";
      private static final int PORT = 3128;
      ```

    - To use **no proxy**, use the `HttpClient` no-args constructor:

      ```java
      HttpClient client = new HttpClient();
      ```
