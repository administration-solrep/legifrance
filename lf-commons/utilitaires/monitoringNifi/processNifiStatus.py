import argparse
import json
import urllib.request
import traceback
import time

from listNifiEntities import listProcessors
from listNifiEntities import listProcessGroup
from listNifiEntities import listRemoteProcessGroups
from listNifiEntities import listConnections
from listNifiEntities import listConnectionsWithFlowfiles

parser = argparse.ArgumentParser()
parser.add_argument("nifiapi", help="URL de l'api de nifi a utiliser", nargs='?', default="http://localhost:8080/nifi-api")
parser.add_argument("logstatusfile", help="fichier dans lequel ecrire les json de status nifi", nargs='?', default="status.log")
args = parser.parse_args()

nifiapiurl = args.nifiapi
logfile = args.logstatusfile

class Entity:
    def __init__(self,id,type):
        self.id = id
        self.type = type

listentity = []
listentity.extend([Entity(x,"remote-process-groups") for x in listRemoteProcessGroups])
listentity.extend([Entity(x,"process-groups") for x in listProcessGroup])
listentity.extend([Entity(x,"processors") for x in listProcessors])
listentity.extend([Entity(x,"connections") for x in listConnections])

with open(logfile, "a") as file:
    try:
        for entity in listentity:
            url = '{}/{}/{}'.format(nifiapiurl,entity.type,entity.id)
            json_entity = json.load(urllib.request.urlopen(url))
            written_json = {
                "nifi_type": entity.type,
                "nifi_status": json_entity["status"]
            }
            if entity.type=="process-groups" :
                # pour les process groups, on ajoute des stats qui ne sont pas dans status
                transfered_attributes = ["runningCount", "stoppedCount", "invalidCount", "disabledCount", "activeRemotePortCount", "inactiveRemotePortCount", "inputPortCount", "outputPortCount"]
                for attribute in transfered_attributes:
                    written_json["nifi_"+attribute]=json_entity[attribute]
            file.write(json.dumps(written_json)+"\n")

        # la recuperation du detail des flowfiles dans une queue se fait differemment de la recuperation des entites
        for connection in listConnectionsWithFlowfiles:
            listing_request_url = '{}/{}/{}/{}'.format(nifiapiurl, "flowfile-queues", connection, "listing-requests")
            post_request = urllib.request.Request(listing_request_url, bytes("",'utf8'))
            listing_json = json.load(urllib.request.urlopen(post_request))
            get_connection_content_url = listing_json["listingRequest"]["uri"]
            queue_list_json = json.load(urllib.request.urlopen(get_connection_content_url))
            requests_before_interrupt = 100
            while not queue_list_json["listingRequest"]["finished"] and --requests_before_interrupt > 0:
                time.sleep(1)
                queue_list_json = json.load(urllib.request.urlopen(get_connection_content_url))
            for flowfile_uri in [f["uri"] for f in queue_list_json["listingRequest"]["flowFileSummaries"]]:
                flowfile_json = json.load(urllib.request.urlopen(flowfile_uri))
                written_json = {
                    "nifi_type": "flowfile",
                    "flowFile": flowfile_json["flowFile"],
                    "flowFile_queue": connection,
                }
                file.write(json.dumps(written_json) + "\n")

    except (KeyboardInterrupt, SystemExit):
        raise
    except:
        traceback.print_exc()
