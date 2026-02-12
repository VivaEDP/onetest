# Case: send mq message
POST {{BASE_URL}}/api/mq/
Authorization: Bearer {{TESTER_API_KEY}}
[Multipart]
ptCod: GOV
file: file,example.txt;
HTTP 200
