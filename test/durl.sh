#!/bin/env bash
container=`docker ps|grep QM1|cut -d' ' -f1`

queue=$1 # DEV.QUEUE.1
participant=$2
msg=$3

mq_filter1_key=APP_PT_COD
mq_filter1_val=$participant
mq_filter2_key=APP_USRID
mq_filter2_val=tester

endpoint="https://localhost:9443/ibmmq/rest/v3/messaging/qmgr/QM1/queue/$queue/message"
http_headers=(-H "ibm-mq-rest-csrf-token: value" -H "Content-Type: text/plain;charset=utf-8")
mq_headers=(-H "ibm-mq-usr: $mq_filter1_key;\"$mq_filter1_val\";string" -H "ibm-mq-usr: $mq_filter2_key;\"$mq_filter2_val\";string")
#HEADERS=(-H "X-API-KEY: $API_KEY" -H "Content-Type: application/xml")

#docker exec $container curl -sv -k $endpoint -u app:passw0rd "${http_headers[@]}" "${mq_headers[@]}" --data "${msg}"
docker exec $container curl -s -k $endpoint -u app:passw0rd "${http_headers[@]}" "${mq_headers[@]}" --data "${msg}"
echo "done $?"
