# Gestion du parc automobile

Java Swing desktop application with a MySQL database.

## Run the app and database in Docker

The app is a Swing desktop GUI. Compose builds it with Java 17 and MySQL
Connector/J, then connects it to the database container. On macOS, install
and open [XQuartz](https://www.xquartz.org/) to provide an X11 display. In
XQuartz settings, enable **Allow connections from network clients**, restart
XQuartz, then run this in the project directory:

```sh
xhost +localhost
docker compose up --build
```

The app window should open on your desktop. On first launch, its login screen
password is `1234`. Use **Paramètres** in the sidebar to update the displayed
name or change the password. These settings persist in a separate Docker
volume. On Linux with X11, use `xhost +local:docker` and the same Compose
command. Wayland and Windows require a compatible X server/display setup.

The sidebar opens separate pages for the dashboard, vehicle lists, availability,
statistics, and **Marques et modèles**. Search can be scoped by type. Use
Ctrl-click to select multiple vehicles and delete them together after
confirmation. The vehicle form validates fields inline and formats dates as
`dd/MM/yyyy` while typing.

Makes and models are stored in the database. Models belong to a make. Add them
from the **Marques et modèles** page or use the **+** buttons in the vehicle
form. The vehicle form reloads the model choices when you change the make, and
the database rejects any vehicle/model pair whose make does not match.

The app uses `db:3306` inside Compose. The default MySQL root password is
`parc-auto-local`. To change it, copy `.env.example` to `.env`, edit
`DB_ROOT_PASSWORD`, and recreate the database volume if MySQL already
initialized with the previous password.

### Existing database upgrade

If the database volume was created with the earlier schema that stored make
and model as text on each vehicle, run this one-time migration before starting
the updated app. Back up the database first; the migration copies the existing
values into the catalogs and then replaces the old text columns with catalog
references.

If that old database does not yet have the insurance and inspection date
columns, apply `ajout_dates.sql` once before the catalog migration. Skip it if
those columns already exist.

```sh
docker exec -i parc-automobile-db mysql -uroot -pparc-auto-local < migration_catalogues.sql
```

If you changed `DB_ROOT_PASSWORD`, use that password in the command. Fresh
database volumes already use the new schema and do not need this migration.

If you have already run `migration_catalogues.sql` on an earlier version of the
catalog schema, run this additional one-time migration to enforce the
make/model pairing in MySQL:

```sh
docker exec -i parc-automobile-db mysql -uroot -pparc-auto-local < migration_modele_marque_fk.sql
```

If the database is already using the catalog schema, also run this one-time
migration to allow cars without a make or model. Trucks still require both in
the application:

```sh
docker exec -i parc-automobile-db mysql -uroot -pparc-auto-local < migration_marque_facultative_voiture.sql
```

## Run only the database in Docker

To run the database in Docker while compiling and launching the app on your
host, run:

```sh
docker compose up -d db
```

Install Java 17 or newer and MySQL Connector/J, then place the connector JAR
in `lib/` and run:

```sh
mkdir -p out
javac -cp 'lib/*' -d out $(find src -name '*.java')
java -cp 'out:lib/*' glaaplication.parcAutomobile
```

The host app connects to `localhost:3306`; you can override `DB_URL`,
`DB_USER`, and `DB_PASSWORD` if needed.

## Stop or reset

```sh
docker compose down
docker compose down -v
```

The first command stops containers but keeps database data and app settings.
The second also deletes both volumes, including the name and password settings.
`parc_automobile.sql` runs only when the database volume
is first created. For an older database, follow **Existing database upgrade**
above; only run `ajout_dates.sql` if its date columns are missing.
