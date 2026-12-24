1. Откройте папку lab1 в терминале. Для запуска нужны JDK 21, Maven 3.9, PostgreSQL и GlassFish 8 (asadmin в PATH).

2. При первом запуске создайте пользователя и базу данных. Если у администратора PostgreSQL другое имя, замените postgres в командах createuser и createdb.

   ```sh
   createuser -h 127.0.0.1 -U postgres -P aks_lab1
   createdb -h 127.0.0.1 -U postgres -O aks_lab1 -E UTF8 -T template0 aks_lab1
   psql -h 127.0.0.1 -U aks_lab1 -d aks_lab1 -v ON_ERROR_STOP=1 -1 -f init.sql
   ```

3. Запустите GlassFish.

   ```sh
   asadmin start-domain domain1
   ```

4. При первом запуске подключите драйвер PostgreSQL.

   ```sh
   curl -fLO https://repo.maven.apache.org/maven2/org/postgresql/postgresql/42.7.11/postgresql-42.7.11.jar
   asadmin add-library postgresql-42.7.11.jar
   asadmin restart-domain domain1
   ```

5. Один раз настройте подключение к базе. Для stationery-db введите пароль пользователя aks_lab1.

   ```sh
   asadmin create-password-alias stationery-db
   asadmin create-jdbc-connection-pool --datasourceclassname org.postgresql.ds.PGSimpleDataSource --restype javax.sql.DataSource --property 'serverName=127.0.0.1:portNumber=5432:databaseName=aks_lab1:user=aks_lab1' StationeryPool
   asadmin set 'resources.jdbc-connection-pool.StationeryPool.property.password=${ALIAS=stationery-db}'
   asadmin create-jdbc-resource --connectionpoolid StationeryPool jdbc/Stationery
   ```

6. Соберите и разверните приложение.

   ```sh
   mvn package
   asadmin deploy --force=true --name lab1 --contextroot lab1 target/lab1-1.0.war
   ```

7. Откройте [список товаров](http://localhost:8080/lab1/).
