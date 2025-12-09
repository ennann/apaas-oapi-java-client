# aPaaS Java SDK

A Java SDK for aPaaS, ported from the Node.js implementation.

## Requirements
- Java 8 or higher
- Maven 3+

## Installation
Add the dependency to your project (after building/installing this SDK locally):

```xml
<dependency>
    <groupId>com.apaas</groupId>
    <artifactId>apaas-sdk-java</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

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
