CREATE TABLE category (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name varchar(80) NOT NULL,
    description varchar(250) NOT NULL
);

CREATE TABLE product (
    id integer GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name varchar(100) NOT NULL,
    price numeric(10, 2) NOT NULL CHECK (price >= 0),
    quantity integer NOT NULL CHECK (quantity >= 0),
    category_id integer NOT NULL REFERENCES category(id)
);

INSERT INTO category (name, description) VALUES
    ('Письменные принадлежности', 'Ручки, карандаши и маркеры'),
    ('Бумажная продукция', 'Тетради и блокноты');

INSERT INTO product (name, price, quantity, category_id) VALUES
    ('Ручка шариковая синяя', 24.50, 37, 1),
    ('Карандаш HB', 15.00, 12, 1),
    ('Тетрадь в клетку, 48 листов', 49.90, 8, 2);
