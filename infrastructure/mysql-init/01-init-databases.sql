-- Create databases for each microservice
CREATE DATABASE IF NOT EXISTS products_db;
CREATE DATABASE IF NOT EXISTS orders_db;
CREATE DATABASE IF NOT EXISTS payments_db;

-- Grant permissions
GRANT ALL PRIVILEGES ON products_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON orders_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON payments_db.* TO 'root'@'%';

FLUSH PRIVILEGES;
