# MAVNest

A ground control station (GCS) app for Android phones and tablets. It connects to an ArduPilot copter over MAVLink 2 and shows you where the vehicle is and what it's doing, on a map that works without internet.

> **Status: early development.** There is no installable build yet. This page describes version 1 as planned and will be updated as features land.

> **Safety:** this is an experimental app. Don't rely on it to fly a real aircraft.

## What it does

Planned for v1:

- [ ] **Flight display (HUD):** attitude, altitude, battery and flight mode, updated live
- [ ] **Stays connected in the background:** the link keeps running when you switch apps or lock the screen
- [ ] **Offline map:** the vehicle's position and track on a map loaded from an MBTiles file, with no internet or mobile data
- [ ] **MGRS position:** the vehicle's position shown as an MGRS grid reference
- [ ] **Missions:** tap the map to add waypoints, upload the mission, start it and follow its progress
- [ ] **Link-loss warning:** the app shows when telemetry stops and reconnects by itself when it comes back
- [ ] **No Google services needed:** runs on devices without Google Play services

Later:

- [ ] Live video from an RTSP stream next to the flight display
- [ ] Connecting to a flight controller directly over USB

## What you need

- An Android phone or tablet.
- A vehicle running **ArduPilot Copter 4.x** that sends **MAVLink 2** telemetry, or the ArduPilot simulator (see [Try it without a drone](#try-it-without-a-drone)).
- The phone and the telemetry source on the **same Wi-Fi network**.

## Install

There is no release yet. When there is, the APK will be on this repository's Releases page.

## Connect to a vehicle

The app listens for MAVLink on **UDP port 14550**. Send your telemetry to the phone's IP address on that port. You can find the IP in the details of the phone's Wi-Fi network in Android Settings.

For example, with MAVProxy in front of the vehicle or simulator, add an output to the phone:

```
output add <PHONE_IP>:14550
```

or start MAVProxy with `--out=udp:<PHONE_IP>:14550`.

You don't need to set telemetry stream rates on the autopilot: the app asks ArduPilot for the messages it needs.

## Try it without a drone

ArduPilot's simulator (SITL) runs a virtual copter on a computer. Run it on a computer on the same Wi-Fi as your phone and send its telemetry to the phone's IP address on UDP port 14550.

| Your computer | Route |
| --- | --- |
| Windows | [Mission Planner's built-in simulator](#windows-mission-planners-simulator): nothing to build |
| Linux or macOS | [SITL with sim_vehicle.py](#linux-macos-or-windows-with-wsl2-sitl-with-sim_vehiclepy) |
| Windows, for developers | [SITL in WSL2](#linux-macos-or-windows-with-wsl2-sitl-with-sim_vehiclepy) |

### Windows: Mission Planner's simulator

1. [Install Mission Planner](https://ardupilot.org/planner/docs/mission-planner-installation.html).
2. Open the **SIMULATION** screen, pick the frame type in **Model**, then click the copter. When asked, choose the stable firmware.
3. Press **Ctrl+F** and click **Mavlink**. Choose **UDP**, tick the write-access checkbox so the app can upload missions, click **Connect**, and enter the phone's IP address and port **14550**.

Mission Planner forwards to one device at a time. See [Mission Planner Simulation](https://ardupilot.org/planner/docs/mission-planner-simulation.html) and [Advanced Tools](https://ardupilot.org/planner/docs/common-mp-tools.html).

### Linux, macOS or Windows with WSL2: SITL with sim_vehicle.py

1. Set up ArduPilot's build environment and SITL with its guide for [Linux](https://ardupilot.org/dev/docs/setting-up-sitl-on-linux.html), [macOS](https://ardupilot.org/dev/docs/building-setup-mac.html) or [Windows with WSL2](https://ardupilot.org/dev/docs/sitl-on-windows-wsl.html).
2. From the `ardupilot` folder, start the simulator with an output to the phone:

   ```bash
   sim_vehicle.py -v copter --console --map --out=udp:<PHONE_IP>:14550
   ```

   If the simulator is already running, type this at its MAVProxy prompt instead:

   ```
   output add <PHONE_IP>:14550
   ```

On macOS, ArduPilot's guide installs the tools for the simulator but doesn't walk through running it, and few ArduPilot developers use a Mac. Expect rougher edges there than on Linux.

## Developer tool: mavtool

`mavtool` is a small Kotlin command-line program that listens for MAVLink 2 on **UDP port 14551** and decodes HEARTBEAT by hand, without a MAVLink library. It's where the protocol code is worked out before it goes into the app.

1. Start the simulator with an output to the computer running the tool:

   ```bash
   sim_vehicle.py -v copter --console --map --out=udp:<COMPUTER_IP>:14551
   ```

2. Run the tool from the root of this repository:

   ```bash
   ./gradlew :mavtool:run
   ```

It prints a line for each heartbeat from an ArduPilot vehicle:

```
sys=1 Quadrotor Loiter ARMED {OK=1}
```

| Value | Where it comes from |
| --- | --- |
| System ID | the MAVLink frame header |
| Vehicle type | HEARTBEAT `type` |
| Flight mode | HEARTBEAT `custom_mode`, read only if `autopilot` is 3 (ArduPilot) |
| Armed or disarmed | HEARTBEAT `base_mode`, bit 128 |
| Counters | results of the frame checks, such as `OK` or `BAD_CRC` |

Every frame's checksum is verified, and bad frames are dropped.

**Limits:** flight mode names cover ArduPilot Copter only. MAVLink 1 frames are ignored, and signatures on signed frames are not verified.