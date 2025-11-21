import urllib.request
import json
import sys
import os

url=os.environ["ES_URL"]
index_count_url=url+str(sys.argv[1])+'/_count'
with open(str(sys.argv[2]), 'r') as file:
    requete = bytes(file.read(),'utf8')

req = urllib.request.Request(index_count_url, requete, {'Content-Type': 'application/json'})
f = urllib.request.urlopen(req)
reponse = f.read()
f.close()

resultat=json.loads(reponse)
print(resultat['count'])
