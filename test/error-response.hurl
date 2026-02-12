# Case: not authorization
GET {{BASE_URL}}/api/db/table/ALIEN
## Authorization: Bearer {{TESTER_API_KEY}}
[Options]
# verbose: true
HTTP 403
Content-Type: application/json

# Case: resource table not found
GET {{BASE_URL}}/api/db/table/ALIEN
Authorization: Bearer {{TESTER_API_KEY}}
HTTP 404
Content-Type:  application/json
[Asserts]
jsonpath "$.code" == "RESOURCE-404"
jsonpath "$.message" == "table with ID ALIEN not found."

# Case: internal error on bad custom SQL query
GET {{BASE_URL}}/api/db/query
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
sql: select w.account_id, a.email,w.money from ALIEN a,wallet w where a.id=w.account_id
HTTP 500
Content-Type: application/json
[Asserts]
jsonpath "$.code" == "000000"
jsonpath "$.message" == "Internal Server Error"
