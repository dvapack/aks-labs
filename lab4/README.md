1. Откройте папку lab4 в терминале. Для запуска нужны JDK 21, Maven 3.9, PostgreSQL и Docker.

2. При первом запуске создайте пользователя и базу данных. Если у администратора PostgreSQL другое имя, замените postgres в командах createuser и createdb.

   ```sh
   createuser -h 127.0.0.1 -U postgres -P aks_lab4
   createdb -h 127.0.0.1 -U postgres -O aks_lab4 -E UTF8 -T template0 aks_lab4
   psql -h 127.0.0.1 -U aks_lab4 -d aks_lab4 -v ON_ERROR_STOP=1 -1 -f init.sql
   ```

3. Запустите Mailpit, если он ещё не запущен.

   ```sh
   docker run -d --rm --name aks-mailpit -p 127.0.0.1:1025:1025 -p 127.0.0.1:8025:8025 axllent/mailpit
   ```

4. Соберите и запустите приложение. После read введите пароль пользователя aks_lab4 и нажмите Enter.

   ```sh
   mvn package
   read -rs DB_PASSWORD && DB_PASSWORD="$DB_PASSWORD" java -jar target/lab4-1.0.jar
   ```

5. Откройте [список товаров](http://localhost:8083/) и [почту Mailpit](http://localhost:8025).
