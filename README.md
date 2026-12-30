# ChatServer

A multi-client chat server written in Java using TCP sockets. Users register or log in, and every message is broadcast to all connected users.

## Project Layout

- `Server.java`: the chat server
- `android/`: Android client (manifest and activity classes). Layout, resource and Gradle files are not included yet.

## Features

- User registration and login
- Multiple clients at the same time (one thread per client)
- Group broadcast of messages, with join and leave notices
- Registered users are saved to a local file (`users.txt`)
- Dockerfile included

## Tech Stack

Java 17, `java.net` sockets, multithreading, `java.util.concurrent`, Docker

## Run

Locally:

```bash
javac Server.java
java Server
```

With Docker:

```bash
docker build -t chatserver .
docker run -p 5000:5000 chatserver
```

The server listens on port `5000`.

## How to Connect

A client sends three lines after connecting:

1. `REGISTER` or `LOGIN`
2. Username
3. Password

Every line after that is sent as a chat message. To try it from a terminal:

```bash
nc localhost 5000
```

## Current Limitations

- Passwords are stored as plain text
- Connections are not encrypted
- No private (one-to-one) messaging
- Chat messages are not saved
