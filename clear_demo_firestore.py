import urllib.request
import json

project_id = 'madrasa-e564d'
api_key = 'AIzaSyDzfSF_nc85Y7-uGTN4vdxnBjb1a6avhDg'

def get_docs(collection):
    url = f'https://firestore.googleapis.com/v1/projects/{project_id}/databases/(default)/documents/{collection}?key={api_key}'
    try:
        req = urllib.request.Request(url)
        with urllib.request.urlopen(req) as resp:
            data = json.loads(resp.read().decode('utf-8'))
            return [d['name'] for d in data.get('documents', [])]
    except Exception as e:
        print(f"Error fetching {collection}: {e}")
        return []

for col in ['madrasa_projects', 'madrasa_notices']:
    docs = get_docs(col)
    print(f"Found {len(docs)} in {col}")
    for doc_path in docs:
        del_url = f'https://firestore.googleapis.com/v1/{doc_path}?key={api_key}'
        try:
            del_req = urllib.request.Request(del_url, method='DELETE')
            with urllib.request.urlopen(del_req) as resp:
                print(f"Deleted {doc_path.split('/')[-1]} -> status {resp.status}")
        except Exception as e:
            print(f"Failed to delete {doc_path}: {e}")

