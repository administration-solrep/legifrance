#!/usr/bin/env python
# -*- coding: utf-8 -*-

from elasticsearch import Elasticsearch
import time
import sys
import os

esclient = Elasticsearch([os.environ["ES_URL"]], sniff_on_start=False, timeout=120)

justeCode = False
indexe = sys.argv[1]
precision = sys.argv[2]
tailleBuckets=50000


def getQuery(precision, justeCode, tailleBuckets):
    if precision == 'justeCode':
        justeCode = True

    if (justeCode == True):
        requete = {
            "size": 0,
            "query": {
                "term": {
                    "nature": "CODE"
                }
            },
            "runtime_mappings": {
                "key": {
                    "type": "keyword",
                    "script": {
                        "source": "emit(doc['id'].value.substring(0,20))"
                    }
                }
            },
            "aggs": {
                "my_buckets": {
                    "composite": {
                        "size": str(tailleBuckets),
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
        requete = {
            "size": 0,
            "runtime_mappings": {
                "key": {
                    "type": "keyword",
                    "script": {
                        "source": "emit(doc['id'].value.substring(0,20))"
                    }
                }
            },
            "aggs": {
                "my_buckets": {
                    "composite": {
                        "size": str(tailleBuckets),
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
    return requete


def getPagination(precision, justeCode, tailleBuckets, keyId):
    if precision == 'justeCode':
        justeCode = True

    if (justeCode == True):
        requete = {
            "size": 0,
            "query": {
                "term": {
                    "nature": "CODE"
                }
            },
            "runtime_mappings": {
                "key": {
                    "type": "keyword",
                    "script": {
                        "source": "emit(doc['id'].value.substring(0,20))"
                    }
                }
            },
            "aggs": {
                "my_buckets": {
                    "composite": {
                        "size": str(tailleBuckets),
                        "after": {
                            "keyId": str(keyId)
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
        requete = {
            "size": 0,
            "runtime_mappings": {
                "key": {
                    "type": "keyword",
                    "script": {
                        "source": "emit(doc['id'].value.substring(0,20))"
                    }
                }
            },
            "aggs": {
                "my_buckets": {
                    "composite": {
                        "size": str(tailleBuckets),
                        "after": {
                            "keyId": str(keyId)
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
    return requete


def getScrollIdEtAfficheResultats(response):
    after_key = ""
    if 'aggregations' in response:
        aggs = response['aggregations']
    if 'my_buckets' in aggs:
        my_buckets = aggs['my_buckets']
        if 'after_key' in my_buckets:
            after_key = my_buckets['after_key']['keyId']
        if 'buckets' in my_buckets:
            buckets = my_buckets['buckets']
            for bucket in buckets:
                print(bucket['key']['keyId'])
    return after_key



response = esclient.search(index=indexe, body=getQuery(precision, justeCode, tailleBuckets,), size=0)
after_key = getScrollIdEtAfficheResultats(response)

while after_key != "":
    response = esclient.search(index=indexe, body=getPagination(precision, justeCode, tailleBuckets, after_key), size=0)
    after_key = getScrollIdEtAfficheResultats(response)
