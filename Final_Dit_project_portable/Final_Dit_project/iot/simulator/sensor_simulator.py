import json
import time
import random
import argparse
import urllib.request
import urllib.error

parser = argparse.ArgumentParser(description="Virtual ESP32 Water Sensor")
parser.add_argument("--tank-id", type=int, default=2)
parser.add_argument("--height", type=float, default=100)
parser.add_argument("--level", type=float, default=40)
parser.add_argument("--interval", type=int, default=10)
parser.add_argument("--api", default="http://localhost:8080/api/readings")
args = parser.parse_args()

level = args.level

print("====================================")
print(" VIRTUAL ESP32 WATER SENSOR")
print(" Household Water Monitoring System")
print("====================================")
print(f"Tank ID: {args.tank_id}")
print(f"Starting level: {level} cm")
print("Press CTRL+C to stop\n")

while True:
    try:
        change = random.uniform(0.2, 0.8)
        level -= change

        event = "Water consumption"

        if level <= 15:
            level = random.uniform(75, 90)
            event = "Simulated water supply/refill"

        level = max(0, min(level, args.height))

        payload = {
            "tankId": args.tank_id,
            "waterLevelCm": round(level, 2),
            "source": "IOT_SIMULATOR"
        }

        data = json.dumps(payload).encode("utf-8")

        request = urllib.request.Request(
            args.api,
            data=data,
            headers={"Content-Type": "application/json"},
            method="POST"
        )

        with urllib.request.urlopen(request, timeout=10) as response:
            result = json.loads(response.read().decode("utf-8"))

            print(
                f"[SENSOR] Level: {level:.2f} cm | "
                f"Volume: {result['volumeLitres']:.2f} L | "
                f"Water: {result['waterPercentage']:.2f}% | "
                f"Event: {event}"
            )

        time.sleep(args.interval)

    except urllib.error.URLError as error:
        print(f"[CONNECTION ERROR] {error}")
        time.sleep(5)

    except KeyboardInterrupt:
        print("\nSensor simulation stopped.")
        break
