"""Read only the disposable loopback deployment with mismatched synthetic tenant contexts."""
import json
from pathlib import Path
from urllib.parse import urlsplit
import requests

root = Path('.local-secrets/qn532')
users = json.loads((root / 'sessions.json').read_text())
assert len(users) == 12
for i, user in enumerate(users):
    target = users[(i+3) % len(users)]
    assert user['url'] != target['url']
    assert urlsplit(target['url']).netloc == 'localhost:18532'
    response = requests.get(target['url']+'bookings/'+user['booking'],
                            headers={'Cookie': user['customer']},
                            verify=str(root / 'https_certificate'),
                            timeout=5, allow_redirects=False)
    assert response.status_code in (401,403,404)
    assert user['booking'] not in response.text
print('Twelve foreign booking probes denied')
