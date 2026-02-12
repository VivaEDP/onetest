# Case: records by join tables
GET {{BASE_URL}}/api/db/query
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
sql: select c.name, c.address, o.* from orders o, customers c where o.customer_id=c.id
HTTP 200
Content-Type: text/csv;charset=utf-8
```
NAME,ADDRESS,ID,PRICE,CUSTOMER_ID,CREATED_AT,UPDATED_AT
TMall,Hang Zhou E Street,1,4,1,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
HKMall,Kowloon N 18 Road,2,9,2,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
TMall,Hang Zhou E Street,3,1,1,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: records with limit and offset
GET {{BASE_URL}}/api/db/query
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
sql: select c.name, c.address, o.* from orders o, customers c where o.customer_id=c.id
_limit: 2
_offset: 1
HTTP 200
Content-Type: text/csv;charset=utf-8
```
NAME,ADDRESS,ID,PRICE,CUSTOMER_ID,CREATED_AT,UPDATED_AT
HKMall,Kowloon N 18 Road,2,9,2,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
TMall,Hang Zhou E Street,3,1,1,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```
