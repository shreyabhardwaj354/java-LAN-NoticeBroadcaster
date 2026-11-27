# Build NoticeApp Windows installers

This project creates **two separate Windows installers**:

- `NoticeApp Admin-1.0.0.exe` — opens the Admin dashboard.
- `NoticeApp Client-1.0.0.exe` — opens the Client dashboard.

Both installers create desktop shortcuts and Start Menu entries. The Java runtime is bundled by `jpackage`, so end users do not need to install Java.

## Important: build on Windows

A Windows `.exe` installer must be built on Windows. This project can be edited on Fedora, but run the packaging script on a Windows 10/11 computer.

## Build requirements

Install:
1. **JDK 21** (not just a JRE). Make sure `java`, `javac`, `jar`, and `jpackage` are available in Command Prompt.
2. **WiX Toolset 3.x** (for example, 3.14). Add its `bin` directory to the Windows `PATH` so the `candle` command is available.

Open a new Command Prompt after installing these tools and check:

```bat
java -version
javac -version
jpackage --version
candle -?
```

## Build the installers

1. Copy/extract the `NoticeApp` folder to Windows.
2. Double-click `build-windows.bat`, or run it from Command Prompt.
3. When the script finishes, find the two `.exe` installers in the `dist` folder.
4. Install **NoticeApp Admin** on the computer that will send notifications.
5. Install **NoticeApp Client** on each computer that will receive notifications.

## LAN use

- Start NoticeApp Admin and click **Start Server**.
- The default port is `5000`.
- On each client computer, open NoticeApp Client and enter the admin computer's local IPv4 address.
- Both computers must be on a network that permits device-to-device traffic.
- Allow inbound TCP port `5000` in Windows Firewall on the admin computer if Windows asks or blocks the connection.

To find the admin computer's local IP, run `ipconfig` in Command Prompt and look for the IPv4 Address of the active Wi-Fi/Ethernet adapter.

## Where history is saved

On Windows, history is saved in:

```text
%APPDATA%\NoticeApp\
```

This is normally inside the current Windows user's AppData\Roaming folder. It is kept outside the installation directory so normal users can write to it.

## Notes

- No Maven, Gson, or other third-party Java libraries are used by the application.
- The installer builder uses the JDK's `jpackage` tool and WiX to create Windows installers.
- The installers are not code-signed. Windows SmartScreen may show an unknown-publisher warning until the application is signed with a trusted code-signing certificate.
