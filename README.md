# aPaaS Java SDK

A Java SDK for aPaaS, ported from the Node.js implementation.

## Requirements
- Java 8 or higher
- Maven 3+

## Installation

### Option 1: JitPack (Recommended for GitHub)
You can use [JitPack](https://jitpack.io) to install this library directly from GitHub.

Step 1. Add the JitPack repository to your build file:
```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>
```

Step 2. Add the dependency:
```xml
<dependency>
    <groupId>com.github.ennann</groupId>
    <artifactId>apaas-oapi-java-client</artifactId>
    <version>main-SNAPSHOT</version>
</dependency>
```

### Option 2: Local Install
Clone this repository and run:
```bash
mvn clean install
```
Then add the dependency as defined in `pom.xml`.


## Build
To build the SDK and install it to your local Maven repository:

```bash
mvn clean install
```

## Usage

```java
import com.apaas.sdk.Client;
import com.apaas.sdk.Client.ClientOptions;

ClientOptions options = new ClientOptions("namespace", "clientId", "clientSecret");
Client client = new Client(options);

client.init(); // Authenticate

// Use modules
client.object.list(0, 20, null);
client.function.invoke("funcName", params);
```

## implemented Modules
- **Object**: Metadata, Search, Create, Update, Delete (supports batch and iterators)
- **Department**: ID Exchange
- **Function**: Cloud Function Invocation
- **Page**: List, Detail, URL
- **Attachment**: File and Avatar operations
- **Global**: Options and Variables
- **Automation**: Flow execution
