import urllib.request
import json
import sys
import os

url=os.environ["ES_URL"]
taillPage=1000

def getScrollIdEtAfficheResultats(resultat):
    sId=resultat['_scroll_id']
    for detail in resultat['hits']['hits']:
        print(detail['_source']['attachmentUrl'].replace('.pdf',''))
    return sId

def getJsonRecherche(url,taillPage,fond,origine):
    indexe=url+fond+'/_search?scroll=1m'
    requete=bytes('{"query": {"bool": {"must": '+origine+',"must_not": [],"should": []}},"_source":["attachmentUrl"], "size":'+str(taillPage)+',"track_total_hits": true}',"utf8")

    req = urllib.request.Request(indexe, requete, {'Content-Type': 'application/json'})
    f = urllib.request.urlopen(req)
    reponse = f.read()
    f.close()
    return json.loads(reponse)

def getJsonPagination(url,sId):
    indexe2=url+'_search/scroll'
    jSonData=bytes('{"scroll" : "1m","scroll_id":"'+sId+'"}',"utf8")

    req2 = urllib.request.Request(indexe2, jSonData, {'Content-Type': 'application/json'})
    f = urllib.request.urlopen(req2)
    reponse2 = f.read()
    f.close()
    return json.loads(reponse2)



fond=str(sys.argv[1])
origine=str(sys.argv[2])
resultat=getJsonRecherche(url,taillPage,fond,origine)
nbElemens=resultat['hits']['total']['value']
nbPages=int(float(nbElemens)/float(taillPage))+1
sId=getScrollIdEtAfficheResultats(resultat)

if nbPages>1:
    for x in range(nbPages-1):
        resultat=getJsonPagination(url,sId)
        sId=getScrollIdEtAfficheResultats(resultat)
