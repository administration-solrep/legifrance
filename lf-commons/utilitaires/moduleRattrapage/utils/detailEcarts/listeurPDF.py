# -*- coding: utf-8 -*-
import urllib3
from elasticsearch import Elasticsearch
import sys
import os
import warnings

urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)
warnings.filterwarnings('ignore')


# ###################   			Declaration Function		#########################

def getQuery(pathPrefix, paginateAggregation, key):
    if(paginateAggregation == True):
        query = {
            "query": {
                "bool": {
                    "must": [
                        {
                            "prefix": {
                                "pathToFile": str(pathPrefix)
                            }
                        }
                    ]
                }
            },
            "runtime_mappings": {
                "key": {
                    "type": "keyword",
                    "script": {
                        "source": "emit(doc['pathToFile'].value)"
                    }
                }
            },
            "aggs": {
                "my_buckets": {
                    "composite": {
                        "size": 50000,
                        "after": {
                            "keyId": str(key)
                        },
                        "sources": [
                            {
                                "keyId": {
                                    "terms": {
                                        "field": "key",
                                        "order": "asc"
                                    }
                                }
                            }
                        ]
                    }
                }
            }
        }
    else:
        query = {
            "query": {
                "bool": {
                    "must": [
                        {
                            "prefix": {
                                "pathToFile": str(pathPrefix)
                            }
                        }
                    ]
                }
            },
            "runtime_mappings": {
                "key": {
                    "type": "keyword",
                    "script": {
                        "source": "emit(doc['pathToFile'].value)"
                    }
                }
            },
            "aggs": {
                "my_buckets": {
                    "composite": {
                        "size": 50000,
                        "sources": [
                            {
                                "keyId": {
                                    "terms": {
                                        "field": "key",
                                        "order": "asc"
                                    }
                                }
                            }
                        ]
                    }
                }
            }
        }
    return query


def getScrollIdEtAfficheResults(response2):
    after_key2 = ""
    if 'aggregations' in response2:
        aggs = response2['aggregations']
    if 'my_buckets' in aggs:
        my_buckets = aggs['my_buckets']
        if 'after_key' in my_buckets:
            after_key2 = my_buckets['after_key']['keyId']
        if 'buckets' in my_buckets:
            buckets = my_buckets['buckets']
            for bucket in buckets:
                print(bucket['key']['keyId'])
    return after_key2


# ###################   			Global Variables		#########################

indexe = str(sys.argv[1])
pathPrefix = str(sys.argv[2])

cluster_url = os.environ["ES_URL"]
esclient = Elasticsearch(hosts=cluster_url, verify_certs=False, timeout=30, retry_on_timeout=True, max_retries=2)

# ##################   			Programme		     ########################

response = esclient.search(index=indexe, size=0, body=getQuery(pathPrefix, False, ""), _source=False)
after_key = getScrollIdEtAfficheResults(response)

while after_key != "":
    response = esclient.search(index=indexe, size=0, body=getQuery(pathPrefix, True, after_key), _source=False)
    after_key = getScrollIdEtAfficheResults(response)
