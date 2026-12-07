-- Fictional demo records; run once after schema.sql.
START TRANSACTION;
INSERT INTO member (name,email) VALUES
('Ali Hassan','ali@example.com'),('Reem Saleh','reem@example.com'),
('Omar Fahad','omar@example.com'),('Lina Ahmed','lina@example.com'),('Zaid Noor','zaid@example.com');
INSERT INTO trainer (name,specialty,contact) VALUES
('Sara','Yoga','sara@gym.example'),('Nora','Pilates','nora@gym.example'),('Ahmed','Boxing','ahmed@gym.example');
INSERT INTO membership_plan (name,duration_months,price,benefits) VALUES
('Basic',1,150,'Gym access'),('Premium',1,260,'Gym + classes'),('Student',1,110,'Discounted access');
INSERT INTO gym_class (name,trainer_id,weekday,start_time,capacity) VALUES
('Yoga',1,'Mon','17:00',20),('Pilates',2,'Tue','18:00',15),('Boxing',3,'Wed','19:00',12),
('Morning Yoga',1,'Thu','08:00',18),('Advanced Boxing',3,'Fri','17:00',10),('Small Group Yoga',1,'Sat','09:00',1);
-- Relative dates keep active/expired examples useful on any demo day.
INSERT INTO subscription (member_id,plan_id,start_date,end_date,cancelled) VALUES
(1,1,CURRENT_DATE - INTERVAL 60 DAY,CURRENT_DATE - INTERVAL 31 DAY,0),
(1,2,CURRENT_DATE - INTERVAL 5 DAY,CURRENT_DATE + INTERVAL 24 DAY,0),
(2,1,CURRENT_DATE - INTERVAL 4 DAY,CURRENT_DATE + INTERVAL 25 DAY,0),
(3,3,CURRENT_DATE - INTERVAL 60 DAY,CURRENT_DATE - INTERVAL 31 DAY,0),
(4,2,CURRENT_DATE - INTERVAL 3 DAY,CURRENT_DATE + INTERVAL 26 DAY,0);
INSERT INTO payment (subscription_id,amount,paid_on,method) VALUES
(1,150,CURRENT_DATE - INTERVAL 60 DAY,'Card'),(2,260,CURRENT_DATE - INTERVAL 5 DAY,'Card'),
(3,150,CURRENT_DATE - INTERVAL 4 DAY,'Cash'),(4,110,CURRENT_DATE - INTERVAL 60 DAY,'Transfer'),
(5,260,CURRENT_DATE - INTERVAL 3 DAY,'Card');
INSERT INTO enrollment (member_id,class_id,enrolled_on,status,cancelled_on) VALUES
(1,1,CURRENT_DATE - INTERVAL 5 DAY,'Confirmed',NULL),(1,3,CURRENT_DATE - INTERVAL 4 DAY,'Confirmed',NULL),
(2,1,CURRENT_DATE - INTERVAL 4 DAY,'Confirmed',NULL),(4,2,CURRENT_DATE - INTERVAL 3 DAY,'Confirmed',NULL),
(2,4,CURRENT_DATE - INTERVAL 2 DAY,'Confirmed',NULL),(1,6,CURRENT_DATE - INTERVAL 1 DAY,'Confirmed',NULL),
(3,2,CURRENT_DATE - INTERVAL 7 DAY,'Cancelled',CURRENT_DATE - INTERVAL 6 DAY);
COMMIT;
