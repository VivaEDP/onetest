# Case: all records
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
HTTP 200
Content-Type:  text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
1,TMall,Hang Zhou E Street,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: by primary key
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
ID: 2
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: multiple by primary keys
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
ID: 1
ID: 2
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
1,TMall,Hang Zhou E Street,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: multiple by greater than
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
ID: >0
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
1,TMall,Hang Zhou E Street,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: multiple by less or equal than
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
ID: <=1
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
1,TMall,Hang Zhou E Street,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: multiple by between
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
ID: >1
ID: <3
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: multiple by between inclusive
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
ID: >=1
ID: <=2
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
1,TMall,Hang Zhou E Street,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: multiple fields
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
ID: >=2
NAME: HKMall
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: order by and limit and offset
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
_order: -NAME
_order: id
_limit: 1
_offset: 1
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: order by and limit and offset and more
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
# ID: >=1
# ID: <=2
ID: 1
ID: 2
ID: 8
_order: -id
_order: ADDRESS
_limit: 3
_offset: 1
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
1,TMall,Hang Zhou E Street,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: limit
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
_limit: 1
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
1,TMall,Hang Zhou E Street,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: offset
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
_offset: 1
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: order by descending
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
_order: -NAME
_order: -id
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
1,TMall,Hang Zhou E Street,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: order by descending
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
_order: -id
_order: -NAME
HTTP 200
Content-Type: text/csv;charset=utf-8
```
ID,NAME,ADDRESS,CREATED_AT,UPDATED_AT
2,HKMall,Kowloon N 18 Road,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
1,TMall,Hang Zhou E Street,2026-02-07 05:27:48.786,2026-02-07 05:27:48.786
```

# Case: selected columns
GET {{BASE_URL}}/api/db/table/customers
Authorization: Bearer {{TESTER_API_KEY}}
[Query]
 _select: name,address
HTTP 200
Content-Type: text/csv;charset=utf-8
```
NAME,ADDRESS
TMall,Hang Zhou E Street
HKMall,Kowloon N 18 Road
```
