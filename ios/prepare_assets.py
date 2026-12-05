from pathlib import Path
import json
from PIL import Image
root = Path(__file__).resolve().parent
android = root.parent / "android/app/src/main"
shared = root / "Shared"
shared.mkdir(exist_ok=True)
cat = Image.open(android / "assets/cat.png").convert("RGBA")
wings = Image.open(android / "assets/wings.png").convert("RGBA")
for state, row in {"idle": 0, "walk": 1, "sleep": 3, "happy": 7}.items():
    for f in range(4):
        cat.crop((f*28,row*22,(f+1)*28,(row+1)*22)).save(shared / f"cat_{state}_{f}.png")
for state, row in {"orange": 0, "blue": 1}.items():
    for f in range(12):
        wings.crop((f*32,row*32,(f+1)*32,(row+1)*32)).save(shared / f"butterfly_{state}_{f}.png")
catalog = root / "PetApp/Assets.xcassets"
iconset = catalog / "AppIcon.appiconset"
iconset.mkdir(parents=True,exist_ok=True)
Image.open(android / "res/drawable/pet_icon.png").convert("RGB").resize((1024,1024),Image.Resampling.NEAREST).save(iconset / "AppIcon.png")
(catalog / "Contents.json").write_text(json.dumps({"info":{"author":"xcode","version":1}}))
(iconset / "Contents.json").write_text(json.dumps({"images":[{"filename":"AppIcon.png","idiom":"universal","platform":"ios","size":"1024x1024"}],"info":{"author":"xcode","version":1}}))
