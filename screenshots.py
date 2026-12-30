import subprocess, time, re, os

def dump():
    subprocess.run(["adb", "shell", "uiautomator", "dump", "/sdcard/ui.xml"], capture_output=True)
    return subprocess.run(["adb", "shell", "cat", "/sdcard/ui.xml"], capture_output=True, text=True).stdout

def tap_text(*texts):
    xml = dump()
    for node in re.findall(r'<node[^>]*>', xml):
        for t in texts:
            if f'text="{t}"' in node or f'content-desc="{t}"' in node:
                m = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node)
                if m:
                    x = (int(m.group(1)) + int(m.group(3))) // 2
                    y = (int(m.group(2)) + int(m.group(4))) // 2
                    subprocess.run(["adb", "shell", "input", "tap", str(x), str(y)])
                    print("tapped", t, x, y, flush=True)
                    return True
    print("not found", texts, flush=True)
    return False

os.makedirs("screenshots", exist_ok=True)
time.sleep(5)
for _ in range(20):
    # Dismiss system ANR dialog if it blocks the app
    if tap_text("Wait"):
        time.sleep(3)
        continue
    if tap_text("Skip", "Get started", "Continue", "Next", "Done", "Start", "Finish", "Let's go", "Let's start", "Open the Store"):
        time.sleep(2)
    else:
        break
time.sleep(3)
# Dismiss What's New dialog if shown
for _ in range(3):
    if tap_text("Got it", "Tamam", "OK", "Close"):
        time.sleep(2)
    else:
        break

def shot(name):
    subprocess.run(["adb", "shell", "screencap", "-p", f"/sdcard/{name}.png"])
    subprocess.run(["adb", "pull", f"/sdcard/{name}.png", f"screenshots/{name}.png"])
    print("shot", name, flush=True)

shot("discover")
for label, name in [("Search", "search"), ("My Apps", "my-apps"), ("Other", "other")]:
    if tap_text(label):
        time.sleep(3)
        shot(name)
tap_text("Discover")
time.sleep(2)
shot("discover")
print(os.listdir("screenshots"))
