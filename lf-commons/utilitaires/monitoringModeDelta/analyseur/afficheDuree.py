# -*- coding: utf-8 -*-
import sys
from datetime import datetime

debut=sys.argv[1]
fin=sys.argv[2]
FMT='%Y-%m-%d %H:%M:%S'

delta=datetime.strptime(fin, FMT) - datetime.strptime(debut, FMT)

print("    - Durée : " + str(delta))
