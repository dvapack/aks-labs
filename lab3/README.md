JAX-RS входит в Jakarta EE и подходит для реализации REST API в приложении из первой работы. Я выбрал Spring REST, поскольку во второй работе уже используются Spring MVC и Hibernate. Для реализации API достаточно добавить REST-контроллеры и использовать существующие сервисы.

1. Откройте папку lab3 в терминале. Для запуска нужны JDK 21, Maven 3.9 и PostgreSQL.

2. При первом запуске создайте пользователя и базу данных. Если у администратора PostgreSQL другое имя, замените postgres в командах createuser и createdb.

   ```sh
   createuser -h 127.0.0.1 -U postgres -P aks_lab3
   createdb -h 127.0.0.1 -U postgres -O aks_lab3 -E UTF8 -T template0 aks_lab3
   psql -h 127.0.0.1 -U aks_lab3 -d aks_lab3 -v ON_ERROR_STOP=1 -1 -f init.sql
   ```

3. Соберите и запустите приложение. После read введите пароль пользователя aks_lab3 и нажмите Enter.

   ```sh
   mvn package
   read -rs DB_PASSWORD && DB_PASSWORD="$DB_PASSWORD" java -jar target/lab3-1.0.jar
   ```

4. Откройте [список товаров](http://localhost:8082/) или [REST API](http://localhost:8082/api/products).
