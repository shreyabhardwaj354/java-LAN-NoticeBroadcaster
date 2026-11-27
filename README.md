# NoticeApp

A beginner-friendly LAN notification system using Core Java, Swing, AWT layout managers and TCP sockets.

## Requirements
- JDK 8 or newer
- No Maven, Gson, or external libraries

## Compile
Run these commands from the `NoticeApp` folder:

```bash
mkdir -p out
javac -d out src/common/*.java src/server/*.java src/client/*.java
```

## Start the admin/server

```bash
java -cp out server.Server
```

Click **Start Server**. The default port is `5000`.

## Start a client

Open another terminal:

```bash
java -cp out client.Client
```

For testing on the same computer, use `127.0.0.1`. For another computer on the same LAN/Wi-Fi, enter the server computer's local IPv4 address.

## Features
- Start and stop the server
- Multiple connected clients
- Broadcast to all clients or send to one selected client
- Normal, High and Urgent priority
- Online client list and server activity log
- Server and client notification history
- Search client-side history

## Socket communication
Each client connects to the server using `Socket`; the server waits using `ServerSocket`. A separate `ClientHandler` thread handles each connected client.

The protocol uses `DataInputStream.readUTF()` and `DataOutputStream.writeUTF()`. Each field is sent as a length-prefixed UTF string, so spaces and characters such as `|` inside a title or message do not break the protocol.

## History
- `history/server-history.txt`
- `history/client-history.txt`

The `history` folder and files are created automatically when the first notification is saved.

## LAN setup
Both computers must be on a network that allows them to communicate. Allow incoming TCP traffic on the selected port (default `5000`) in the server computer's firewall.


## Windows installers
See [WINDOWS_BUILD.md](WINDOWS_BUILD.md). On Windows, run `build-windows.bat` with JDK 21 and WiX Toolset 3.x installed. It creates separate Admin and Client `.exe` installers with desktop shortcuts and a bundled Java runtime.
