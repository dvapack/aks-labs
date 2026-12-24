1. Откройте папку lab2 в терминале. Для запуска нужны JDK 21, Maven 3.9 и PostgreSQL.

2. При первом запуске создайте пользователя и базу данных. Если у администратора PostgreSQL другое имя, замените postgres в командах createuser и createdb.

   ```sh
   createuser -h 127.0.0.1 -U postgres -P aks_lab2
   createdb -h 127.0.0.1 -U postgres -O aks_lab2 -E UTF8 -T template0 aks_lab2
   psql -h 127.0.0.1 -U aks_lab2 -d aks_lab2 -v ON_ERROR_STOP=1 -1 -f init.sql
   ```

3. Соберите и запустите приложение. После read введите пароль пользователя aks_lab2 и нажмите Enter.

   ```sh
   mvn package
   read -rs DB_PASSWORD && DB_PASSWORD="$DB_PASSWORD" java -jar target/lab2-1.0.jar
   ```

4. Откройте [список товаров](http://localhost:8081/).
