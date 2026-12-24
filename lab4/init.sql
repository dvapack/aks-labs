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

CREATE TABLE outbox (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    payload text NOT NULL
);

CREATE TABLE change_log (
    event_id bigint PRIMARY KEY,
    logged_at timestamptz NOT NULL DEFAULT now(),
    operation text NOT NULL,
    entity_type text NOT NULL,
    entity_id integer NOT NULL,
    details jsonb NOT NULL
);

CREATE TABLE stock_notification (
    event_id bigint PRIMARY KEY
);
