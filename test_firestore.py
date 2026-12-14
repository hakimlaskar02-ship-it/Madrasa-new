import urllib.request
import json

project_id = "madrasa-e564d"
api_key = "AIzaSyDzfSF_nc85Y7-uGTN4vdxnBjb1a6avhDg"

url = f"https://firestore.googleapis.com/v1/projects/{project_id}/databases/(default)/documents/madrasa_members?key={api_key}"

try:
    req = urllib.request.Request(url)
    with urllib.request.urlopen(req) as resp:
        data = json.loads(resp.read().decode('utf-8'))
        print("Firestore response code:", resp.status)
        docs = data.get("documents", [])
        print(f"Total members documents in Firestore: {len(docs)}")
        for d in docs[:5]:
            print(d.get("name"))
except Exception as e:
    print("Firestore request error:", e)
