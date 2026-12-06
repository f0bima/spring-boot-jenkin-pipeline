# Spring Boot Starter

Project Spring Boot (Java 25 + Maven) yang dikonfigurasi menggunakan DevContainer (`.devcontainer/devcontainer.json` & `.devcontainer/docker-compose.yml`).

---

## Prasyarat

Sebelum menjalankan project, pastikan hal berikut sudah siap:

1. **Docker Desktop** sudah terinstal dan sedang berjalan.
2. **PostgreSQL** sudah berjalan dan dapat diakses dari dalam container (misalnya via `host.docker.internal:5444`).
3. File **`starter/.env`** sudah tersedia dan terisi dengan benar:
   ```env
   DB_URL=jdbc:postgresql://host.docker.internal:5444/spring-boot
   DB_USERNAME=your_username
   DB_PASSWORD=your_password
   LIQUIBASE_ENABLED=true
   APP_PORT=8080
   ```

---

## Cara 1: Menjalankan di VS Code

1. Pastikan ekstensi **Dev Containers** (`ms-vscode-remote.remote-containers`) sudah terinstal di VS Code.
2. Buka folder root project (`springboot`) di VS Code.
3. Tekan `Ctrl+Shift+P` (atau `Cmd+Shift+P` di macOS), lalu pilih:
   **`Dev Containers: Reopen in Container`**
4. Tunggu hingga proses build/start container selesai.
5. Buka terminal di VS Code (otomatis berada di dalam container `/workspaces/springboot`), lalu jalankan:
   ```bash
   cd starter
   ./mvnw spring-boot:run
   ```

---

## Cara 2: Menjalankan di Antigravity (via DevContainer CLI)

Karena Antigravity tidak menggunakan ekstensi Dev Containers milik VS Code, container dijalankan menggunakan **`@devcontainers/cli`** dari terminal Antigravity.

### 1. Instalasi DevContainer CLI

Pastikan **Node.js** sudah terinstal di komputer Anda, lalu install `@devcontainers/cli` secara global:

```bash
npm install -g @devcontainers/cli
```

Verifikasi instalasi berhasil:

```bash
devcontainer --version
```

### 2. Menyalakan DevContainer

Buka terminal di Antigravity pada folder root project (`springboot`), lalu jalankan:

```bash
devcontainer up --workspace-folder .
```

> **Tip:** Jika Anda baru saja mengubah `.devcontainer/devcontainer.json` atau `.devcontainer/docker-compose.yml`, recreate container dengan:
>
> ```bash
> devcontainer up --workspace-folder . --remove-existing-container
> ```

### 3. Menjalankan Aplikasi Spring Boot

Jalankan Spring Boot di dalam container yang sudah menyala:

```bash
devcontainer exec --workspace-folder . bash -c "cd starter && ./mvnw spring-boot:run"
```

Atau jika ingin masuk ke shell container terlebih dahulu:

```bash
devcontainer exec --workspace-folder . bash
cd starter
./mvnw spring-boot:run
```

> Karena `spring-boot-devtools` sudah aktif, perubahan kode yang Anda edit di Antigravity akan otomatis me-restart aplikasi di dalam container.

---

## Mengakses Aplikasi

Setelah aplikasi berjalan, buka di browser atau API client:

- **Base URL:** `http://localhost:8080`
- **Dokumentasi API (Scalar):** `http://localhost:8080/scalar`

> **Catatan tentang `APP_PORT`:**
>
> - `env_file: ../starter/.env` di `.devcontainer/docker-compose.yml` memasukkan environment variable ke dalam container untuk dibaca oleh Spring Boot (`server.port=${APP_PORT:8080}`).
> - Mapping port di Docker Compose (`${APP_PORT:-8080}:${APP_PORT:-8080}`) secara default menggunakan `8080:8080`. Jika ingin mengganti port selain `8080`, pastikan `APP_PORT` juga di-set di `.devcontainer/.env` atau environment terminal host sebelum menjalankan `devcontainer up`.

---

## Database Migration (Liquibase)

Project ini menggunakan **Liquibase** dengan format YAML. Master changelog berada di `starter/src/main/resources/db/changelog/db.changelog-master.yaml`.

### 1. Step Membuat Migrasi Baru

1. **Buat file changelog baru** di folder `starter/src/main/resources/db/changelog/changes/` dengan nomor urut berurutan, misalnya `002-create-store-table.yaml`.
2. **Definisikan `changeSet`** di dalam file tersebut:
   - `id`: unik (samakan dengan nama file, misal `002-create-store-table`) dan `author`.
   - `preConditions` _(opsional, direkomendasikan)_: misalnya `not` -> `tableExists` dengan `onFail: MARK_RAN` agar aman jika tabel sudah ada.
   - `changes`: perubahan skema (`createTable`, `addColumn`, `createIndex`, dll.).
   - `rollback`: perintah rollback (misal `dropTable`) agar perubahan dapat dibatalkan bila diperlukan.

   Contoh:

   ```yaml
   databaseChangeLog:
     - changeSet:
         id: 002-create-store-table
         author: starter
         preConditions:
           - onFail: MARK_RAN
           - not:
               - tableExists:
                   tableName: store
         changes:
           - createTable:
               tableName: store
               columns:
                 - column:
                     name: id
                     type: BIGINT
                     autoIncrement: true
                     constraints:
                       primaryKey: true
                       nullable: false
                 - column:
                     name: name
                     type: VARCHAR(100)
                     constraints:
                       nullable: false
                 - column:
                     name: created_at
                     type: TIMESTAMP
                     defaultValueComputed: CURRENT_TIMESTAMP
                     constraints:
                       nullable: false
         rollback:
           - dropTable:
               tableName: store
   ```

3. **Daftarkan file ke master changelog** di `starter/src/main/resources/db/changelog/db.changelog-master.yaml`:
   ```yaml
   databaseChangeLog:
     - include:
         file: db/changelog/changes/001-create-products-table.yaml
     - include:
         file: db/changelog/changes/002-create-store-table.yaml
   ```

### 2. Cara Apply Migrasi

#### Opsi A: Otomatis saat Spring Boot dijalankan

Pastikan `LIQUIBASE_ENABLED=true` di `starter/.env` (bersama `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`). Saat aplikasi dijalankan (`./mvnw spring-boot:run`), Liquibase otomatis mengeksekusi `changeSet` yang belum tercatat di tabel `databasechangelog`.

#### Opsi B: Manual via Maven Liquibase Plugin (tanpa menyalakan aplikasi)

Jalankan dari folder `starter` (di dalam DevContainer, atau dari terminal lokal dengan menyesuaikan `DB_URL`):

- **Cek status migrasi yang pending:**
  ```bash
  cd starter
  ./mvnw liquibase:status \
    -Dliquibase.url="$DB_URL" \
    -Dliquibase.username="$DB_USERNAME" \
    -Dliquibase.password="$DB_PASSWORD"
  ```
- **Apply migrasi:**
  ```bash
  cd starter
  ./mvnw liquibase:update \
    -Dliquibase.url="$DB_URL" \
    -Dliquibase.username="$DB_USERNAME" \
    -Dliquibase.password="$DB_PASSWORD"
  ```
- **Rollback 1 `changeSet` terakhir:**
  ```bash
  cd starter
  ./mvnw liquibase:rollback \
    -Dliquibase.rollbackCount=1 \
    -Dliquibase.url="$DB_URL" \
    -Dliquibase.username="$DB_USERNAME" \
    -Dliquibase.password="$DB_PASSWORD"
  ```
