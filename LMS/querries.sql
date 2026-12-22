use lms_db_nov_2026;
Create table category(
id INT primary key auto_increment,
name varchar(255) not null);

Create table product(
	id int primary key auto_increment,
    name varchar(255) not null,
    price double not null,
    category_id int not null,
    constraint fk_product_category FOREIGN key (category_id) references category (id)
 );

desc category;
desc product;

show tables;
desc user;

insert into user (username, password,role,is_active) values
('test','test','LEARNER',TRUE);

SELECT * FROM USER WHERE (username='test');
INSERT INTO category (name)
VALUES
('Electronics'),
('Accessories'),
('Computer Peripherals');

INSERT INTO product (name, price, category_id)
VALUES
('Laptop', 55000.00, 1),
('Wireless Mouse', 750.00, 2),
('Mechanical Keyboard', 2500.00, 2);