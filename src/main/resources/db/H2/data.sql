insert into users(name, password, api_key) values('tester', '$2b$12$28BNzRqAGl1/4lDsjKyQReVYqAR.3iGIwPYekOWoLG5/0WfRfobIS', 'test-api-key');
insert into customers(name, address,created_at, updated_at) values('TMall', 'Hang Zhou E Street','2026-02-07 05:27:48.786','2026-02-07 05:27:48.786');
insert into customers(name, address,created_at, updated_at) values('HKMall', 'Kowloon N 18 Road','2026-02-07 05:27:48.786','2026-02-07 05:27:48.786');

INSERT INTO orders (price, customer_id,created_at, updated_at) VALUES (3.50, 1,'2026-02-07 05:27:48.786','2026-02-07 05:27:48.786');
INSERT INTO orders (price, customer_id,created_at, updated_at) VALUES (8.75, 2,'2026-02-07 05:27:48.786','2026-02-07 05:27:48.786');
INSERT INTO orders (price, customer_id,created_at, updated_at) VALUES (1.20, 1,'2026-02-07 05:27:48.786','2026-02-07 05:27:48.786');
