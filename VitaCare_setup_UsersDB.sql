
USE vitacare_login;


CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL 
);



/*INSERT INTO users (username, password) VALUES 
('Palesa','@5600');
*/

SELECT * FROM users;
