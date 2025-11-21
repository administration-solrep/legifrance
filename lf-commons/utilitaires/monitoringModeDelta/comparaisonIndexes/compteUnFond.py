import urllib.request
import json
import sys
import os

url=os.environ["ES_URL"]
indexe=url+str(sys.argv[1])+'/_search'
with open(str(sys.argv[2]), 'r') as file:
    requete = bytes(file.read(), 'utf8')

req = urllib.request.Request(indexe, requete, {'Content-Type': 'application/json'})
f = urllib.request.urlopen(req)
reponse = f.read()
f.close()

resultat=json.loads(reponse)
print(resultat['hits']['total']['value'])
