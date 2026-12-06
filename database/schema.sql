CREATE DATABASE IF NOT EXISTS spaceshare;
USE spaceshare;

CREATE TABLE users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  email VARCHAR(80) UNIQUE NOT NULL,
  membership VARCHAR(10) DEFAULT 'BASIC'
);

CREATE TABLE resources (
  resource_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  type VARCHAR(20) NOT NULL,
  capacity INT NOT NULL,
  hourly_rate DECIMAL(8,2) NOT NULL,
  status VARCHAR(15) DEFAULT 'AVAILABLE'
);

CREATE TABLE bookings (
  booking_id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  resource_id INT NOT NULL,
  booking_date DATE NOT NULL,
  start_hour INT NOT NULL,
  duration INT NOT NULL,
  total_cost DECIMAL(10,2),
  status VARCHAR(15) DEFAULT 'ACTIVE',
  FOREIGN KEY (user_id) REFERENCES users(user_id),
  FOREIGN KEY (resource_id) REFERENCES resources(resource_id)
);

INSERT INTO users(name,email,membership) VALUES
('Amit Shah','amit@mail.com','PREMIUM'),('Riya Patil','riya@mail.com','BASIC');
INSERT INTO resources(name,type,capacity,hourly_rate) VALUES
('Desk-A1','DESK',1,100),('Room-Alpha','MEETING_ROOM',8,400),('Hall-Grand','CONFERENCE_HALL',50,1500);